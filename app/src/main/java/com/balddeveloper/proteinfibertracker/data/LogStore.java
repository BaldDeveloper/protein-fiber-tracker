package com.balddeveloper.proteinfibertracker.data;

import androidx.annotation.NonNull;

import com.balddeveloper.proteinfibertracker.model.DailyGoals;

import java.util.List;
import java.util.Map;

/** Persistence operations for goals and the date-keyed daily log. Blocking; call off the main thread. */
public interface LogStore {

    @NonNull
    DailyGoals getDailyGoals();

    void updateDailyGoals(double proteinGoalG, double fiberGoalG);

    void incrementFoodServing(@NonNull String logDate, @NonNull String foodId);

    void decrementFoodServing(@NonNull String logDate, @NonNull String foodId);

    void removeFood(@NonNull String logDate, @NonNull String foodId);

    /** Returns a map of food_id -> quantity for a given ISO date. */
    @NonNull
    Map<String, Integer> getLogForDate(@NonNull String logDate);

    /** Returns up to {@code limit} logged dates (newest first) as date -> food_id -> quantity, skipping {@code offset} dates. */
    @NonNull
    Map<String, Map<String, Integer>> getLogsByDate(int limit, int offset);

    @NonNull
    List<String> getLoggedDates();
}
