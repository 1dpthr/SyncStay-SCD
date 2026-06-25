package com.mycompany.pbl;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "building_transfer_requests")
public class BuildingTransferRequest {
    public enum Status { PENDING, APPROVED, DECLINED }

    @Id
    @Column(name = "request_id", length = 128)
    private String requestId;
    private String buildingId;
    private String buildingName;
    private String requestedByAdminId;
    private String requestedByAdminName;
    private String reason;
    private String requestedHostelType;
    private String requestedAt;
    @Enumerated(EnumType.STRING)
    private Status status;

    protected BuildingTransferRequest() {
        this.status = Status.PENDING;
    }

    public BuildingTransferRequest(String buildingId, String buildingName, String requestedByAdminId, String requestedByAdminName, String reason) {
        this(buildingId, buildingName, requestedByAdminId, requestedByAdminName, reason, null);
    }

    public BuildingTransferRequest(String buildingId, String buildingName, String requestedByAdminId,
                                   String requestedByAdminName, String reason, String requestedHostelType) {
        this.requestId = buildingId + "_" + requestedByAdminId + "_" + System.currentTimeMillis();
        this.buildingId = buildingId;
        this.buildingName = buildingName;
        this.requestedByAdminId = requestedByAdminId;
        this.requestedByAdminName = requestedByAdminName;
        this.reason = reason;
        this.requestedHostelType = requestedHostelType;
        this.requestedAt = java.time.LocalDateTime.now().toString();
        this.status = Status.PENDING;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getBuildingId() {
        return buildingId;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public String getRequestedByAdminId() {
        return requestedByAdminId;
    }

    public String getRequestedByAdminName() {
        return requestedByAdminName;
    }

    public String getReason() {
        return reason;
    }

    public String getRequestedHostelType() {
        if (requestedHostelType != null && !requestedHostelType.isBlank()) {
            return requestedHostelType;
        }
        if (reason != null) {
            if (reason.toLowerCase().contains("girls")) {
                return "Girls";
            }
            if (reason.toLowerCase().contains("boys")) {
                return "Boys";
            }
        }
        return null;
    }

    public void setRequestedHostelType(String requestedHostelType) {
        this.requestedHostelType = requestedHostelType;
    }

    public String getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(String requestedAt) {
        this.requestedAt = requestedAt;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public void setBuildingName(String buildingName) {
        this.buildingName = buildingName;
    }

    public void setRequestedByAdminName(String requestedByAdminName) {
        this.requestedByAdminName = requestedByAdminName;
    }
}
