package gov.dolr.wdcpmksy3.DPR.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import gov.dolr.wdcpmksy3.DPR.entity.WdcpmksyProjectPhysicalPlanDetails;



@Repository
public interface WdcpmksyProjectPhysicalPlanDetailsRepository extends JpaRepository<WdcpmksyProjectPhysicalPlanDetails, Integer> {

    List<WdcpmksyProjectPhysicalPlanDetails> findByPlan_PlanId(Integer planId);

    void deleteByPlan_PlanId(Integer planId);
    
    @Query(value = "SELECT pd.plan_dtl_id, pd.plan_id, project_name, pd.phy_activity_code,  CASE WHEN pd.level = 'N' THEN mh.head_desc WHEN pd.level = 'E' THEN 'EPA'  WHEN pd.level = 'P' THEN 'Production System' "
    		+ "    	WHEN pd.level = 'L' THEN 'Livelihood' WHEN pd.level = 'O' THEN oh.other_head_desc END AS head_desc, CASE WHEN pd.level = 'N' THEN 'NRM' WHEN pd.level = 'E' THEN 'EPA'  "
    		+ "		WHEN pd.level = 'P' THEN 'Production System' WHEN pd.level = 'L' THEN 'Livelihood' WHEN pd.level = 'O' THEN 'Other' END AS levels, CASE WHEN pd.level = 'E' THEN epa.epa_desc "
    		+ "		WHEN pd.level = 'P' THEN pa.productivity_coreactivity_desc WHEN pd.level = 'L' THEN la.livelihood_activity_name WHEN pd.level = 'N' THEN ma.activity_desc WHEN pd.level = 'O' THEN oa.other_activity_desc END AS activity_name, "
    		+ "		pd.qty_planned, CASE  WHEN pd.level = 'E' THEN mu_epa.unit_desc WHEN pd.level = 'P' THEN mu_prod.unit_desc WHEN pd.level = 'L' THEN mu_liv.unit_desc WHEN pd.level = 'N' THEN mu_nrm.unit_desc "
    		+ "		WHEN pd.level = 'O' THEN mu_oth.unit_desc END AS unit_desc FROM m_ppr m JOIN m_district d ON d.dcode = m.dcode JOIN wdcpmksy_project_physical_plan p ON m.ppr_id = p.proj_id "
    		+ "    	JOIN wdcpmksy_project_physical_plan_details pd ON p.plan_id = pd.plan_id LEFT JOIN m_phy_activity ma ON pd.level = 'N' AND ma.activity_code = pd.phy_activity_code "
    		+ "    	LEFT JOIN m_phy_heads mh ON ma.head_code = mh.head_code LEFT JOIN m_unit mu_nrm ON ma.unit_code = mu_nrm.unit_code LEFT JOIN m_other_activity oa ON pd.level = 'O' AND oa.other_activity_id = pd.phy_activity_code "
    		+ "    	LEFT JOIN m_other_heads oh ON oa.other_heads_id = oh.other_heads_id LEFT JOIN m_unit mu_oth ON oa.unit_code = mu_oth.unit_code LEFT JOIN m_epa_activity epa ON pd.level = 'E' AND pd.phy_activity_code = epa.epa_activity_id "
    		+ "    	LEFT JOIN m_unit mu_epa ON epa.unit_code = mu_epa.unit_code LEFT JOIN m_productivity_activity pa ON pd.level = 'P' AND pd.phy_activity_code = pa.productivity_activity_id "
    		+ "    	LEFT JOIN m_unit mu_prod ON pa.unit_code = mu_prod.unit_code LEFT JOIN m_livelihood_activities la ON pd.level = 'L' AND pd.phy_activity_code = la.livelihood_activity_id "
    		+ "    	LEFT JOIN m_unit mu_liv ON la.unit_code = mu_liv.unit_code WHERE p.plan_id =:planId "
    		+ "    	ORDER BY  CASE WHEN pd.level = 'N' THEN 1 WHEN pd.level = 'E' THEN 2 WHEN pd.level = 'P' THEN 3 WHEN pd.level = 'L' THEN 4 WHEN pd.level = 'O' THEN 5 END, "
    		+ "    	 mh.seq_no NULLS LAST, ma.seq_no NULLS LAST", nativeQuery = true)
        List<PhysicalActionPlanViewProjection> getPhysicalActionPlanViewProjection( @Param("planId") Integer planId );
    
    @Query("select count(d) > 0 from WdcpmksyProjectPhysicalPlanDetails d  WHERE d.plan.project.pprId = :projId AND d.level = :Level and d.phyActivityCode = :actId AND d.plan.finYear.finYrCd = :finYrCd")
    boolean existsByProjIdAndFinYrCdAndActId(Integer projId, Integer finYrCd, Character Level, Integer actId); 
    
    List<WdcpmksyProjectPhysicalPlanDetails> getListOfWdcpmksyProjectPhysicalPlanDetailsByPlan_project_district_dcodeOrderByPlan_statusDesc(Integer dcode);
    
    List<WdcpmksyProjectPhysicalPlanDetails> getListOfWdcpmksyProjectPhysicalPlanDetailsByLevelInAndPlan_project_district_dcodeOrderByPlan_statusDesc(Character level[], Integer dcode);
    
    List<WdcpmksyProjectPhysicalPlanDetails> getListOfWdcpmksyProjectPhysicalPlanDetailsByLevelInAndPlan_project_pprId(Character level[], Integer pprId);
    
    List<WdcpmksyProjectPhysicalPlanDetails> getListOfWdcpmksyProjectPhysicalPlanDetailsByLevelInAndPlan_project_pprIdAndPlan_finYear_finYrCd(Character level[], Integer pprId, Integer finYrCd);
    
    List<WdcpmksyProjectPhysicalPlanDetails> getListOfWdcpmksyProjectPhysicalPlanDetailsByPlan_project_pprIdAndPlan_finYear_finYrCdOrderByLevel(Integer pprId, Integer finYrCd);
}