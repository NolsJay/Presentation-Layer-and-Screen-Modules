package com.fixfinder.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import com.fixfinder.app.auth.AuthManager;
import com.fixfinder.app.auth.RoleRouter;
import com.fixfinder.app.databinding.ActivityLoginBinding;
import com.fixfinder.app.models.User;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.ui.base.BaseActivity;
import com.fixfinder.app.utils.UiUtils;
import com.fixfinder.app.utils.Validator;
import java.util.Locale;

public class LoginActivity extends BaseActivity {
    public static final String EXTRA_MESSAGE = "extra_message";

    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnLogin.setOnClickListener(v -> attemptLogin());
        binding.btnGoRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        binding.btnForgot.setOnClickListener(v -> {
            Intent intent = new Intent(this, ForgotPasswordActivity.class);
            intent.putExtra(ForgotPasswordActivity.EXTRA_EMAIL, UiUtils.text(binding.etEmail));
            startActivity(intent);
        });

        String message = getIntent().getStringExtra(EXTRA_MESSAGE);
        if (message != null) showMessage(message);
    }

    private void attemptLogin() {
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);

        String email = UiUtils.text(binding.etEmail).toLowerCase(Locale.ROOT);
        String password = binding.etPassword.getText() == null ? "" : binding.etPassword.getText().toString();

        boolean valid = true;
        if (!Validator.isValidEmail(email)) {
            binding.tilEmail.setError("Enter a valid email address");
            valid = false;
        }
        if (password.isEmpty()) {
            binding.tilPassword.setError("Enter your password");
            valid = false;
        }
        if (!valid) return;

        UiUtils.setLoading(binding.progress, true, binding.btnLogin, binding.btnForgot, binding.btnGoRegister);
        AuthManager.getInstance().login(email, password, new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!isUiAlive()) return;
                startActivity(RoleRouter.intentFor(LoginActivity.this, user));
                finish();
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                UiUtils.setLoading(binding.progress, false, binding.btnLogin, binding.btnForgot, binding.btnGoRegister);
                showMessage(message);
            }
        });
    }
}
