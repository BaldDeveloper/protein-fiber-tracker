package com.balddeveloper.proteinfibertracker.ui.today;

import android.os.Bundle;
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

import com.balddeveloper.proteinfibertracker.R;
import com.balddeveloper.proteinfibertracker.data.FoodRepository;
import com.balddeveloper.proteinfibertracker.model.DailyLogEntry;
import com.balddeveloper.proteinfibertracker.model.DayLog;
import com.balddeveloper.proteinfibertracker.ui.AppViewModelFactory;
import com.balddeveloper.proteinfibertracker.ui.UiUtils;
import com.balddeveloper.proteinfibertracker.ui.adapters.LogAdapter;

/** Today's log with remaining protein/fiber and per-item +/-/remove controls. */
public class LogFragment extends Fragment implements LogAdapter.OnLogActionListener {

    private TodayViewModel viewModel;
    private LogAdapter adapter;
    private View summaryCard;
    private TextView dateText;
    private TextView unknownItemsText;
    private View emptyText;
    private boolean catalogReady;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_log, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        catalogReady = !UiUtils.showCatalogErrorIfNeeded(view, FoodRepository.getInstance(requireContext()));
        if (!catalogReady) {
            return;
        }
        viewModel = new ViewModelProvider(requireActivity(),
                new AppViewModelFactory(requireContext())).get(TodayViewModel.class);
        summaryCard = view.findViewById(R.id.summary);
        dateText = view.findViewById(R.id.date_text);
        unknownItemsText = view.findViewById(R.id.unknown_items_text);
        emptyText = view.findViewById(R.id.empty_text);

        adapter = new LogAdapter(this);
        RecyclerView list = view.findViewById(R.id.log_list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);

        viewModel.getToday().observe(getViewLifecycleOwner(), this::render);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (catalogReady) {
            viewModel.refresh();
        }
    }

    @Override
    public void onIncrease(@NonNull DailyLogEntry entry) {
        viewModel.addServing(entry.getFood().getId());
    }

    @Override
    public void onDecrease(@NonNull DailyLogEntry entry) {
        viewModel.removeServing(entry.getFood().getId());
    }

    @Override
    public void onRemove(@NonNull DailyLogEntry entry) {
        viewModel.removeFood(entry.getFood().getId());
    }

    private void render(@NonNull DayLog day) {
        UiUtils.bindSummaryCard(summaryCard, day.getSummary());
        dateText.setText(day.getDate());
        adapter.setEntries(day.getEntries());
        emptyText.setVisibility(day.getEntries().isEmpty() ? View.VISIBLE : View.GONE);
        int unknown = day.getUnknownItemCount();
        unknownItemsText.setVisibility(unknown > 0 ? View.VISIBLE : View.GONE);
        if (unknown > 0) {
            unknownItemsText.setText(getString(R.string.unknown_items_note, unknown));
        }
    }
}
