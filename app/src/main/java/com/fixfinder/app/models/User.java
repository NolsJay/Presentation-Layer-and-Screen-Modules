package com.fixfinder.app.models;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

/**
 * Users entity. Passwords are NEVER stored here; Firebase Authentication holds credentials. role = customer | provider | admin.
 * Firestore note: mapped with toObject()/set(); needs the public no-arg constructor.
 */
public class User {

    private String userId;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String address;
    private String role;
    private String profileImageUrl;
    private String fcmToken;
    private boolean active;
    private Date createdAt;
    private Date updatedAt;

    public User() { }

    @DocumentId
    public String getUserId() { return userId; }

    public void setUserId(String userId) { this.userId = userId; }

    public String getFullName() { return fullName; }

    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }

    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }

    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getAddress() { return address; }

    public void setAddress(String address) { this.address = address; }

    public String getRole() { return role; }

    public void setRole(String role) { this.role = role; }

    public String getProfileImageUrl() { return profileImageUrl; }

    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }

    public String getFcmToken() { return fcmToken; }

    public void setFcmToken(String fcmToken) { this.fcmToken = fcmToken; }

    public boolean isActive() { return active; }

    public void setActive(boolean active) { this.active = active; }

    @ServerTimestamp
    public Date getCreatedAt() { return createdAt; }

    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }

    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    public boolean hasRole(String expectedRole) { return expectedRole != null && expectedRole.equals(role); }
}
