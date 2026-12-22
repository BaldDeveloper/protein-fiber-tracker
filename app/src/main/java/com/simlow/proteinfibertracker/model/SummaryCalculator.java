package com.simlow.proteinfibertracker.model;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Pure-Java totals logic (no Android dependencies) so it can be unit tested. */
public final class SummaryCalculator {

    private SummaryCalculator() {
    }

    /** Joins logged food ids/quantities with the catalog, skipping unknown ids and quantities below 1. */
    @NonNull
    public static List<DailyLogEntry> buildEntries(@NonNull Map<String, Integer> log,
                                                   @NonNull Map<String, FoodItem> foodsById) {
        if (log.isEmpty()) {
            return Collections.emptyList();
        }
        List<DailyLogEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Integer> row : log.entrySet()) {
            FoodItem food = foodsById.get(row.getKey());
            if (food != null && row.getValue() != null && row.getValue() > 0) {
                entries.add(new DailyLogEntry(food, row.getValue()));
            }
        }
        return entries;
    }

    @NonNull
    public static DailySummary calculateRemainingMacros(@NonNull List<DailyLogEntry> entries,
                                                        double proteinGoalG, double fiberGoalG) {
        double protein = 0;
        double fiber = 0;
        for (DailyLogEntry entry : entries) {
            protein += entry.getTotalProteinG();
            fiber += entry.getTotalFiberG();
        }
        return new DailySummary(proteinGoalG, fiberGoalG, protein, fiber);
    }
}
