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
import gov.dolr.wdcpmksy3.DPR.Dto.WdcpmksyProjectPhysicalPlanDtlDto;
import gov.dolr.wdcpmksy3.DPR.entity.DprDetails;
import gov.dolr.wdcpmksy3.DPR.entity.DprOtherDtl;
import gov.dolr.wdcpmksy3.DPR.entity.WdcpmksyProjectPhysicalPlanDetails;
import gov.dolr.wdcpmksy3.DPR.entity.WdcpmksyProjectPhysicalPlanTranx;
import gov.dolr.wdcpmksy3.DPR.repository.MOtherHeadsRepository;
import gov.dolr.wdcpmksy3.DPR.repository.MPhyHeadsRepository;
import gov.dolr.wdcpmksy3.DPR.repository.WdcpmksyProjectPhysicalPlanDetailsRepository;
import gov.dolr.wdcpmksy3.DPR.repository.WdcpmksyProjectPhysicalPlanTranxRepository;
import gov.dolr.wdcpmksy3.DPR.service.AddAnnualDPRTargetService;
import gov.dolr.wdcpmksy3.PPR.entity.MPpr;
import gov.dolr.wdcpmksy3.PPR.service.FinYearService;
import gov.dolr.wdcpmksy3.common.CommonFunctions;
import gov.dolr.wdcpmksy3.entity.WdcpmksyProjectVillageWc;
import gov.dolr.wdcpmksy3.entity.WdcpmksyUserProjectMap;
import gov.dolr.wdcpmksy3.repository.WdcpmksyProjectVillageWcRepository;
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
	
	@Autowired
	private WdcpmksyProjectPhysicalPlanDetailsRepository wdcpmksyProjectPhysicalPlanDetailsRepo;
	
	@Autowired
	private WdcpmksyProjectPhysicalPlanTranxRepository wdcpmksyProjectPhysicalPlanTranxRepo;
	
	@Autowired
	private WdcpmksyProjectVillageWcRepository wdcpmksyProjectVillgeWcRepo;
	
	@GetMapping("/addDPRAnnualTarget")
    public String getDPRAnnualTarget(@RequestParam(required = false) String superHead, HttpSession session, 
    		Model model, @RequestParam(required = false) Integer project, @RequestParam(required = false) Integer fyear, @RequestParam(required = false) String head) {
		List<WdcpmksyProjectPhysicalPlanDtlDto> dprAnnualTargetList = new ArrayList<>();
		String userid=(String)session.getAttribute("userid");
		if(userid==null){
            return "redirect:/login";
        }
		Integer regId = Integer.parseInt(session.getAttribute("regid").toString());
		List<WdcpmksyUserProjectMap> projectMappings = userProjectMapRepository.findByUser_RegId(regId);
		List<MPpr> projectList = projectMappings.stream().map(WdcpmksyUserProjectMap::getProject)
	            .filter(Objects::nonNull).sorted(Comparator.comparing(MPpr::getProjectName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))).toList();
		Integer dcode = projectList.get(0).getDistrict().getDcode();
		boolean comCheck = false;
		Character action = null;
		Character status = null;
		String sentTo = null;
		String sentFrom = null;
		if(project != null) {
			model.addAttribute("pprId", project);
			model.addAttribute("finYearList", finService.getFinYearCdAndDesc());
			List<WdcpmksyProjectVillageWc> projectVillageWcList = wdcpmksyProjectVillgeWcRepo.findByLocation_Project_PprIdOrderByProjWcIdAsc(project);
			boolean projLocationCheck = projectVillageWcList != null && projectVillageWcList.stream().anyMatch(projVill -> "D".equals(projVill.getStatus()));
			if(projectVillageWcList ==null || projectVillageWcList.isEmpty() ||projLocationCheck) {
				model.addAttribute("mappingError", "Project Location is not completed. First complete the Project Location.");
				comCheck = projLocationCheck;
			}
			else if(fyear != null) {
				model.addAttribute("selectedFinYrCd", fyear);
				dprAnnualTargetList = addAnnualDPRTargetServ.getProjPhyPlanDtlListByProjAndFyear(project, fyear);
				comCheck = dprAnnualTargetList != null && dprAnnualTargetList.stream().anyMatch(dtl -> dtl.getStatus() != null && dtl.getStatus() == 'C');
				
				if(!dprAnnualTargetList.isEmpty()){
					Integer planId = dprAnnualTargetList.get(0).getPlanId();
					WdcpmksyProjectPhysicalPlanTranx tranx = new WdcpmksyProjectPhysicalPlanTranx();
					tranx = wdcpmksyProjectPhysicalPlanTranxRepo.findFirstByPlan_PlanIdOrderBySentOnDesc(planId);
					if(tranx != null) {
						action = tranx.getSentTo().getRegId() == regId ? tranx.getAction() : 'F';
						sentTo = tranx.getSentTo().getUserType().equals("DI") ? "District ("+tranx.getSentTo().getUserId()+")" 
								: tranx.getSentTo().getUserType().equals("SL") ? "State (" + tranx.getSentTo().getUserId() + ")" : "PIA (" + tranx.getSentTo().getUserId() + ")";
						sentFrom = tranx.getSentFrom().getUserType().equals("DI") ? "District ("+tranx.getSentFrom().getUserId()+")" 
								: tranx.getSentFrom().getUserType().equals("SL") ? "State (" + tranx.getSentFrom().getUserId() + ")" : "PIA (" + tranx.getSentFrom().getUserId() + ")";
					}
						
				}
				if(superHead != null) {
					List<DprHeadCodeAndDescDto> dtolist = addAnnualDPRTargetServ.getDPRHeadList(superHead, project);
					model.addAttribute("headList", dtolist);
					model.addAttribute("superHead",superHead);
				}
				if(head != null) {
					model.addAttribute("activityList", addAnnualDPRTargetServ.getDPRActivityList(superHead, head));
					model.addAttribute("selectedHead", head);
				}
				Map<String, String> superHeadMap = new LinkedHashMap<>();
				superHeadMap.put("EPA", "EPA/Livlihood/Production");
				superHeadMap.put("NRM", "NRM");
				superHeadMap.put("Other", "Other");
				model.addAttribute("superHeadMap",superHeadMap);
				status = comCheck ? 'C' : action != null ? action : 'D';
				comCheck = action != null ? action == 'F' : comCheck;
				if(comCheck && status == 'F')
					model.addAttribute("error", "Your Physical Annual Action Plan is already Forwarded to " +sentTo+" from " + sentFrom +" for the Selected Project and Financial Year.");
				if(comCheck && status == 'C')
					model.addAttribute("error", "Your Physical Annual Action Plan is already Completed for the Selected Project and Financial Year.");
			}
		}
		model.addAttribute("comCheck", comCheck);
		model.addAttribute("status", String.valueOf(status));
		model.addAttribute("pprList", projectList);
		model.addAttribute("dprAnnualTargetList", dprAnnualTargetList);
		model.addAttribute("statusCheck", dprAnnualTargetList != null && dprAnnualTargetList.stream().anyMatch(dtl -> dtl.getStatus() != null && dtl.getStatus() == 'D') && status == 'R');
		return "dpr/addAnnualDPRTarget";
	}
	
	@GetMapping("/getUnitDescByActivityAnnually")
	@ResponseBody
	public ResponseEntity<Map<String, String>> getUnitDescByActivity(@RequestParam String superHead, @RequestParam String head,
	               @RequestParam Integer actId, @RequestParam Integer projectId, @RequestParam Integer finYrCd) {
	    String unitDesc = null;
	    String status = null;
	    String target = null;
	    unitDesc = addAnnualDPRTargetServ.getUnitDescByActivity(superHead, head, actId);
	    // Check if this activity already exists for the given project + head
	    status = addAnnualDPRTargetServ.checkExistsActivity(superHead, head, projectId, finYrCd, actId);
	    target = addAnnualDPRTargetServ.getDprTargetByPPRAndActivity(superHead, projectId, head, actId);
	    if (unitDesc == null) {
	        return ResponseEntity.notFound().build();
	    }
	    Map<String, String> response = new HashMap<>();
	    response.put("unitDesc", unitDesc);
	    response.put("status", status);
	    response.put("target", target);
	    return ResponseEntity.ok(response);
	}
	
	@PostMapping("/saveDPRAnnualTarget")
	public String saveDPRAnnualTarget(@RequestParam String superHead, @RequestParam Integer project,
	        @RequestParam Integer fyear, @RequestParam String head, @RequestParam Integer activity,
	        @RequestParam BigDecimal target, @RequestParam String action, HttpSession session,
	        HttpServletRequest request, RedirectAttributes redirectAttributes) {
	    String userid = (String) session.getAttribute("userid");
	    if (userid == null) {
	        return "redirect:/login";
	    }
	    try {
	        if (target.compareTo(BigDecimal.ZERO) <= 0) {
	            redirectAttributes.addFlashAttribute("error", "Please enter a valid target greater than zero.");
	            return "redirect:/addDPRAnnualTarget";
	        }
	        addAnnualDPRTargetServ.saveDPRAnnualTarget(superHead, project, fyear, activity, target, userid, CommonFunctions.getClientIpAddr(request), head);
	        redirectAttributes.addFlashAttribute("success", "Physical Action Plan saved successfully.");
	    } catch (Exception e) {
	        e.printStackTrace();
	        redirectAttributes.addFlashAttribute("error", "Unable to save Physical Action Plan: " + e.getMessage());
	    }
	    redirectAttributes.addAttribute("project", project);
	    redirectAttributes.addAttribute("fyear", fyear);
	    return "redirect:/addDPRAnnualTarget";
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
			WdcpmksyProjectPhysicalPlanDetails detail = wdcpmksyProjectPhysicalPlanDetailsRepo.findById(id).orElseThrow(() -> new RuntimeException("Record not found"));
		        Integer project = detail.getPlan().getProject().getPprId();
		        Integer fyear = detail.getPlan().getFinYear().getFinYrCd();
	        addAnnualDPRTargetServ.deleteDPRAnnualTarget(id);
	        redirectAttributes.addFlashAttribute("success","Record deleted successfully.");
	        redirectAttributes.addAttribute("project", project);
	        redirectAttributes.addAttribute("fyear", fyear);
	    } catch (Exception e) {
	        redirectAttributes.addFlashAttribute("error","Unable to delete record.");
	        e.printStackTrace();
	    }
		return "redirect:/addDPRAnnualTarget";
    }
	
	@PostMapping("/updateDPRAnnualTargetRecord")
	public String updateDPRAnnualTargetRecord(@RequestParam Integer planDtlId, @RequestParam BigDecimal target, 
			HttpServletRequest request, HttpSession session, RedirectAttributes redirectAttributes) {
		String userId = (String) session.getAttribute("userid");
		if (userId == null) 
			return "redirect:/login";
		try {
			WdcpmksyProjectPhysicalPlanDetails detail = wdcpmksyProjectPhysicalPlanDetailsRepo.findById(planDtlId).orElseThrow(() -> new RuntimeException("Record not found"));
	        Integer project = detail.getPlan().getProject().getPprId();
	        Integer fyear = detail.getPlan().getFinYear().getFinYrCd();
			boolean save = false;
			save = addAnnualDPRTargetServ.updateDPRAnnualTargetRecord(planDtlId, target, userId, CommonFunctions.getClientIpAddr(request));
			if (save)
				redirectAttributes.addFlashAttribute("success", "DPR Annual Target Update successfully.");
			else
				redirectAttributes.addFlashAttribute("error", "Unable to Update DPR Annual Target.");
			redirectAttributes.addAttribute("project", project);
	        redirectAttributes.addAttribute("fyear", fyear);
		} catch (Exception e) {
			e.printStackTrace();
			redirectAttributes.addFlashAttribute("error", "Unable to Update DPR Annual Target.");
		}
	    return "redirect:/addDPRAnnualTarget";
	}	
	
	@GetMapping("/completeDprAnnualTargetData")
	public String completeDprAnnualTargetData(HttpSession session, @RequestParam(value = "id", required = false) Integer id,
			@RequestParam("remarks") String remarks, RedirectAttributes redirectAttributes) {
		Integer regId = Integer.parseInt(session.getAttribute("regid").toString());
		List<WdcpmksyUserProjectMap> projectMappings = userProjectMapRepository.findByUser_RegId(regId);
		List<MPpr> projectList = projectMappings.stream().map(WdcpmksyUserProjectMap::getProject)
	            .filter(Objects::nonNull).sorted(Comparator.comparing(MPpr::getProjectName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))).toList();
		Integer dcode = projectList.get(0).getDistrict().getDcode();
	    try {
	        if (id != null) {
	        	addAnnualDPRTargetServ.completeDprAnnualTargetData(id, dcode, regId, remarks);
	        	WdcpmksyProjectPhysicalPlanTranx tranx = wdcpmksyProjectPhysicalPlanTranxRepo.findFirstByPlan_PlanIdOrderBySentOnDesc(id);
	        	if(tranx != null) {
	        		String sentTo = tranx.getSentTo().getUserType().equals("DI") ? "District ("+tranx.getSentTo().getUserId()+")" 
		    				: tranx.getSentTo().getUserType().equals("SL") ? "State (" + tranx.getSentTo().getUserId() + ")" : "PIA (" + tranx.getSentTo().getUserId() + ")";
		    		String sentFrom = tranx.getSentFrom().getUserType().equals("DI") ? "District ("+tranx.getSentFrom().getUserId()+")" 
		    				: tranx.getSentFrom().getUserType().equals("SL") ? "State (" + tranx.getSentFrom().getUserId() + ")" : "PIA (" + tranx.getSentFrom().getUserId() + ")";
		        	redirectAttributes.addFlashAttribute("success", "Your Physical Annual Action Plan records are Successfully Forwarded to " +sentTo+" from " + sentFrom +" for the Selected Project and Financial Year.");
	        	}
	        }else 
	            redirectAttributes.addFlashAttribute("error", "No record selected.");
	    } catch (Exception e) {
	        redirectAttributes.addFlashAttribute("error", "Failed to Forward records.");
	    }

	    return "redirect:/addDPRAnnualTarget";
	}

}
