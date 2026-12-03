package com.fixfinder.app.ui.base;

import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import com.fixfinder.app.ui.auth.LoginActivity;
import com.google.android.material.snackbar.Snackbar;

public abstract class BaseActivity extends AppCompatActivity {

    /** Async callbacks must not touch views after the screen is gone. */
    protected boolean isUiAlive() {
        return !isFinishing() && !isDestroyed();
    }

    protected void showMessage(String message) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show();
    }

    protected void goToLogin(String message) {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        if (message != null) intent.putExtra(LoginActivity.EXTRA_MESSAGE, message);
        startActivity(intent);
        finish();
    }
}
