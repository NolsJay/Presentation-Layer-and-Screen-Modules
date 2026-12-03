package com.fixfinder.app.ui.provider;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.fixfinder.app.adapters.ReviewAdapter;
import com.fixfinder.app.auth.AuthManager;
import com.fixfinder.app.databinding.ActivityProviderDetailsBinding;
import com.fixfinder.app.models.Review;
import com.fixfinder.app.models.ServiceProvider;
import com.fixfinder.app.models.User;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.repository.FavoriteRepository;
import com.fixfinder.app.repository.ProviderRepository;
import com.fixfinder.app.repository.ReviewRepository;
import com.fixfinder.app.ui.base.BaseActivity;
import com.fixfinder.app.ui.concern.SubmitConcernActivity;
import com.fixfinder.app.ui.reviews.ReviewsActivity;
import com.fixfinder.app.utils.SampleData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProviderDetailsActivity extends BaseActivity {

    public static final String EXTRA_PROVIDER_ID = "extra_provider_id";

    private ActivityProviderDetailsBinding binding;
    private ServiceProvider provider;
    private String providerId;
    private boolean isFavorite = false;
    private final FavoriteRepository favoriteRepo = new FavoriteRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProviderDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        providerId = getIntent().getStringExtra(EXTRA_PROVIDER_ID);
        provider = findSampleProvider(providerId);

        binding.btnBack.setOnClickListener(v -> finish());
        loadProviderBackend();
        setupListeners();
    }

    private ServiceProvider findSampleProvider(String id) {
        List<ServiceProvider> list = SampleData.getProviders();
        if (id != null) {
            for (ServiceProvider p : list) {
                if (id.equals(p.getProviderId())) return p;
            }
        }
        return list.get(0);
    }

    private void loadProviderBackend() {
        if (providerId != null) {
            new ProviderRepository().getProviderById(providerId, new Callback<ServiceProvider>() {
                @Override
                public void onSuccess(ServiceProvider result) {
                    if (!isUiAlive() || result == null) return;
                    provider = result;
                    displayProviderDetails();
                }

                @Override
                public void onError(String message) {
                    if (!isUiAlive()) return;
                    displayProviderDetails();
                }
            });
        } else {
            displayProviderDetails();
        }

        checkFavoriteStatus();
        loadReviewsBackend();
    }

    private void checkFavoriteStatus() {
        AuthManager.getInstance().loadCurrentUser(new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!isUiAlive() || user == null || providerId == null) return;
                favoriteRepo.isFavorite(user.getUserId(), providerId, new Callback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean result) {
                        if (!isUiAlive()) return;
                        isFavorite = Boolean.TRUE.equals(result);
                    }

                    @Override
                    public void onError(String message) { }
                });
            }

            @Override
            public void onError(String message) { }
        });
    }

    private void loadReviewsBackend() {
        binding.rvReviews.setLayoutManager(new LinearLayoutManager(this));
        if (providerId != null) {
            new ReviewRepository().getReviewsForProvider(providerId, new Callback<ArrayList<Review>>() {
                @Override
                public void onSuccess(ArrayList<Review> result) {
                    if (!isUiAlive()) return;
                    List<Review> list = (result != null && !result.isEmpty()) ? result : SampleData.getReviews(providerId);
                    binding.rvReviews.setAdapter(new ReviewAdapter(list));
                }

                @Override
                public void onError(String message) {
                    if (!isUiAlive()) return;
                    binding.rvReviews.setAdapter(new ReviewAdapter(SampleData.getReviews(providerId)));
                }
            });
        } else {
            binding.rvReviews.setAdapter(new ReviewAdapter(SampleData.getReviews("p1")));
        }
    }

    private void displayProviderDetails() {
        binding.tvProviderName.setText(provider.getProviderName());
        binding.tvDescription.setText(provider.getDescription());
        binding.tvLocation.setText(provider.getLocation());
        binding.tvOperatingHours.setText("Operating Hours: " + (provider.getOperatingHours() != null ? provider.getOperatingHours() : "8:00 AM - 6:00 PM"));
        binding.tvRating.setText(String.format(Locale.getDefault(), "%.1f (%d reviews)", provider.getAverageRating(), provider.getReviewCount()));
        binding.ivVerified.setVisibility(provider.isVerified() ? View.VISIBLE : View.GONE);
        binding.btnCall.setText("Call Provider (" + (provider.getContactNumber() != null ? provider.getContactNumber() : "Contact") + ")");
    }

    private void setupListeners() {
        binding.btnCall.setOnClickListener(v -> {
            String phone = provider.getContactNumber() != null ? provider.getContactNumber() : "+1 (555) 234-5678";
            Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone));
            startActivity(dialIntent);
        });

        binding.btnFavorite.setOnClickListener(v -> toggleFavorite());

        binding.btnViewAllReviews.setOnClickListener(v -> {
            Intent intent = new Intent(this, ReviewsActivity.class);
            intent.putExtra(ReviewsActivity.EXTRA_PROVIDER_ID, provider.getProviderId());
            intent.putExtra(ReviewsActivity.EXTRA_PROVIDER_NAME, provider.getProviderName());
            startActivity(intent);
        });

        binding.btnSubmitConcern.setOnClickListener(v -> {
            Intent intent = new Intent(this, SubmitConcernActivity.class);
            intent.putExtra(SubmitConcernActivity.EXTRA_PROVIDER_ID, provider.getProviderId());
            intent.putExtra(SubmitConcernActivity.EXTRA_PROVIDER_NAME, provider.getProviderName());
            startActivity(intent);
        });
    }

    private void toggleFavorite() {
        AuthManager.getInstance().loadCurrentUser(new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!isUiAlive() || user == null || providerId == null) return;
                if (isFavorite) {
                    favoriteRepo.removeFavorite(user.getUserId(), providerId, new Callback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            if (!isUiAlive()) return;
                            isFavorite = false;
                            Toast.makeText(ProviderDetailsActivity.this, "Removed from Favorites", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(String message) {
                            if (isUiAlive()) Toast.makeText(ProviderDetailsActivity.this, message, Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    favoriteRepo.addFavorite(user.getUserId(), providerId, new Callback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            if (!isUiAlive()) return;
                            isFavorite = true;
                            Toast.makeText(ProviderDetailsActivity.this, "Saved to Favorites", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(String message) {
                            if (isUiAlive()) Toast.makeText(ProviderDetailsActivity.this, message, Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }

            @Override
            public void onError(String message) {
                if (isUiAlive()) {
                    isFavorite = !isFavorite;
                    Toast.makeText(ProviderDetailsActivity.this, isFavorite ? "Saved to Favorites" : "Removed from Favorites", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
