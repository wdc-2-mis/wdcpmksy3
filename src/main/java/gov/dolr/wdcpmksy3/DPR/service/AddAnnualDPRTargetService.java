package gov.dolr.wdcpmksy3.DPR.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import gov.dolr.wdcpmksy3.DPR.Dto.DprHeadCodeAndDescDto;
import gov.dolr.wdcpmksy3.DPR.entity.DprDetails;
import gov.dolr.wdcpmksy3.DPR.entity.DprOtherDtl;
import gov.dolr.wdcpmksy3.DPR.entity.EpaActivity;
import gov.dolr.wdcpmksy3.DPR.entity.MDprHead;
import gov.dolr.wdcpmksy3.DPR.entity.MOtherActivity;
import gov.dolr.wdcpmksy3.DPR.entity.MOtherHeads;
import gov.dolr.wdcpmksy3.DPR.entity.MPhyActivity;
import gov.dolr.wdcpmksy3.DPR.entity.MPhyHeads;
import gov.dolr.wdcpmksy3.DPR.entity.ProductivityActivity;
import gov.dolr.wdcpmksy3.DPR.entity.WdcpmksyProjectPhysicalPlan;
import gov.dolr.wdcpmksy3.DPR.entity.WdcpmksyProjectPhysicalPlanDetails;
import gov.dolr.wdcpmksy3.DPR.repository.DprEpaLivProdDtlRepo;
import gov.dolr.wdcpmksy3.DPR.repository.EpaActivityRepo;
import gov.dolr.wdcpmksy3.DPR.repository.MOtherActivityRepository;
import gov.dolr.wdcpmksy3.DPR.repository.MOtherHeadsRepository;
import gov.dolr.wdcpmksy3.DPR.repository.MPhyActivityRepository;
import gov.dolr.wdcpmksy3.DPR.repository.MPhyHeadsRepository;
import gov.dolr.wdcpmksy3.DPR.repository.ProductionActivityRepo;
import gov.dolr.wdcpmksy3.DPR.repository.WdcpmksyProjectPhysicalPlanDetailsRepository;
import gov.dolr.wdcpmksy3.DPR.repository.WdcpmksyProjectPhysicalPlanRepository;
import gov.dolr.wdcpmksy3.PPR.entity.LivelihoodActivity;
import gov.dolr.wdcpmksy3.PPR.entity.MFinYear;
import gov.dolr.wdcpmksy3.PPR.entity.MPpr;
import gov.dolr.wdcpmksy3.PPR.repository.LivelihoodActivityRepository;
import gov.dolr.wdcpmksy3.PPR.repository.MPprRepository;
import gov.dolr.wdcpmksy3.PPR.repository.WdcpmksyMFinYearRepository;
import jakarta.transaction.Transactional;

@Service
public class AddAnnualDPRTargetService {
	
	@Autowired
	private MOtherHeadsRepository mOtherHeadsRepo;
	
	@Autowired
	private MPhyHeadsRepository mPhyHeadsRepo;
	
	@Autowired
	private DprEpaLivProdDtlRepo dprEpaLivProdDtlRepo;
	
	@Autowired 
	private MOtherActivityRepository mOtherActivityRepo;
	
	@Autowired
	private MPhyActivityRepository mPhyActivityRepo;
	
	@Autowired
	private EpaActivityRepo epaActivityRepo;
	
	@Autowired
	private LivelihoodActivityRepository livelihoodActivityRepo;
	
	@Autowired
	private ProductionActivityRepo productionActivityRepo;
	
	@Autowired
	private WdcpmksyProjectPhysicalPlanRepository wdcpmksyProjectPhysicalPlanRepo;
	
	@Autowired
	private WdcpmksyProjectPhysicalPlanDetailsRepository wdcpmksyProjectPhysicalPlanDetailsRepo;
	
	@Autowired
    private MPprRepository mPprRepo;
	
	@Autowired
	private WdcpmksyMFinYearRepository finYearRepo;
	
	public List<DprHeadCodeAndDescDto> getDPRHeadList(String superHead, Integer pprId) {
	    List<DprHeadCodeAndDescDto> dtoList = new ArrayList<>();
	    if ("Other".equalsIgnoreCase(superHead)) {
	        List<MOtherHeads> otherHeadList = mOtherHeadsRepo.findCompletedOtherHeadsByPprId(pprId);
	        dtoList = otherHeadList.stream().map(data -> {
	            DprHeadCodeAndDescDto dto = new DprHeadCodeAndDescDto();
	            dto.setHeadCode(data.getOtherHeadsId().toString());
	            dto.setHeadDesc(data.getOtherHeadDesc());
	            return dto;
	        }).collect(Collectors.toList());
	    } else if ("NRM".equalsIgnoreCase(superHead)) {
	        List<MPhyHeads> phyHeadList = mPhyHeadsRepo.findCompletedHeadsByPprId(pprId);
	        dtoList = phyHeadList.stream().map(data -> {
	            DprHeadCodeAndDescDto dto = new DprHeadCodeAndDescDto();
	            dto.setHeadCode(data.getHeadCode().toString());
	            dto.setHeadDesc(data.getHeadDesc());
	            return dto;
	        }).collect(Collectors.toList());
	    } else {
	        List<Character> levelHeadList = dprEpaLivProdDtlRepo.findDistinctLevelHeadByPprId(pprId);
	        dtoList = levelHeadList.stream()
	            .filter(Objects::nonNull)
	            .map(data -> {
	                DprHeadCodeAndDescDto dto = new DprHeadCodeAndDescDto();
	                dto.setHeadCode(data.toString());
	                dto.setHeadDesc(data == 'E' ? "EPA" : data == 'L' ? "Livelihood" : "Production");
	                return dto;
	            }).collect(Collectors.toList());
	    }
	    return dtoList;
	}
	
