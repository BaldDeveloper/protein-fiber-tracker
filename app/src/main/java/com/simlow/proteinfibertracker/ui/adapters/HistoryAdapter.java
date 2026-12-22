package com.simlow.proteinfibertracker.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.simlow.proteinfibertracker.R;
import com.simlow.proteinfibertracker.model.DailyLogEntry;
import com.simlow.proteinfibertracker.model.DailySummary;
import com.simlow.proteinfibertracker.ui.UiUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** One row per logged date with that day's totals versus the current goals. */
public final class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    public static final class DayRow {
        private final String date;
        private final DailySummary summary;
        private final List<DailyLogEntry> entries;

        public DayRow(@NonNull String date, @NonNull DailySummary summary,
                      @NonNull List<DailyLogEntry> entries) {
            this.date = date;
            this.summary = summary;
            this.entries = Collections.unmodifiableList(new ArrayList<>(entries));
        }

        @NonNull public String getDate() { return date; }
        @NonNull public DailySummary getSummary() { return summary; }
        @NonNull public List<DailyLogEntry> getEntries() { return entries; }
    }

    public interface OnDayClickListener {
        void onDayClick(@NonNull DayRow row);
    }

    private final OnDayClickListener listener;
    private List<DayRow> rows = Collections.emptyList();

    public HistoryAdapter(@NonNull OnDayClickListener listener) {
        this.listener = listener;
    }

    public void setRows(@NonNull List<DayRow> newRows) {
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
        DayRow row = rows.get(position);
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
