package com.balddeveloper.proteinfibertracker.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.balddeveloper.proteinfibertracker.R;
import com.balddeveloper.proteinfibertracker.model.DailyLogEntry;
import com.balddeveloper.proteinfibertracker.ui.UiUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Today's logged foods with per-item totals and +/-/remove actions. */
public final class LogAdapter extends RecyclerView.Adapter<LogAdapter.LogViewHolder> {

    public interface OnLogActionListener {
        void onIncrease(@NonNull DailyLogEntry entry);

        void onDecrease(@NonNull DailyLogEntry entry);

        void onRemove(@NonNull DailyLogEntry entry);
    }

    private final OnLogActionListener listener;
    private List<DailyLogEntry> entries = Collections.emptyList();

    public LogAdapter(@NonNull OnLogActionListener listener) {
        this.listener = listener;
    }

    public void setEntries(@NonNull List<DailyLogEntry> newEntries) {
        entries = new ArrayList<>(newEntries);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_log_entry, parent, false);
        return new LogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        DailyLogEntry entry = entries.get(position);
        holder.name.setText(entry.getFood().getName());
        holder.quantity.setText(holder.itemView.getContext().getString(R.string.log_quantity_portion,
                entry.getQuantity(), entry.getFood().getPortion()));
        holder.totals.setText(holder.itemView.getContext().getString(R.string.log_totals,
                UiUtils.formatGrams(entry.getTotalProteinG()), UiUtils.formatGrams(entry.getTotalFiberG())));
        UiUtils.loadFoodImage(holder.image, entry.getFood());
        holder.increase.setOnClickListener(v -> listener.onIncrease(entry));
        holder.decrease.setOnClickListener(v -> listener.onDecrease(entry));
        holder.remove.setOnClickListener(v -> listener.onRemove(entry));
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    static final class LogViewHolder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView name;
        final TextView quantity;
        final TextView totals;
        final View increase;
        final View decrease;
        final View remove;

        LogViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.log_image);
            name = itemView.findViewById(R.id.log_name);
            quantity = itemView.findViewById(R.id.log_quantity);
            totals = itemView.findViewById(R.id.log_totals);
            increase = itemView.findViewById(R.id.log_increase);
            decrease = itemView.findViewById(R.id.log_decrease);
            remove = itemView.findViewById(R.id.log_remove);
        }
    }
}
