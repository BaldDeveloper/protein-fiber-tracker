package com.simlow.proteinfibertracker.ui.today;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.simlow.proteinfibertracker.R;
import com.simlow.proteinfibertracker.data.DatabaseHelper;
import com.simlow.proteinfibertracker.data.FoodRepository;
import com.simlow.proteinfibertracker.model.DailyLogEntry;
import com.simlow.proteinfibertracker.model.SummaryCalculator;
import com.simlow.proteinfibertracker.ui.UiUtils;
import com.simlow.proteinfibertracker.ui.adapters.LogAdapter;

import java.time.LocalDate;
import java.util.List;

/** Today's log with remaining protein/fiber and per-item +/-/remove controls. */
public class LogFragment extends Fragment implements LogAdapter.OnLogActionListener {

    private DatabaseHelper database;
    private FoodRepository foodRepository;
    private LogAdapter adapter;
    private View summaryCard;
    private TextView dateText;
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
        database = DatabaseHelper.getInstance(requireContext());
        foodRepository = FoodRepository.getInstance(requireContext());
        catalogReady = !UiUtils.showCatalogErrorIfNeeded(view, foodRepository);
        if (!catalogReady) {
            return;
        }
        summaryCard = view.findViewById(R.id.summary);
        dateText = view.findViewById(R.id.date_text);
        emptyText = view.findViewById(R.id.empty_text);

        adapter = new LogAdapter(this);
        RecyclerView list = view.findViewById(R.id.log_list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (catalogReady) {
            refresh();
        }
    }

    @Override
    public void onIncrease(@NonNull DailyLogEntry entry) {
        database.incrementFoodServing(LocalDate.now().toString(), entry.getFood().getId());
        refresh();
    }

    @Override
    public void onDecrease(@NonNull DailyLogEntry entry) {
        database.decrementFoodServing(LocalDate.now().toString(), entry.getFood().getId());
        refresh();
    }

    @Override
    public void onRemove(@NonNull DailyLogEntry entry) {
        database.removeFood(LocalDate.now().toString(), entry.getFood().getId());
        refresh();
    }

    private void refresh() {
        String today = LocalDate.now().toString();
        List<DailyLogEntry> entries = SummaryCalculator.buildEntries(
                database.getLogForDate(today), foodRepository.getFoodsById());
        double[] goals = database.getDailyGoals();
        UiUtils.bindSummaryCard(summaryCard,
                SummaryCalculator.calculateRemainingMacros(entries, goals[0], goals[1]));
        dateText.setText(today);
        adapter.setEntries(entries);
        emptyText.setVisibility(entries.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
