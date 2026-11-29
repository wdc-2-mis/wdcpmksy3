package gov.dolr.wdcpmksy3.DPR.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import gov.dolr.wdcpmksy3.DPR.Dto.DprHeadCodeAndDescDto;
import gov.dolr.wdcpmksy3.DPR.entity.EpaActivity;
import gov.dolr.wdcpmksy3.DPR.entity.MOtherActivity;
import gov.dolr.wdcpmksy3.DPR.entity.MOtherHeads;
import gov.dolr.wdcpmksy3.DPR.entity.MPhyActivity;
import gov.dolr.wdcpmksy3.DPR.entity.MPhyHeads;
import gov.dolr.wdcpmksy3.DPR.entity.ProductivityActivity;
import gov.dolr.wdcpmksy3.DPR.repository.DprEpaLivProdDtlRepo;
import gov.dolr.wdcpmksy3.DPR.repository.EpaActivityRepo;
import gov.dolr.wdcpmksy3.DPR.repository.MOtherActivityRepository;
import gov.dolr.wdcpmksy3.DPR.repository.MOtherHeadsRepository;
import gov.dolr.wdcpmksy3.DPR.repository.MPhyActivityRepository;
import gov.dolr.wdcpmksy3.DPR.repository.MPhyHeadsRepository;
import gov.dolr.wdcpmksy3.DPR.repository.ProductionActivityRepo;
import gov.dolr.wdcpmksy3.PPR.entity.LivelihoodActivity;
import gov.dolr.wdcpmksy3.PPR.repository.LivelihoodActivityRepository;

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

}