	public List<DprHeadCodeAndDescDto> getDPRActivityList(String superHead, String head){
		List<DprHeadCodeAndDescDto> dtoList = new ArrayList<>();
		 if ("Other".equalsIgnoreCase(superHead)) {
		        List<MOtherActivity> otherActivityList = mOtherActivityRepo.findByOtherHeads_OtherHeadsIdOrderBySeqNoAsc(Integer.parseInt(head));
		        dtoList = otherActivityList.stream().map(data -> {
		            DprHeadCodeAndDescDto dto = new DprHeadCodeAndDescDto();
		            dto.setActivityId(data.getOtherActivityId());
		            dto.setActivityDesc(data.getOtherActivityDesc());
		            return dto;
		        }).collect(Collectors.toList());
		    } else if ("NRM".equalsIgnoreCase(superHead)) {
		        List<MPhyActivity> phyActivityList = mPhyActivityRepo.findByHead_HeadCodeOrderBySeqNoAsc(Integer.parseInt(head));
		        dtoList = phyActivityList.stream().map(data -> {
		            DprHeadCodeAndDescDto dto = new DprHeadCodeAndDescDto();
		            dto.setActivityId(data.getActivityCode());
		            dto.setActivityDesc(data.getActivityDesc());
		            return dto;
		        }).collect(Collectors.toList());
		    } else {
		    	if("E".equalsIgnoreCase(head)) {
		    		List<EpaActivity> epaActivityList = epaActivityRepo.findAll();
		    		dtoList = epaActivityList.stream()
				            .filter(Objects::nonNull)
				            .map(data -> {
				                DprHeadCodeAndDescDto dto = new DprHeadCodeAndDescDto();
				                dto.setActivityId(data.getId());
				                dto.setActivityDesc(data.getDescription());
				                return dto;
				            }).collect(Collectors.toList());
		    	}else if("L".equalsIgnoreCase(head)) {
		    		List<LivelihoodActivity> livActivityList = livelihoodActivityRepo.findAll();
		    		dtoList = livActivityList.stream()
				            .filter(Objects::nonNull)
				            .map(data -> {
				                DprHeadCodeAndDescDto dto = new DprHeadCodeAndDescDto();
				                dto.setActivityId(data.getLivelihoodActivityId());
				                dto.setActivityDesc(data.getLivelihoodActivityName());
				                return dto;
				            }).collect(Collectors.toList());
		    	}else {
		    		List<ProductivityActivity> prodActivityList = productionActivityRepo.findAll();
		    		dtoList = prodActivityList.stream()
				            .filter(Objects::nonNull)
				            .map(data -> {
				                DprHeadCodeAndDescDto dto = new DprHeadCodeAndDescDto();
				                dto.setActivityId(data.getId());
				                dto.setActivityDesc(data.getDescription());
				                return dto;
				            }).collect(Collectors.toList());
		    	}
		        
		    }
		    return dtoList;
	}
	
	public String getUnitDescByActivity(String superHead, String head, Integer actId) {
	    String unitDesc = mOtherActivityRepo.findUnitDescByOtherActivityId(actId);
	    if ("Other".equalsIgnoreCase(superHead)) {
	    	unitDesc = mOtherActivityRepo.findUnitDescByOtherActivityId(actId);
	    }else if ("NRM".equalsIgnoreCase(superHead)) {
	    	unitDesc = mPhyActivityRepo.findUnitDescByActivityCode(actId);
	    }else {
	    	 switch (head) {
		        case "E":
		            unitDesc = epaActivityRepo.findById(actId).map(e -> e.getUnit().getUnitDesc()).orElse(null);
		            break;
		        case "L":
		            unitDesc = livelihoodActivityRepo.findById(actId).map(l -> l.getUnit().getUnitDesc()).orElse(null);
		            break;
		        case "P":
		            unitDesc = productionActivityRepo.findById(actId).map(p -> p.getUnit().getUnitDesc()).orElse(null);
		            break;
		    }
	    }
	    return unitDesc;
	}
	
	public String checkExistsActivity(Integer projId, Integer finYrCd, Integer actId) {
	    boolean exists = wdcpmksyProjectPhysicalPlanDetailsRepo.existsByProjIdAndFinYrCdAndActId(projId, finYrCd, actId);
	    return exists?"EXISTS":"NOT_EXISTS";
	}
	
