package com.fixfinder.app.models;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

/**
 * Report filed by a user against a provider or a review; handled by administrators.
 * Firestore note: mapped with toObject()/set(); needs the public no-arg constructor.
 */
public class Report {

    private String reportId;
    private String reporterId;
    private String targetType;
    private String targetId;
    private String reason;
    private String details;
    private String status;
    private Date createdAt;

    public Report() { }

    @DocumentId
    public String getReportId() { return reportId; }

    public void setReportId(String reportId) { this.reportId = reportId; }

    public String getReporterId() { return reporterId; }

    public void setReporterId(String reporterId) { this.reporterId = reporterId; }

    public String getTargetType() { return targetType; }

    public void setTargetType(String targetType) { this.targetType = targetType; }

    public String getTargetId() { return targetId; }

    public void setTargetId(String targetId) { this.targetId = targetId; }

    public String getReason() { return reason; }

    public void setReason(String reason) { this.reason = reason; }

    public String getDetails() { return details; }

    public void setDetails(String details) { this.details = details; }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    @ServerTimestamp
    public Date getCreatedAt() { return createdAt; }

    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
