package gov.dolr.wdcpmksy3.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import gov.dolr.wdcpmksy3.entity.WdcpmksyProjectVillageWc;



@Repository
public interface WdcpmksyProjectVillageWcRepository
        extends JpaRepository<WdcpmksyProjectVillageWc, Long> {

    boolean existsByLocation_LocationId(Integer locationId);

    Optional<WdcpmksyProjectVillageWc>
            findByLocation_LocationId(Integer locationId);

    List<WdcpmksyProjectVillageWc>
            findByLocation_Project_PprIdOrderByProjWcIdAsc(Integer pprId);

    List<WdcpmksyProjectVillageWc>
            findByWatershedCommittee_WcId(Integer wcId);

    // Check whether this committee is used in any mapping
    boolean existsByWatershedCommittee_WcId(Integer wcId);
}

