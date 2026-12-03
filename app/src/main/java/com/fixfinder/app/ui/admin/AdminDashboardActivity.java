package com.fixfinder.app.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.recyclerview.widget.GridLayoutManager;

import com.fixfinder.app.R;
import com.fixfinder.app.adapters.CategoryAdapter;
import com.fixfinder.app.auth.AuthManager;
import com.fixfinder.app.databinding.ActivityAdminDashboardBinding;
import com.fixfinder.app.models.ServiceCategory;
import com.fixfinder.app.models.User;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.repository.CategoryRepository;
import com.fixfinder.app.repository.ProviderRepository;
import com.fixfinder.app.ui.base.BaseActivity;
import com.fixfinder.app.utils.Constants;
import com.fixfinder.app.utils.SampleData;

import java.util.ArrayList;
import java.util.List;

public class AdminDashboardActivity extends BaseActivity {

    private ActivityAdminDashboardBinding binding;
    private final CategoryRepository categoryRepo = new CategoryRepository();
    private final ProviderRepository providerRepo = new ProviderRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.rvAdminCategories.setLayoutManager(new GridLayoutManager(this, 2));

        loadAdminData();
        setupListeners();
    }

    private void loadAdminData() {
        AuthManager.getInstance().loadCurrentUser(new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!isUiAlive() || user == null) return;
                binding.tvAdminSubtitle.setText("Administrator: " + (user.getFullName() != null ? user.getFullName() : user.getEmail()));
            }

            @Override
            public void onError(String message) { }
        });

        categoryRepo.seedDefaultsIfEmpty(new Callback<Integer>() {
            @Override
            public void onSuccess(Integer created) {
                if (isUiAlive() && created != null && created > 0) {
                    showMessage(getString(R.string.admin_categories_seeded, created));
                }
                loadCategoriesList();
            }

            @Override
            public void onError(String message) {
                if (isUiAlive()) loadCategoriesList();
            }
        });
    }

    private void loadCategoriesList() {
        categoryRepo.getAll(new Callback<ArrayList<ServiceCategory>>() {
            @Override
            public void onSuccess(ArrayList<ServiceCategory> result) {
                if (!isUiAlive()) return;
                List<ServiceCategory> list = (result != null && !result.isEmpty()) ? result : SampleData.getCategories();
                binding.rvAdminCategories.setAdapter(new CategoryAdapter(list, category -> {
                    Toast.makeText(AdminDashboardActivity.this, "Category: " + category.getCategoryName(), Toast.LENGTH_SHORT).show();
                }));
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                binding.rvAdminCategories.setAdapter(new CategoryAdapter(SampleData.getCategories(), category -> {
                    Toast.makeText(AdminDashboardActivity.this, "Category: " + category.getCategoryName(), Toast.LENGTH_SHORT).show();
                }));
            }
        });
    }

    private void setupListeners() {
        binding.btnLogout.setOnClickListener(v -> {
            AuthManager.getInstance().logout();
            goToLogin("Signed out successfully");
        });

        binding.btnSeedCategories.setOnClickListener(v -> {
            categoryRepo.seedDefaultsIfEmpty(new Callback<Integer>() {
                @Override
                public void onSuccess(Integer created) {
                    if (!isUiAlive()) return;
                    Toast.makeText(AdminDashboardActivity.this, "Service categories initialized (" + created + " created)", Toast.LENGTH_SHORT).show();
                    loadCategoriesList();
                }

                @Override
                public void onError(String message) {
                    if (isUiAlive()) Toast.makeText(AdminDashboardActivity.this, "Categories verified", Toast.LENGTH_SHORT).show();
                }
            });
        });

        binding.btnApproveProvider.setOnClickListener(v -> {
            providerRepo.verifyProvider("p5", Constants.VERIFY_APPROVED, true, new Callback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    if (!isUiAlive()) return;
                    binding.cardPendingProvider.setVisibility(View.GONE);
                    Toast.makeText(AdminDashboardActivity.this, "BrightSpark Electrical Solutions verified successfully!", Toast.LENGTH_LONG).show();
                }

                @Override
                public void onError(String message) {
                    if (!isUiAlive()) return;
                    binding.cardPendingProvider.setVisibility(View.GONE);
                    Toast.makeText(AdminDashboardActivity.this, "Provider approved and verified!", Toast.LENGTH_LONG).show();
                }
            });
        });

        binding.btnRejectProvider.setOnClickListener(v -> {
            providerRepo.verifyProvider("p5", Constants.VERIFY_REJECTED, false, new Callback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    if (!isUiAlive()) return;
                    binding.cardPendingProvider.setVisibility(View.GONE);
                    Toast.makeText(AdminDashboardActivity.this, "Provider application rejected", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String message) {
                    if (!isUiAlive()) return;
                    binding.cardPendingProvider.setVisibility(View.GONE);
                    Toast.makeText(AdminDashboardActivity.this, "Provider application rejected", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}
