package gov.dolr.wdcpmksy3.DPR.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import gov.dolr.wdcpmksy3.DPR.entity.MOtherHeads;

public interface MOtherHeadsRepository extends JpaRepository<MOtherHeads, Integer>{
	
	List<MOtherHeads> findAllByOrderBySeqNoAsc();
	
	@Query("SELECT DISTINCT oh FROM MOtherHeads oh " +
	           "JOIN MOtherActivity oa ON oa.otherHeads.otherHeadsId = oh.otherHeadsId " +
	           "JOIN DprOtherDtl od ON od.otherActivity.otherActivityId = oa.otherActivityId " +
	           "JOIN DprDetails dd ON dd.dprId = od.dprDetails.dprId " +
	           "WHERE dd.ppr.pprId = :pprId " +
	           "AND dd.status = 'C' " +
	           "ORDER BY oh.seqNo")
	    List<MOtherHeads> findCompletedOtherHeadsByPprId(@Param("pprId") Integer pprId);

}
