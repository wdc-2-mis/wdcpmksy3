package gov.dolr.wdcpmksy3.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import gov.dolr.wdcpmksy3.entity.WdcpmksyUserMap;

public interface WdcpmksyUserMapRepository extends JpaRepository<WdcpmksyUserMap, Integer> {
	
	WdcpmksyUserMap getWdcpmksyUserMapByDistrict_dcodeAndUser_userType(Integer dcode, String userType);
	
	WdcpmksyUserMap getWdcpmksyUserMapByState_approvalReqAndDistrict_dcodeAndUser_statusAndUser_userType(Character approvalReq, Integer dcode, String status, String userType);

}
