package com.fixfinder.app.utils;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.firestore.FirebaseFirestoreException;

/** Converts Firebase exceptions into messages that are safe and understandable for users. */
public final class ErrorMessages {
    private ErrorMessages() { }

    private static final String NO_NETWORK = "No internet connection. Check your network and try again.";

    public static String auth(Exception e, boolean forLogin) {
        // WeakPassword extends InvalidCredentials, so it must be checked first.
        if (e instanceof FirebaseAuthWeakPasswordException) {
            return "Password is too weak. Use at least 8 characters with letters and numbers.";
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return "An account with this email already exists.";
        }
        if (e instanceof FirebaseAuthInvalidUserException) {
            String code = ((FirebaseAuthInvalidUserException) e).getErrorCode();
            if ("ERROR_USER_DISABLED".equals(code)) return "This account has been disabled. Contact support.";
            return forLogin ? "Invalid email or password." : "Please enter a valid email address.";
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return forLogin ? "Invalid email or password." : "Please enter a valid email address.";
        }
        if (e instanceof FirebaseNetworkException) return NO_NETWORK;
        if (e instanceof FirebaseTooManyRequestsException) return "Too many attempts. Please wait a moment and try again.";
        return "Something went wrong. Please try again.";
    }

    public static String firestore(Exception e) {
        if (e instanceof FirebaseFirestoreException) {
            switch (((FirebaseFirestoreException) e).getCode()) {
                case PERMISSION_DENIED:
                    return "You do not have permission to do that.";
                case UNAVAILABLE:
                    return NO_NETWORK;
                default:
                    break;
            }
        }
        if (e instanceof FirebaseNetworkException) return NO_NETWORK;
        return "Could not complete the request. Please try again.";
    }
}
