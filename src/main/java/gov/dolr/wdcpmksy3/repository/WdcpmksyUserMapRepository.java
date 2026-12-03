package gov.dolr.wdcpmksy3.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import gov.dolr.wdcpmksy3.entity.WdcpmksyUserMap;

public interface WdcpmksyUserMapRepository extends JpaRepository<WdcpmksyUserMap, Integer> {
	
	List<WdcpmksyUserMap> getListOfWdcpmksyUserMapByDistrict_dcodeAndUser_userType(Integer dcode, String userType);

}
