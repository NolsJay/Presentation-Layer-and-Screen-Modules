package com.fixfinder.app.ui.provider;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.fixfinder.app.R;
import com.fixfinder.app.adapters.ProviderAdapter;
import com.fixfinder.app.databinding.ActivityProviderListBinding;
import com.fixfinder.app.models.ServiceProvider;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.repository.ProviderRepository;
import com.fixfinder.app.ui.base.BaseActivity;
import com.fixfinder.app.ui.categories.CategoriesActivity;
import com.fixfinder.app.ui.favorites.FavoritesActivity;
import com.fixfinder.app.ui.home.HomeActivity;
import com.fixfinder.app.ui.profile.ProfileActivity;
import com.fixfinder.app.ui.search.SearchActivity;
import com.fixfinder.app.utils.SampleData;

import java.util.ArrayList;
import java.util.List;

public class ProviderListActivity extends BaseActivity {

    public static final String EXTRA_CATEGORY_ID = "extra_category_id";
    public static final String EXTRA_CATEGORY_NAME = "extra_category_name";

    private ActivityProviderListBinding binding;
    private String categoryId;
    private List<ServiceProvider> baseList = new ArrayList<>();
    private final List<ServiceProvider> displayedList = new ArrayList<>();
    private ProviderAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProviderListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        categoryId = getIntent().getStringExtra(EXTRA_CATEGORY_ID);
        String categoryName = getIntent().getStringExtra(EXTRA_CATEGORY_NAME);

        if (categoryName != null && !categoryName.isEmpty()) {
            binding.tvTitle.setText(categoryName);
            binding.tvSubtitle.setText("Available repair providers for " + categoryName);
        }

        binding.btnBack.setOnClickListener(v -> finish());
        binding.rvProviders.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ProviderAdapter(displayedList, provider -> {
            Intent intent = new Intent(this, ProviderDetailsActivity.class);
            intent.putExtra(ProviderDetailsActivity.EXTRA_PROVIDER_ID, provider.getProviderId());
            startActivity(intent);
        });
        binding.rvProviders.setAdapter(adapter);

        loadProviders();
        setupFilterChips();
        setupBottomNav();
    }

    private void loadProviders() {
        ProviderRepository repo = new ProviderRepository();
        Callback<ArrayList<ServiceProvider>> callback = new Callback<ArrayList<ServiceProvider>>() {
            @Override
            public void onSuccess(ArrayList<ServiceProvider> result) {
                if (!isUiAlive()) return;
                List<ServiceProvider> list = (result != null && !result.isEmpty()) ? result : SampleData.getProviders();
                baseList = list;
                displayedList.clear();
                displayedList.addAll(baseList);
                adapter.notifyDataSetChanged();
                binding.tvEmptyState.setVisibility(displayedList.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                baseList = SampleData.getProviders();
                displayedList.clear();
                displayedList.addAll(baseList);
                adapter.notifyDataSetChanged();
                binding.tvEmptyState.setVisibility(displayedList.isEmpty() ? View.VISIBLE : View.GONE);
            }
        };

        if (categoryId != null && !categoryId.isEmpty()) {
            repo.getProvidersByCategory(categoryId, callback);
        } else {
            repo.getAllProviders(callback);
        }
    }

    private void setupFilterChips() {
        binding.chipAll.setOnClickListener(v -> filterList("all"));
        binding.chipTopRated.setOnClickListener(v -> filterList("top"));
        binding.chipVerified.setOnClickListener(v -> filterList("verified"));
    }

    private void filterList(String filter) {
        displayedList.clear();
        for (ServiceProvider p : baseList) {
            if ("top".equals(filter) && p.getAverageRating() >= 4.7) {
                displayedList.add(p);
            } else if ("verified".equals(filter) && p.isVerified()) {
                displayedList.add(p);
            } else if ("all".equals(filter)) {
                displayedList.add(p);
            }
        }
        if ("all".equals(filter) && displayedList.isEmpty()) {
            displayedList.addAll(baseList);
        }
        adapter.notifyDataSetChanged();
        binding.tvEmptyState.setVisibility(displayedList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void setupBottomNav() {
        binding.bottomNav.setSelectedItemId(R.id.nav_categories);
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_categories) {
                startActivity(new Intent(this, CategoriesActivity.class));
                finish();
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
            return false;
        });
    }
}
