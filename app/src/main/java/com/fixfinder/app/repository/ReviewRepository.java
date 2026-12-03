package com.fixfinder.app.repository;

import com.fixfinder.app.models.Review;
import com.fixfinder.app.utils.Constants;
import com.fixfinder.app.utils.ErrorMessages;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;

public class ReviewRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final CollectionReference col = db.collection(Constants.COL_REVIEWS);

    private String docId(String providerId, String userId) {
        return providerId + "_" + userId;
    }

    public void getReviewsForProvider(String providerId, Callback<ArrayList<Review>> callback) {
        col.whereEqualTo("providerId", providerId)
                .whereEqualTo("hidden", false)
                .orderBy("reviewDate", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snap -> {
                    ArrayList<Review> list = new ArrayList<>(snap.toObjects(Review.class));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void addReview(Review review, Callback<Void> callback) {
        String docId = docId(review.getProviderId(), review.getUserId());
        DocumentReference reviewRef = col.document(docId);
        DocumentReference providerRef = db.collection(Constants.COL_PROVIDERS).document(review.getProviderId());

        db.runTransaction(transaction -> {
            transaction.set(reviewRef, review);

            // Read provider document to update averageRating and reviewCount atomically
            DocumentSnapshot pSnap = transaction.get(providerRef);
            if (pSnap.exists()) {
                Long countObj = pSnap.getLong("reviewCount");
                Long totalObj = pSnap.getLong("ratingTotal");

                long currentCount = countObj != null ? countObj : 0;
                long currentTotal = totalObj != null ? totalObj : 0;

                long newCount = currentCount + 1;
                long newTotal = currentTotal + review.getRating();
                double newAvg = (double) newTotal / newCount;

                transaction.update(providerRef, "reviewCount", newCount);
                transaction.update(providerRef, "ratingTotal", newTotal);
                transaction.update(providerRef, "averageRating", newAvg);
            }
            return null;
        }).addOnSuccessListener(v -> callback.onSuccess(null))
          .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }
}
