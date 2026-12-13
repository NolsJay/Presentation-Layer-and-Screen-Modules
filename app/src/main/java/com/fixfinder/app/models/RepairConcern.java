package com.fixfinder.app.models;

import com.fixfinder.app.utils.Constants;
import java.util.Date;

/**
 * Repair Concerns entity. Natural FIFO order is by dateSubmitted (oldest first), used by the Queue in the concern workflow.
 * Firestore note: mapped with toObject()/set(); needs the public no-arg constructor.
 */
public class RepairConcern implements Comparable<RepairConcern> {

    private String concernId;
    private String concernCode;
    private String userId;
    private String customerName;
    private String customerPhone;
    private String customerEmail;
    private String customerAddress;
    private String categoryId;
    private String categoryName;
    private String providerId;
    private String providerName;
    private String concernTitle;
    private String description;
    private String imageUrl;
    private String preferredLocation;
    private String contactInfo;
    private String status;
    private Date dateSubmitted;
    private Date updatedAt;

    public RepairConcern() { }
    public String getConcernId() { return concernId; }

    public void setConcernId(String concernId) { this.concernId = concernId; }

    public String getConcernCode() { return concernCode; }

    public void setConcernCode(String concernCode) { this.concernCode = concernCode; }

    public String getUserId() { return userId; }

    public void setUserId(String userId) { this.userId = userId; }

    public String getCustomerName() { return customerName; }

    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }

    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getCustomerEmail() { return customerEmail; }

    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getCustomerAddress() { return customerAddress; }

    public void setCustomerAddress(String customerAddress) { this.customerAddress = customerAddress; }

    public String getCategoryId() { return categoryId; }

    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }

    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getProviderId() { return providerId; }

    public void setProviderId(String providerId) { this.providerId = providerId; }

    public String getProviderName() { return providerName; }

    public void setProviderName(String providerName) { this.providerName = providerName; }

    public String getConcernTitle() { return concernTitle; }

    public void setConcernTitle(String concernTitle) { this.concernTitle = concernTitle; }

    public String getDescription() { return description; }

    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }

    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getPreferredLocation() { return preferredLocation; }

    public void setPreferredLocation(String preferredLocation) { this.preferredLocation = preferredLocation; }

    public String getContactInfo() { return contactInfo; }

    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }
    public Date getDateSubmitted() { return dateSubmitted; }

    public void setDateSubmitted(Date dateSubmitted) { this.dateSubmitted = dateSubmitted; }

    public Date getUpdatedAt() { return updatedAt; }

    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
    public boolean isFinished() {
        return Constants.STATUS_COMPLETED.equals(status) || Constants.STATUS_CANCELLED.equals(status);
    }

    /** FIFO ordering: the earliest submitted concern comes first. Concerns still awaiting a server timestamp sort last. */
    @Override
    public int compareTo(RepairConcern other) {
        if (dateSubmitted == null && other.dateSubmitted == null) return 0;
        if (dateSubmitted == null) return 1;
        if (other.dateSubmitted == null) return -1;
        return dateSubmitted.compareTo(other.dateSubmitted);
    }
}
