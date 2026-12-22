package com.simlow.proteinfibertracker.ui.foods;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.simlow.proteinfibertracker.R;
import com.simlow.proteinfibertracker.data.DatabaseHelper;
import com.simlow.proteinfibertracker.data.FoodRepository;
import com.simlow.proteinfibertracker.model.DailyLogEntry;
import com.simlow.proteinfibertracker.model.DailySummary;
import com.simlow.proteinfibertracker.model.FoodItem;
import com.simlow.proteinfibertracker.model.SummaryCalculator;
import com.simlow.proteinfibertracker.ui.UiUtils;
import com.simlow.proteinfibertracker.ui.adapters.FoodGridAdapter;
import com.simlow.proteinfibertracker.ui.today.GoalsDialog;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Category chips + food grid; tapping a food adds one serving to today's log. */
public class FoodsFragment extends Fragment {

    private static final String STATE_CATEGORY = "selected_category";
    private static final int GRID_SPAN_COUNT = 2;

    private DatabaseHelper database;
    private FoodRepository foodRepository;
    private FoodGridAdapter adapter;
    private View summaryCard;
    private String selectedCategory;
    private boolean catalogReady;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_foods, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        database = DatabaseHelper.getInstance(requireContext());
        foodRepository = FoodRepository.getInstance(requireContext());
        catalogReady = !UiUtils.showCatalogErrorIfNeeded(view, foodRepository);
        if (!catalogReady) {
            return;
        }
        selectedCategory = savedInstanceState != null ? savedInstanceState.getString(STATE_CATEGORY) : null;

        summaryCard = view.findViewById(R.id.summary);
        view.findViewById(R.id.goals_button).setOnClickListener(v ->
                GoalsDialog.show(requireContext(), database, this::refreshSummaryAndBadges));

        adapter = new FoodGridAdapter(this::onFoodClicked);
        RecyclerView list = view.findViewById(R.id.food_list);
        list.setLayoutManager(new GridLayoutManager(requireContext(), GRID_SPAN_COUNT));
        list.setAdapter(adapter);

        setUpCategoryChips(view.findViewById(R.id.category_chips));
        showFoodsForSelectedCategory();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (catalogReady) {
            refreshSummaryAndBadges();
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_CATEGORY, selectedCategory);
    }

    private void setUpCategoryChips(@NonNull ChipGroup group) {
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        List<String> labels = new ArrayList<>();
        labels.add(null);
        labels.addAll(foodRepository.getCategories());
        for (String category : labels) {
            Chip chip = (Chip) inflater.inflate(R.layout.item_category_chip, group, false);
            chip.setId(View.generateViewId());
            chip.setText(category != null ? category : getString(R.string.label_all));
            chip.setTag(category);
            chip.setChecked(equalsNullable(category, selectedCategory));
            group.addView(chip);
        }
        group.setOnCheckedStateChangeListener((chipGroup, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            Chip checked = chipGroup.findViewById(checkedIds.get(0));
            selectedCategory = (String) checked.getTag();
            showFoodsForSelectedCategory();
        });
    }

    private void showFoodsForSelectedCategory() {
        List<FoodItem> visible = new ArrayList<>();
        for (FoodItem food : foodRepository.getFoods()) {
            if (selectedCategory == null || selectedCategory.equals(food.getCategory())) {
                visible.add(food);
            }
        }
        adapter.setFoods(visible);
    }

    private void onFoodClicked(@NonNull FoodItem food) {
        database.incrementFoodServing(LocalDate.now().toString(), food.getId());
        refreshSummaryAndBadges();
    }

    private void refreshSummaryAndBadges() {
        Map<String, Integer> log = database.getLogForDate(LocalDate.now().toString());
        List<DailyLogEntry> entries = SummaryCalculator.buildEntries(log, foodRepository.getFoodsById());
        double[] goals = database.getDailyGoals();
        DailySummary summary = SummaryCalculator.calculateRemainingMacros(entries, goals[0], goals[1]);
        UiUtils.bindSummaryCard(summaryCard, summary);
        adapter.setQuantities(log);
    }

    private static boolean equalsNullable(@Nullable String a, @Nullable String b) {
        return a == null ? b == null : a.equals(b);
    }
}
