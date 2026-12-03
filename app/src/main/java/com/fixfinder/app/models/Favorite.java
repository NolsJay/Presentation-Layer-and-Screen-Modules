package com.fixfinder.app.models;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

/**
 * Favorites entity. Document id is userId_providerId so duplicates are impossible at database level.
 * Firestore note: mapped with toObject()/set(); needs the public no-arg constructor.
 */
public class Favorite {

    private String favoriteId;
    private String userId;
    private String providerId;
    private Date dateAdded;

    public Favorite() { }

    @DocumentId
    public String getFavoriteId() { return favoriteId; }

    public void setFavoriteId(String favoriteId) { this.favoriteId = favoriteId; }

    public String getUserId() { return userId; }

    public void setUserId(String userId) { this.userId = userId; }

    public String getProviderId() { return providerId; }

    public void setProviderId(String providerId) { this.providerId = providerId; }

    @ServerTimestamp
    public Date getDateAdded() { return dateAdded; }

    public void setDateAdded(Date dateAdded) { this.dateAdded = dateAdded; }
}
