package com.fixfinder.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.fixfinder.app.R;
import com.fixfinder.app.models.RepairConcern;
import java.util.List;

public class ConcernAdapter extends RecyclerView.Adapter<ConcernAdapter.ViewHolder> {

    public interface OnConcernClickListener {
        void onConcernClick(RepairConcern concern);
    }

    private final List<RepairConcern> concerns;
    private final OnConcernClickListener listener;

    public ConcernAdapter(List<RepairConcern> concerns, OnConcernClickListener listener) {
        this.concerns = concerns;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_concern, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RepairConcern c = concerns.get(position);
        holder.tvConcernCode.setText(c.getConcernCode() != null ? c.getConcernCode() : "#RC-100" + (position + 1));
        holder.tvConcernTitle.setText(c.getConcernTitle());
        holder.tvProviderName.setText("Provider: " + (c.getProviderName() != null ? c.getProviderName() : "General Request"));
        holder.tvDescription.setText(c.getDescription());
        holder.tvStatus.setText(c.getStatus() != null ? c.getStatus() : "Pending");
        holder.tvDate.setText("Submitted recently");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onConcernClick(c);
        });
        holder.btnViewDetails.setOnClickListener(v -> {
            if (listener != null) listener.onConcernClick(c);
        });
    }

    @Override
    public int getItemCount() {
        return concerns != null ? concerns.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvConcernCode;
        TextView tvConcernTitle;
        TextView tvProviderName;
        TextView tvDescription;
        TextView tvStatus;
        TextView tvDate;
        TextView btnViewDetails;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvConcernCode = itemView.findViewById(R.id.tvConcernCode);
            tvConcernTitle = itemView.findViewById(R.id.tvConcernTitle);
            tvProviderName = itemView.findViewById(R.id.tvProviderName);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }
    }
}
