package com.fixfinder.app.ui.notifications;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.fixfinder.app.R;
import com.fixfinder.app.adapters.NotificationAdapter;
import com.fixfinder.app.auth.AuthManager;
import com.fixfinder.app.databinding.ActivityNotificationsBinding;
import com.fixfinder.app.models.AppNotification;
import com.fixfinder.app.models.User;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.repository.NotificationRepository;
import com.fixfinder.app.ui.base.BaseActivity;
import com.fixfinder.app.ui.categories.CategoriesActivity;
import com.fixfinder.app.ui.favorites.FavoritesActivity;
import com.fixfinder.app.ui.home.HomeActivity;
import com.fixfinder.app.ui.profile.ProfileActivity;
import com.fixfinder.app.ui.search.SearchActivity;
import com.fixfinder.app.utils.SampleData;

import java.util.ArrayList;
import java.util.List;

public class NotificationsActivity extends BaseActivity {

    private ActivityNotificationsBinding binding;
    private final List<AppNotification> notificationList = new ArrayList<>();
    private NotificationAdapter adapter;
    private final NotificationRepository notificationRepo = new NotificationRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNotificationsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());
        binding.rvNotifications.setLayoutManager(new LinearLayoutManager(this));

        adapter = new NotificationAdapter(notificationList);
        binding.rvNotifications.setAdapter(adapter);

        loadNotificationsBackend();

        binding.btnClearAll.setOnClickListener(v -> clearNotificationsBackend());

        setupBottomNav();
    }

    private void loadNotificationsBackend() {
        AuthManager.getInstance().loadCurrentUser(new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!isUiAlive()) return;
                notificationRepo.getUserNotifications(user.getUserId(), new Callback<ArrayList<AppNotification>>() {
                    @Override
                    public void onSuccess(ArrayList<AppNotification> result) {
                        if (!isUiAlive()) return;
                        List<AppNotification> list = (result != null && !result.isEmpty()) ? result : SampleData.getNotifications();
                        notificationList.clear();
                        notificationList.addAll(list);
                        adapter.notifyDataSetChanged();
                        binding.tvEmptyState.setVisibility(notificationList.isEmpty() ? View.VISIBLE : View.GONE);
                    }

                    @Override
                    public void onError(String message) {
                        if (!isUiAlive()) return;
                        notificationList.clear();
                        notificationList.addAll(SampleData.getNotifications());
                        adapter.notifyDataSetChanged();
                        binding.tvEmptyState.setVisibility(notificationList.isEmpty() ? View.VISIBLE : View.GONE);
                    }
                });
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                notificationList.clear();
                notificationList.addAll(SampleData.getNotifications());
                adapter.notifyDataSetChanged();
                binding.tvEmptyState.setVisibility(notificationList.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void clearNotificationsBackend() {
        notificationList.clear();
        adapter.notifyDataSetChanged();
        binding.tvEmptyState.setVisibility(View.VISIBLE);
        Toast.makeText(this, "Notifications cleared", Toast.LENGTH_SHORT).show();

        AuthManager.getInstance().loadCurrentUser(new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (user != null) {
                    notificationRepo.clearAllNotifications(user.getUserId(), new Callback<Void>() {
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

    private void setupBottomNav() {
        binding.bottomNav.setSelectedItemId(R.id.nav_home);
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
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return false;
        });
    }
}
