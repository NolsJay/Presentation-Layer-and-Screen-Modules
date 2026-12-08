package com.fixfinder.app.repository;

import com.fixfinder.app.models.RepairConcern;
import com.fixfinder.app.utils.Constants;
import com.fixfinder.app.utils.ErrorMessages;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class ConcernRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final CollectionReference col = db.collection(Constants.COL_CONCERNS);

    public void submitConcern(RepairConcern concern, Callback<String> callback) {
        DocumentReference docRef = col.document();
        String concernId = docRef.getId();
        String code = "RC-" + (1000 + new Random().nextInt(9000));

        concern.setConcernId(concernId);
        concern.setConcernCode(code);
        if (concern.getStatus() == null) {
            concern.setStatus(Constants.STATUS_PENDING);
        }

        docRef.set(concern)
                .addOnSuccessListener(v -> callback.onSuccess(code))
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void getUserConcerns(String userId, Callback<ArrayList<RepairConcern>> callback) {
        col.whereEqualTo("userId", userId)
                .orderBy("dateSubmitted", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snap -> {
                    ArrayList<RepairConcern> list = new ArrayList<>(snap.toObjects(RepairConcern.class));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void getProviderConcerns(String providerId, Callback<ArrayList<RepairConcern>> callback) {
        col.whereEqualTo("providerId", providerId)
                .orderBy("dateSubmitted", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snap -> {
                    ArrayList<RepairConcern> list = new ArrayList<>(snap.toObjects(RepairConcern.class));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void updateConcernStatus(String concernId, String status, Callback<Void> callback) {
        updateConcernStatus(concernId, status, null, null, callback);
    }

    public void updateConcernStatus(String concernId, String status, String providerId, String providerName, Callback<Void> callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", status);
        updates.put("updatedAt", FieldValue.serverTimestamp());
        if (providerId != null) updates.put("providerId", providerId);
        if (providerName != null) updates.put("providerName", providerName);

        col.document(concernId).update(updates)
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }
}
