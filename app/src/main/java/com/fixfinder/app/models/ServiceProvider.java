package com.fixfinder.app.models;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Service Providers entity (1:1 with a provider User; document id == the owner's user id). status = available | unavailable | temporarily_closed.
 * Firestore note: mapped with toObject()/set(); needs the public no-arg constructor.
 */
public class ServiceProvider {

    private String providerId;
    private String userId;
    private String providerName;
    private String description;
    private String location;
    private double latitude;
    private double longitude;
    private String contactNumber;
    private String operatingHours;
    private int openMinutes;
    private int closeMinutes;
    private List<Integer> openDays = new ArrayList<>();
    private String status;
    private String verificationStatus;
    private boolean verified;
    private boolean active;
    private String profileImageUrl;
    private List<String> categoryIds = new ArrayList<>();
    private List<String> serviceNames = new ArrayList<>();
    private double averageRating;
    private int reviewCount;
    private int ratingTotal;
    private Date createdAt;
    private Date updatedAt;

    public ServiceProvider() { }

    @DocumentId
    public String getProviderId() { return providerId; }

    public void setProviderId(String providerId) { this.providerId = providerId; }

    public String getUserId() { return userId; }

    public void setUserId(String userId) { this.userId = userId; }

    public String getProviderName() { return providerName; }

    public void setProviderName(String providerName) { this.providerName = providerName; }

    public String getDescription() { return description; }

    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }

    public void setLocation(String location) { this.location = location; }

    public double getLatitude() { return latitude; }

    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }

    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getContactNumber() { return contactNumber; }

    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getOperatingHours() { return operatingHours; }

    public void setOperatingHours(String operatingHours) { this.operatingHours = operatingHours; }

    public int getOpenMinutes() { return openMinutes; }

    public void setOpenMinutes(int openMinutes) { this.openMinutes = openMinutes; }

    public int getCloseMinutes() { return closeMinutes; }

    public void setCloseMinutes(int closeMinutes) { this.closeMinutes = closeMinutes; }

    public List<Integer> getOpenDays() { return openDays; }

    public void setOpenDays(List<Integer> openDays) { this.openDays = openDays; }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    public String getVerificationStatus() { return verificationStatus; }

    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }

    public boolean isVerified() { return verified; }

    public void setVerified(boolean verified) { this.verified = verified; }

    public boolean isActive() { return active; }

    public void setActive(boolean active) { this.active = active; }

    public String getProfileImageUrl() { return profileImageUrl; }

    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }

    public List<String> getCategoryIds() { return categoryIds; }

    public void setCategoryIds(List<String> categoryIds) { this.categoryIds = categoryIds; }

    public List<String> getServiceNames() { return serviceNames; }

    public void setServiceNames(List<String> serviceNames) { this.serviceNames = serviceNames; }

    public double getAverageRating() { return averageRating; }

    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    public int getReviewCount() { return reviewCount; }

    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    public int getRatingTotal() { return ratingTotal; }

    public void setRatingTotal(int ratingTotal) { this.ratingTotal = ratingTotal; }

    @ServerTimestamp
    public Date getCreatedAt() { return createdAt; }

    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }

    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}
