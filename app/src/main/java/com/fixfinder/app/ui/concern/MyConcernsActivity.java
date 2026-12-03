package com.fixfinder.app.ui.concern;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.fixfinder.app.R;
import com.fixfinder.app.adapters.ConcernAdapter;
import com.fixfinder.app.auth.AuthManager;
import com.fixfinder.app.databinding.ActivityMyConcernsBinding;
import com.fixfinder.app.models.RepairConcern;
import com.fixfinder.app.models.User;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.repository.ConcernRepository;
import com.fixfinder.app.ui.base.BaseActivity;
import com.fixfinder.app.ui.categories.CategoriesActivity;
import com.fixfinder.app.ui.favorites.FavoritesActivity;
import com.fixfinder.app.ui.home.HomeActivity;
import com.fixfinder.app.ui.profile.ProfileActivity;
import com.fixfinder.app.ui.search.SearchActivity;
import com.fixfinder.app.utils.SampleData;

import java.util.ArrayList;
import java.util.List;

public class MyConcernsActivity extends BaseActivity {

    private ActivityMyConcernsBinding binding;
    private List<RepairConcern> baseList = new ArrayList<>();
    private final List<RepairConcern> displayedList = new ArrayList<>();
    private ConcernAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyConcernsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnAddConcern.setOnClickListener(v -> startActivity(new Intent(this, SubmitConcernActivity.class)));
        binding.rvConcerns.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ConcernAdapter(displayedList, concern ->
            Toast.makeText(this, "Concern " + concern.getConcernCode() + ": " + concern.getStatus(), Toast.LENGTH_SHORT).show()
        );
        binding.rvConcerns.setAdapter(adapter);

        loadUserConcerns();
        setupFilterChips();
        setupBottomNav();
    }

    private void loadUserConcerns() {
        AuthManager.getInstance().loadCurrentUser(new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!isUiAlive()) return;
                new ConcernRepository().getUserConcerns(user.getUserId(), new Callback<ArrayList<RepairConcern>>() {
                    @Override
                    public void onSuccess(ArrayList<RepairConcern> result) {
                        if (!isUiAlive()) return;
                        List<RepairConcern> list = (result != null && !result.isEmpty()) ? result : SampleData.getConcerns();
                        baseList = list;
                        displayedList.clear();
                        displayedList.addAll(baseList);
                        adapter.notifyDataSetChanged();
                        binding.tvEmptyState.setVisibility(displayedList.isEmpty() ? View.VISIBLE : View.GONE);
                    }

                    @Override
                    public void onError(String message) {
                        if (!isUiAlive()) return;
                        baseList = SampleData.getConcerns();
                        displayedList.clear();
                        displayedList.addAll(baseList);
                        adapter.notifyDataSetChanged();
                        binding.tvEmptyState.setVisibility(displayedList.isEmpty() ? View.VISIBLE : View.GONE);
                    }
                });
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                baseList = SampleData.getConcerns();
                displayedList.clear();
                displayedList.addAll(baseList);
                adapter.notifyDataSetChanged();
                binding.tvEmptyState.setVisibility(displayedList.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void setupFilterChips() {
        binding.chipAll.setOnClickListener(v -> filter("all"));
        binding.chipInProgress.setOnClickListener(v -> filter("In Progress"));
        binding.chipPending.setOnClickListener(v -> filter("Pending"));
        binding.chipCompleted.setOnClickListener(v -> filter("Completed"));
    }

    private void filter(String status) {
        displayedList.clear();
        if ("all".equalsIgnoreCase(status)) {
            displayedList.addAll(baseList);
        } else {
            for (RepairConcern c : baseList) {
                if (status.equalsIgnoreCase(c.getStatus())) {
                    displayedList.add(c);
                }
            }
        }
        adapter.notifyDataSetChanged();
        binding.tvEmptyState.setVisibility(displayedList.isEmpty() ? View.VISIBLE : View.GONE);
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
