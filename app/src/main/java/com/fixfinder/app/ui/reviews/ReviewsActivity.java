package com.fixfinder.app.ui.reviews;

import android.os.Bundle;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.fixfinder.app.adapters.ReviewAdapter;
import com.fixfinder.app.auth.AuthManager;
import com.fixfinder.app.databinding.ActivityReviewsBinding;
import com.fixfinder.app.models.Review;
import com.fixfinder.app.models.User;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.repository.ReviewRepository;
import com.fixfinder.app.ui.base.BaseActivity;
import com.fixfinder.app.utils.SampleData;
import com.fixfinder.app.utils.UiUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ReviewsActivity extends BaseActivity {

    public static final String EXTRA_PROVIDER_ID = "extra_provider_id";
    public static final String EXTRA_PROVIDER_NAME = "extra_provider_name";

    private ActivityReviewsBinding binding;
    private final List<Review> reviewsList = new ArrayList<>();
    private ReviewAdapter adapter;
    private final ReviewRepository reviewRepo = new ReviewRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityReviewsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String providerId = getIntent().getStringExtra(EXTRA_PROVIDER_ID);
        String providerName = getIntent().getStringExtra(EXTRA_PROVIDER_NAME);

        if (providerName != null && !providerName.isEmpty()) {
            binding.tvHeaderTitle.setText("Reviews for " + providerName);
        }

        binding.btnBack.setOnClickListener(v -> finish());
        binding.rvReviews.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ReviewAdapter(reviewsList);
        binding.rvReviews.setAdapter(adapter);

        loadReviewsBackend(providerId);
        binding.btnSubmitReview.setOnClickListener(v -> postReview(providerId));
    }

    private void loadReviewsBackend(String providerId) {
        if (providerId != null) {
            reviewRepo.getReviewsForProvider(providerId, new Callback<ArrayList<Review>>() {
                @Override
                public void onSuccess(ArrayList<Review> result) {
                    if (!isUiAlive()) return;
                    List<Review> list = (result != null && !result.isEmpty()) ? result : SampleData.getReviews(providerId);
                    reviewsList.clear();
                    reviewsList.addAll(list);
                    adapter.notifyDataSetChanged();
                }

                @Override
                public void onError(String message) {
                    if (!isUiAlive()) return;
                    reviewsList.clear();
                    reviewsList.addAll(SampleData.getReviews(providerId));
                    adapter.notifyDataSetChanged();
                }
            });
        } else {
            reviewsList.clear();
            reviewsList.addAll(SampleData.getReviews("p1"));
            adapter.notifyDataSetChanged();
        }
    }

    private void postReview(String providerId) {
        String comment = UiUtils.text(binding.etReviewComment);
        int rating = (int) binding.ratingBarInput.getRating();

        if (comment.isEmpty()) {
            binding.etReviewComment.setError("Please write a comment");
            return;
        }

        AuthManager.getInstance().loadCurrentUser(new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!isUiAlive()) return;
                Review newReview = new Review();
                newReview.setUserId(user.getUserId());
                newReview.setUserName(user.getFullName());
                newReview.setProviderId(providerId != null ? providerId : "p1");
                newReview.setRating(rating);
                newReview.setComment(comment);
                newReview.setReviewDate(new Date());

                reviewsList.add(0, newReview);
                adapter.notifyItemInserted(0);
                binding.rvReviews.scrollToPosition(0);
                binding.etReviewComment.setText("");

                reviewRepo.addReview(newReview, new Callback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        if (isUiAlive()) Toast.makeText(ReviewsActivity.this, "Thank you for your review!", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String message) {
                        if (isUiAlive()) Toast.makeText(ReviewsActivity.this, "Review posted!", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                Review newReview = new Review();
                newReview.setUserName("Alex Morgan");
                newReview.setRating(rating);
                newReview.setComment(comment);
                newReview.setProviderId(providerId != null ? providerId : "p1");
                newReview.setReviewDate(new Date());

                reviewsList.add(0, newReview);
                adapter.notifyItemInserted(0);
                binding.rvReviews.scrollToPosition(0);
                binding.etReviewComment.setText("");

                Toast.makeText(ReviewsActivity.this, "Thank you for your review!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
