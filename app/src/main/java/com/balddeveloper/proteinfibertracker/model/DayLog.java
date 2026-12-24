package com.balddeveloper.proteinfibertracker.model;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** One date's resolved log: catalog-backed entries, totals versus goals, and rows whose food is no longer in the catalog. */
public final class DayLog {

    private final String date;
    private final List<DailyLogEntry> entries;
    private final DailySummary summary;
    private final int unknownItemCount;

    public DayLog(@NonNull String date, @NonNull List<DailyLogEntry> entries,
                  @NonNull DailySummary summary, int unknownItemCount) {
        this.date = date;
        this.entries = Collections.unmodifiableList(new ArrayList<>(entries));
        this.summary = summary;
        this.unknownItemCount = unknownItemCount;
    }

    @NonNull public String getDate() { return date; }
    @NonNull public List<DailyLogEntry> getEntries() { return entries; }
    @NonNull public DailySummary getSummary() { return summary; }

    /** Food id -> quantity for the catalog-backed entries. */
    @NonNull
    public Map<String, Integer> getQuantitiesByFoodId() {
        Map<String, Integer> quantities = new HashMap<>();
        for (DailyLogEntry entry : entries) {
            quantities.put(entry.getFood().getId(), entry.getQuantity());
        }
        return quantities;
    }

    /** Number of logged rows skipped because their food id is missing from the catalog. */
    public int getUnknownItemCount() { return unknownItemCount; }
}
