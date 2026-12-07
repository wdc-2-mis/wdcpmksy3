package gov.dolr.wdcpmksy3.controller;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import gov.dolr.wdcpmksy3.PPR.entity.MPpr;
import gov.dolr.wdcpmksy3.PPR.repository.MPprRepository;
import gov.dolr.wdcpmksy3.PPR.repository.VillageRepository;
import gov.dolr.wdcpmksy3.entity.MBlock;
import gov.dolr.wdcpmksy3.entity.MVillage;
import gov.dolr.wdcpmksy3.entity.WdcpmksyProjectLocation;
import gov.dolr.wdcpmksy3.entity.WdcpmksyProjectVillageWc;
import gov.dolr.wdcpmksy3.entity.WdcpmksyProjectWc;
import gov.dolr.wdcpmksy3.entity.WdcpmksyUserProjectMap;
import gov.dolr.wdcpmksy3.repository.MBlockRepository;
import gov.dolr.wdcpmksy3.repository.WdcpmksyProjectLocationRepository;
import gov.dolr.wdcpmksy3.repository.WdcpmksyProjectWcRepository;
import gov.dolr.wdcpmksy3.repository.WdcpmksyUserProjectMapRepository;
import gov.dolr.wdcpmksy3.service.ProjectLocationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class ProjectLocationController {

	@Autowired
	private WdcpmksyUserProjectMapRepository userProjectMapRepository;
	
	@Autowired
	private MBlockRepository blockRepository;
	
	@Autowired
	private VillageRepository villageRepository;
	
	@Autowired
	private MPprRepository projectRepository;
	
	@Autowired
	private WdcpmksyProjectLocationRepository projectLocationRepository;
	
	@Autowired
	private  ProjectLocationService  projectLocationService;
	
	


@GetMapping("/piaPjtNotLocatiaon")
public ModelAndView projectLocation(
        @RequestParam(required = false) Integer pprId,
        @RequestParam(required = false) String tab,
        HttpServletRequest request) {

    HttpSession session = request.getSession(false);

    if (session == null || session.getAttribute("regid") == null) {
        return new ModelAndView("redirect:/login");
    }

    Integer regId = Integer.parseInt(
            session.getAttribute("regid").toString());

    // -----------------------------------------
    // 1. Get assigned projects
    // -----------------------------------------

    List<WdcpmksyUserProjectMap> projectMappings =
            userProjectMapRepository.findByUser_RegId(regId);

    List<MPpr> projectList = projectMappings.stream()
            .map(WdcpmksyUserProjectMap::getProject)
            .filter(Objects::nonNull)
            .sorted(Comparator.comparing(
                    MPpr::getProjectName,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
            .toList();

    // -----------------------------------------
    // 2. Validate selected project assignment
    // -----------------------------------------

    Integer selectedPprId = null;

    if (pprId != null && userProjectMapRepository
            .existsByUser_RegIdAndProject_PprId(regId, pprId)) {

        selectedPprId = pprId;
    }

    ModelAndView mav =
            new ModelAndView("project/projectLocation");

    // -----------------------------------------
    // 3. Initialize common data
    // -----------------------------------------

    boolean projectLocationCompleted = false;

    List<WdcpmksyProjectWc> watershedCommitteeList =
            selectedPprId != null
                    ? projectLocationService.getWatershedCommittees(selectedPprId)
                    : Collections.emptyList();

    mav.addObject("watershedCommitteeList", watershedCommitteeList);

    // -----------------------------------------
    // 4. Initialize Tab 3 data
    // -----------------------------------------

    List<WdcpmksyProjectLocation> mappingLocationList =
            Collections.emptyList();

    List<WdcpmksyProjectWc> mappingCommitteeList =
            Collections.emptyList();

    Map<Integer, Integer> selectedWcByLocation = new HashMap<>();

    boolean mappingReady = false;
    boolean mappingDraftSaved = false;
    boolean mappingCompleted = false;
    boolean dprCompleted = false;
    // -----------------------------------------
    // 5. Check selected project
    // -----------------------------------------


 // -----------------------------------------
 // 5. Check selected project
 // -----------------------------------------

 if (selectedPprId != null) {

     projectLocationCompleted =
             projectLocationService.isProjectLocationCompleted(selectedPprId);

  // -----------------------------------------
     // Check DPR completion
     // -----------------------------------------

     dprCompleted =
             projectLocationService.isDprCompleted(selectedPprId);

     // Show validation only when Add Project Location is active.
     // If tab is null, Add Project Location is the default tab.

     if (!dprCompleted
             && (tab == null || "addLocation".equals(tab))) {

         mav.addObject("dprError",
                 "Please complete DPR of this project before entering Project Location details.");
     }
     
     // Check mapping completion for BOTH Tab 2 and Tab 3.
     // Do not put this check inside the Tab 3 condition.
     mappingCompleted =
             projectLocationService.isVillageWatershedMappingCompleted(selectedPprId);

     // -----------------------------------------
     // 6. Tab 2 validation
     // -----------------------------------------

     if ("watershedCommittee".equals(tab) && !projectLocationCompleted) {

         mav.addObject("projectLocationError",
                 "Please complete the Add Project Location details before entering Watershed Committee details.");

     } else if ("watershedCommittee".equals(tab) && mappingCompleted) {

         mav.addObject("watershedCommitteeCompletedMessage",
                 "Village and Watershed Committee mapping is already completed. You cannot add, update or delete Watershed Committee details.");
     }

     // -----------------------------------------
     // 7. Tab 3 validation and data loading
     // -----------------------------------------

     if (projectLocationCompleted) {

         mappingCommitteeList =
                 projectLocationService.getWatershedCommittees(selectedPprId);

         if (mappingCommitteeList.isEmpty()) {

             if ("villageWatershedMapping".equals(tab)) {

                 mav.addObject("mappingWcError",
                         "Please add at least one Watershed Committee before proceeding with Village Mapping.");
             }

         } else {

             mappingLocationList =
                     projectLocationService.getProjectLocations(selectedPprId);

             List<WdcpmksyProjectVillageWc> existingMappingList =
                     projectLocationService.getVillageWatershedMappings(selectedPprId);

             for (WdcpmksyProjectVillageWc mapping : existingMappingList) {

                 if (mapping.getLocation() != null
                         && mapping.getWatershedCommittee() != null) {

                     selectedWcByLocation.put(
                             mapping.getLocation().getLocationId(),
                             mapping.getWatershedCommittee().getWcId()
                     );
                 }
             }

             mappingDraftSaved = !existingMappingList.isEmpty();

             mappingReady = !mappingLocationList.isEmpty();

             if ("villageWatershedMapping".equals(tab) && !mappingReady) {

                 mav.addObject("mappingError",
                         "No Project Location records found for Village and Watershed Committee Mapping.");
             }
         }

         // Tab 3 completion alert
         if ("villageWatershedMapping".equals(tab) && mappingCompleted) {

             mav.addObject("mappingCompletedMessage",
                     "You have already mapped villages with watershed committee.!");
         }

     } else if ("villageWatershedMapping".equals(tab)) {

         mav.addObject("mappingError",
                 "Please complete Project Location before proceeding with Village and Watershed Committee Mapping.");
     }
  
  
 }


    // -----------------------------------------
    // 8. Add common model attributes
    // -----------------------------------------

    mav.addObject("projectList", projectList);
    mav.addObject("selectedPprId", selectedPprId);
    mav.addObject("username", session.getAttribute("username"));
    mav.addObject("projectLocationCompleted", projectLocationCompleted);
    mav.addObject("dprCompleted", dprCompleted);
    // -----------------------------------------
    // 9. Add Tab 3 model attributes
    // -----------------------------------------

    mav.addObject("mappingLocationList", mappingLocationList);
    mav.addObject("mappingCommitteeList", mappingCommitteeList);
    mav.addObject("selectedWcByLocation", selectedWcByLocation);

    mav.addObject("mappingReady", mappingReady);
    mav.addObject("mappingDraftSaved", mappingDraftSaved);
    mav.addObject("mappingCompleted", mappingCompleted);

    // -----------------------------------------
    // 10. Active tab
    // -----------------------------------------

    mav.addObject("activeTab", tab);

    return mav;
}


	
	

@GetMapping("/getProjectBlocks")
@ResponseBody
public ResponseEntity<?> getProjectBlocks(
        @RequestParam("pprId") Integer pprId,
        HttpServletRequest request) {

    HttpSession session = request.getSession(false);

    if (session == null || session.getAttribute("regid") == null) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    Integer regId = Integer.parseInt(
            session.getAttribute("regid").toString());

    // Check project assignment for logged-in PIA
    boolean assigned = userProjectMapRepository
            .existsByUser_RegIdAndProject_PprId(regId, pprId);

    if (!assigned) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    // Check DPR completion before loading Blocks
    boolean dprCompleted =
            projectLocationService.isDprCompleted(pprId);

    if (!dprCompleted) {

        Map<String, Object> response = new HashMap<>();

        response.put("dprCompleted", false);

        response.put("message",
                "Please complete DPR of this project before entering Project Location details.");

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    // DPR completed: load project Blocks
    List<MBlock> blocks =
            blockRepository.findBlocksByProjectId(pprId);

    List<Map<String, Object>> result = blocks.stream()
            .map(b -> {
                Map<String, Object> map = new HashMap<>();
                map.put("bcode", b.getBcode());
                map.put("blockName", b.getBlockName());
                return map;
            })
            .toList();

    return ResponseEntity.ok(result);
}


	@GetMapping("/getBlockVillages")
	@ResponseBody
	public ResponseEntity<?> getBlockVillages(
	        @RequestParam Integer bcode,
	        @RequestParam Integer pprId,
	        HttpServletRequest request) {

	    HttpSession session = request.getSession(false);

	    if (session == null || session.getAttribute("regid") == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
	    }

	    Integer regId = Integer.parseInt(
	            session.getAttribute("regid").toString());

	    String userType = String.valueOf(session.getAttribute("usertype"));

	    if (!"PI".equalsIgnoreCase(userType)) {
	        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
	    }

	    boolean assigned = userProjectMapRepository
	            .existsByUser_RegIdAndProject_PprId(regId, pprId);

	    if (!assigned) {
	        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
	    }

	    // Verify that this block belongs to the selected project's district.
	    MPpr project = projectRepository.findById(pprId).orElse(null);

	    if (project == null || project.getDistrict() == null ||
	            !blockRepository.existsByBcodeAndDistrict_Dcode(
	                    bcode, project.getDistrict().getDcode())) {
	        return ResponseEntity.badRequest().build();
	    }

	    List<Map<String, Object>> result =
	            villageRepository.findAvailableVillagesByBlockAndProject(bcode, pprId)
	                    .stream()
	                    .map(v -> {
	                        Map<String, Object> map = new HashMap<>();
	                        map.put("vcode", v.getVcode());
	                        map.put("villageName", v.getVillageName());
	                        map.put("gcode", v.getGramPanchayat().getGcode());
	                        map.put("gramPanchayatName",
	                                v.getGramPanchayat().getGramPanchayatName());
	                        map.put("blockName",
	                                v.getGramPanchayat().getBlock().getBlockName());
	                        return map;
	                    })
	                    .toList();

	    return ResponseEntity.ok(result);
	}
	
	@GetMapping("/getProjectLocationData")
	@ResponseBody
	public ResponseEntity<?> getProjectLocationData(
	        @RequestParam Integer pprId,
	        HttpServletRequest request) {

	    HttpSession session = request.getSession(false);

	    if (session == null || session.getAttribute("regid") == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
	    }

	    Integer regId = Integer.parseInt(session.getAttribute("regid").toString());

	    if (!"PI".equalsIgnoreCase(
	            String.valueOf(session.getAttribute("usertype")))) {
	        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
	    }

	    if (!userProjectMapRepository
	            .existsByUser_RegIdAndProject_PprId(regId, pprId)) {
	        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
	    }

	    List<WdcpmksyProjectLocation> locations =
	            projectLocationRepository.findByProject_PprIdOrderByLocationIdAsc(pprId);
	    
	    

	    List<Map<String, Object>> result = locations.stream()
	            .map(location -> {
	                MVillage v = location.getVillage();

	                Map<String, Object> map = new HashMap<>();
	                map.put("vcode", v.getVcode());
	                map.put("villageName", v.getVillageName());
	                map.put("gcode", v.getGramPanchayat().getGcode());
	                map.put("gramPanchayatName",
	                        v.getGramPanchayat().getGramPanchayatName());
	                map.put("blockName",
	                        v.getGramPanchayat().getBlock().getBlockName());
	                map.put("status", location.getStatus());
	                map.put("locationId", location.getLocationId());
	                return map;
	            })
	            .toList();

	    return ResponseEntity.ok(result);
	}
	

	@PostMapping("/saveProjectLocationDraft")
	public String saveProjectLocationDraft(
	        @RequestParam Integer pprId,
	        @RequestParam(required = false) List<Integer> villageCodes,
	        HttpServletRequest request,
	        RedirectAttributes redirectAttributes) {

	    HttpSession session = request.getSession(false);

	    if (session == null || session.getAttribute("regid") == null) {
	        return "redirect:/login";
	    }

	    try {

	        Integer regId = Integer.parseInt(
	                session.getAttribute("regid").toString());

	        if (!"PI".equalsIgnoreCase(
	                String.valueOf(session.getAttribute("usertype")))) {

	            redirectAttributes.addFlashAttribute(
	                    "error", "You are not authorized to save project locations.");

	            return "redirect:/piaPjtNotLocatiaon";
	        }

	        if (!userProjectMapRepository
	                .existsByUser_RegIdAndProject_PprId(regId, pprId)) {

	            redirectAttributes.addFlashAttribute(
	                    "error", "You are not authorized for this project.");

	            return "redirect:/piaPjtNotLocatiaon";
	        }

	        String userid = String.valueOf(session.getAttribute("userid"));

	        projectLocationService.saveProjectLocationDraft(
	                pprId,
	                villageCodes,
	                userid,
	                request.getRemoteAddr());

	        redirectAttributes.addFlashAttribute(
	                "success", "Data saved successfully.");

	    } catch (Exception e) {

	        redirectAttributes.addFlashAttribute(
	                "error", e.getMessage());
	    }

	    return "redirect:/piaPjtNotLocatiaon?pprId=" + pprId;
	}


@PostMapping("/deleteProjectLocation")
public String deleteProjectLocation(
        @RequestParam Integer pprId,
        @RequestParam Integer locationId,
        HttpServletRequest request,
        RedirectAttributes redirectAttributes) {

    HttpSession session = request.getSession(false);

    if (session == null || session.getAttribute("regid") == null) {
        return "redirect:/login";
    }

    Integer regId = Integer.parseInt(
            session.getAttribute("regid").toString());

    String userType = String.valueOf(
            session.getAttribute("usertype"));

    if (!"PI".equalsIgnoreCase(userType) ||
            !userProjectMapRepository
                    .existsByUser_RegIdAndProject_PprId(regId, pprId)) {

        redirectAttributes.addFlashAttribute(
                "error", "You are not authorized to delete this record.");

        return "redirect:/piaPjtNotLocatiaon";
    }

    try {

        projectLocationService.deleteProjectLocation(
                pprId, locationId);

        redirectAttributes.addFlashAttribute(
                "success", "Project location deleted successfully.");

    } catch (IllegalArgumentException | IllegalStateException e) {

        redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
    }

    return "redirect:/piaPjtNotLocatiaon?pprId=" + pprId;
}


@PostMapping("/completeProjectLocation")
public String completeProjectLocation(
        @RequestParam Integer pprId,
        HttpServletRequest request,
        RedirectAttributes redirectAttributes) {

    HttpSession session = request.getSession(false);

    if (session == null || session.getAttribute("regid") == null) {
        return "redirect:/login";
    }

    Integer regId = Integer.parseInt(
            session.getAttribute("regid").toString());

    String userType = String.valueOf(
            session.getAttribute("usertype"));

    if (!"PI".equalsIgnoreCase(userType) ||
            !userProjectMapRepository
                    .existsByUser_RegIdAndProject_PprId(regId, pprId)) {

        redirectAttributes.addFlashAttribute(
                "error", "You are not authorized to complete this project.");

        return "redirect:/piaPjtNotLocatiaon";
    }

    String userid = String.valueOf(session.getAttribute("userid"));

    try {

        projectLocationService.completeProjectLocation(
                pprId,
                userid,
                request.getRemoteAddr()
        );

        redirectAttributes.addFlashAttribute(
                "success", "Project location completed successfully.");
        
        

    } catch (IllegalArgumentException | IllegalStateException e) {

        redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
    }

    return "redirect:/piaPjtNotLocatiaon?pprId=" + pprId;
}


@PostMapping("/piaListWSComittee")
public String saveWatershedCommittee(
        @RequestParam("pprId") Integer pprId,
        @RequestParam("wcname") String wcname,
        HttpServletRequest request,
        RedirectAttributes redirectAttributes) {

    HttpSession session = request.getSession(false);

    if (session == null || session.getAttribute("regid") == null) {
        return "redirect:/login";
    }

    // Get logged-in user details
    Integer regId = Integer.parseInt(
            session.getAttribute("regid").toString());

    String username = session.getAttribute("username") != null
            ? session.getAttribute("username").toString()
            : null;

    String requestIp = request.getRemoteAddr();

    // Call service method
    String result = projectLocationService.saveWatershedCommittee(
            pprId,
            wcname,
            regId,
            username,
            requestIp
    );

    // Set response message
    if ("SUCCESS".equals(result)) {

        redirectAttributes.addFlashAttribute(
                "watercommsuccess",
                "Watershed Committee saved successfully."
        );

    } else {

        redirectAttributes.addFlashAttribute("error", result);
    }

    // Return to Watershed Committee tab
    return "redirect:/piaPjtNotLocatiaon?pprId="
            + pprId
            + "&tab=watershedCommittee";
}

@PostMapping("/deleteWatershedCommittee")
public String deleteWatershedCommittee(
        @RequestParam("pprId") Integer pprId,
        @RequestParam(value = "wcIds", required = false)
        List<Integer> wcIds,
        HttpServletRequest request,
        RedirectAttributes redirectAttributes) {

    HttpSession session = request.getSession(false);

    if (session == null || session.getAttribute("regid") == null) {
        return "redirect:/login";
    }

    Integer regId = Integer.parseInt(
            session.getAttribute("regid").toString());

    // Call service
    String result = projectLocationService.deleteWatershedCommittees(
            wcIds,
            pprId,
            regId
    );

    if ("SUCCESS".equals(result)) {

        redirectAttributes.addFlashAttribute(
                "watercommsuccess",
                "Selected Watershed Committee records deleted successfully."
        );

    } else {

        redirectAttributes.addFlashAttribute("error", result);
    }

    return "redirect:/piaPjtNotLocatiaon?pprId="
            + pprId
            + "&tab=watershedCommittee";
}


@PostMapping("/saveVillageWatershedMappingDraft")
public String saveVillageWatershedMappingDraft(
        @RequestParam Integer pprId,
        @RequestParam List<Integer> locationIds,
        @RequestParam List<Integer> wcIds,
        HttpServletRequest request,
        RedirectAttributes redirectAttributes) {

    HttpSession session = request.getSession(false);

    if (session == null || session.getAttribute("regid") == null) {
        return "redirect:/login";
    }

    Integer regId = Integer.parseInt(
            session.getAttribute("regid").toString());

    String userId = session.getAttribute("username").toString();

    String requestIp = request.getRemoteAddr();

    String result =
            projectLocationService.saveVillageWatershedMappingDraft(
                    pprId,
                    locationIds,
                    wcIds,
                    regId,
                    userId,
                    requestIp
            );

    if ("SUCCESS".equals(result)) {
        redirectAttributes.addFlashAttribute(
                "villageMappingSuccess",
                "Village and Watershed Committee mapping saved as draft successfully."
        );
    } else {
        redirectAttributes.addFlashAttribute("error", result);
    }

    return "redirect:/piaPjtNotLocatiaon?pprId="
            + pprId
            + "&tab=villageWatershedMapping";
}


@PostMapping("/completeVillageWatershedMapping")
public String completeVillageWatershedMapping(
        @RequestParam Integer pprId,
        HttpServletRequest request,
        RedirectAttributes redirectAttributes) {

    HttpSession session = request.getSession(false);

    if (session == null || session.getAttribute("regid") == null) {
        return "redirect:/login";
    }

    Integer regId = Integer.parseInt(
            session.getAttribute("regid").toString());

    String userId = session.getAttribute("username").toString();

    String requestIp = request.getRemoteAddr();

    String result =
            projectLocationService.completeVillageWatershedMapping(
                    pprId,
                    regId,
                    userId,
                    requestIp
            );

    if ("SUCCESS".equals(result)) {
        redirectAttributes.addFlashAttribute(
                "villageMappingSuccess",
                "Village and Watershed Committee mapping completed successfully."
        );
    } else {
        redirectAttributes.addFlashAttribute("error", result);
    }

    return "redirect:/piaPjtNotLocatiaon?pprId="
            + pprId
            + "&tab=villageWatershedMapping";
}


}
