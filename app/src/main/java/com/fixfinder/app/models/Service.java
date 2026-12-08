package com.fixfinder.app.models;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

/**
 * Services entity (N:1 provider, N:1 category).
 * Firestore note: mapped with toObject()/set(); needs the public no-arg constructor.
 */
public class Service {

    private String serviceId;
    private String providerId;
    private String categoryId;
    private String serviceName;
    private String description;
    private boolean active;
    private Date createdAt;
    private Date updatedAt;

    public Service() { }

    @DocumentId
    public String getServiceId() { return serviceId; }

    public void setServiceId(String serviceId) { this.serviceId = serviceId; }

    public String getProviderId() { return providerId; }

    public void setProviderId(String providerId) { this.providerId = providerId; }

    public String getCategoryId() { return categoryId; }

    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public String getServiceName() { return serviceName; }

    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public String getDescription() { return description; }

    public void setDescription(String description) { this.description = description; }

    public boolean isActive() { return active; }

    public void setActive(boolean active) { this.active = active; }

    @ServerTimestamp
    public Date getCreatedAt() { return createdAt; }

    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }

    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}
