package com.fixfinder.app.models;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

/**
 * Reviews entity. Document id is providerId_userId so one user can review one provider only once (enforced by Firestore rules).
 * Firestore note: mapped with toObject()/set(); needs the public no-arg constructor.
 */
public class Review {

    private String reviewId;
    private String userId;
    private String userName;
    private String providerId;
    private int rating;
    private String comment;
    private boolean hidden;
    private boolean reported;
    private Date reviewDate;
    private Date updatedAt;

    public Review() { }

    @DocumentId
    public String getReviewId() { return reviewId; }

    public void setReviewId(String reviewId) { this.reviewId = reviewId; }

    public String getUserId() { return userId; }

    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }

    public void setUserName(String userName) { this.userName = userName; }

    public String getProviderId() { return providerId; }

    public void setProviderId(String providerId) { this.providerId = providerId; }

    public int getRating() { return rating; }

    public void setRating(int rating) { this.rating = rating; }

    public String getComment() { return comment; }

    public void setComment(String comment) { this.comment = comment; }

    public boolean isHidden() { return hidden; }

    public void setHidden(boolean hidden) { this.hidden = hidden; }

    public boolean isReported() { return reported; }

    public void setReported(boolean reported) { this.reported = reported; }

    @ServerTimestamp
    public Date getReviewDate() { return reviewDate; }

    public void setReviewDate(Date reviewDate) { this.reviewDate = reviewDate; }

    public Date getUpdatedAt() { return updatedAt; }

    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}
