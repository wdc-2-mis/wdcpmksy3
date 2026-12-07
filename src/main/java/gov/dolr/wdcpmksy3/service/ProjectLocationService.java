package gov.dolr.wdcpmksy3.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import gov.dolr.wdcpmksy3.DPR.repository.DprDetailsRepository;
import gov.dolr.wdcpmksy3.PPR.entity.MPpr;
import gov.dolr.wdcpmksy3.PPR.repository.MPprRepository;
import gov.dolr.wdcpmksy3.PPR.repository.VillageRepository;
import gov.dolr.wdcpmksy3.entity.MVillage;
import gov.dolr.wdcpmksy3.entity.WdcpmksyProjectLocation;
import gov.dolr.wdcpmksy3.entity.WdcpmksyProjectVillageWc;
import gov.dolr.wdcpmksy3.entity.WdcpmksyProjectWc;
import gov.dolr.wdcpmksy3.repository.WdcpmksyProjectLocationRepository;
import gov.dolr.wdcpmksy3.repository.WdcpmksyProjectVillageWcRepository;
import gov.dolr.wdcpmksy3.repository.WdcpmksyProjectWcRepository;
import gov.dolr.wdcpmksy3.repository.WdcpmksyUserProjectMapRepository;
import jakarta.transaction.Transactional;


@Service
public class ProjectLocationService {

    private final WdcpmksyProjectLocationRepository locationRepository;
    private final MPprRepository projectRepository;
    private final VillageRepository villageRepository;
    private final WdcpmksyUserProjectMapRepository userProjectMapRepository;
    private final WdcpmksyProjectWcRepository projectWcRepository;
    private final WdcpmksyProjectVillageWcRepository projectVillageWcRepository;
    private final DprDetailsRepository dprDetailsRepository;
    
    public ProjectLocationService(
            WdcpmksyProjectLocationRepository locationRepository,
            MPprRepository projectRepository,
            VillageRepository villageRepository,
            WdcpmksyUserProjectMapRepository userProjectMapRepository,
            WdcpmksyProjectWcRepository projectWcRepository,
            WdcpmksyProjectVillageWcRepository projectVillageWcRepository,
            DprDetailsRepository dprDetailsRepository) {

        this.locationRepository = locationRepository;
        this.projectRepository = projectRepository;
        this.villageRepository = villageRepository;
        this.userProjectMapRepository = userProjectMapRepository;
        this.projectWcRepository = projectWcRepository;
        this.projectVillageWcRepository = projectVillageWcRepository;
        this.dprDetailsRepository = dprDetailsRepository;
    }


    // --------------------------------------------------
    // 1. SAVE SELECTED VILLAGES AS DRAFT
    // --------------------------------------------------

