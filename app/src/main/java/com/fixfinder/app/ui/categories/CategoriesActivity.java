package com.fixfinder.app.ui.categories;

import android.content.Intent;
import android.os.Bundle;

import androidx.recyclerview.widget.GridLayoutManager;

import com.fixfinder.app.R;
import com.fixfinder.app.adapters.CategoryAdapter;
import com.fixfinder.app.databinding.ActivityCategoriesBinding;
import com.fixfinder.app.models.ServiceCategory;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.repository.CategoryRepository;
import com.fixfinder.app.ui.base.BaseActivity;
import com.fixfinder.app.ui.favorites.FavoritesActivity;
import com.fixfinder.app.ui.home.HomeActivity;
import com.fixfinder.app.ui.profile.ProfileActivity;
import com.fixfinder.app.ui.provider.ProviderListActivity;
import com.fixfinder.app.ui.search.SearchActivity;
import com.fixfinder.app.utils.SampleData;

import java.util.ArrayList;
import java.util.List;

public class CategoriesActivity extends BaseActivity {

    private ActivityCategoriesBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCategoriesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());
        binding.rvCategoriesGrid.setLayoutManager(new GridLayoutManager(this, 2));

        loadCategories();
        setupBottomNav();
    }

    private void loadCategories() {
        new CategoryRepository().getAll(new Callback<ArrayList<ServiceCategory>>() {
            @Override
            public void onSuccess(ArrayList<ServiceCategory> result) {
                if (!isUiAlive()) return;
                List<ServiceCategory> list = (result != null && !result.isEmpty()) ? result : SampleData.getCategories();
                displayCategories(list);
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                displayCategories(SampleData.getCategories());
            }
        });
    }

    private void displayCategories(List<ServiceCategory> list) {
        binding.rvCategoriesGrid.setAdapter(new CategoryAdapter(list, category -> {
            Intent intent = new Intent(this, ProviderListActivity.class);
            intent.putExtra(ProviderListActivity.EXTRA_CATEGORY_ID, category.getCategoryId());
            intent.putExtra(ProviderListActivity.EXTRA_CATEGORY_NAME, category.getCategoryName());
            startActivity(intent);
        }));
    }

    private void setupBottomNav() {
        binding.bottomNav.setSelectedItemId(R.id.nav_categories);
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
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
            return itemId == R.id.nav_categories;
        });
    }
}
