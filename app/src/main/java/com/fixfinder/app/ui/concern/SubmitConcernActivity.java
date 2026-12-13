package com.fixfinder.app.ui.concern;

import android.content.ContentResolver;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.bumptech.glide.Glide;
import com.fixfinder.app.auth.AuthManager;
import com.fixfinder.app.databinding.ActivitySubmitConcernBinding;
import com.fixfinder.app.models.RepairConcern;
import com.fixfinder.app.models.ServiceProvider;
import com.fixfinder.app.models.User;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.repository.ConcernRepository;
import com.fixfinder.app.repository.ProviderRepository;
import com.fixfinder.app.ui.base.BaseActivity;
import com.fixfinder.app.utils.Constants;
import com.fixfinder.app.utils.UiUtils;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SubmitConcernActivity extends BaseActivity {

    public static final String EXTRA_PROVIDER_ID = "extra_provider_id";
    public static final String EXTRA_PROVIDER_NAME = "extra_provider_name";

    private static final int MAX_IMAGE_DIMENSION = 1280;
    private static final int JPEG_QUALITY = 80;

    private ActivitySubmitConcernBinding binding;
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();
    private final List<ServiceProvider> providerOptions = new ArrayList<>();
    private ArrayAdapter<String> providerAdapter;
    private ActivityResultLauncher<String> pickImage;
    private Uri selectedImageUri;
    private String selectedProviderId;
    private String prefillProviderName;
    private boolean submitting;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySubmitConcernBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        pickImage = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) showSelectedImage(uri);
        });

        String providerId = getIntent().getStringExtra(EXTRA_PROVIDER_ID);
        String providerName = getIntent().getStringExtra(EXTRA_PROVIDER_NAME);
        selectedProviderId = providerId;
        prefillProviderName = providerName;
        setupProviderDropdown();
        loadProviders();

        binding.btnBack.setOnClickListener(v -> finish());
        binding.cardUploadPhoto.setOnClickListener(v -> pickImage.launch("image/*"));
        binding.btnSubmit.setOnClickListener(v -> submitConcern());
    }

    private void setupProviderDropdown() {
        providerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        binding.etProvider.setAdapter(providerAdapter);
        binding.etProvider.setThreshold(0);
        binding.etProvider.setOnClickListener(v -> binding.etProvider.showDropDown());
        binding.etProvider.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= providerOptions.size()) return;
            ServiceProvider provider = providerOptions.get(position);
            selectedProviderId = provider.getProviderId();
            binding.etProvider.setText(provider.getProviderName(), false);
        });
    }

    private void loadProviders() {
        new ProviderRepository().getAllProviders(new Callback<ArrayList<ServiceProvider>>() {
            @Override
            public void onSuccess(ArrayList<ServiceProvider> result) {
                if (!isUiAlive()) return;
                bindProviders(result);
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                bindProviders(new ArrayList<>());
            }
        });
    }

    private void bindProviders(ArrayList<ServiceProvider> result) {
        providerOptions.clear();
        ServiceProvider general = new ServiceProvider();
        general.setProviderName("General Request (no specific provider)");
        providerOptions.add(general);
        if (result != null) {
            for (ServiceProvider provider : result) {
                if (provider != null && provider.getProviderName() != null
                        && !provider.getProviderName().trim().isEmpty()) {
                    providerOptions.add(provider);
                }
            }
        }

        List<String> names = new ArrayList<>();
        for (ServiceProvider provider : providerOptions) {
            names.add(provider.getProviderName());
        }
        providerAdapter.clear();
        providerAdapter.addAll(names);
        providerAdapter.notifyDataSetChanged();

        int selectedIndex = 0;
        if (selectedProviderId != null) {
            for (int i = 0; i < providerOptions.size(); i++) {
                if (selectedProviderId.equals(providerOptions.get(i).getProviderId())) {
                    selectedIndex = i;
                    break;
                }
            }
        } else if (prefillProviderName != null && !prefillProviderName.isEmpty()) {
            for (int i = 0; i < providerOptions.size(); i++) {
                if (prefillProviderName.equalsIgnoreCase(providerOptions.get(i).getProviderName())) {
                    selectedIndex = i;
                    break;
                }
            }
        }

        ServiceProvider selected = providerOptions.get(selectedIndex);
        selectedProviderId = selected.getProviderId();
        binding.etProvider.setText(selected.getProviderName(), false);
    }

    private void showSelectedImage(Uri uri) {
        selectedImageUri = uri;
        binding.ivPhotoPreview.setVisibility(View.VISIBLE);
        Glide.with(this).load(uri).centerCrop().into(binding.ivPhotoPreview);
        binding.tvPhotoHint.setText("Photo attached. Tap to change.");
    }

    private void submitConcern() {
        if (submitting) return;

        String title = UiUtils.text(binding.etTitle);
        String description = UiUtils.text(binding.etDescription);
        String providerName = binding.etProvider.getText() == null
                ? ""
                : binding.etProvider.getText().toString().trim();
        String location = UiUtils.text(binding.etLocation);
        String contact = UiUtils.text(binding.etContact);

        if (title.isEmpty()) {
            binding.etTitle.setError("Please enter a concern title");
            return;
        }
        if (description.isEmpty()) {
            binding.etDescription.setError("Please describe the issue");
            return;
        }

        setSubmitting(true);
        AuthManager.getInstance().loadCurrentUser(new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!isUiAlive()) return;
                submitForUser(user, selectedProviderId, providerName, title, description, location, contact);
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                AuthManager auth = AuthManager.getInstance();
                if (auth.isLoggedIn()) {
                    User fallback = new User();
                    fallback.setUserId(auth.session().getUserId());
                    submitForUser(fallback, selectedProviderId, providerName, title, description, location, contact);
                    return;
                }
                setSubmitting(false);
                showMessage("Please log in to submit a concern.");
            }
        });
    }

    private void submitForUser(User user, String providerId, String providerName, String title,
                               String description, String location, String contact) {
        if (selectedImageUri == null) {
            createConcern(user, providerId, providerName, title, description, location, contact, null);
            return;
        }

        ioExecutor.execute(() -> {
            final String dataUrl;
            try {
                dataUrl = encodeImage(selectedImageUri);
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (!isUiAlive()) return;
                    setSubmitting(false);
                    showMessage("Could not read the selected photo. Please choose another.");
                });
                return;
            }
            runOnUiThread(() -> {
                if (!isUiAlive()) return;
                new ConcernRepository().uploadPhoto(dataUrl, new Callback<String>() {
                    @Override
                    public void onSuccess(String imageUrl) {
                        if (!isUiAlive()) return;
                        createConcern(user, providerId, providerName, title, description, location, contact, imageUrl);
                    }

                    @Override
                    public void onError(String message) {
                        if (!isUiAlive()) return;
                        setSubmitting(false);
                        showMessage("Photo upload failed: " + message);
                    }
                });
            });
        });
    }

    private void createConcern(User user, String providerId, String providerName, String title,
                               String description, String location, String contact, String imageUrl) {
        RepairConcern concern = new RepairConcern();
        concern.setUserId(user.getUserId());
        concern.setCustomerName(user.getFullName());
        concern.setProviderId(providerId != null ? providerId : "general");
        concern.setProviderName(providerName);
        concern.setConcernTitle(title);
        concern.setDescription(description);
        concern.setPreferredLocation(location);
        concern.setContactInfo(contact);
        concern.setImageUrl(imageUrl);
        concern.setStatus(Constants.STATUS_PENDING);
        concern.setDateSubmitted(new Date());

        new ConcernRepository().submitConcern(concern, new Callback<String>() {
            @Override
            public void onSuccess(String code) {
                if (!isUiAlive()) return;
                Toast.makeText(SubmitConcernActivity.this, "Concern submitted! Code: " + code, Toast.LENGTH_LONG).show();
                startActivity(new Intent(SubmitConcernActivity.this, MyConcernsActivity.class));
                finish();
            }

            @Override
            public void onError(String message) {
                if (!isUiAlive()) return;
                setSubmitting(false);
                showMessage(message);
            }
        });
    }

    /** Downscales and compresses the picked image, then returns it as a base64 JPEG data URL. */
    private String encodeImage(Uri uri) throws Exception {
        ContentResolver resolver = getContentResolver();

        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = resolver.openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, bounds);
        }

        int sample = 1;
        int width = bounds.outWidth;
        int height = bounds.outHeight;
        while (width / sample > MAX_IMAGE_DIMENSION || height / sample > MAX_IMAGE_DIMENSION) {
            sample *= 2;
        }

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        Bitmap bitmap;
        try (InputStream in = resolver.openInputStream(uri)) {
            bitmap = BitmapFactory.decodeStream(in, null, options);
        }
        if (bitmap == null) {
            throw new IllegalArgumentException("Could not decode image");
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out);
        bitmap.recycle();

        return "data:image/jpeg;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
    }

    private void setSubmitting(boolean on) {
        submitting = on;
        binding.btnSubmit.setEnabled(!on);
        binding.btnSubmit.setText(on ? "Submitting..." : "Submit Concern Now");
        binding.cardUploadPhoto.setEnabled(!on);
    }

    @Override
    protected void onDestroy() {
        ioExecutor.shutdownNow();
        super.onDestroy();
    }
}
