package com.fixfinder.app.ui.auth;

import android.os.Bundle;
import android.view.View;
import com.fixfinder.app.R;
import com.fixfinder.app.auth.AuthManager;
import com.fixfinder.app.databinding.ActivityForgotPasswordBinding;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.ui.base.BaseActivity;
import com.fixfinder.app.utils.UiUtils;
import com.fixfinder.app.utils.Validator;
import java.util.Locale;

public class ForgotPasswordActivity extends BaseActivity {
    public static final String EXTRA_EMAIL = "extra_email";

    private ActivityForgotPasswordBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String prefill = getIntent().getStringExtra(EXTRA_EMAIL);
        if (prefill != null) binding.etEmail.setText(prefill);

        binding.btnSend.setOnClickListener(v -> sendReset());
        binding.btnBack.setOnClickListener(v -> finish());
    }

    private void sendReset() {
        binding.tilEmail.setError(null);
        String email = UiUtils.text(binding.etEmail).toLowerCase(Locale.ROOT);
        if (!Validator.isValidEmail(email)) {
            binding.tilEmail.setError("Enter a valid email address");
            return;
        }
        UiUtils.setLoading(binding.progress, true, binding.btnSend, binding.btnBack);
        AuthManager.getInstance().sendPasswordReset(email, new Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (!isUiAlive()) return;
                UiUtils.setLoading(binding.progress, false, binding.btnSend, binding.btnBack);
                binding.tvMessage.setText(R.string.forgot_sent);
                binding.tvMessage.setVisibility(View.VISIBLE);
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                UiUtils.setLoading(binding.progress, false, binding.btnSend, binding.btnBack);
                showMessage(message);
            }
        });
    }
}
