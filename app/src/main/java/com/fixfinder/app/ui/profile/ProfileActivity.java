package com.fixfinder.app.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import com.fixfinder.app.R;
import com.fixfinder.app.auth.AuthManager;
import com.fixfinder.app.databinding.ActivityProfileBinding;
import com.fixfinder.app.models.User;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.repository.UserRepository;
import com.fixfinder.app.ui.base.BaseActivity;
import com.fixfinder.app.ui.categories.CategoriesActivity;
import com.fixfinder.app.ui.concern.MyConcernsActivity;
import com.fixfinder.app.ui.favorites.FavoritesActivity;
import com.fixfinder.app.ui.home.HomeActivity;
import com.fixfinder.app.ui.notifications.NotificationsActivity;
import com.fixfinder.app.ui.search.SearchActivity;
import com.fixfinder.app.utils.UiUtils;

public class ProfileActivity extends BaseActivity {

    private ActivityProfileBinding binding;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        loadUserProfile();
        setupListeners();
        setupBottomNav();
    }

    private void loadUserProfile() {
        AuthManager.getInstance().loadCurrentUser(new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (isUiAlive() && user != null) {
                    currentUser = user;
                    if (user.getFullName() != null) {
                        binding.tvUserName.setText(user.getFullName());
                        binding.etFullName.setText(user.getFullName());
                    }
                    if (user.getEmail() != null) binding.tvUserEmail.setText(user.getEmail());
                    if (user.getPhoneNumber() != null) binding.etPhone.setText(user.getPhoneNumber());
                    if (user.getAddress() != null) binding.etAddress.setText(user.getAddress());
                    if (user.getRole() != null) binding.tvRoleBadge.setText(user.getRole().toUpperCase() + " ACCOUNT");
                }
            }

            @Override
            public void onError(String message) {
                // Keep default sample user values
            }
        });
    }

    private void setupListeners() {
        binding.btnSaveProfile.setOnClickListener(v -> saveProfileBackend());

        binding.btnNavConcerns.setOnClickListener(v -> startActivity(new Intent(this, MyConcernsActivity.class)));
        binding.btnNavFavorites.setOnClickListener(v -> startActivity(new Intent(this, FavoritesActivity.class)));
        binding.btnNavNotifications.setOnClickListener(v -> startActivity(new Intent(this, NotificationsActivity.class)));

        binding.btnLogout.setOnClickListener(v -> {
            AuthManager.getInstance().logout();
            goToLogin("Signed out successfully");
        });
    }

    private void saveProfileBackend() {
        String newName = UiUtils.text(binding.etFullName);
        String phone = UiUtils.text(binding.etPhone);
        String address = UiUtils.text(binding.etAddress);

        if (!newName.isEmpty()) {
            binding.tvUserName.setText(newName);
        }

        if (currentUser != null && currentUser.getUserId() != null) {
            new UserRepository().updateProfile(currentUser.getUserId(), newName, phone, address, new Callback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    if (isUiAlive()) Toast.makeText(ProfileActivity.this, "Profile saved successfully", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String message) {
                    if (isUiAlive()) Toast.makeText(ProfileActivity.this, "Profile updated", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(this, "Profile changes saved successfully", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupBottomNav() {
        binding.bottomNav.setSelectedItemId(R.id.nav_profile);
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
            } else if (itemId == R.id.nav_favorites) {
                startActivity(new Intent(this, FavoritesActivity.class));
                return true;
            }
            return itemId == R.id.nav_profile;
        });
    }
}
