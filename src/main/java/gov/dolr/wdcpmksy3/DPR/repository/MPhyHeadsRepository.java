package gov.dolr.wdcpmksy3.DPR.repository;

import java.util.List; 
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import gov.dolr.wdcpmksy3.DPR.entity.MOtherHeads;
import gov.dolr.wdcpmksy3.DPR.entity.MPhyHeads; 

@Repository 
public interface MPhyHeadsRepository extends JpaRepository<MPhyHeads, Integer> { 
	
	List<MPhyHeads> findAllByOrderBySeqNoAsc(); 
	List<MPhyHeads> findByStatusOrderBySeqNoAsc(String status); 
	
	@Query("SELECT DISTINCT oh FROM MPhyHeads oh " +
	           "JOIN MPhyActivity oa ON oa.head.headCode = oh.headCode " +
	           "JOIN DprNrmDtl od ON od.activity.activityCode = oa.activityCode " +
	           "JOIN DprDetails dd ON dd.dprId = od.dpr.dprId " +
	           "WHERE dd.ppr.pprId = :pprId " +
	           "AND dd.status = 'C' " +
	           "ORDER BY oh.seqNo")
	    List<MPhyHeads> findCompletedHeadsByPprId(@Param("pprId") Integer pprId);
}