    @Transactional
    public void saveProjectLocationDraft(
            Integer pprId,
            List<Integer> villageCodes,
            String userid,
            String requestIp) {

        MPpr project = projectRepository.findById(pprId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Project not found."));

        if (project.getDistrict() == null) {
            throw new IllegalArgumentException(
                    "Project district is not available.");
        }

        // Once completed, no more records can be added.
        if (locationRepository.existsByProject_PprIdAndStatus(pprId, 'C')) {
            throw new IllegalStateException(
                    "Project location is already completed. No changes are allowed.");
        }

        if (villageCodes == null || villageCodes.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select at least one village.");
        }

        
        // Remove duplicate codes from the submitted selection.
        Set<Integer> selectedCodes = new LinkedHashSet<>(villageCodes);

        List<MVillage> villages =
                villageRepository.findAllById(selectedCodes);

        if (villages.size() != selectedCodes.size()) {
            throw new IllegalArgumentException(
                    "One or more selected villages are invalid.");
        }

        List<WdcpmksyProjectLocation> locationsToSave =
                new ArrayList<>();

        for (MVillage village : villages) {

            if (village.getGramPanchayat() == null ||
                    village.getGramPanchayat().getBlock() == null ||
                    village.getGramPanchayat().getBlock().getDistrict() == null) {

                throw new IllegalArgumentException(
                        "Invalid village location details.");
            }

            // Verify village belongs to the project's district.
            if (!project.getDistrict().getDcode().equals(
                    village.getGramPanchayat()
                            .getBlock()
                            .getDistrict()
                            .getDcode())) {

                throw new IllegalArgumentException(
                        "A selected village does not belong to the project's district.");
            }

            // Do not insert a village already saved for this project.
            boolean alreadyExists =
                    locationRepository.existsByProject_PprIdAndVillage_Vcode(
                            pprId, village.getVcode());

            if (alreadyExists) {
                continue;
            }

            WdcpmksyProjectLocation location =
                    new WdcpmksyProjectLocation();

            location.setProject(project);
            location.setVillage(village);
            location.setStatus('D');

            location.setCreatedBy(userid);
            location.setCreatedDt(LocalDateTime.now());

            location.setLastUpdatedBy(userid);
            location.setLastUpdatedDate(LocalDate.now());

            location.setRequestIp(requestIp);

            locationsToSave.add(location);
        }

        if (locationsToSave.isEmpty()) {
            throw new IllegalArgumentException(
                    "All selected villages are already saved.");
        }

        locationRepository.saveAll(locationsToSave);
    }


    // --------------------------------------------------
    // 2. DELETE ONE DRAFT LOCATION
    // --------------------------------------------------

    @Transactional
    public void deleteProjectLocation(
            Integer pprId,
            Integer locationId) {

        WdcpmksyProjectLocation location =
                locationRepository
                        .findByLocationIdAndProject_PprId(
                                locationId, pprId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Project location record not found."));

        // Do not allow deletion after completion.
        if (locationRepository.existsByProject_PprIdAndStatus(pprId, 'C')) {
            throw new IllegalStateException(
                    "Project location is already completed. Deletion is not allowed.");
        }

        if (!Character.valueOf('D').equals(location.getStatus())) {
            throw new IllegalStateException(
                    "Only draft records can be deleted.");
        }

        locationRepository.delete(location);
    }


    // --------------------------------------------------
    // 3. COMPLETE ALL DRAFT LOCATIONS
    // --------------------------------------------------

    @Transactional
    public void completeProjectLocation(
            Integer pprId,
            String userid,
            String requestIp) {

        List<WdcpmksyProjectLocation> existing =
                locationRepository.findByProject_PprId(pprId);

        if (existing.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please add at least one project location before completing.");
        }

        // Completion can happen only once.
        if (existing.stream().anyMatch(
                location -> Character.valueOf('C')
                        .equals(location.getStatus()))) {

            throw new IllegalStateException(
                    "Project location has already been completed.");
        }

        int updated = locationRepository.completeDraftLocations(
                pprId,
                userid,
                LocalDate.now(),
                requestIp
        );

        if (updated == 0) {
            throw new IllegalStateException(
                    "No draft project locations found to complete.");
        }
    }


    public boolean isProjectLocationCompleted(Integer pprId) {

        long totalRecords =
        		locationRepository.countByProject_PprId(pprId);

        long completedRecords =
        		locationRepository.countByProject_PprIdAndStatus(
                        pprId, 'C'
                );

        return totalRecords > 0 && totalRecords == completedRecords;
    }
    

@Transactional
public String saveWatershedCommittee(
        Integer pprId,
        String wcname,
        Integer regId,
        String username,
        String requestIp) {

    // 1. Validate committee name
    if (wcname == null || wcname.trim().isEmpty()) {
        return "Please enter Watershed Committee name.";
    }

    // 2. Check project assignment
    boolean assigned = userProjectMapRepository
            .existsByUser_RegIdAndProject_PprId(regId, pprId);

    if (!assigned) {
        return "You are not authorized to add details for this project.";
    }

    // 3. Check Project Location completion
    boolean locationCompleted =
            isProjectLocationCompleted(pprId);

    if (!locationCompleted) {
        return "Please complete Project Location before adding Watershed Committee details.";
    }

    if (isVillageWatershedMappingCompleted(pprId)) {
        return "Village and Watershed Committee mapping is already completed. You cannot add another Watershed Committee.";
    }
    
    // 4. Fetch project
    MPpr project = projectRepository.findById(pprId).orElse(null);

    if (project == null) {
        return "Project not found.";
    }

    // 5. Create Watershed Committee record
    WdcpmksyProjectWc committee = new WdcpmksyProjectWc();

    committee.setProject(project);
    committee.setWcname(wcname.trim());
    committee.setCreatedBy(username);
    committee.setCreatedDt(LocalDateTime.now());
    committee.setRequestIp(requestIp);

    // 6. Save record
    projectWcRepository.save(committee);

    return "SUCCESS";
}

public List<WdcpmksyProjectWc> getWatershedCommittees(Integer pprId) {

    if (pprId == null) {
        return Collections.emptyList();
    }

    return projectWcRepository
            .findByProject_PprIdOrderByWcIdAsc(pprId);
}


@Transactional
public String deleteWatershedCommittees(
        List<Integer> wcIds,
        Integer pprId,
        Integer regId) {

    if (pprId == null || wcIds == null || wcIds.isEmpty()) {
        return "Please select at least one Watershed Committee.";
    }

    // Check whether project is assigned to this user
    boolean assigned = userProjectMapRepository
            .existsByUser_RegIdAndProject_PprId(regId, pprId);

    if (!assigned) {
        return "You are not authorized to delete records for this project.";
    }

    // Remove duplicate IDs and ignore null values
    Set<Integer> uniqueIds = wcIds.stream()
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

    if (uniqueIds.isEmpty()) {
        return "Please select at least one Watershed Committee.";
    }

    if (isVillageWatershedMappingCompleted(pprId)) {
        return "Village and Watershed Committee mapping is already completed. You cannot delete Watershed Committee details.";
    }
    
    // Delete only records belonging to the selected project
    for (Integer wcId : uniqueIds) {

        projectWcRepository
                .deleteByWcIdAndProject_PprId(wcId, pprId);
    }

    return "SUCCESS";
}


public List<WdcpmksyProjectLocation> getProjectLocations(Integer pprId) {

    if (pprId == null) {
        return Collections.emptyList();
    }

    return locationRepository
            .findByProject_PprIdOrderByLocationIdAsc(pprId);
}



@Transactional
public String saveVillageWatershedMappingDraft(
        Integer pprId,
        List<Integer> locationIds,
        List<Integer> wcIds,
        Integer regId,
        String userId,
        String requestIp) {

    if (pprId == null || locationIds == null || wcIds == null) {
        return "Invalid mapping request.";
    }

    // 1. Check project assignment
    boolean assigned = userProjectMapRepository
            .existsByUser_RegIdAndProject_PprId(regId, pprId);

    if (!assigned) {
        return "You are not authorized to update this project.";
    }

    // 2. Check Project Location completion
    if (!isProjectLocationCompleted(pprId)) {
        return "Please complete Project Location first.";
    }

    // 3. Fetch all project locations
    List<WdcpmksyProjectLocation> locations =
            locationRepository.findByProject_PprIdOrderByLocationIdAsc(pprId);

    if (locations.isEmpty()) {
        return "No Project Location records found.";
    }

    // 4. Validate submitted row count
    if (locationIds.size() != locations.size()
            || wcIds.size() != locations.size()) {
        return "Invalid village mapping data. Please refresh the page.";
    }

    // 5. Prepare submitted location IDs
    Set<Integer> submittedLocationIds =
            new HashSet<>(locationIds);

    if (submittedLocationIds.size() != locationIds.size()) {
        return "Duplicate village records found in the request.";
    }

    Set<Integer> actualLocationIds = locations.stream()
            .map(WdcpmksyProjectLocation::getLocationId)
            .collect(Collectors.toSet());

    if (!actualLocationIds.equals(submittedLocationIds)) {
        return "Village records do not match the selected project. Please refresh the page.";
    }

    // 6. Fetch existing mappings
    List<WdcpmksyProjectVillageWc> existingMappings =
            projectVillageWcRepository
                    .findByLocation_Project_PprIdOrderByProjWcIdAsc(pprId);

    Map<Integer, WdcpmksyProjectVillageWc> existingMap =
            existingMappings.stream().collect(Collectors.toMap(
                    mapping -> mapping.getLocation().getLocationId(),
                    mapping -> mapping
            ));

    // 7. Do not allow changes after completion
    if (existingMappings.stream()
            .anyMatch(mapping -> "C".equals(mapping.getStatus()))) {
        return "Village and Watershed Committee mapping is already completed.";
    }

    // 8. Prepare committee IDs
    Set<Integer> selectedWcIds = new HashSet<>(wcIds);

    if (selectedWcIds.contains(null)) {
        return "Please select Watershed Committee for every village.";
    }

    // 9. Fetch committees and verify project ownership
    List<WdcpmksyProjectWc> committees =
            projectWcRepository.findAllById(selectedWcIds);

    Map<Integer, WdcpmksyProjectWc> committeeMap =
            committees.stream().collect(Collectors.toMap(
                    WdcpmksyProjectWc::getWcId,
                    committee -> committee
            ));

    if (committeeMap.size() != selectedWcIds.size()) {
        return "One or more selected Watershed Committees are invalid.";
    }

    for (WdcpmksyProjectWc committee : committees) {
        if (committee.getProject() == null
                || !pprId.equals(committee.getProject().getPprId())) {
            return "Selected Watershed Committee does not belong to this project.";
        }
    }

    // 10. Insert new records or update existing draft records
    List<WdcpmksyProjectVillageWc> mappingsToSave =
            new ArrayList<>();

    for (int i = 0; i < locationIds.size(); i++) {

        Integer locationId = locationIds.get(i);
        Integer wcId = wcIds.get(i);

        WdcpmksyProjectLocation location =
                locations.stream()
                        .filter(l -> l.getLocationId().equals(locationId))
                        .findFirst()
                        .orElse(null);

        if (location == null) {
            return "Invalid Project Location selected.";
        }

        WdcpmksyProjectVillageWc mapping =
                existingMap.get(locationId);

        // First save: create a new record
        if (mapping == null) {
            mapping = new WdcpmksyProjectVillageWc();

            mapping.setLocation(location);
            mapping.setCreatedBy(userId);
            mapping.setCreatedDt(LocalDateTime.now());
        }

        // Subsequent draft save: update existing record
        mapping.setWatershedCommittee(committeeMap.get(wcId));
        mapping.setStatus("D");
        mapping.setLastUpdatedBy(userId);
        mapping.setLastUpdatedDate(LocalDate.now());
        mapping.setRequestIp(requestIp);

        mappingsToSave.add(mapping);
    }

    projectVillageWcRepository.saveAll(mappingsToSave);

    return "SUCCESS";
}


@Transactional
public String completeVillageWatershedMapping(
        Integer pprId,
        Integer regId,
        String userId,
        String requestIp) {

    // 1. Check project assignment
    boolean assigned = userProjectMapRepository
            .existsByUser_RegIdAndProject_PprId(regId, pprId);

    if (!assigned) {
        return "You are not authorized to complete this project.";
    }

    // 2. Check Project Location completion
    if (!isProjectLocationCompleted(pprId)) {
        return "Please complete Project Location first.";
    }

    // 3. Get all project locations
    List<WdcpmksyProjectLocation> locations =
            locationRepository.findByProject_PprIdOrderByLocationIdAsc(pprId);

    if (locations.isEmpty()) {
        return "No Project Location records found.";
    }

    // 4. Get all saved mappings
    List<WdcpmksyProjectVillageWc> mappings =
            projectVillageWcRepository
                    .findByLocation_Project_PprIdOrderByProjWcIdAsc(pprId);

    if (mappings.size() != locations.size()) {
        return "Please save Watershed Committee mapping for every village before completing.";
    }

    // 5. Check every village has a committee
    if (mappings.stream().anyMatch(
            mapping -> mapping.getWatershedCommittee() == null)) {
        return "Please select Watershed Committee for every village.";
    }

    // 6. Prevent completing twice
    if (mappings.stream().anyMatch(
            mapping -> "C".equals(mapping.getStatus()))) {
        return "Village and Watershed Committee mapping is already completed.";
    }

    // 7. Complete all mapping records
    LocalDate today = LocalDate.now();

    for (WdcpmksyProjectVillageWc mapping : mappings) {

        mapping.setStatus("C");
        mapping.setLastUpdatedBy(userId);
        mapping.setLastUpdatedDate(today);
        mapping.setRequestIp(requestIp);
    }

    projectVillageWcRepository.saveAll(mappings);

    return "SUCCESS";
}


public boolean isVillageWatershedMappingDraftSaved(Integer pprId) {

    List<WdcpmksyProjectVillageWc> mappings =
            projectVillageWcRepository
                    .findByLocation_Project_PprIdOrderByProjWcIdAsc(pprId);

    return !mappings.isEmpty();
}

public boolean isVillageWatershedMappingCompleted(Integer pprId) {

    List<WdcpmksyProjectVillageWc> mappings =
            projectVillageWcRepository
                    .findByLocation_Project_PprIdOrderByProjWcIdAsc(pprId);

    return !mappings.isEmpty()
            && mappings.stream().allMatch(
                    mapping -> "C".equals(mapping.getStatus()));
}


public List<WdcpmksyProjectVillageWc> getVillageWatershedMappings(
        Integer pprId) {

    if (pprId == null) {
        return Collections.emptyList();
    }

    return projectVillageWcRepository
            .findByLocation_Project_PprIdOrderByProjWcIdAsc(pprId);
}

public boolean isDprCompleted(Integer pprId) {

    if (pprId == null) {
        return false;
    }

    long totalDprRecords =
            dprDetailsRepository.countByPpr_PprId(pprId);

    long completedDprRecords =
            dprDetailsRepository.countByPpr_PprIdAndStatus(pprId, 'C');

    return totalDprRecords > 0
            && totalDprRecords == completedDprRecords;
}


}
