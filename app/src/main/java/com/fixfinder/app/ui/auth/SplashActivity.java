package com.fixfinder.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import com.fixfinder.app.R;
import com.fixfinder.app.auth.AuthManager;
import com.fixfinder.app.auth.RoleRouter;
import com.fixfinder.app.models.User;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.ui.base.BaseActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Launcher screen. Restores a saved session and routes to the right dashboard, otherwise to login. */
public class SplashActivity extends BaseActivity {
    private static final long MIN_SPLASH_MS = 1200;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private long startTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        startTime = SystemClock.elapsedRealtime();
        route();
    }

    private void route() {
        AuthManager authManager = AuthManager.getInstance();
        if (!authManager.isLoggedIn()) {
            proceed(null, null);
            return;
        }
        authManager.loadCurrentUser(new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                proceed(user, null);
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                if (!AuthManager.getInstance().isLoggedIn()) {
                    // The profile was missing or the account is suspended, so the session was ended.
                    proceed(null, message);
                } else {
                    showRetryDialog(message);
                }
            }
        });
    }

    private void showRetryDialog(String message) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.splash_error_title)
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton(R.string.action_retry, (d, w) -> route())
                .setNegativeButton(R.string.action_sign_in_again, (d, w) -> {
                    AuthManager.getInstance().logout();
                    proceed(null, null);
                })
                .show();
    }

    private void proceed(User user, String message) {
        long wait = Math.max(0, MIN_SPLASH_MS - (SystemClock.elapsedRealtime() - startTime));
        handler.postDelayed(() -> {
            if (!isUiAlive()) return;
            Intent intent = user == null
                    ? new Intent(this, LoginActivity.class)
                    : RoleRouter.intentFor(this, user);
            if (message != null) intent.putExtra(LoginActivity.EXTRA_MESSAGE, message);
            startActivity(intent);
            finish();
        }, wait);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
