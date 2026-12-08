package com.fixfinder.app.repository;

import com.fixfinder.app.models.User;
import com.fixfinder.app.utils.Constants;
import com.fixfinder.app.utils.ErrorMessages;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class UserRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final CollectionReference col = db.collection(Constants.COL_USERS);

    public void getUserById(String userId, Callback<User> callback) {
        col.document(userId).get()
                .addOnSuccessListener(snap -> {
                    User user = snap.toObject(User.class);
                    if (user != null) {
                        callback.onSuccess(user);
                    } else {
                        callback.onError("User not found.");
                    }
                })
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void updateProfile(String userId, String fullName, String phone, String address, Callback<Void> callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", fullName);
        updates.put("phoneNumber", phone);
        updates.put("address", address);
        updates.put("updatedAt", FieldValue.serverTimestamp());

        col.document(userId).update(updates)
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void updateFcmToken(String userId, String fcmToken, Callback<Void> callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("fcmToken", fcmToken);
        updates.put("updatedAt", FieldValue.serverTimestamp());
        col.document(userId).update(updates)
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }
}
