package com.balddeveloper.proteinfibertracker.ui.history;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.balddeveloper.proteinfibertracker.data.FoodCatalog;
import com.balddeveloper.proteinfibertracker.data.LogStore;
import com.balddeveloper.proteinfibertracker.model.DailyGoals;
import com.balddeveloper.proteinfibertracker.model.DayLog;
import com.balddeveloper.proteinfibertracker.model.FoodItem;
import com.balddeveloper.proteinfibertracker.model.SummaryCalculator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

/** Loads history newest-first in pages so a long log is never read into memory at once. */
public class HistoryViewModel extends ViewModel {

    static final int PAGE_SIZE = 30;

    /** Immutable snapshot of the history screen. */
    public static final class State {
        private final List<DayLog> days;
        private final boolean loading;
        private final boolean hasMore;
        private final Throwable error;

        State(@NonNull List<DayLog> days, boolean loading, boolean hasMore, @Nullable Throwable error) {
            this.days = Collections.unmodifiableList(days);
            this.loading = loading;
            this.hasMore = hasMore;
            this.error = error;
        }

        @NonNull public List<DayLog> getDays() { return days; }
        public boolean isLoading() { return loading; }
        public boolean hasMore() { return hasMore; }
        @Nullable public Throwable getError() { return error; }
    }

    private final LogStore store;
    private final FoodCatalog catalog;
    private final Executor io;
    private final MutableLiveData<State> state =
            new MutableLiveData<>(new State(Collections.emptyList(), true, false, null));
    private final AtomicBoolean loadMoreQueued = new AtomicBoolean();
    // Only touched on the io executor.
    private final List<DayLog> loaded = new ArrayList<>();
    private boolean hasMore;

    public HistoryViewModel(@NonNull LogStore store, @NonNull FoodCatalog catalog, @NonNull Executor io) {
        this.store = store;
        this.catalog = catalog;
        this.io = io;
    }

    @NonNull
    public LiveData<State> getState() {
        return state;
    }

    /** Reloads everything shown so far (at least one page), picking up edits and goal changes. */
    public void refresh() {
        io.execute(() -> {
            try {
                DailyGoals goals = store.getDailyGoals();
                int count = Math.max(PAGE_SIZE, loaded.size());
                List<DayLog> fresh = fetch(goals, count, 0);
                loaded.clear();
                loaded.addAll(fresh);
                hasMore = fresh.size() == count;
                publish(false, null);
            } catch (RuntimeException e) {
                publish(false, e);
            }
        });
    }

    public void loadMore() {
        if (!loadMoreQueued.compareAndSet(false, true)) {
            return;
        }
        io.execute(() -> {
            loadMoreQueued.set(false);
            if (!hasMore) {
                return;
            }
            try {
                List<DayLog> next = fetch(store.getDailyGoals(), PAGE_SIZE, loaded.size());
                loaded.addAll(next);
                hasMore = next.size() == PAGE_SIZE;
                publish(false, null);
            } catch (RuntimeException e) {
                publish(false, e);
            }
        });
    }

    @NonNull
    private List<DayLog> fetch(@NonNull DailyGoals goals, int limit, int offset) {
        Map<String, FoodItem> foods = catalog.getFoodsById();
        List<DayLog> days = new ArrayList<>();
        for (Map.Entry<String, Map<String, Integer>> day : store.getLogsByDate(limit, offset).entrySet()) {
            days.add(SummaryCalculator.buildDayLog(day.getKey(), day.getValue(), foods, goals));
        }
        return days;
    }

    private void publish(boolean loading, @Nullable Throwable error) {
        state.postValue(new State(new ArrayList<>(loaded), loading, hasMore, error));
    }
}
