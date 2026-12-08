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
    private String reporterUserId;
    private String reportedItemType; // provider | review
    private String reportedItemId;
    private String reason;
    private String details;
    private String status; // pending | resolved | dismissed
    private Date createdAt;
    private Date updatedAt;
    private String resolvedBy;
    private Date resolvedAt;
    private String adminNotes;

    public Report() { }

    @DocumentId
    public String getReportId() { return reportId; }

    public void setReportId(String reportId) { this.reportId = reportId; }

    public String getReporterUserId() { return reporterUserId; }

    public void setReporterUserId(String reporterUserId) { this.reporterUserId = reporterUserId; }

    /** Backward-compatible alias for older code paths. */
    public String getReporterId() { return reporterUserId; }

    public void setReporterId(String reporterId) { this.reporterUserId = reporterId; }

    public String getReportedItemType() { return reportedItemType; }

    public void setReportedItemType(String reportedItemType) { this.reportedItemType = reportedItemType; }

    /** Backward-compatible alias. */
    public String getTargetType() { return reportedItemType; }

    public void setTargetType(String targetType) { this.reportedItemType = targetType; }

    public String getReportedItemId() { return reportedItemId; }

    public void setReportedItemId(String reportedItemId) { this.reportedItemId = reportedItemId; }

    /** Backward-compatible alias. */
    public String getTargetId() { return reportedItemId; }

    public void setTargetId(String targetId) { this.reportedItemId = targetId; }

    public String getReason() { return reason; }

    public void setReason(String reason) { this.reason = reason; }

    public String getDetails() { return details; }

    public void setDetails(String details) { this.details = details; }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    @ServerTimestamp
    public Date getCreatedAt() { return createdAt; }

    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }

    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    public String getResolvedBy() { return resolvedBy; }

    public void setResolvedBy(String resolvedBy) { this.resolvedBy = resolvedBy; }

    public Date getResolvedAt() { return resolvedAt; }

    public void setResolvedAt(Date resolvedAt) { this.resolvedAt = resolvedAt; }

    public String getAdminNotes() { return adminNotes; }

    public void setAdminNotes(String adminNotes) { this.adminNotes = adminNotes; }
}
