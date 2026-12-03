package com.fixfinder.app.ui.search;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.fixfinder.app.R;
import com.fixfinder.app.adapters.ProviderAdapter;
import com.fixfinder.app.databinding.ActivitySearchBinding;
import com.fixfinder.app.models.ServiceProvider;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.repository.ProviderRepository;
import com.fixfinder.app.ui.base.BaseActivity;
import com.fixfinder.app.ui.categories.CategoriesActivity;
import com.fixfinder.app.ui.favorites.FavoritesActivity;
import com.fixfinder.app.ui.home.HomeActivity;
import com.fixfinder.app.ui.profile.ProfileActivity;
import com.fixfinder.app.ui.provider.ProviderDetailsActivity;
import com.fixfinder.app.utils.SampleData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SearchActivity extends BaseActivity {

    private ActivitySearchBinding binding;
    private final List<ServiceProvider> allProviders = new ArrayList<>();
    private final List<ServiceProvider> filteredProviders = new ArrayList<>();
    private ProviderAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySearchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());
        binding.rvSearchResults.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ProviderAdapter(filteredProviders, provider -> {
            Intent intent = new Intent(this, ProviderDetailsActivity.class);
            intent.putExtra(ProviderDetailsActivity.EXTRA_PROVIDER_ID, provider.getProviderId());
            startActivity(intent);
        });
        binding.rvSearchResults.setAdapter(adapter);

        loadProviders();
        setupSearchTextWatcher();
        setupChips();
        setupBottomNav();
    }

    private void loadProviders() {
        new ProviderRepository().getAllProviders(new Callback<ArrayList<ServiceProvider>>() {
            @Override
            public void onSuccess(ArrayList<ServiceProvider> result) {
                if (!isUiAlive()) return;
                List<ServiceProvider> list = (result != null && !result.isEmpty()) ? result : SampleData.getProviders();
                allProviders.clear();
                allProviders.addAll(list);
                filter("");
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                allProviders.clear();
                allProviders.addAll(SampleData.getProviders());
                filter("");
            }
        });
    }

    private void setupSearchTextWatcher() {
        binding.etSearchQuery.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
    }

    private void setupChips() {
        binding.chipScreen.setOnClickListener(v -> binding.etSearchQuery.setText("Screen"));
        binding.chipAC.setOnClickListener(v -> binding.etSearchQuery.setText("AC"));
        binding.chipPlumbing.setOnClickListener(v -> binding.etSearchQuery.setText("Leak"));
        binding.chipBrakes.setOnClickListener(v -> binding.etSearchQuery.setText("Brake"));
    }

    private void filter(String query) {
        filteredProviders.clear();
        String q = query.toLowerCase(Locale.ROOT).trim();
        if (q.isEmpty()) {
            filteredProviders.addAll(allProviders);
        } else {
            for (ServiceProvider p : allProviders) {
                boolean matchName = p.getProviderName() != null && p.getProviderName().toLowerCase(Locale.ROOT).contains(q);
                boolean matchDesc = p.getDescription() != null && p.getDescription().toLowerCase(Locale.ROOT).contains(q);
                boolean matchLocation = p.getLocation() != null && p.getLocation().toLowerCase(Locale.ROOT).contains(q);
                boolean matchServices = p.getServiceNames() != null && p.getServiceNames().toString().toLowerCase(Locale.ROOT).contains(q);

                if (matchName || matchDesc || matchLocation || matchServices) {
                    filteredProviders.add(p);
                }
            }
        }
        adapter.notifyDataSetChanged();
        binding.tvEmptyState.setVisibility(filteredProviders.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void setupBottomNav() {
        binding.bottomNav.setSelectedItemId(R.id.nav_search);
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_categories) {
                startActivity(new Intent(this, CategoriesActivity.class));
                return true;
            } else if (itemId == R.id.nav_favorites) {
                startActivity(new Intent(this, FavoritesActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return itemId == R.id.nav_search;
        });
    }
}
