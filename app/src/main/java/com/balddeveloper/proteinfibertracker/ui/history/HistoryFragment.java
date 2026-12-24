package com.balddeveloper.proteinfibertracker.ui.history;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.balddeveloper.proteinfibertracker.R;
import com.balddeveloper.proteinfibertracker.data.FoodRepository;
import com.balddeveloper.proteinfibertracker.model.DailyLogEntry;
import com.balddeveloper.proteinfibertracker.model.DailySummary;
import com.balddeveloper.proteinfibertracker.model.DayLog;
import com.balddeveloper.proteinfibertracker.ui.AppViewModelFactory;
import com.balddeveloper.proteinfibertracker.ui.UiUtils;
import com.balddeveloper.proteinfibertracker.ui.adapters.HistoryAdapter;

/** Past days with their totals; tap a day to see the foods logged. Compares against the current goals. */
public class HistoryFragment extends Fragment {

    private static final String TAG = "HistoryFragment";
    private static final int LOAD_MORE_THRESHOLD = 5;
    private HistoryViewModel viewModel;
    private HistoryAdapter adapter;
    private TextView emptyText;
    private boolean catalogReady;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        catalogReady = !UiUtils.showCatalogErrorIfNeeded(view, FoodRepository.getInstance(requireContext()));
        if (!catalogReady) {
            return;
        }
        viewModel = new ViewModelProvider(this, new AppViewModelFactory(requireContext()))
                .get(HistoryViewModel.class);
        emptyText = view.findViewById(R.id.empty_text);

        adapter = new HistoryAdapter(this::showDayDetails);
        RecyclerView list = view.findViewById(R.id.history_list);
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        list.setLayoutManager(layoutManager);
        list.setAdapter(adapter);
        list.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                HistoryViewModel.State current = viewModel.getState().getValue();
                if (dy > 0 && current != null && current.hasMore()
                        && layoutManager.findLastVisibleItemPosition()
                        >= adapter.getItemCount() - LOAD_MORE_THRESHOLD) {
                    viewModel.loadMore();
                }
            }
        });

        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (catalogReady) {
            viewModel.refresh();
        }
    }

    private void render(@NonNull HistoryViewModel.State state) {
        if (state.getError() != null) {
            Log.e(TAG, "Unable to load history", state.getError());
            emptyText.setText(R.string.history_load_error);
            emptyText.setVisibility(View.VISIBLE);
            return;
        }
        adapter.setRows(state.getDays());
        if (state.isLoading()) {
            emptyText.setText(R.string.history_loading);
            emptyText.setVisibility(View.VISIBLE);
        } else {
            emptyText.setText(R.string.history_empty);
            emptyText.setVisibility(state.getDays().isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    private void showDayDetails(@NonNull DayLog row) {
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
        if (row.getUnknownItemCount() > 0) {
            message.append('\n').append(getString(R.string.unknown_items_note, row.getUnknownItemCount()));
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(row.getDate())
                .setMessage(message.toString())
                .setPositiveButton(R.string.action_close, null)
                .show();
    }
}
