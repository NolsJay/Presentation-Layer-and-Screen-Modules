package com.fixfinder.app.utils;

import android.util.Patterns;

/** Input validation shared by all forms. Methods returning String return null when the input is valid. */
public final class Validator {
    private Validator() { }

    public static boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    public static String passwordError(String password) {
        if (password == null || password.length() < Constants.MIN_PASSWORD_LENGTH) {
            return "Password must be at least " + Constants.MIN_PASSWORD_LENGTH + " characters";
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isLetter(c)) hasLetter = true;
            if (Character.isDigit(c)) hasDigit = true;
        }
        if (!hasLetter || !hasDigit) return "Use at least one letter and one number";
        return null;
    }

    /** Accepts local and international numbers: optional +, then 7 to 15 digits (spaces, dashes and brackets ignored). */
    public static boolean isValidPhone(String phone) {
        if (phone == null) return false;
        String digits = phone.replaceAll("[\\s\\-()]", "");
        return digits.matches("^\\+?\\d{7,15}$");
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
