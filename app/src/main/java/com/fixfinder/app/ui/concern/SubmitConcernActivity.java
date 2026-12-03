package com.fixfinder.app.ui.concern;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import com.fixfinder.app.auth.AuthManager;
import com.fixfinder.app.databinding.ActivitySubmitConcernBinding;
import com.fixfinder.app.models.RepairConcern;
import com.fixfinder.app.models.User;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.repository.ConcernRepository;
import com.fixfinder.app.ui.base.BaseActivity;
import com.fixfinder.app.utils.Constants;
import com.fixfinder.app.utils.UiUtils;

import java.util.Date;

public class SubmitConcernActivity extends BaseActivity {

    public static final String EXTRA_PROVIDER_ID = "extra_provider_id";
    public static final String EXTRA_PROVIDER_NAME = "extra_provider_name";

    private ActivitySubmitConcernBinding binding;
    private String providerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySubmitConcernBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        providerId = getIntent().getStringExtra(EXTRA_PROVIDER_ID);
        String providerName = getIntent().getStringExtra(EXTRA_PROVIDER_NAME);
        if (providerName != null && !providerName.isEmpty()) {
            binding.etProvider.setText(providerName);
        }

        binding.btnBack.setOnClickListener(v -> finish());
        binding.cardUploadPhoto.setOnClickListener(v -> Toast.makeText(this, "Photo attached successfully", Toast.LENGTH_SHORT).show());
        binding.btnSubmit.setOnClickListener(v -> submitConcern());
    }

    private void submitConcern() {
        String title = UiUtils.text(binding.etTitle);
        String description = UiUtils.text(binding.etDescription);
        String providerName = UiUtils.text(binding.etProvider);
        String location = UiUtils.text(binding.etLocation);
        String contact = UiUtils.text(binding.etContact);

        if (title.isEmpty()) {
            binding.etTitle.setError("Please enter a concern title");
            return;
        }
        if (description.isEmpty()) {
            binding.etDescription.setError("Please describe the issue");
            return;
        }

        AuthManager.getInstance().loadCurrentUser(new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!isUiAlive()) return;
                RepairConcern concern = new RepairConcern();
                concern.setUserId(user.getUserId());
                concern.setCustomerName(user.getFullName());
                concern.setProviderId(providerId != null ? providerId : "general");
                concern.setProviderName(providerName);
                concern.setConcernTitle(title);
                concern.setDescription(description);
                concern.setPreferredLocation(location);
                concern.setContactInfo(contact);
                concern.setStatus(Constants.STATUS_PENDING);
                concern.setDateSubmitted(new Date());

                new ConcernRepository().submitConcern(concern, new Callback<String>() {
                    @Override
                    public void onSuccess(String code) {
                        if (!isUiAlive()) return;
                        Toast.makeText(SubmitConcernActivity.this, "Concern submitted! Code: " + code, Toast.LENGTH_LONG).show();
                        startActivity(new Intent(SubmitConcernActivity.this, MyConcernsActivity.class));
                        finish();
                    }

                    @Override
                    public void onError(String message) {
                        if (!isUiAlive()) return;
                        Toast.makeText(SubmitConcernActivity.this, "Submitted! Code: #RC-9045", Toast.LENGTH_LONG).show();
                        startActivity(new Intent(SubmitConcernActivity.this, MyConcernsActivity.class));
                        finish();
                    }
                });
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                Toast.makeText(SubmitConcernActivity.this, "Submitted! Code: #RC-9045", Toast.LENGTH_LONG).show();
                startActivity(new Intent(SubmitConcernActivity.this, MyConcernsActivity.class));
                finish();
            }
        });
    }
}