	@Transactional
	public void saveDPRAnnualTarget(String superHead, Integer project, Integer fyear, Integer activity,
            BigDecimal target, String userid, String requestIp, String head) {
		LocalDateTime now = LocalDateTime.now();
        MPpr ppr = mPprRepo.findById(project).orElse(null);
        MFinYear finyear = finYearRepo.getById(fyear);
        WdcpmksyProjectPhysicalPlan plan = wdcpmksyProjectPhysicalPlanRepo.findByProject_PprIdAndFinYear_FinYrCd(project, fyear).orElse(null);
        if(plan == null) {
        	plan.setProject(ppr);
            plan.setFinYear(finyear);
            plan.setStatus('D');
            plan.setCreatedBy(userid);
            plan.setCreatedOn(now);
            plan.setRequestIp(requestIp);
            plan = wdcpmksyProjectPhysicalPlanRepo.save(plan);
        }
        
        WdcpmksyProjectPhysicalPlanDetails planDetails = new WdcpmksyProjectPhysicalPlanDetails();
        planDetails.setPlan(plan);
        planDetails.setPhyActivityCode(activity);
        planDetails.setLevel("EPA".equalsIgnoreCase(superHead)?head.charAt(0):superHead.charAt(0));
        planDetails.setQtyPlanned(target);
        planDetails.setCreatedBy(userid);
        planDetails.setCreatedOn(now);
        planDetails.setRequestIp(requestIp);
        wdcpmksyProjectPhysicalPlanDetailsRepo.save(planDetails);
    }
	
	public Map<String,Object> getAnnualDPRTargetDtlEditById(@RequestParam Integer id) {
		WdcpmksyProjectPhysicalPlanDetails data = wdcpmksyProjectPhysicalPlanDetailsRepo.getById(id);
	    Map<String,Object> map = new HashMap<>();
	    map.put("id", data.getPlanDtlId());
	    map.put("project", data.getPlan().getProject().getProjectName());
	    map.put("fyear", data.getPlan().getFinYear().getFinYrDesc());
	    Character head = data.getLevel();
	    String headDesc = null;
	    String actDesc = null;
	    String unitDesc = null;
	    switch (head) {
	    	case 'E':
	    		headDesc = "EPA";
	    		actDesc = epaActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getDescription()).orElse(null);
	    		break;
	    	case 'L':
	    		headDesc = "Livelihood";
	    		actDesc = livelihoodActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getLivelihoodActivityName()).orElse(null);
	    		break;
	    	case 'P':
	    		headDesc = "Produciton";
	    		actDesc = productionActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getDescription()).orElse(null);
	    		break;
	    	case 'O':
	    		headDesc = "Other";
	    		actDesc = mOtherActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getOtherActivityDesc()).orElse(null);
	    		unitDesc = mOtherActivityRepo.findUnitDescByOtherActivityId(data.getPhyActivityCode());
	    		break;
	    	case 'N':
	    		headDesc = "NRM";
	    		actDesc = mPhyActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getActivityDesc()).orElse(null);
	    		unitDesc = mPhyActivityRepo.findUnitDescByActivityCode(data.getPhyActivityCode());
	    		break;
	    }
	    map.put("head", headDesc);
	    map.put("activity", actDesc);
	    map.put("unit", unitDesc);
	    map.put("target", data.getQtyPlanned());
	    return map;
	}
	
	public void deleteDPRAnnualTarget(Integer id) {
		WdcpmksyProjectPhysicalPlanDetails planDetails = wdcpmksyProjectPhysicalPlanDetailsRepo.findById(id).orElseThrow(() -> new RuntimeException("Record not found"));
		wdcpmksyProjectPhysicalPlanDetailsRepo.delete(planDetails);
	}
	
	public boolean updateDPRAnnualTargetRecord(Integer planDtlId, BigDecimal target, String userId, String clientIpAddr) {
		boolean state=false;
		try {
			WdcpmksyProjectPhysicalPlanDetails planDetails = wdcpmksyProjectPhysicalPlanDetailsRepo.findById(planDtlId).orElseThrow(() -> new RuntimeException("Record not found"));
			planDetails.setQtyPlanned(target);
			planDetails.setUpdatedBy(userId);
			planDetails.setUpdatedOn(LocalDateTime.now());
			planDetails.setRequestIp(clientIpAddr);
			wdcpmksyProjectPhysicalPlanDetailsRepo.save(planDetails);
			state=true;
		}
		catch (Exception e) {
			e.printStackTrace();
			state=false;
		}
		return state;	
	}
	
	public void completeDprAnnualTargetData(Integer id) {
		WdcpmksyProjectPhysicalPlan plan = wdcpmksyProjectPhysicalPlanRepo.findById(id).orElseThrow(() -> new RuntimeException("Record not found"));
		plan.setStatus('C');
		wdcpmksyProjectPhysicalPlanRepo.save(plan);
	}

}
