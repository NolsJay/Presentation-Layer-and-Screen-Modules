package com.fixfinder.app.repository;

import com.fixfinder.app.models.Favorite;
import com.fixfinder.app.models.ServiceProvider;
import com.fixfinder.app.utils.Constants;
import com.fixfinder.app.utils.ErrorMessages;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class FavoriteRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final CollectionReference col = db.collection(Constants.COL_FAVORITES);

    private String docId(String userId, String providerId) {
        return userId + "_" + providerId;
    }

    public void addFavorite(String userId, String providerId, Callback<Void> callback) {
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProviderId(providerId);

        col.document(docId(userId, providerId)).set(favorite)
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void removeFavorite(String userId, String providerId, Callback<Void> callback) {
        col.document(docId(userId, providerId)).delete()
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void isFavorite(String userId, String providerId, Callback<Boolean> callback) {
        col.document(docId(userId, providerId)).get()
                .addOnSuccessListener(snap -> callback.onSuccess(snap.exists()))
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void getUserFavoriteProviders(String userId, Callback<ArrayList<ServiceProvider>> callback) {
        col.whereEqualTo("userId", userId).get()
                .addOnSuccessListener(snap -> {
                    List<Favorite> favorites = snap.toObjects(Favorite.class);
                    if (favorites.isEmpty()) {
                        callback.onSuccess(new ArrayList<>());
                        return;
                    }
                    List<String> providerIds = new ArrayList<>();
                    for (Favorite f : favorites) {
                        providerIds.add(f.getProviderId());
                    }
                    db.collection(Constants.COL_PROVIDERS)
                            .whereIn("providerId", providerIds)
                            .get()
                            .addOnSuccessListener(pSnap -> {
                                ArrayList<ServiceProvider> providers = new ArrayList<>(pSnap.toObjects(ServiceProvider.class));
                                callback.onSuccess(providers);
                            })
                            .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
                })
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }
}
