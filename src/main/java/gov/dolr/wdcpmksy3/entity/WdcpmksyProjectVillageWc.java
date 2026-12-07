package gov.dolr.wdcpmksy3.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(
    name = "wdcpmksy_project_village_wc",
    schema = "public",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_wdcpmksy_project_village_wc_location",
            columnNames = {"location_id"}
        )
    }
)
public class WdcpmksyProjectVillageWc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "proj_wc_id")
    private Long projWcId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private WdcpmksyProjectLocation location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wc_id", nullable = false)
    private WdcpmksyProjectWc watershedCommittee;

    @Column(name = "status", length = 1)
    private String status;

    @Column(name = "created_by", length = 20)
    private String createdBy;

    @Column(name = "created_dt")
    private LocalDateTime createdDt;

    @Column(name = "last_updated_by", length = 25)
    private String lastUpdatedBy;

    @Column(name = "last_updated_date")
    private LocalDate lastUpdatedDate;

    @Column(name = "request_ip", length = 20)
    private String requestIp;

    // Getters and Setters

    public Long getProjWcId() {
        return projWcId;
    }

    public void setProjWcId(Long projWcId) {
        this.projWcId = projWcId;
    }

    public WdcpmksyProjectLocation getLocation() {
        return location;
    }

    public void setLocation(WdcpmksyProjectLocation location) {
        this.location = location;
    }

    public WdcpmksyProjectWc getWatershedCommittee() {
        return watershedCommittee;
    }

    public void setWatershedCommittee(WdcpmksyProjectWc watershedCommittee) {
        this.watershedCommittee = watershedCommittee;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedDt() {
        return createdDt;
    }

    public void setCreatedDt(LocalDateTime createdDt) {
        this.createdDt = createdDt;
    }

    public String getLastUpdatedBy() {
        return lastUpdatedBy;
    }

    public void setLastUpdatedBy(String lastUpdatedBy) {
        this.lastUpdatedBy = lastUpdatedBy;
    }

    public LocalDate getLastUpdatedDate() {
        return lastUpdatedDate;
    }

    public void setLastUpdatedDate(LocalDate lastUpdatedDate) {
        this.lastUpdatedDate = lastUpdatedDate;
    }

    public String getRequestIp() {
        return requestIp;
    }

    public void setRequestIp(String requestIp) {
        this.requestIp = requestIp;
    }
}
