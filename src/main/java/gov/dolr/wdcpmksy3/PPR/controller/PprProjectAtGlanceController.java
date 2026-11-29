package gov.dolr.wdcpmksy3.PPR.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import gov.dolr.wdcpmksy3.PPR.dto.GPDropdownDTO;
import gov.dolr.wdcpmksy3.PPR.dto.MicroWatershedDTO;
import gov.dolr.wdcpmksy3.PPR.dto.PprProjectAtGlanceDTO;
import gov.dolr.wdcpmksy3.PPR.dto.VillageDetailsDTO;
import gov.dolr.wdcpmksy3.PPR.dto.VillageDropdownDTO;
import gov.dolr.wdcpmksy3.PPR.entity.MPpr;
import gov.dolr.wdcpmksy3.PPR.entity.MicroWatershed;
import gov.dolr.wdcpmksy3.PPR.entity.PprProjectGlance;
import gov.dolr.wdcpmksy3.PPR.entity.PprVillage;
import gov.dolr.wdcpmksy3.PPR.repository.MPprRepository;
import gov.dolr.wdcpmksy3.PPR.repository.MicroWatershedRepository;
import gov.dolr.wdcpmksy3.PPR.repository.PprProjectGlanceRepository;
import gov.dolr.wdcpmksy3.PPR.repository.VillageRepository;
import gov.dolr.wdcpmksy3.PPR.service.PprProjectGlanceService;
import gov.dolr.wdcpmksy3.PPR.service.ProjectTypeService;
import gov.dolr.wdcpmksy3.entity.MGramPanchayat;
import gov.dolr.wdcpmksy3.entity.MVillage;
import gov.dolr.wdcpmksy3.repository.MBlockRepository;
import gov.dolr.wdcpmksy3.repository.MGramPanchayatRepository;
import gov.dolr.wdcpmksy3.service.DistrictService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class PprProjectAtGlanceController {
	
	@Autowired
    private DistrictService districtService;
	
	@Autowired
	private MPprRepository mPprRepo;
	
	@Autowired 
	private ProjectTypeService projectTypeServ;
	
	@Autowired
	private PprProjectGlanceService pprProjectGlanceServ;
	
	@Autowired
	private MBlockRepository mBlockRepo;
	
	@Autowired
	private MicroWatershedRepository microWatershedRepo;
	
	@Autowired
	private MGramPanchayatRepository mGPRepo;
	
	@Autowired
	private VillageRepository villageRepo;
	
	@Autowired
	private PprProjectGlanceRepository pprProjectGlanceRepo;
	 
	@GetMapping("/pprProjectAtGlance")
    public String pprProjectAtGlance(@RequestParam(required = false) Integer dcode, HttpSession session, 
    		Model model, @RequestParam(required = false) Integer pprid, @RequestParam(required = false) Integer project) {
		
		String statename=session.getAttribute("statename").toString();
		Integer stcode = Integer.parseInt(session.getAttribute("stcode").toString());
	    List<PprProjectGlance> pprProjectGlanceList = new ArrayList<>();
		String userid=(String)session.getAttribute("userid");
		if(userid==null){
            return "redirect:/login";
        }
		if (pprid != null) {
			pprProjectGlanceServ.changeStatusByPprId(pprid);
        }
		boolean pprCompleted = mPprRepo.existsByDistrict_State_StCodeAndStatusIn(stcode, List.of("A","F","C","B"));
        model.addAttribute("pprCompleted", pprCompleted);
	    if (!pprCompleted) 
	        model.addAttribute("error", "Please complete the Preliminary Project Report First before entering Project at a Glance.");
	    boolean approvedOrForworded = false;
		if(dcode != null){
			model.addAttribute("selectedDistrict", dcode);
			List<MPpr> pprList = mPprRepo.findByDistrict_DcodeAndStatus(dcode);
	        if(!pprList.isEmpty()){
	        	model.addAttribute("blockList", mBlockRepo.findByDistrict_DcodeOrderByBlockNameAsc(dcode));
	        	model.addAttribute("pprList", pprList);
	        	if(project != null) {
	        		MPpr ppr = pprList.stream().filter(s-> s.getPprId().equals(project)).findFirst().orElse(null);
	        		pprProjectGlanceList = pprProjectGlanceRepo.getListOfPprProjectGlanceByPprOrderByStatusDesc(ppr);
	        		approvedOrForworded = mPprRepo.existsByPprIdAndStatusIn(project, List.of("A","F"));
	        	    if (approvedOrForworded) 
	        	        model.addAttribute("approvedOrForwordedMsg", "This PPR data already Forward/Approved. Please select a different PPR Project.");
	        		model.addAttribute("pprId", project);
		            model.addAttribute("project", ppr.getProjectName());
		            model.addAttribute("microWatershedList", microWatershedRepo.getListOfMicroWatershedbyMwIds(ppr.getPprId()));
	        	}else {
	        		pprProjectGlanceList = pprProjectGlanceRepo.findPprProjectGlanceBydcode(dcode);
	        	}
	        }
	    }
		if(dcode == null && project == null)
			pprProjectGlanceList = pprProjectGlanceRepo.findPprProjectGlanceBystCode(stcode);
		model.addAttribute("approvedOrForworded", approvedOrForworded);
		model.addAttribute("districtList", districtService.getPPRDistrictsByState(stcode));
		model.addAttribute("projectTypeList", projectTypeServ.getProjectType());
		model.addAttribute("state", statename);
		model.addAttribute("pprProjectAtGlanceList", pprProjectGlanceList);
		
		return "ppr/pprProjectAtGlance";
	}
	
	@GetMapping("/getMWListbyPprId")
	@ResponseBody
	public List<MicroWatershedDTO> getMWListbyPprId(@RequestParam Integer pprId) {
		List<MicroWatershed> list = microWatershedRepo.getListOfMicroWatershedbyMwIds(pprId); 
	    return list.stream().map(mw -> new MicroWatershedDTO(mw.getMwId(), mw.getMwCode())).toList();
	}
	
	@GetMapping("/getGPlistbyBlock")
	@ResponseBody
	public List<GPDropdownDTO> getGPlistbyBlock(@RequestParam Integer blockcode) {
	    List<MGramPanchayat> gpList = mGPRepo.getListMGramPanchayatByBlock(blockcode);
	    return gpList.stream().map(gp -> new GPDropdownDTO(
	                    gp.getGcode(),
	                    gp.getGramPanchayatName()
	            )).toList();
	}
	
	@GetMapping("/getVillageListByGcode")
	@ResponseBody
	public List<VillageDropdownDTO> getVillageListByGcode(@RequestParam Integer gcode) {
	    List<MVillage> villageList = villageRepo.findByGramPanchayat_Gcode(gcode);
	    return villageList.stream().map(village -> new VillageDropdownDTO(
	                    village.getVcode(),
	                    village.getVillageName()
	            )).toList();
	}
	
	@PostMapping("/savePprProjectAtGlance")
	public String savePprProjectAtGlance(@ModelAttribute PprProjectAtGlanceDTO dto, HttpSession session, 
			HttpServletRequest request, RedirectAttributes redirectAttributes) {
	    String userid = (String) session.getAttribute("userid");
	    if (userid == null) {
	        return "redirect:/login";
	    }
		try {
			pprProjectGlanceServ.savePprProjectAtGlance(dto, userid, request.getRemoteAddr());
			redirectAttributes.addFlashAttribute("success", "Project Glance saved successfully.");
		}catch(Exception e) {
	    	redirectAttributes.addFlashAttribute("error", "Unable to save Project Glance.");
	    }
	    return "redirect:/pprProjectAtGlance";
	}
	
	@GetMapping("/getPprProjectGlanceById")
	@ResponseBody
	public PprProjectAtGlanceDTO getPprProjectGlanceById(@RequestParam Integer id) {
	    return pprProjectGlanceServ.getPprProjectGlanceById(id);
	}
	
	@PostMapping("/updatePprProjectAtGlance")
	public String updatePprProjectAtGlance(@ModelAttribute PprProjectAtGlanceDTO dto, HttpSession session, 
			HttpServletRequest request, RedirectAttributes redirectAttributes) {
	    String userid =(String) session.getAttribute("userid");
	    if (userid == null) {
	        return "redirect:/login";
	    }
		try {
			pprProjectGlanceServ.updatePprProjectAtGlance(dto, userid, request.getRemoteAddr());
			redirectAttributes.addFlashAttribute("success", "Project Glance updated successfully.");
		}catch(Exception e) {
	    	redirectAttributes.addFlashAttribute("error", "Unable to update Project Glance.");
	    }

	    return "redirect:/pprProjectAtGlance";
	}
	
	@GetMapping("/getVillageDetailsByVcode")
	@ResponseBody
	public VillageDetailsDTO getVillageDetailsByVcode(@RequestParam Integer vcode) {
	    MVillage village = villageRepo.findByVcode(vcode);
	    if (village == null) {
	        return null;
	    }
	    return new VillageDetailsDTO(
	        village.getVcode(),
	        village.getGramPanchayat().getGcode(),
	        village.getGramPanchayat().getBlock().getBcode()
	    );
	}
	
	@GetMapping("/deletePprProProjectGlance")
	public String deletePprProProjectGlance(@RequestParam Integer id, RedirectAttributes redirectAttributes) {

	    try {
	        pprProjectGlanceServ.deletePprProjectGlance(id);
	        redirectAttributes.addFlashAttribute("success", "Project Glance deleted successfully.");
	    } catch (Exception e) {
	        redirectAttributes.addFlashAttribute("error", "Unable to delete Project Glance.");
	    }
	    return "redirect:/pprProjectAtGlance";
	}
	
	@GetMapping("/completePprProProjectGlance")
	public String completePprProProjectGlance(@RequestParam Integer id,
	        RedirectAttributes redirectAttributes) {
		try {
	    pprProjectGlanceServ.completePprProjectGlance(id);
	    redirectAttributes.addFlashAttribute("success", "Project Glance completed successfully.");
		}catch(Exception e) {
			redirectAttributes.addFlashAttribute("error", "Unable to complete Project Glance.");
		}

	    return "redirect:/pprProjectAtGlance";
	}
	
	@GetMapping("/skipProjectAtGlanceDetails")
    public String skipProjectAtGlanceDetails(@RequestParam Integer pprid, Model model, HttpServletRequest servletRequest, 
    		HttpSession session, RedirectAttributes redirectAttributes) {
	  String userId = (String) session.getAttribute("userid");
	  try {
		  pprProjectGlanceServ.skipProjectAtGlanceDetails(pprid, userId, servletRequest);
           // redirectAttributes.addFlashAttribute("success", "Records saved successfully!");
	    } 
	  	catch (Exception ex) {
	        redirectAttributes.addFlashAttribute("error", "Failed to viewPPR records: " + ex.getMessage());
	    }
         return "redirect:/viewPPR";
    }
	
	@GetMapping("/checkMwIdAndVcodesExistsInProjectGlance")
	@ResponseBody
	public String checkMwIdAndVcodesExistsInProjectGlance(@RequestParam("pprid") Integer pprid, 
			@RequestParam(required = false) Integer mwId, @RequestParam(required = false) List<Integer> villages) {
		if (pprid == null || mwId == null || villages == null) 
	        return "NOT_EXISTS";
		MPpr ppr = mPprRepo.getById(pprid);
		List<PprProjectGlance> pprProjectGlanceList = pprProjectGlanceRepo.getListOfPprProjectGlanceByPprOrderByStatusDesc(ppr);
//		boolean exists = false;	
//		boolean anyExists = false;
//		for(Integer vcode : villages){
//			anyExists = pprProjectGlanceList.stream().filter(Objects::nonNull).anyMatch(obj -> obj.getVillages() != null && obj.getVillages().contains(vcode) 
//					&& obj.getMicroWatershed() != null && mwId.equals(obj.getMicroWatershed().getMwId()));
//			if(anyExists)
//				exists = anyExists;
//		}
		boolean exists = pprProjectGlanceList.stream().filter(Objects::nonNull).anyMatch(obj -> {
			        if (obj.getMicroWatershed() == null || !Objects.equals(mwId, obj.getMicroWatershed().getMwId()) || obj.getVillages() == null) {
			            return false;
			        }
			        Set<Integer> existingVcodes = obj.getVillages().stream().filter(Objects::nonNull).map(PprVillage::getVillage)
			        		.filter(Objects::nonNull).map(MVillage::getVcode).filter(Objects::nonNull).collect(Collectors.toSet());
			        return existingVcodes.containsAll(villages);
			    });

	    return exists ? "EXISTS" : "NOT_EXISTS";
	}
	

}
