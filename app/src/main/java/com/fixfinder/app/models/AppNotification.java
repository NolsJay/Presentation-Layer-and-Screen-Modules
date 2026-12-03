package com.fixfinder.app.models;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

/**
 * In-app notification stored in Firestore (named AppNotification to avoid clashing with android.app.Notification).
 * Firestore note: mapped with toObject()/set(); needs the public no-arg constructor.
 */
public class AppNotification {

    private String notificationId;
    private String userId;
    private String type;
    private String title;
    private String message;
    private String referenceId;
    private boolean read;
    private Date createdAt;

    public AppNotification() { }

    @DocumentId
    public String getNotificationId() { return notificationId; }

    public void setNotificationId(String notificationId) { this.notificationId = notificationId; }

    public String getUserId() { return userId; }

    public void setUserId(String userId) { this.userId = userId; }

    public String getType() { return type; }

    public void setType(String type) { this.type = type; }

    public String getTitle() { return title; }

    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }

    public void setMessage(String message) { this.message = message; }

    public String getReferenceId() { return referenceId; }

    public void setReferenceId(String referenceId) { this.referenceId = referenceId; }

    public boolean isRead() { return read; }

    public void setRead(boolean read) { this.read = read; }

    @ServerTimestamp
    public Date getCreatedAt() { return createdAt; }

    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
