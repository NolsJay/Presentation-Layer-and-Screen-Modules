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
        favorite.setFavoriteId(docId(userId, providerId));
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
                        if (f.getProviderId() != null) providerIds.add(f.getProviderId());
                    }
                    if (providerIds.isEmpty()) {
                        callback.onSuccess(new ArrayList<>());
                        return;
                    }
                    // Firestore whereIn supports up to 10 values per query.
                    fetchProvidersByIds(providerIds, callback);
                })
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    private void fetchProvidersByIds(List<String> providerIds, Callback<ArrayList<ServiceProvider>> callback) {
        ArrayList<ServiceProvider> all = new ArrayList<>();
        fetchProvidersChunk(providerIds, 0, all, callback);
    }

    private void fetchProvidersChunk(List<String> ids, int start, ArrayList<ServiceProvider> acc, Callback<ArrayList<ServiceProvider>> callback) {
        if (start >= ids.size()) {
            callback.onSuccess(acc);
            return;
        }
        int end = Math.min(start + 10, ids.size());
        List<String> chunk = ids.subList(start, end);
        db.collection(Constants.COL_PROVIDERS)
                .whereIn("providerId", chunk)
                .get()
                .addOnSuccessListener(pSnap -> {
                    acc.addAll(pSnap.toObjects(ServiceProvider.class));
                    fetchProvidersChunk(ids, end, acc, callback);
                })
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }
}
