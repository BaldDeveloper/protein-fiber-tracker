package com.simlow.proteinfibertracker.ui.history;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.database.sqlite.SQLiteException;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.simlow.proteinfibertracker.R;
import com.simlow.proteinfibertracker.data.DatabaseHelper;
import com.simlow.proteinfibertracker.data.FoodRepository;
import com.simlow.proteinfibertracker.model.DailyLogEntry;
import com.simlow.proteinfibertracker.model.DailySummary;
import com.simlow.proteinfibertracker.model.FoodItem;
import com.simlow.proteinfibertracker.model.SummaryCalculator;
import com.simlow.proteinfibertracker.ui.UiUtils;
import com.simlow.proteinfibertracker.ui.adapters.HistoryAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Past days with their totals; tap a day to see the foods logged. Compares against the current goals. */
public class HistoryFragment extends Fragment {

    private static final String TAG = "HistoryFragment";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private DatabaseHelper database;
    private FoodRepository foodRepository;
    private HistoryAdapter adapter;
    private TextView emptyText;
    private boolean catalogReady;
    private int loadGeneration;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        database = DatabaseHelper.getInstance(requireContext());
        foodRepository = FoodRepository.getInstance(requireContext());
        catalogReady = !UiUtils.showCatalogErrorIfNeeded(view, foodRepository);
        if (!catalogReady) {
            return;
        }
        emptyText = view.findViewById(R.id.empty_text);

        adapter = new HistoryAdapter(this::showDayDetails);
        RecyclerView list = view.findViewById(R.id.history_list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!catalogReady) {
            return;
        }
        int generation = ++loadGeneration;
        adapter.setRows(Collections.emptyList());
        emptyText.setText(R.string.history_loading);
        emptyText.setVisibility(View.VISIBLE);
        executor.execute(() -> loadHistory(generation));
    }

    @Override
    public void onPause() {
        loadGeneration++;
        super.onPause();
    }

    @Override
    public void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }

    private void loadHistory(int generation) {
        try {
            double[] goals = database.getDailyGoals();
            Map<String, FoodItem> foods = foodRepository.getFoodsById();
            List<HistoryAdapter.DayRow> rows = new ArrayList<>();
            for (Map.Entry<String, Map<String, Integer>> day : database.getLogsByDate().entrySet()) {
                List<DailyLogEntry> entries = SummaryCalculator.buildEntries(day.getValue(), foods);
                rows.add(new HistoryAdapter.DayRow(day.getKey(),
                        SummaryCalculator.calculateRemainingMacros(entries, goals[0], goals[1]), entries));
            }
            mainHandler.post(() -> {
                if (generation != loadGeneration || getView() == null) {
                    return;
                }
                adapter.setRows(rows);
                emptyText.setText(R.string.history_empty);
                emptyText.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
            });
        } catch (SQLiteException e) {
            Log.e(TAG, "Unable to load history", e);
            mainHandler.post(() -> {
                if (generation == loadGeneration && getView() != null) {
                    emptyText.setText(R.string.history_load_error);
                    emptyText.setVisibility(View.VISIBLE);
                }
            });
        }
    }

    private void showDayDetails(@NonNull HistoryAdapter.DayRow row) {
        StringBuilder message = new StringBuilder();
        for (DailyLogEntry entry : row.getEntries()) {
            message.append(getString(R.string.history_detail_line,
                    entry.getFood().getName(), entry.getQuantity(),
                    UiUtils.formatGrams(entry.getTotalProteinG()),
                    UiUtils.formatGrams(entry.getTotalFiberG()))).append('\n');
        }
        DailySummary summary = row.getSummary();
        message.append('\n').append(getString(R.string.history_detail_total,
                UiUtils.formatGrams(summary.getProteinConsumedG()),
                UiUtils.formatGrams(summary.getFiberConsumedG())));

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(row.getDate())
                .setMessage(message.toString())
                .setPositiveButton(R.string.action_close, null)
                .show();
    }
}
