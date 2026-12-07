
package gov.dolr.wdcpmksy3.dto;

/** One row of Report M1. Used for both the state-wise and the district-wise level. */
public class ReportM1Row {

    private Integer stateCode;
    private String stateName;
    private Integer districtCode;
    private String districtName;
    private long totalDistricts;
    private long districtsCovered;
    private long projectsSanctioned;
    private long piaAssigned;
    private long projectsWithLocation;
    private long villagesCovered;
    private long watershedCommittees;
    private long villagesMapped;
    private long aapSubmitted;

    public Integer getStateCode() { return stateCode; }
    public void setStateCode(Integer stateCode) { this.stateCode = stateCode; }

    public String getStateName() { return stateName; }
    public void setStateName(String stateName) { this.stateName = stateName; }

    public Integer getDistrictCode() { return districtCode; }
    public void setDistrictCode(Integer districtCode) { this.districtCode = districtCode; }

    public String getDistrictName() { return districtName; }
    public void setDistrictName(String districtName) { this.districtName = districtName; }

    public long getTotalDistricts() { return totalDistricts; }
    public void setTotalDistricts(long totalDistricts) { this.totalDistricts = totalDistricts; }

    public long getDistrictsCovered() { return districtsCovered; }
    public void setDistrictsCovered(long districtsCovered) { this.districtsCovered = districtsCovered; }

    public long getProjectsSanctioned() { return projectsSanctioned; }
    public void setProjectsSanctioned(long projectsSanctioned) { this.projectsSanctioned = projectsSanctioned; }

    public long getPiaAssigned() { return piaAssigned; }
    public void setPiaAssigned(long piaAssigned) { this.piaAssigned = piaAssigned; }

    public long getProjectsWithLocation() { return projectsWithLocation; }
    public void setProjectsWithLocation(long projectsWithLocation) { this.projectsWithLocation = projectsWithLocation; }

    public long getVillagesCovered() { return villagesCovered; }
    public void setVillagesCovered(long villagesCovered) { this.villagesCovered = villagesCovered; }

    public long getWatershedCommittees() { return watershedCommittees; }
    public void setWatershedCommittees(long watershedCommittees) { this.watershedCommittees = watershedCommittees; }

    public long getVillagesMapped() { return villagesMapped; }
    public void setVillagesMapped(long villagesMapped) { this.villagesMapped = villagesMapped; }

    public long getAapSubmitted() { return aapSubmitted; }
    public void setAapSubmitted(long aapSubmitted) { this.aapSubmitted = aapSubmitted; }
}