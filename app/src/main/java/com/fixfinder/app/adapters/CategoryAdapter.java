package com.fixfinder.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.fixfinder.app.R;
import com.fixfinder.app.models.ServiceCategory;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(ServiceCategory category);
    }

    private final List<ServiceCategory> categories;
    private final OnCategoryClickListener listener;

    public CategoryAdapter(List<ServiceCategory> categories, OnCategoryClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ServiceCategory category = categories.get(position);
        holder.tvCategoryName.setText(category.getCategoryName());
        holder.tvDescription.setText(category.getDescription());
        holder.ivIcon.setImageResource(getCategoryIcon(category.getIconKey()));
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onCategoryClick(category);
        });
    }

    @Override
    public int getItemCount() {
        return categories != null ? categories.size() : 0;
    }

    private int getCategoryIcon(String iconKey) {
        if (iconKey == null) return R.drawable.ic_tools;
        switch (iconKey.toLowerCase()) {
            case "phone": return R.drawable.ic_phone_repair;
            case "laptop": return R.drawable.ic_laptop_repair;
            case "appliance": return R.drawable.ic_appliance_repair;
            case "motorcycle": return R.drawable.ic_motorcycle_repair;
            case "plumbing": return R.drawable.ic_plumbing;
            case "electrical": return R.drawable.ic_electrical;
            case "car": return R.drawable.ic_car_repair;
            default: return R.drawable.ic_tools;
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvCategoryName;
        TextView tvDescription;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivIcon);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvDescription = itemView.findViewById(R.id.tvDescription);
        }
    }
}
