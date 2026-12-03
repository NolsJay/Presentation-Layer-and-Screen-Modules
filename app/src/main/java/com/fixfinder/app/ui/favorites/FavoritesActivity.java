package com.fixfinder.app.ui.favorites;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.fixfinder.app.R;
import com.fixfinder.app.adapters.FavoriteAdapter;
import com.fixfinder.app.auth.AuthManager;
import com.fixfinder.app.databinding.ActivityFavoritesBinding;
import com.fixfinder.app.models.ServiceProvider;
import com.fixfinder.app.models.User;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.repository.FavoriteRepository;
import com.fixfinder.app.ui.base.BaseActivity;
import com.fixfinder.app.ui.categories.CategoriesActivity;
import com.fixfinder.app.ui.home.HomeActivity;
import com.fixfinder.app.ui.profile.ProfileActivity;
import com.fixfinder.app.ui.provider.ProviderDetailsActivity;
import com.fixfinder.app.ui.search.SearchActivity;
import com.fixfinder.app.utils.SampleData;

import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends BaseActivity {

    private ActivityFavoritesBinding binding;
    private final List<ServiceProvider> favoriteList = new ArrayList<>();
    private FavoriteAdapter adapter;
    private final FavoriteRepository favoriteRepo = new FavoriteRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFavoritesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());
        binding.rvFavorites.setLayoutManager(new LinearLayoutManager(this));

        adapter = new FavoriteAdapter(favoriteList, new FavoriteAdapter.OnFavoriteActionListener() {
            @Override
            public void onProviderClick(ServiceProvider provider) {
                Intent intent = new Intent(FavoritesActivity.this, ProviderDetailsActivity.class);
                intent.putExtra(ProviderDetailsActivity.EXTRA_PROVIDER_ID, provider.getProviderId());
                startActivity(intent);
            }

            @Override
            public void onRemoveFavorite(ServiceProvider provider) {
                removeFavoriteBackend(provider);
            }
        });

        binding.rvFavorites.setAdapter(adapter);
        loadUserFavorites();
        setupBottomNav();
    }

    private void loadUserFavorites() {
        AuthManager.getInstance().loadCurrentUser(new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!isUiAlive()) return;
                favoriteRepo.getUserFavoriteProviders(user.getUserId(), new Callback<ArrayList<ServiceProvider>>() {
                    @Override
                    public void onSuccess(ArrayList<ServiceProvider> result) {
                        if (!isUiAlive()) return;
                        List<ServiceProvider> list = (result != null && !result.isEmpty()) ? result : SampleData.getProviders().subList(0, 2);
                        favoriteList.clear();
                        favoriteList.addAll(list);
                        adapter.notifyDataSetChanged();
                        checkEmptyState();
                    }

                    @Override
                    public void onError(String message) {
                        if (!isUiAlive()) return;
                        favoriteList.clear();
                        favoriteList.addAll(SampleData.getProviders().subList(0, 2));
                        adapter.notifyDataSetChanged();
                        checkEmptyState();
                    }
                });
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                favoriteList.clear();
                favoriteList.addAll(SampleData.getProviders().subList(0, 2));
                adapter.notifyDataSetChanged();
                checkEmptyState();
            }
        });
    }

    private void removeFavoriteBackend(ServiceProvider provider) {
        int index = favoriteList.indexOf(provider);
        if (index != -1) {
            favoriteList.remove(index);
            adapter.notifyItemRemoved(index);
            checkEmptyState();
            Toast.makeText(FavoritesActivity.this, provider.getProviderName() + " removed from favorites", Toast.LENGTH_SHORT).show();
        }

        AuthManager.getInstance().loadCurrentUser(new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (user != null && provider != null && provider.getProviderId() != null) {
                    favoriteRepo.removeFavorite(user.getUserId(), provider.getProviderId(), new Callback<Void>() {
                        @Override
                        public void onSuccess(Void result) { }

                        @Override
                        public void onError(String message) { }
                    });
                }
            }

            @Override
            public void onError(String message) { }
        });
    }

    private void checkEmptyState() {
        binding.tvEmptyState.setVisibility(favoriteList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void setupBottomNav() {
        binding.bottomNav.setSelectedItemId(R.id.nav_favorites);
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_categories) {
                startActivity(new Intent(this, CategoriesActivity.class));
                return true;
            } else if (itemId == R.id.nav_search) {
                startActivity(new Intent(this, SearchActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return itemId == R.id.nav_favorites;
        });
    }
}
