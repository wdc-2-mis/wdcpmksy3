package gov.dolr.wdcpmksy3.DPR.service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import gov.dolr.wdcpmksy3.DPR.Dto.DprHeadCodeAndDescDto;
import gov.dolr.wdcpmksy3.DPR.Dto.WdcpmksyProjectPhysicalPlanDtlDto;
import gov.dolr.wdcpmksy3.DPR.entity.DprEpaLivProdDtl;
import gov.dolr.wdcpmksy3.DPR.entity.DprNrmDtl;
import gov.dolr.wdcpmksy3.DPR.entity.DprOtherDtl;
import gov.dolr.wdcpmksy3.DPR.entity.EpaActivity;
import gov.dolr.wdcpmksy3.DPR.entity.MOtherActivity;
import gov.dolr.wdcpmksy3.DPR.entity.MOtherHeads;
import gov.dolr.wdcpmksy3.DPR.entity.MPhyActivity;
import gov.dolr.wdcpmksy3.DPR.entity.MPhyHeads;
import gov.dolr.wdcpmksy3.DPR.entity.ProductivityActivity;
import gov.dolr.wdcpmksy3.DPR.entity.WdcpmksyProjectPhysicalPlan;
import gov.dolr.wdcpmksy3.DPR.entity.WdcpmksyProjectPhysicalPlanDetails;
import gov.dolr.wdcpmksy3.DPR.entity.WdcpmksyProjectPhysicalPlanTranx;
import gov.dolr.wdcpmksy3.DPR.repository.DprEpaLivProdDtlRepo;
import gov.dolr.wdcpmksy3.DPR.repository.DprNrmDtlRepository;
import gov.dolr.wdcpmksy3.DPR.repository.DprOtherDtlRepository;
import gov.dolr.wdcpmksy3.DPR.repository.EpaActivityRepo;
import gov.dolr.wdcpmksy3.DPR.repository.MOtherActivityRepository;
import gov.dolr.wdcpmksy3.DPR.repository.MOtherHeadsRepository;
import gov.dolr.wdcpmksy3.DPR.repository.MPhyActivityRepository;
import gov.dolr.wdcpmksy3.DPR.repository.MPhyHeadsRepository;
import gov.dolr.wdcpmksy3.DPR.repository.ProductionActivityRepo;
import gov.dolr.wdcpmksy3.DPR.repository.WdcpmksyProjectPhysicalPlanDetailsRepository;
import gov.dolr.wdcpmksy3.DPR.repository.WdcpmksyProjectPhysicalPlanRepository;
import gov.dolr.wdcpmksy3.DPR.repository.WdcpmksyProjectPhysicalPlanTranxRepository;
import gov.dolr.wdcpmksy3.PPR.entity.LivelihoodActivity;
import gov.dolr.wdcpmksy3.PPR.entity.MFinYear;
import gov.dolr.wdcpmksy3.PPR.entity.MPpr;
import gov.dolr.wdcpmksy3.PPR.repository.LivelihoodActivityRepository;
import gov.dolr.wdcpmksy3.PPR.repository.MPprRepository;
import gov.dolr.wdcpmksy3.PPR.repository.WdcpmksyMFinYearRepository;
import gov.dolr.wdcpmksy3.entity.WdcpmksyUserMap;
import gov.dolr.wdcpmksy3.entity.WdcpmksyUserReg;
import gov.dolr.wdcpmksy3.repository.UserRepository;
import gov.dolr.wdcpmksy3.repository.WdcpmksyUserMapRepository;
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
	private DprNrmDtlRepository dprNrmDtlRepo;
	
	@Autowired
	private DprOtherDtlRepository dprOtherDtlRepo;
	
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
	private WdcpmksyProjectPhysicalPlanTranxRepository wdcpmksyProjectPhysicalPlanTranxRepo;
	
	@Autowired
    private MPprRepository mPprRepo;
	
	@Autowired
	private WdcpmksyUserMapRepository wdcpmksyUserMapRepo;
	
	@Autowired
	private WdcpmksyMFinYearRepository finYearRepo;
	
	@Autowired
	private UserRepository userRegRepo; 
	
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
	    String unitDesc = null;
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
	
	public String getDprTargetByPPRAndActivity(String superHead, Integer pprId, String head, Integer actId) {
		BigDecimal target = BigDecimal.ZERO; 
	    if ("Other".equalsIgnoreCase(superHead)) {
	    	DprOtherDtl otherDtl = dprOtherDtlRepo.getDprOtherDtlByDprDetails_ppr_pprIdAndOtherActivity_otherActivityId(pprId, actId);
	    	target = otherDtl != null ? otherDtl.getQtyPlanned() : BigDecimal.ZERO;
	    }else if ("NRM".equalsIgnoreCase(superHead)) {
	    	DprNrmDtl nrmDtl = dprNrmDtlRepo.getDprNrmDtlByDpr_ppr_pprIdAndActivity_activityCode(pprId, actId);
	    	target = nrmDtl != null ? nrmDtl.getQtyPlanned() : BigDecimal.ZERO;
	    }else {
	    	 DprEpaLivProdDtl epaLivProdDtl = dprEpaLivProdDtlRepo.getDprEpaLivProdDtlByDpr_ppr_pprIdAndLevelHeadAndActivityId(pprId, head.charAt(0), actId);
	    	 target = epaLivProdDtl != null ? epaLivProdDtl.getQtyPlanned() : BigDecimal.ZERO;
	    }
	    return target.toString();
	}
	
	public String checkExistsActivity(String superHead, String head, Integer projId, Integer finYrCd, Integer actId) {
		Character level = "EPA".equalsIgnoreCase(superHead) ? head.charAt(0) : superHead.charAt(0);
	    boolean exists = wdcpmksyProjectPhysicalPlanDetailsRepo.existsByProjIdAndFinYrCdAndActId(projId, finYrCd, level, actId);
	    return exists?"EXISTS":"NOT_EXISTS";
	}
	
	@Transactional
	public void saveDPRAnnualTarget(String superHead, Integer project, Integer fyear, Integer activity,
            BigDecimal target, String userid, String requestIp, String head) {
		LocalDateTime now = LocalDateTime.now();
		MPpr ppr = mPprRepo.findById(project).orElseThrow(() -> new RuntimeException("Project not found"));
		MFinYear finyear = finYearRepo.findById(fyear).orElseThrow(() -> new RuntimeException("Financial Year not found"));
		WdcpmksyProjectPhysicalPlan plan = wdcpmksyProjectPhysicalPlanRepo.findByProject_PprIdAndFinYear_FinYrCd(project, fyear).orElse(null);
        if(plan == null) {
        	plan = new WdcpmksyProjectPhysicalPlan();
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
        Map<String, String> map =  getDataByHeadLevel("EPA".equalsIgnoreCase(superHead)?head.charAt(0):superHead.charAt(0), planDetails);
        planDetails.setLevel("EPA".equalsIgnoreCase(superHead)?head.charAt(0):superHead.charAt(0));
        planDetails.setWorkCreated(map.get("asset"));
        planDetails.setQtyPlanned(target);
        planDetails.setCreatedBy(userid);
        planDetails.setCreatedOn(now);
        planDetails.setRequestIp(requestIp);
        wdcpmksyProjectPhysicalPlanDetailsRepo.save(planDetails);
    }
	
	public List<WdcpmksyProjectPhysicalPlanDtlDto> getProjectPhysicalPlanDtlListByDcode(Integer dcode){
		List<WdcpmksyProjectPhysicalPlanDetails> dprAnnualTargetList = wdcpmksyProjectPhysicalPlanDetailsRepo.getListOfWdcpmksyProjectPhysicalPlanDetailsByPlan_project_district_dcodeOrderByPlan_statusDesc(dcode);
		
		return getDtoListFromProjectPhyPlanDtlList(dprAnnualTargetList);
	}
	
	public List<WdcpmksyProjectPhysicalPlanDtlDto> getProjectPhysicalPlanDtlListBySuperHeadAndDcode(String superHead, Integer dcode){
		Character[] heads = "EPA".equalsIgnoreCase(superHead) ? new Character[]{'E', 'L', 'P'} : "Other".equalsIgnoreCase(superHead) ? new Character[]{'O'} : new Character[]{'N'};
		List<WdcpmksyProjectPhysicalPlanDetails> dprAnnualTargetList = wdcpmksyProjectPhysicalPlanDetailsRepo.getListOfWdcpmksyProjectPhysicalPlanDetailsByLevelInAndPlan_project_district_dcodeOrderByPlan_statusDesc(heads, dcode);
		
		return getDtoListFromProjectPhyPlanDtlList(dprAnnualTargetList);
	}
	
	public List<WdcpmksyProjectPhysicalPlanDtlDto> getProjPhyPlanDtlListBySuperHeadAndProj(String superHead, Integer projId){
		Character[] heads = "EPA".equalsIgnoreCase(superHead) ? new Character[]{'E', 'L', 'P'} : "Other".equalsIgnoreCase(superHead) ? new Character[]{'O'} : new Character[]{'N'};
		List<WdcpmksyProjectPhysicalPlanDetails> dprAnnualTargetList = wdcpmksyProjectPhysicalPlanDetailsRepo.getListOfWdcpmksyProjectPhysicalPlanDetailsByLevelInAndPlan_project_pprId(heads, projId);
		
		return getDtoListFromProjectPhyPlanDtlList(dprAnnualTargetList);
	}
	
	public List<WdcpmksyProjectPhysicalPlanDtlDto> getProjPhyPlanDtlListBySuperHeadAndProjAndFyear(String superHead, Integer projId, Integer finYrCd){
		Character[] heads = "EPA".equalsIgnoreCase(superHead) ? new Character[]{'E', 'L', 'P'} : "Other".equalsIgnoreCase(superHead) ? new Character[]{'O'} : new Character[]{'N'};
		List<WdcpmksyProjectPhysicalPlanDetails> dprAnnualTargetList = wdcpmksyProjectPhysicalPlanDetailsRepo.getListOfWdcpmksyProjectPhysicalPlanDetailsByLevelInAndPlan_project_pprIdAndPlan_finYear_finYrCd(heads, projId, finYrCd);
		
		return getDtoListFromProjectPhyPlanDtlList(dprAnnualTargetList);
	}
	
	public List<WdcpmksyProjectPhysicalPlanDtlDto> getProjPhyPlanDtlListByProjAndFyear(Integer projId, Integer finYrCd){
		List<WdcpmksyProjectPhysicalPlanDetails> dprAnnualTargetList = wdcpmksyProjectPhysicalPlanDetailsRepo.getListOfWdcpmksyProjectPhysicalPlanDetailsByPlan_project_pprIdAndPlan_finYear_finYrCdOrderByLevel(projId, finYrCd);
		
		return getDtoListFromProjectPhyPlanDtlList(dprAnnualTargetList);
	}
	
	public List<WdcpmksyProjectPhysicalPlanDtlDto> getDtoListFromProjectPhyPlanDtlList(List<WdcpmksyProjectPhysicalPlanDetails> dprAnnualTargetList){
		List<WdcpmksyProjectPhysicalPlanDtlDto> dtoList = new ArrayList<>();
		dtoList = dprAnnualTargetList.stream().map(data -> {
		    WdcpmksyProjectPhysicalPlanDtlDto dto = new WdcpmksyProjectPhysicalPlanDtlDto();
		    dto.setPlanDtlId(data.getPlanDtlId());
		    dto.setPlanId(data.getPlan().getPlanId());
		    dto.setProjId(data.getPlan().getProject().getPprId());
		    dto.setProject(data.getPlan().getProject().getProjectName());
		    dto.setFinYrCd(data.getPlan().getFinYear().getFinYrCd());
		    dto.setFinYear(data.getPlan().getFinYear().getFinYrDesc());
		    String Level = data.getLevel().equals('E') || data.getLevel().equals('L') || data.getLevel().equals('P') ? "EPA/Livlihood/Production" : data.getLevel().equals('N') ? "NRM" : "Other";
		    dto.setLevel(Level);
		    dto.setStatus(data.getPlan().getStatus());
		    Character head = data.getLevel();
		    Map<String, String> map = getDataByHeadLevel(head,data);
		    
		    dto.setHeadCode(head.toString());
		    dto.setHeadDesc(map.get("headDesc"));
		    dto.setActivityId(data.getPhyActivityCode());
		    dto.setActivityDesc(map.get("actDesc"));
		    dto.setUnitDesc(map.get("unitDesc"));
		    dto.setQtyPlanned(data.getQtyPlanned());
		    dto.setWorkCreated(data.getWorkCreated());
		    return dto;
		}).toList();
		
		return dtoList;
	}
	
	public Map<String, String> getDataByHeadLevel(Character head, WdcpmksyProjectPhysicalPlanDetails data){
		String headDesc = null;
	    String actDesc = null;
	    String unitDesc = null;
	    Character asset = null;
		switch (head) {
		case 'E':
			headDesc = "EPA";
			actDesc = epaActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getDescription()).orElse(null);
			unitDesc = epaActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getUnit().getUnitDesc()).orElse(null);
			asset = epaActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getAsset()).orElse(null);
			break;
		case 'L':
			headDesc = "Livelihood";
			actDesc = livelihoodActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getLivelihoodActivityName()).orElse(null);
			unitDesc = livelihoodActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getUnit().getUnitDesc()).orElse(null);
			asset = livelihoodActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getAsset()).orElse(null);
			break;
		case 'P':
			headDesc = "Production";
			actDesc = productionActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getDescription()).orElse(null);
			unitDesc = productionActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getUnit().getUnitDesc()).orElse(null);
			asset = productionActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getAsset()).orElse(null);
			break;
		case 'O':
			headDesc = mOtherActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getOtherHeads().getOtherHeadDesc()).orElse(null);
			actDesc = mOtherActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getOtherActivityDesc()).orElse(null);
			unitDesc = mOtherActivityRepo.findUnitDescByOtherActivityId(data.getPhyActivityCode());
			break;
		case 'N':
			headDesc = mPhyActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getHead().getHeadDesc()).orElse(null);
			actDesc = mPhyActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getActivityDesc()).orElse(null);
			unitDesc = mPhyActivityRepo.findUnitDescByActivityCode(data.getPhyActivityCode());
			asset = mPhyActivityRepo.findById(data.getPhyActivityCode()).map(e -> e.getAsset()).orElse(null);
			break;
		}
		Map<String, String> map = new LinkedHashMap<>();
		map.put("headDesc", headDesc);
		map.put("actDesc", actDesc);
		map.put("unitDesc", unitDesc);
		map.put("asset", asset !=null ? asset.toString() : null);
		
		return map;
	}
	
	public Map<String,Object> getAnnualDPRTargetDtlEditById(@RequestParam Integer id) {
		WdcpmksyProjectPhysicalPlanDetails data = wdcpmksyProjectPhysicalPlanDetailsRepo.getById(id);
	    Map<String,Object> map = new HashMap<>();
	    map.put("id", data.getPlanDtlId());
	    map.put("project", data.getPlan().getProject().getProjectName());
	    map.put("fyear", data.getPlan().getFinYear().getFinYrDesc());
	    Character head = data.getLevel();
	    String superHead = head == 'E' || head == 'L' || head == 'P' ? "EPA" : head == 'O' ? "Other" : "NRM";
 	    String dprTarget = getDprTargetByPPRAndActivity(superHead, data.getPlan().getProject().getPprId(), head.toString(), data.getPhyActivityCode());
	    Map<String, String> descMap = getDataByHeadLevel(head,data);
	    
	    map.put("head", descMap.get("headDesc"));
	    map.put("activity", descMap.get("actDesc"));
	    map.put("unit", descMap.get("unitDesc"));
	    map.put("target", data.getQtyPlanned());
	    map.put("dprTarget", dprTarget);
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
	
	/**
	 * @param id
	 * @param dcode
	 * @param regId
	 * @param remarks
	 */
	public void completeDprAnnualTargetData(Integer id, Integer dcode, Integer regId, String remarks) {
		WdcpmksyUserMap userMap = wdcpmksyUserMapRepo.getWdcpmksyUserMapByState_approvalReqAndDistrict_dcodeAndUser_statusAndUser_userType('Y', dcode, "Active", "DI");
		Integer sentto = null;
		WdcpmksyUserReg sentTo = new WdcpmksyUserReg();
		if(userMap == null) {
			sentto = userRegRepo.getSentToByRegIdDIF(regId);
			sentTo= userRegRepo.getById(sentto.longValue());
		}
		WdcpmksyProjectPhysicalPlan plan = wdcpmksyProjectPhysicalPlanRepo.findById(id).orElseThrow(() -> new RuntimeException("Record not found"));
		WdcpmksyProjectPhysicalPlanTranx tranx = new WdcpmksyProjectPhysicalPlanTranx();
		WdcpmksyUserReg reg= userRegRepo.getById(regId.longValue());
		LocalDateTime time = Timestamp.from(Instant.now()).toLocalDateTime();
		
		tranx.setAction('F');
		tranx.setPlan(plan);
		tranx.setRemarks(remarks);
		tranx.setSentTo(userMap == null ? sentTo :userMap.getUser());
		tranx.setSentFrom(reg);
		tranx.setSentOn(time);
		
		wdcpmksyProjectPhysicalPlanTranxRepo.save(tranx);
	}

}
