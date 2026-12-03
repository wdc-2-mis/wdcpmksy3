package gov.dolr.wdcpmksy3.DPR.Dto;

import java.math.BigDecimal;

public class WdcpmksyProjectPhysicalPlanDtlDto {
	
    private Integer planDtlId;
    private Integer planId;
    private Integer projId;
    private String project;
    private Integer finYrCd;
    private String finYear;
    private Character status;
    private String level;
    private BigDecimal qtyPlanned;
    private String workCreated;
    private String headCode;
	private String headDesc;
	private Integer activityId;
	private String activityDesc;
	private String unitDesc;
	public Integer getPlanDtlId() {
		return planDtlId;
	}
	public void setPlanDtlId(Integer planDtlId) {
		this.planDtlId = planDtlId;
	}
	public Integer getPlanId() {
		return planId;
	}
	public void setPlanId(Integer planId) {
		this.planId = planId;
	}
	public Integer getProjId() {
		return projId;
	}
	public void setProjId(Integer projId) {
		this.projId = projId;
	}
	public String getProject() {
		return project;
	}
	public void setProject(String project) {
		this.project = project;
	}
	public Integer getFinYrCd() {
		return finYrCd;
	}
	public void setFinYrCd(Integer finYrCd) {
		this.finYrCd = finYrCd;
	}
	public String getFinYear() {
		return finYear;
	}
	public void setFinYear(String finYear) {
		this.finYear = finYear;
	}
	public Character getStatus() {
		return status;
	}
	public void setStatus(Character status) {
		this.status = status;
	}
	public String getLevel() {
		return level;
	}
	public void setLevel(String level) {
		this.level = level;
	}
	public BigDecimal getQtyPlanned() {
		return qtyPlanned;
	}
	public void setQtyPlanned(BigDecimal qtyPlanned) {
		this.qtyPlanned = qtyPlanned;
	}
	public String getWorkCreated() {
		return workCreated;
	}
	public void setWorkCreated(String workCreated) {
		this.workCreated = workCreated;
	}
	public String getHeadCode() {
		return headCode;
	}
	public void setHeadCode(String headCode) {
		this.headCode = headCode;
	}
	public String getHeadDesc() {
		return headDesc;
	}
	public void setHeadDesc(String headDesc) {
		this.headDesc = headDesc;
	}
	public Integer getActivityId() {
		return activityId;
	}
	public void setActivityId(Integer activityId) {
		this.activityId = activityId;
	}
	public String getActivityDesc() {
		return activityDesc;
	}
	public void setActivityDesc(String activityDesc) {
		this.activityDesc = activityDesc;
	}
	public String getUnitDesc() {
		return unitDesc;
	}
	public void setUnitDesc(String unitDesc) {
		this.unitDesc = unitDesc;
	}
	
	

}
