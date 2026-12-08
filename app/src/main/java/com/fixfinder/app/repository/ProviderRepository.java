package com.fixfinder.app.repository;

import com.fixfinder.app.models.ServiceProvider;
import com.fixfinder.app.utils.Constants;
import com.fixfinder.app.utils.ErrorMessages;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ProviderRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final CollectionReference col = db.collection(Constants.COL_PROVIDERS);

    public void getProviderById(String providerId, Callback<ServiceProvider> callback) {
        col.document(providerId).get()
                .addOnSuccessListener(snap -> {
                    ServiceProvider provider = snap.toObject(ServiceProvider.class);
                    if (provider != null) {
                        callback.onSuccess(provider);
                    } else {
                        callback.onError("Provider not found.");
                    }
                })
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void getAllProviders(Callback<ArrayList<ServiceProvider>> callback) {
        col.whereEqualTo("active", true).get()
                .addOnSuccessListener(snap -> {
                    ArrayList<ServiceProvider> list = new ArrayList<>(snap.toObjects(ServiceProvider.class));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void getProvidersByCategory(String categoryId, Callback<ArrayList<ServiceProvider>> callback) {
        col.whereArrayContains("categoryIds", categoryId)
                .whereEqualTo("active", true)
                .get()
                .addOnSuccessListener(snap -> {
                    ArrayList<ServiceProvider> list = new ArrayList<>(snap.toObjects(ServiceProvider.class));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void getTopRatedProviders(int limit, Callback<ArrayList<ServiceProvider>> callback) {
        col.whereEqualTo("active", true)
                .orderBy("averageRating", Query.Direction.DESCENDING)
                .limit(limit)
                .get()
                .addOnSuccessListener(snap -> {
                    ArrayList<ServiceProvider> list = new ArrayList<>(snap.toObjects(ServiceProvider.class));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void updateStatus(String providerId, String status, Callback<Void> callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", status);
        updates.put("updatedAt", FieldValue.serverTimestamp());
        col.document(providerId).update(updates)
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void verifyProvider(String providerId, String verificationStatus, boolean verified, Callback<Void> callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("verificationStatus", verificationStatus);
        updates.put("verified", verified);
        updates.put("updatedAt", FieldValue.serverTimestamp());

        col.document(providerId).update(updates)
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }
}
