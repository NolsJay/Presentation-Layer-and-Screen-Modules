package com.fixfinder.app.repository;

import com.fixfinder.app.models.Review;
import com.fixfinder.app.utils.Constants;
import com.fixfinder.app.utils.ErrorMessages;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ReviewRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final CollectionReference col = db.collection(Constants.COL_REVIEWS);

    public static String docId(String providerId, String userId) {
        return providerId + "_" + userId;
    }

    public void getReviewsForProvider(String providerId, Callback<ArrayList<Review>> callback) {
        col.whereEqualTo("providerId", providerId)
                .whereEqualTo("hidden", false)
                .orderBy("reviewDate", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snap -> callback.onSuccess(new ArrayList<>(snap.toObjects(Review.class))))
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void getUserReviewForProvider(String providerId, String userId, Callback<Review> callback) {
        col.document(docId(providerId, userId)).get()
                .addOnSuccessListener(snap -> callback.onSuccess(snap.toObject(Review.class)))
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    /** Create or update a review and atomically recalculate provider rating aggregates (no race conditions). */
    public void saveReview(Review review, Callback<Void> callback) {
        if (review == null || review.getProviderId() == null || review.getUserId() == null) {
            callback.onError("Invalid review data.");
            return;
        }
        if (review.getRating() < Constants.MIN_RATING || review.getRating() > Constants.MAX_RATING) {
            callback.onError("Rating must be between 1 and 5.");
            return;
        }

        String docId = docId(review.getProviderId(), review.getUserId());
        DocumentReference reviewRef = col.document(docId);
        DocumentReference providerRef = db.collection(Constants.COL_PROVIDERS).document(review.getProviderId());

        db.runTransaction(transaction -> {
            DocumentSnapshot reviewSnap = transaction.get(reviewRef);
            DocumentSnapshot providerSnap = transaction.get(providerRef);
            if (!providerSnap.exists()) throw new RuntimeException("Provider not found.");

            long count = valueOrZero(providerSnap.getLong("reviewCount"));
            long total = valueOrZero(providerSnap.getLong("ratingTotal"));

            if (!reviewSnap.exists()) {
                total += review.getRating();
                count += 1;
                Map<String, Object> data = new HashMap<>();
                data.put("reviewId", docId);
                data.put("userId", review.getUserId());
                data.put("userName", review.getUserName());
                data.put("providerId", review.getProviderId());
                data.put("rating", review.getRating());
                data.put("comment", review.getComment());
                data.put("hidden", false);
                data.put("reported", false);
                data.put("reviewDate", FieldValue.serverTimestamp());
                data.put("updatedAt", FieldValue.serverTimestamp());
                transaction.set(reviewRef, data);
            } else {
                Long oldRatingObj = reviewSnap.getLong("rating");
                int oldRating = oldRatingObj != null ? oldRatingObj.intValue() : review.getRating();
                total += (review.getRating() - oldRating);
                Map<String, Object> updates = new HashMap<>();
                updates.put("rating", review.getRating());
                updates.put("comment", review.getComment());
                updates.put("updatedAt", FieldValue.serverTimestamp());
                transaction.update(reviewRef, updates);
            }

            if (count < 0) count = 0;
            if (total < 0) total = 0;
            double avg = count > 0 ? Math.round(((double) total / count) * 10.0) / 10.0 : 0.0;
            Map<String, Object> providerUpdates = new HashMap<>();
            providerUpdates.put("reviewCount", count);
            providerUpdates.put("ratingTotal", total);
            providerUpdates.put("averageRating", avg);
            providerUpdates.put("updatedAt", FieldValue.serverTimestamp());
            transaction.update(providerRef, providerUpdates);
            return null;
        }).addOnSuccessListener(v -> callback.onSuccess(null))
          .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    /** Backward-compatible wrapper. */
    public void addReview(Review review, Callback<Void> callback) {
        saveReview(review, callback);
    }

    /** Delete a review and atomically recalculate provider rating aggregates. */
    public void deleteReview(String providerId, String userId, Callback<Void> callback) {
        String docId = docId(providerId, userId);
        DocumentReference reviewRef = col.document(docId);
        DocumentReference providerRef = db.collection(Constants.COL_PROVIDERS).document(providerId);

        db.runTransaction(transaction -> {
            DocumentSnapshot reviewSnap = transaction.get(reviewRef);
            DocumentSnapshot providerSnap = transaction.get(providerRef);
            if (!reviewSnap.exists()) throw new RuntimeException("Review not found.");
            if (!providerSnap.exists()) throw new RuntimeException("Provider not found.");

            long count = valueOrZero(providerSnap.getLong("reviewCount"));
            long total = valueOrZero(providerSnap.getLong("ratingTotal"));
            Long oldRatingObj = reviewSnap.getLong("rating");
            int oldRating = oldRatingObj != null ? oldRatingObj.intValue() : 0;

            count = Math.max(count - 1, 0);
            total = Math.max(total - oldRating, 0);
            double avg = count > 0 ? Math.round(((double) total / count) * 10.0) / 10.0 : 0.0;

            transaction.delete(reviewRef);
            Map<String, Object> providerUpdates = new HashMap<>();
            providerUpdates.put("reviewCount", count);
            providerUpdates.put("ratingTotal", total);
            providerUpdates.put("averageRating", avg);
            providerUpdates.put("updatedAt", FieldValue.serverTimestamp());
            transaction.update(providerRef, providerUpdates);
            return null;
        }).addOnSuccessListener(v -> callback.onSuccess(null))
          .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void reportReview(String reviewId, Callback<Void> callback) {
        col.document(reviewId).update("reported", true)
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    private long valueOrZero(Long value) {
        return value != null ? value : 0L;
    }
}
