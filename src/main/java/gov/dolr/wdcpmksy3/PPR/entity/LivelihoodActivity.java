package gov.dolr.wdcpmksy3.PPR.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import gov.dolr.wdcpmksy3.DPR.entity.MUnit;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "m_livelihood_activities")
public class LivelihoodActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "livelihood_activity_id")
    private Integer livelihoodActivityId;

    @Column(name = "livelihood_activity_name", length = 50)
    private String livelihoodActivityName;
    
    @Column(name = "asset", length = 1)
    private Character asset;

    @Column(name = "request_ip", length = 20)
    private String requestIp;

    @Column(name = "created_by", length = 20)
    private String createdBy;

    @Column(name = "created_date")
    private LocalDateTime createdDate;

    @Column(name = "updated_by", length = 20)
    private String updatedBy;

    @Column(name = "updated_date")
    private LocalDate updatedDate;
    
    @ManyToOne
    @JoinColumn(name = "unit_code", referencedColumnName = "unit_code")
    private MUnit unit;

    // Getters and Setters

    public Integer getLivelihoodActivityId() {
        return livelihoodActivityId;
    }

    public void setLivelihoodActivityId(Integer livelihoodActivityId) {
        this.livelihoodActivityId = livelihoodActivityId;
    }

    public String getLivelihoodActivityName() {
        return livelihoodActivityName;
    }

    public void setLivelihoodActivityName(String livelihoodActivityName) {
        this.livelihoodActivityName = livelihoodActivityName;
    }

    public Character getAsset() {
		return asset;
	}

	public void setAsset(Character asset) {
		this.asset = asset;
	}

	public String getRequestIp() {
        return requestIp;
    }

    public void setRequestIp(String requestIp) {
        this.requestIp = requestIp;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public LocalDate getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(LocalDate updatedDate) {
        this.updatedDate = updatedDate;
    }

	public MUnit getUnit() {
		return unit;
	}

	public void setUnit(MUnit unit) {
		this.unit = unit;
	}

	
    
    
}