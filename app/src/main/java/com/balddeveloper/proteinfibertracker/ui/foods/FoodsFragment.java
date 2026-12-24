package com.balddeveloper.proteinfibertracker.ui.foods;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.balddeveloper.proteinfibertracker.R;
import com.balddeveloper.proteinfibertracker.data.FoodRepository;
import com.balddeveloper.proteinfibertracker.model.DailyGoals;
import com.balddeveloper.proteinfibertracker.model.DayLog;
import com.balddeveloper.proteinfibertracker.ui.AppViewModelFactory;
import com.balddeveloper.proteinfibertracker.ui.UiUtils;
import com.balddeveloper.proteinfibertracker.ui.adapters.FoodGridAdapter;
import com.balddeveloper.proteinfibertracker.ui.today.GoalsDialog;
import com.balddeveloper.proteinfibertracker.ui.today.TodayViewModel;

import java.util.ArrayList;
import java.util.List;

/** Category chips + food grid; tapping a food adds one serving to today's log. */
public class FoodsFragment extends Fragment {

    private static final int GRID_SPAN_COUNT = 2;

    private TodayViewModel todayViewModel;
    private FoodsViewModel foodsViewModel;
    private FoodGridAdapter adapter;
    private View summaryCard;
    private boolean catalogReady;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_foods, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        catalogReady = !UiUtils.showCatalogErrorIfNeeded(view, FoodRepository.getInstance(requireContext()));
        if (!catalogReady) {
            return;
        }
        AppViewModelFactory factory = new AppViewModelFactory(requireContext());
        todayViewModel = new ViewModelProvider(requireActivity(), factory).get(TodayViewModel.class);
        foodsViewModel = new ViewModelProvider(this, factory).get(FoodsViewModel.class);

        summaryCard = view.findViewById(R.id.summary);
        view.findViewById(R.id.goals_button).setOnClickListener(v -> {
            DayLog day = todayViewModel.getToday().getValue();
            DailyGoals current = day != null
                    ? new DailyGoals(day.getSummary().getProteinGoalG(), day.getSummary().getFiberGoalG())
                    : DailyGoals.DEFAULT;
            GoalsDialog.show(requireContext(), current, todayViewModel::saveGoals);
        });

        adapter = new FoodGridAdapter(food -> todayViewModel.addServing(food.getId()));
        RecyclerView list = view.findViewById(R.id.food_list);
        list.setLayoutManager(new GridLayoutManager(requireContext(), GRID_SPAN_COUNT));
        list.setAdapter(adapter);

        setUpCategoryChips(view.findViewById(R.id.category_chips));
        foodsViewModel.getVisibleFoods().observe(getViewLifecycleOwner(), adapter::setFoods);
        todayViewModel.getToday().observe(getViewLifecycleOwner(), day -> {
            UiUtils.bindSummaryCard(summaryCard, day.getSummary());
            adapter.setQuantities(day.getQuantitiesByFoodId());
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (catalogReady) {
            todayViewModel.refresh();
        }
    }

    private void setUpCategoryChips(@NonNull ChipGroup group) {
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        String selectedCategory = foodsViewModel.getSelectedCategory().getValue();
        List<String> labels = new ArrayList<>();
        labels.add(null);
        labels.addAll(foodsViewModel.getCategories());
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
            foodsViewModel.selectCategory((String) checked.getTag());
        });
    }

    private static boolean equalsNullable(@Nullable String a, @Nullable String b) {
        return a == null ? b == null : a.equals(b);
    }
}
