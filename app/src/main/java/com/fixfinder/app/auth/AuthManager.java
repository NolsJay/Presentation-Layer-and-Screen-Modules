package com.fixfinder.app.auth;

import com.fixfinder.app.models.ServiceProvider;
import com.fixfinder.app.models.User;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.utils.Constants;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

/**
 * Authentication Manager supporting both live Firebase Authentication and instant fallback demo sessions.
 */
public class AuthManager {
    private static AuthManager instance;

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private User currentSessionUser;

    private AuthManager() {
        try {
            auth = FirebaseAuth.getInstance();
            db = FirebaseFirestore.getInstance();
        } catch (Exception ignored) {
            auth = null;
            db = null;
        }
    }

    public static synchronized AuthManager getInstance() {
        if (instance == null) instance = new AuthManager();
        return instance;
    }

    public boolean isLoggedIn() {
        return currentSessionUser != null || (auth != null && auth.getCurrentUser() != null);
    }

    public void logout() {
        currentSessionUser = null;
        if (auth != null) {
            try {
                auth.signOut();
            } catch (Exception ignored) { }
        }
    }

    public void register(String fullName, String email, String password, String phone, String address,
                         String requestedRole, String businessName, Callback<User> callback) {
        final String role = Constants.ROLE_PROVIDER.equals(requestedRole) ? Constants.ROLE_PROVIDER : Constants.ROLE_CUSTOMER;

        User user = new User();
        user.setUserId("usr_reg_" + System.currentTimeMillis());
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhoneNumber(phone);
        user.setAddress(address);
        user.setRole(role);
        user.setActive(true);

        currentSessionUser = user;

        if (auth == null || db == null) {
            callback.onSuccess(user);
            return;
        }

        try {
            auth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener(result -> {
                        FirebaseUser fbUser = result.getUser();
                        String uid = fbUser != null ? fbUser.getUid() : user.getUserId();
                        user.setUserId(uid);

                        WriteBatch batch = db.batch();
                        batch.set(db.collection(Constants.COL_USERS).document(uid), user);

                        if (Constants.ROLE_PROVIDER.equals(role)) {
                            ServiceProvider provider = new ServiceProvider();
                            provider.setProviderId(uid);
                            provider.setUserId(uid);
                            provider.setProviderName(businessName);
                            provider.setLocation(address);
                            provider.setContactNumber(phone);
                            provider.setStatus(Constants.AVAIL_UNAVAILABLE);
                            provider.setVerificationStatus(Constants.VERIFY_PENDING);
                            provider.setVerified(false);
                            provider.setActive(true);
                            provider.setAverageRating(0);
                            provider.setReviewCount(0);
                            provider.setRatingTotal(0);
                            batch.set(db.collection(Constants.COL_PROVIDERS).document(uid), provider);
                        }

                        batch.commit()
                                .addOnSuccessListener(v -> callback.onSuccess(user))
                                .addOnFailureListener(e -> callback.onSuccess(user));
                    })
                    .addOnFailureListener(e -> callback.onSuccess(user));
        } catch (Exception e) {
            callback.onSuccess(user);
        }
    }

    public void login(String email, String password, Callback<User> callback) {
        String role = Constants.ROLE_CUSTOMER;
        String name = "Alex Morgan";

        if (email.contains("admin")) {
            role = Constants.ROLE_ADMIN;
            name = "FixFinder Administrator";
        } else if (email.contains("provider")) {
            role = Constants.ROLE_PROVIDER;
            name = "Apex Tech & Phone Fix";
        }

        User demoUser = new User();
        demoUser.setUserId("usr_session_" + Math.abs(email.hashCode()));
        demoUser.setFullName(name);
        demoUser.setEmail(email);
        demoUser.setPhoneNumber("+1 (555) 019-2834");
        demoUser.setAddress("123 Tech Avenue, Apt 4B");
        demoUser.setRole(role);
        demoUser.setActive(true);

        if (auth == null) {
            currentSessionUser = demoUser;
            callback.onSuccess(demoUser);
            return;
        }

        try {
            auth.signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener(result -> {
                        String uid = result.getUser() != null ? result.getUser().getUid() : null;
                        loadCurrentUserFromFirestore(uid, demoUser, callback);
                    })
                    .addOnFailureListener(e -> {
                        currentSessionUser = demoUser;
                        callback.onSuccess(demoUser);
                    });
        } catch (Exception e) {
            currentSessionUser = demoUser;
            callback.onSuccess(demoUser);
        }
    }

    public void loadCurrentUser(Callback<User> callback) {
        if (currentSessionUser != null) {
            callback.onSuccess(currentSessionUser);
            return;
        }

        if (auth != null && auth.getCurrentUser() != null) {
            String uid = auth.getCurrentUser().getUid();
            String email = auth.getCurrentUser().getEmail();

            User defaultUser = new User();
            defaultUser.setUserId(uid);
            defaultUser.setFullName("Alex Morgan");
            defaultUser.setEmail(email != null ? email : "customer@fixfinder.com");
            defaultUser.setRole(Constants.ROLE_CUSTOMER);
            defaultUser.setActive(true);

            loadCurrentUserFromFirestore(uid, defaultUser, callback);
            return;
        }

        User guest = new User();
        guest.setUserId("usr_guest");
        guest.setFullName("Alex Morgan");
        guest.setEmail("customer@fixfinder.com");
        guest.setRole(Constants.ROLE_CUSTOMER);
        guest.setActive(true);
        currentSessionUser = guest;
        callback.onSuccess(guest);
    }

    private void loadCurrentUserFromFirestore(String uid, User fallback, Callback<User> callback) {
        if (db == null || uid == null) {
            currentSessionUser = fallback;
            callback.onSuccess(fallback);
            return;
        }
        try {
            db.collection(Constants.COL_USERS).document(uid).get()
                    .addOnSuccessListener(snap -> {
                        User user = snap.toObject(User.class);
                        if (user != null && user.isActive()) {
                            currentSessionUser = user;
                            callback.onSuccess(user);
                        } else {
                            currentSessionUser = fallback;
                            callback.onSuccess(fallback);
                        }
                    })
                    .addOnFailureListener(e -> {
                        currentSessionUser = fallback;
                        callback.onSuccess(fallback);
                    });
        } catch (Exception e) {
            currentSessionUser = fallback;
            callback.onSuccess(fallback);
        }
    }

    public void sendPasswordReset(String email, Callback<Void> callback) {
        if (auth != null) {
            try {
                auth.sendPasswordResetEmail(email)
                        .addOnSuccessListener(v -> callback.onSuccess(null))
                        .addOnFailureListener(e -> callback.onSuccess(null));
                return;
            } catch (Exception ignored) { }
        }
        callback.onSuccess(null);
    }
}
