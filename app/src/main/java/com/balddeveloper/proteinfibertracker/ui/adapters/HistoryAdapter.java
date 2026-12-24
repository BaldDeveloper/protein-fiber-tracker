package com.balddeveloper.proteinfibertracker.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.balddeveloper.proteinfibertracker.R;
import com.balddeveloper.proteinfibertracker.model.DailySummary;
import com.balddeveloper.proteinfibertracker.model.DayLog;
import com.balddeveloper.proteinfibertracker.ui.UiUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** One row per logged date with that day's totals versus the current goals. */
public final class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    public interface OnDayClickListener {
        void onDayClick(@NonNull DayLog day);
    }

    private final OnDayClickListener listener;
    private List<DayLog> rows = Collections.emptyList();

    public HistoryAdapter(@NonNull OnDayClickListener listener) {
        this.listener = listener;
    }

    public void setRows(@NonNull List<DayLog> newRows) {
        rows = new ArrayList<>(newRows);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history_day, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        DayLog row = rows.get(position);
        DailySummary summary = row.getSummary();
        holder.date.setText(row.getDate());
        holder.totals.setText(holder.itemView.getContext().getString(R.string.history_row_totals,
                UiUtils.formatGrams(summary.getProteinConsumedG()), UiUtils.formatGrams(summary.getProteinGoalG()),
                UiUtils.formatGrams(summary.getFiberConsumedG()), UiUtils.formatGrams(summary.getFiberGoalG())));
        holder.itemView.setOnClickListener(v -> listener.onDayClick(row));
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static final class HistoryViewHolder extends RecyclerView.ViewHolder {
        final TextView date;
        final TextView totals;

        HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            date = itemView.findViewById(R.id.history_date);
            totals = itemView.findViewById(R.id.history_totals);
        }
    }
}
