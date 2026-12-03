package com.fixfinder.app.repository;

import com.fixfinder.app.models.AppNotification;
import com.fixfinder.app.utils.Constants;
import com.fixfinder.app.utils.ErrorMessages;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;

public class NotificationRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final CollectionReference col = db.collection(Constants.COL_NOTIFICATIONS);

    public void getUserNotifications(String userId, Callback<ArrayList<AppNotification>> callback) {
        col.whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snap -> {
                    ArrayList<AppNotification> list = new ArrayList<>(snap.toObjects(AppNotification.class));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void sendNotification(AppNotification notification, Callback<Void> callback) {
        DocumentReference docRef = col.document();
        notification.setNotificationId(docRef.getId());

        docRef.set(notification)
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void markAsRead(String notificationId, Callback<Void> callback) {
        col.document(notificationId).update("read", true)
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void clearAllNotifications(String userId, Callback<Void> callback) {
        col.whereEqualTo("userId", userId).get()
                .addOnSuccessListener(snap -> {
                    WriteBatch batch = db.batch();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        batch.delete(doc.getReference());
                    }
                    batch.commit()
                            .addOnSuccessListener(v -> callback.onSuccess(null))
                            .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
                })
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }
}
