package com.fixfinder.app.utils;

import android.view.View;
import com.google.android.material.textfield.TextInputEditText;

public final class UiUtils {
    private UiUtils() { }

    /** Shows or hides a progress indicator and disables the given controls while work is in progress. */
    public static void setLoading(View progress, boolean loading, View... controls) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        for (View control : controls) control.setEnabled(!loading);
    }

    public static String text(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }
}
