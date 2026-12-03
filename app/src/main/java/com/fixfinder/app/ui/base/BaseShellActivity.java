package com.fixfinder.app.ui.base;

import android.os.Bundle;
import android.view.View;
import com.fixfinder.app.R;
import com.fixfinder.app.auth.AuthManager;
import com.fixfinder.app.auth.RoleRouter;
import com.fixfinder.app.databinding.ActivityRoleShellBinding;
import com.fixfinder.app.models.User;
import com.fixfinder.app.repository.Callback;
import com.google.android.material.snackbar.Snackbar;

/**
 * Role-checked landing screen used by the three dashboards. It re-loads the profile from Firestore, sends the
 * person to the correct dashboard if the role does not match, and offers sign out. Later batches replace the
 * body of each dashboard but keep this access check. Real security is enforced by the Firestore rules.
 */
public abstract class BaseShellActivity extends BaseActivity {
    protected ActivityRoleShellBinding binding;
    protected User currentUser;

    protected abstract String requiredRole();

    protected abstract String dashboardTitle();

    protected abstract String dashboardNote();

    protected void onUserReady(User user) { }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRoleShellBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.tvTitle.setText(dashboardTitle());
        binding.tvNote.setText(dashboardNote());
        binding.btnLogout.setOnClickListener(v -> {
            AuthManager.getInstance().logout();
            goToLogin(null);
        });
        verifyAccess();
    }

    private void verifyAccess() {
        binding.progress.setVisibility(View.VISIBLE);
        AuthManager.getInstance().loadCurrentUser(new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!isUiAlive()) return;
                if (!requiredRole().equals(user.getRole())) {
                    startActivity(RoleRouter.intentFor(BaseShellActivity.this, user));
                    finish();
                    return;
                }
                currentUser = user;
                binding.progress.setVisibility(View.GONE);
                binding.tvWelcome.setText(getString(R.string.shell_welcome, user.getFullName()));
                onUserReady(user);
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                binding.progress.setVisibility(View.GONE);
                if (!AuthManager.getInstance().isLoggedIn()) {
                    goToLogin(message);
                    return;
                }
                Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_INDEFINITE)
                        .setAction(R.string.action_retry, v -> verifyAccess())
                        .show();
            }
        });
    }
}
