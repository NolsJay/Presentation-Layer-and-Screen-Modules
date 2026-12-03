package com.fixfinder.app.ui.home;

import android.content.Intent;
import android.os.Bundle;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.fixfinder.app.R;
import com.fixfinder.app.adapters.CategoryAdapter;
import com.fixfinder.app.adapters.ProviderAdapter;
import com.fixfinder.app.auth.AuthManager;
import com.fixfinder.app.databinding.ActivityHomeBinding;
import com.fixfinder.app.models.ServiceCategory;
import com.fixfinder.app.models.ServiceProvider;
import com.fixfinder.app.models.User;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.repository.CategoryRepository;
import com.fixfinder.app.repository.ProviderRepository;
import com.fixfinder.app.ui.base.BaseActivity;
import com.fixfinder.app.ui.categories.CategoriesActivity;
import com.fixfinder.app.ui.concern.MyConcernsActivity;
import com.fixfinder.app.ui.concern.SubmitConcernActivity;
import com.fixfinder.app.ui.favorites.FavoritesActivity;
import com.fixfinder.app.ui.notifications.NotificationsActivity;
import com.fixfinder.app.ui.profile.ProfileActivity;
import com.fixfinder.app.ui.provider.ProviderDetailsActivity;
import com.fixfinder.app.ui.provider.ProviderListActivity;
import com.fixfinder.app.ui.search.SearchActivity;
import com.fixfinder.app.utils.SampleData;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends BaseActivity {

    private ActivityHomeBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupUserHeader();
        setupCategories();
        setupProviders();
        setupListeners();
        setupBottomNav();
    }

    private void setupUserHeader() {
        AuthManager.getInstance().loadCurrentUser(new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (isUiAlive() && user != null && user.getFullName() != null) {
                    binding.tvWelcomeUser.setText("Welcome back, " + user.getFullName() + "! 👋");
                }
            }

            @Override
            public void onError(String message) {
                // Fallback UI
            }
        });
    }

    private void setupCategories() {
        binding.rvCategories.setLayoutManager(new GridLayoutManager(this, 2));
        new CategoryRepository().getAll(new Callback<ArrayList<ServiceCategory>>() {
            @Override
            public void onSuccess(ArrayList<ServiceCategory> result) {
                if (!isUiAlive()) return;
                List<ServiceCategory> list = (result != null && !result.isEmpty()) ? result : SampleData.getCategories();
                if (list.size() > 4) list = list.subList(0, 4);
                displayCategories(list);
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                displayCategories(SampleData.getCategories().subList(0, 4));
            }
        });
    }

    private void displayCategories(List<ServiceCategory> list) {
        binding.rvCategories.setAdapter(new CategoryAdapter(list, category -> {
            Intent intent = new Intent(this, ProviderListActivity.class);
            intent.putExtra(ProviderListActivity.EXTRA_CATEGORY_ID, category.getCategoryId());
            intent.putExtra(ProviderListActivity.EXTRA_CATEGORY_NAME, category.getCategoryName());
            startActivity(intent);
        }));
    }

    private void setupProviders() {
        binding.rvProviders.setLayoutManager(new LinearLayoutManager(this));
        new ProviderRepository().getTopRatedProviders(5, new Callback<ArrayList<ServiceProvider>>() {
            @Override
            public void onSuccess(ArrayList<ServiceProvider> result) {
                if (!isUiAlive()) return;
                List<ServiceProvider> list = (result != null && !result.isEmpty()) ? result : SampleData.getProviders();
                displayProviders(list);
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                displayProviders(SampleData.getProviders());
            }
        });
    }

    private void displayProviders(List<ServiceProvider> list) {
        binding.rvProviders.setAdapter(new ProviderAdapter(list, provider -> {
            Intent intent = new Intent(this, ProviderDetailsActivity.class);
            intent.putExtra(ProviderDetailsActivity.EXTRA_PROVIDER_ID, provider.getProviderId());
            startActivity(intent);
        }));
    }

    private void setupListeners() {
        binding.cardSearchBar.setOnClickListener(v -> startActivity(new Intent(this, SearchActivity.class)));
        binding.btnNotifications.setOnClickListener(v -> startActivity(new Intent(this, NotificationsActivity.class)));
        binding.btnProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
        binding.btnSubmitConcern.setOnClickListener(v -> startActivity(new Intent(this, SubmitConcernActivity.class)));
        binding.btnMyConcerns.setOnClickListener(v -> startActivity(new Intent(this, MyConcernsActivity.class)));
        binding.btnSeeAllCategories.setOnClickListener(v -> startActivity(new Intent(this, CategoriesActivity.class)));
        binding.btnSeeAllProviders.setOnClickListener(v -> startActivity(new Intent(this, ProviderListActivity.class)));
    }

    private void setupBottomNav() {
        binding.bottomNav.setSelectedItemId(R.id.nav_home);
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_categories) {
                startActivity(new Intent(this, CategoriesActivity.class));
                return true;
            } else if (itemId == R.id.nav_search) {
                startActivity(new Intent(this, SearchActivity.class));
                return true;
            } else if (itemId == R.id.nav_favorites) {
                startActivity(new Intent(this, FavoritesActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return itemId == R.id.nav_home;
        });
    }
}
