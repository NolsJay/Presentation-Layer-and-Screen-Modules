package com.fixfinder.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.fixfinder.app.R;
import com.fixfinder.app.models.ServiceProvider;
import java.util.List;
import java.util.Locale;

public class ProviderAdapter extends RecyclerView.Adapter<ProviderAdapter.ViewHolder> {

    public interface OnProviderClickListener {
        void onProviderClick(ServiceProvider provider);
    }

    private final List<ServiceProvider> providers;
    private final OnProviderClickListener listener;

    public ProviderAdapter(List<ServiceProvider> providers, OnProviderClickListener listener) {
        this.providers = providers;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_provider, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ServiceProvider p = providers.get(position);
        holder.tvProviderName.setText(p.getProviderName());
        holder.tvDescription.setText(p.getDescription());
        holder.tvLocation.setText(p.getLocation());
        holder.tvRating.setText(String.format(Locale.getDefault(), "%.1f (%d reviews)", p.getAverageRating(), p.getReviewCount()));
        holder.ivVerified.setVisibility(p.isVerified() ? View.VISIBLE : View.GONE);
        holder.tvStatus.setText(p.getStatus() != null && p.getStatus().equalsIgnoreCase("available") ? "Available" : "Unavailable");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onProviderClick(p);
        });
        holder.btnViewDetails.setOnClickListener(v -> {
            if (listener != null) listener.onProviderClick(p);
        });
    }

    @Override
    public int getItemCount() {
        return providers != null ? providers.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvProviderName;
        TextView tvDescription;
        TextView tvLocation;
        TextView tvRating;
        TextView tvStatus;
        TextView btnViewDetails;
        ImageView ivVerified;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProviderName = itemView.findViewById(R.id.tvProviderName);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
            ivVerified = itemView.findViewById(R.id.ivVerified);
        }
    }
}
