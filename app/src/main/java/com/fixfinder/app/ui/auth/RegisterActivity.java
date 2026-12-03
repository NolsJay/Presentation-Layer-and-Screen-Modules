package com.fixfinder.app.ui.auth;

import android.os.Bundle;
import android.view.View;
import com.fixfinder.app.R;
import com.fixfinder.app.auth.AuthManager;
import com.fixfinder.app.auth.RoleRouter;
import com.fixfinder.app.databinding.ActivityRegisterBinding;
import com.fixfinder.app.models.User;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.ui.base.BaseActivity;
import com.fixfinder.app.utils.Constants;
import com.fixfinder.app.utils.UiUtils;
import com.fixfinder.app.utils.Validator;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.Locale;

/** Registration for customers and service providers. Administrator accounts cannot be created here. */
public class RegisterActivity extends BaseActivity {
    private ActivityRegisterBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toggleRole.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) updateRoleUi(checkedId == R.id.btnRoleProvider);
        });
        binding.toggleRole.check(R.id.btnRoleCustomer);
        updateRoleUi(false);

        binding.btnRegister.setOnClickListener(v -> attemptRegister());
        binding.btnGoLogin.setOnClickListener(v -> finish());
    }

    private boolean isProviderSelected() {
        return binding.toggleRole.getCheckedButtonId() == R.id.btnRoleProvider;
    }

    private void updateRoleUi(boolean provider) {
        binding.tilBusinessName.setVisibility(provider ? View.VISIBLE : View.GONE);
        binding.tvRoleHint.setText(provider ? R.string.role_hint_provider : R.string.role_hint_customer);
        binding.tilAddress.setHint(provider ? R.string.hint_address_provider : R.string.hint_address);
    }

    private void clearErrors() {
        binding.tilBusinessName.setError(null);
        binding.tilFullName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilPhone.setError(null);
        binding.tilAddress.setError(null);
        binding.tilPassword.setError(null);
        binding.tilConfirm.setError(null);
    }

    private void attemptRegister() {
        clearErrors();
        final boolean provider = isProviderSelected();
        final String business = UiUtils.text(binding.etBusinessName);
        final String name = UiUtils.text(binding.etFullName);
        final String email = UiUtils.text(binding.etEmail).toLowerCase(Locale.ROOT);
        final String phone = UiUtils.text(binding.etPhone);
        final String address = UiUtils.text(binding.etAddress);
        final String password = binding.etPassword.getText() == null ? "" : binding.etPassword.getText().toString();
        final String confirm = binding.etConfirm.getText() == null ? "" : binding.etConfirm.getText().toString();

        boolean valid = true;
        if (provider && business.length() < 2) {
            binding.tilBusinessName.setError("Enter your business or provider name");
            valid = false;
        }
        if (name.length() < 2) {
            binding.tilFullName.setError("Enter your full name");
            valid = false;
        }
        if (!Validator.isValidEmail(email)) {
            binding.tilEmail.setError("Enter a valid email address");
            valid = false;
        }
        if (!Validator.isValidPhone(phone)) {
            binding.tilPhone.setError("Enter a valid contact number");
            valid = false;
        }
        if (provider && address.length() < 3) {
            binding.tilAddress.setError("Enter your business address or service area");
            valid = false;
        }
        String passwordError = Validator.passwordError(password);
        if (passwordError != null) {
            binding.tilPassword.setError(passwordError);
            valid = false;
        }
        if (!password.equals(confirm)) {
            binding.tilConfirm.setError("Passwords do not match");
            valid = false;
        }
        if (!valid) return;

        UiUtils.setLoading(binding.progress, true, binding.btnRegister, binding.btnGoLogin, binding.toggleRole);
        AuthManager.getInstance().register(name, email, password, phone, address,
                provider ? Constants.ROLE_PROVIDER : Constants.ROLE_CUSTOMER, business, new Callback<User>() {
                    @Override
                    public void onSuccess(User user) {
                        if (!isUiAlive()) return;
                        if (provider) {
                            new MaterialAlertDialogBuilder(RegisterActivity.this)
                                    .setTitle(R.string.provider_submitted_title)
                                    .setMessage(R.string.provider_submitted_message)
                                    .setCancelable(false)
                                    .setPositiveButton(R.string.action_continue, (d, w) -> openDashboard(user))
                                    .show();
                        } else {
                            openDashboard(user);
                        }
                    }

                    @Override
                    public void onError(String message) {
                        if (!isUiAlive()) return;
                        UiUtils.setLoading(binding.progress, false, binding.btnRegister, binding.btnGoLogin, binding.toggleRole);
                        showMessage(message);
                    }
                });
    }

    private void openDashboard(User user) {
        startActivity(RoleRouter.intentFor(this, user));
        finish();
    }
}
