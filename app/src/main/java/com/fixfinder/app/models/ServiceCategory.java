package com.fixfinder.app.models;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

/**
 * Service Categories entity.
 * Firestore note: mapped with toObject()/set(); needs the public no-arg constructor.
 */
public class ServiceCategory {

    private String categoryId;
    private String categoryName;
    private String description;
    private String iconKey;
    private int sortOrder;
    private boolean active;
    private Date createdAt;
    private Date updatedAt;

    public ServiceCategory() { }

    @DocumentId
    public String getCategoryId() { return categoryId; }

    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }

    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getDescription() { return description; }

    public void setDescription(String description) { this.description = description; }

    public String getIconKey() { return iconKey; }

    public void setIconKey(String iconKey) { this.iconKey = iconKey; }

    public int getSortOrder() { return sortOrder; }

    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }

    public boolean isActive() { return active; }

    public void setActive(boolean active) { this.active = active; }

    @ServerTimestamp
    public Date getCreatedAt() { return createdAt; }

    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }

    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}
