package gov.dolr.wdcpmksy3.DPR.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import gov.dolr.wdcpmksy3.DPR.Dto.DprHeadCodeAndDescDto;
import gov.dolr.wdcpmksy3.DPR.entity.DprDetails;
import gov.dolr.wdcpmksy3.DPR.entity.DprOtherDtl;
import gov.dolr.wdcpmksy3.DPR.entity.WdcpmksyProjectPhysicalPlanDetails;
import gov.dolr.wdcpmksy3.DPR.repository.MOtherHeadsRepository;
import gov.dolr.wdcpmksy3.DPR.repository.MPhyHeadsRepository;
import gov.dolr.wdcpmksy3.DPR.service.AddAnnualDPRTargetService;
import gov.dolr.wdcpmksy3.PPR.entity.MPpr;
import gov.dolr.wdcpmksy3.PPR.service.FinYearService;
import gov.dolr.wdcpmksy3.common.CommonFunctions;
import gov.dolr.wdcpmksy3.entity.WdcpmksyUserProjectMap;
import gov.dolr.wdcpmksy3.repository.WdcpmksyUserProjectMapRepository;
import gov.dolr.wdcpmksy3.service.IPService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class AddAnnualDPRTargetController {
	
	@Autowired
    private FinYearService finService;
	
	@Autowired
	private WdcpmksyUserProjectMapRepository userProjectMapRepository;
	
	@Autowired
	private MOtherHeadsRepository mOtherHeadsRepo;
	
	@Autowired
	private MPhyHeadsRepository mPhyHeadsRepo;
	
	@Autowired
	private AddAnnualDPRTargetService addAnnualDPRTargetServ;
	
	@GetMapping("/addDPRAnnualTarget")
    public String getDPRAnnualTarget(@RequestParam(required = false) String superHead, HttpSession session, 
    		Model model, @RequestParam(required = false) Integer project, @RequestParam(required = false) Integer fyear, @RequestParam(required = false) String head) {
		
		String userid=(String)session.getAttribute("userid");
		if(userid==null){
            return "redirect:/login";
        }
		Integer regId = Integer.parseInt(session.getAttribute("regid").toString());
		List<WdcpmksyUserProjectMap> projectMappings = userProjectMapRepository.findByUser_RegId(regId);
		List<MPpr> projectList = projectMappings.stream()
	            .map(WdcpmksyUserProjectMap::getProject)
	            .filter(Objects::nonNull).sorted(Comparator.comparing(MPpr::getProjectName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))).toList();
		if(superHead != null) {
			if(project != null) {
				List<DprHeadCodeAndDescDto> dtolist = addAnnualDPRTargetServ.getDPRHeadList(superHead, project);
				model.addAttribute("pprId", project);
				model.addAttribute("finYearList", finService.getFinYearCdAndDesc());
				model.addAttribute("headList", dtolist);
				if(fyear != null)
					model.addAttribute("selectedFinYrCd", fyear);
				if(head != null) {
					model.addAttribute("activityList", addAnnualDPRTargetServ.getDPRActivityList(superHead, head));
					model.addAttribute("selectedHead", head);
				}
			}
			model.addAttribute("superHead",superHead);
			model.addAttribute("pprList", projectList);
		}
			
		Map<String, String> superHeadMap = new LinkedHashMap<>();
		superHeadMap.put("EPA", "EPA/Livlihood/Production");
		superHeadMap.put("NRM", "NRM");
		superHeadMap.put("Other", "Other");
		List<WdcpmksyProjectPhysicalPlanDetails> dprAnnualTargetList = new ArrayList<>();
		
		
		model.addAttribute("superHeadMap",superHeadMap);
//		model.addAttribute("dprOtherTargetList", dprOtherDtlList);
//		model.addAttribute("statusCheck", dprOtherDtlList != null && dprOtherDtlList.stream().anyMatch(dtl -> dtl.getStatus() != null && dtl.getStatus() == 'D'));
		return "dpr/addAnnualDPRTarget";
	}
	
	@GetMapping("/getUnitDescByActivityAnnually")
	@ResponseBody
	public ResponseEntity<Map<String, String>> getUnitDescByActivity(@RequestParam String superHead, @RequestParam String head,
	               @RequestParam Integer actId, @RequestParam Integer projectId, @RequestParam Integer finYrCd) {
	    String unitDesc = null;
	    String status = null;
	    unitDesc = addAnnualDPRTargetServ.getUnitDescByActivity(superHead, head, actId);
	    // Check if this activity already exists for the given project + head
	    status = addAnnualDPRTargetServ.checkExistsActivity(projectId, finYrCd, actId);
	    if (unitDesc == null) {
	        return ResponseEntity.notFound().build();
	    }
	    Map<String, String> response = new HashMap<>();
	    response.put("unitDesc", unitDesc);
	    response.put("status", status);
	    return ResponseEntity.ok(response);
	}
	
	@PostMapping("/saveDPRAnnualTarget")
	public String saveDPRAnnualTarget(@RequestParam String superHead, @RequestParam Integer project,
			@RequestParam Integer fyear,
	        @RequestParam String head,
	        @RequestParam Integer activity,
	        @RequestParam BigDecimal target,
	        @RequestParam String action,
	        HttpSession session,
	        HttpServletRequest request,
	        RedirectAttributes redirectAttributes) {
	    String userid = (String) session.getAttribute("userid");
	    if (userid == null) {
	        return "redirect:/login";
	    }
	    if (superHead == null || project == null|| fyear == null || head == null || activity == null || target == null || target.compareTo(BigDecimal.ZERO) < 0) {
	        redirectAttributes.addFlashAttribute("errorMessage", "Please enter valid project, head, activity and target details.");
	        return "redirect:/addAnnualDPRTarget";
	    }
	    try {
	    	addAnnualDPRTargetServ.saveDPRAnnualTarget(superHead, project, fyear, activity, target, userid, CommonFunctions.getClientIpAddr(request), head);
	        redirectAttributes.addFlashAttribute("success", "DPR Annual Target saved successfully.");
	    } catch (RuntimeException e) {
	        redirectAttributes.addFlashAttribute("error", "Unable to save DPR Annual Target.");
	    }

	    return "redirect:/addAnnualDPRTarget";
	}
	
	@GetMapping("/getAnnualDPRTargetDtlEditById")
	@ResponseBody
	public Map<String,Object> getAnnualDPRTargetDtlEditById(@RequestParam Integer id) {
	    return addAnnualDPRTargetServ.getAnnualDPRTargetDtlEditById(id);
	}
	
	@GetMapping("/deleteDPRAnnualTarget")
    public String deleteDPRAnnualTarget(HttpSession session, Model model, @RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
		String userId =(String) session.getAttribute("userid");
        if (userId == null) 
			return "redirect:/login";
		try {
	        addAnnualDPRTargetServ.deleteDPRAnnualTarget(id);
	        redirectAttributes.addFlashAttribute("success","Record deleted successfully.");
	    } catch (Exception e) {
	        redirectAttributes.addFlashAttribute("error","Unable to delete record.");
	        e.printStackTrace();
	    }
		return "redirect:/addAnnualDPRTarget";
    }
	
	@PostMapping("/updateDPRAnnualTargetRecord")
	public String updateDPRAnnualTargetRecord(@RequestParam Integer planDtlId, @RequestParam BigDecimal target, 
			HttpServletRequest request, HttpSession session, RedirectAttributes redirectAttributes) {
		String userId = (String) session.getAttribute("userid");
		try {
			if (userId == null) 
				return "redirect:/login";
			boolean save = false;
			save = addAnnualDPRTargetServ.updateDPRAnnualTargetRecord(planDtlId, target, userId, CommonFunctions.getClientIpAddr(request));
			if (save)
				redirectAttributes.addFlashAttribute("success", "DPR Annual Target Update successfully.");
			else
				redirectAttributes.addFlashAttribute("error", "Unable to Update DPR Annual Target.");
		} 
	catch (Exception e) {
		e.printStackTrace();
		redirectAttributes.addFlashAttribute("error", "Unable to Update DPR Annual Target.");
	}
	    return "redirect:/addAnnualDPRTarget";
	}	
	
	@GetMapping("/completeDprAnnualTargetData")
	public String completeDprAnnualTargetData(@RequestParam(value = "id", required = false) Integer id,
	        @RequestParam(value = "ids", required = false) List<Integer> ids, RedirectAttributes redirectAttributes) {
	    try {
	        if (id != null) {
	        	addAnnualDPRTargetServ.completeDprAnnualTargetData(id);
	        	redirectAttributes.addFlashAttribute("success", "Record completed successfully.");
	        }
	        else if (ids != null && !ids.isEmpty()) {
	            for (Integer selectedId : ids) {
	            	addAnnualDPRTargetServ.completeDprAnnualTargetData(selectedId);
	            }
	            redirectAttributes.addFlashAttribute("success", "All Records completed successfully.");
	        } else 
	            redirectAttributes.addFlashAttribute("error", "No record selected.");
	    } catch (Exception e) {
	        redirectAttributes.addFlashAttribute("error", "Failed to complete records.");
	    }

	    return "redirect:/addAnnualDPRTarget";
	}

}
