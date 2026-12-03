package com.fixfinder.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.fixfinder.app.R;
import com.fixfinder.app.models.ServiceProvider;
import java.util.List;
import java.util.Locale;

public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteAdapter.ViewHolder> {

    public interface OnFavoriteActionListener {
        void onProviderClick(ServiceProvider provider);
        void onRemoveFavorite(ServiceProvider provider);
    }

    private final List<ServiceProvider> favorites;
    private final OnFavoriteActionListener listener;

    public FavoriteAdapter(List<ServiceProvider> favorites, OnFavoriteActionListener listener) {
        this.favorites = favorites;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_favorite, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ServiceProvider p = favorites.get(position);
        holder.tvProviderName.setText(p.getProviderName());
        holder.tvCategory.setText(p.getDescription());
        holder.tvRating.setText(String.format(Locale.getDefault(), "%.1f (%d)", p.getAverageRating(), p.getReviewCount()));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onProviderClick(p);
        });
        holder.btnRemoveFavorite.setOnClickListener(v -> {
            if (listener != null) listener.onRemoveFavorite(p);
        });
    }

    @Override
    public int getItemCount() {
        return favorites != null ? favorites.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvProviderName;
        TextView tvCategory;
        TextView tvRating;
        ImageButton btnRemoveFavorite;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProviderName = itemView.findViewById(R.id.tvProviderName);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvRating = itemView.findViewById(R.id.tvRating);
            btnRemoveFavorite = itemView.findViewById(R.id.btnRemoveFavorite);
        }
    }
}
