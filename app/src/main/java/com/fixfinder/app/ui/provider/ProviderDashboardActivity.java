package com.fixfinder.app.ui.provider;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.fixfinder.app.adapters.ConcernAdapter;
import com.fixfinder.app.auth.AuthManager;
import com.fixfinder.app.databinding.ActivityProviderDashboardBinding;
import com.fixfinder.app.models.RepairConcern;
import com.fixfinder.app.models.ServiceProvider;
import com.fixfinder.app.models.User;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.repository.ConcernRepository;
import com.fixfinder.app.repository.ProviderRepository;
import com.fixfinder.app.ui.base.BaseActivity;
import com.fixfinder.app.ui.concern.ConcernDetailsActivity;
import com.fixfinder.app.ui.reviews.ReviewsActivity;
import com.fixfinder.app.utils.Constants;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public class ProviderDashboardActivity extends BaseActivity {

    private ActivityProviderDashboardBinding binding;
    private User currentUser;
    private final List<RepairConcern> concernsList = new ArrayList<>();
    private ConcernAdapter adapter;
    private final ProviderRepository providerRepo = new ProviderRepository();
    private final ConcernRepository concernRepo = new ConcernRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProviderDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.rvProviderConcerns.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ConcernAdapter(concernsList, this::showConcernStatusDialog, this::openConcernDetails);
        binding.rvProviderConcerns.setAdapter(adapter);

        loadProviderData();
        setupListeners();
    }

    private void loadProviderData() {
        AuthManager.getInstance().loadCurrentUser(new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!isUiAlive() || user == null) return;
                currentUser = user;
                if (user.getFullName() != null) {
                    binding.tvBusinessName.setText(user.getFullName());
                }

                loadProviderProfile(user.getUserId());
                loadProviderConcerns(user.getUserId());
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                concernsList.clear();
                adapter.notifyDataSetChanged();
                binding.tvStatConcernsCount.setText("0");
            }
        });
    }

    private void loadProviderProfile(String userId) {
        providerRepo.getProviderById(userId, new Callback<ServiceProvider>() {
            @Override
            public void onSuccess(ServiceProvider provider) {
                if (!isUiAlive() || provider == null) return;
                if (provider.getProviderName() != null) {
                    binding.tvBusinessName.setText(provider.getProviderName());
                }
                binding.ivVerifiedBadge.setVisibility(provider.isVerified() ? View.VISIBLE : View.GONE);
                binding.tvVerificationStatus.setText(provider.isVerified() ? "Verified Service Provider • Open" : "Verification Status: " + provider.getVerificationStatus());
                binding.switchAvailability.setChecked(Constants.AVAIL_AVAILABLE.equalsIgnoreCase(provider.getStatus()));
            }

            @Override
            public void onError(String message) { }
        });
    }

    private void loadProviderConcerns(String userId) {
        concernRepo.getProviderConcerns(userId, new Callback<ArrayList<RepairConcern>>() {
            @Override
            public void onSuccess(ArrayList<RepairConcern> result) {
                if (!isUiAlive()) return;
                concernsList.clear();
                if (result != null) {
                    concernsList.addAll(result);
                }
                adapter.notifyDataSetChanged();
                binding.tvStatConcernsCount.setText(String.valueOf(concernsList.size()));
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                concernsList.clear();
                adapter.notifyDataSetChanged();
                binding.tvStatConcernsCount.setText("0");
            }
        });
    }

    private void setupListeners() {
        binding.btnLogout.setOnClickListener(v -> {
            AuthManager.getInstance().logout();
            goToLogin("Signed out successfully");
        });

        binding.switchAvailability.setOnCheckedChangeListener((buttonView, isChecked) -> {
            String newStatus = isChecked ? Constants.AVAIL_AVAILABLE : Constants.AVAIL_UNAVAILABLE;
            binding.tvStatusTitle.setText("Shop Availability: " + (isChecked ? "Available" : "Unavailable"));
            if (currentUser != null && currentUser.getUserId() != null) {
                providerRepo.updateStatus(currentUser.getUserId(), newStatus, new Callback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        if (isUiAlive()) Toast.makeText(ProviderDashboardActivity.this, "Status updated to " + newStatus, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String message) { }
                });
            }
        });

        binding.btnViewReviews.setOnClickListener(v -> {
            Intent intent = new Intent(this, ReviewsActivity.class);
            intent.putExtra(ReviewsActivity.EXTRA_PROVIDER_ID, currentUser != null ? currentUser.getUserId() : "p1");
            intent.putExtra(ReviewsActivity.EXTRA_PROVIDER_NAME, binding.tvBusinessName.getText().toString());
            startActivity(intent);
        });
    }

    private void openConcernDetails(RepairConcern concern) {
        Intent intent = new Intent(this, ConcernDetailsActivity.class);
        intent.putExtra(ConcernDetailsActivity.EXTRA_CONCERN_ID, concern.getConcernId());
        startActivity(intent);
    }

    private void showConcernStatusDialog(RepairConcern concern) {
        String[] options = {"Mark Received", "Mark In Progress", "Mark Completed", "Cancel Request"};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Update Status: " + concern.getConcernCode())
                .setItems(options, (dialog, which) -> {
                    String selectedStatus = Constants.STATUS_PENDING;
                    if (which == 0) selectedStatus = Constants.STATUS_RECEIVED;
                    else if (which == 1) selectedStatus = Constants.STATUS_IN_PROGRESS;
                    else if (which == 2) selectedStatus = Constants.STATUS_COMPLETED;
                    else if (which == 3) selectedStatus = Constants.STATUS_CANCELLED;

                    concern.setStatus(selectedStatus);
                    adapter.notifyDataSetChanged();

                    if (concern.getConcernId() != null) {
                        concernRepo.updateConcernStatus(concern.getConcernId(), selectedStatus, new Callback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                if (isUiAlive()) Toast.makeText(ProviderDashboardActivity.this, "Status updated to " + concern.getStatus(), Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onError(String message) { }
                        });
                    }
                })
                .show();
    }
}
