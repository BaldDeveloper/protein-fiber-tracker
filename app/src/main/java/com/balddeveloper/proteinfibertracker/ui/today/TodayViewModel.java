package com.balddeveloper.proteinfibertracker.ui.today;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.balddeveloper.proteinfibertracker.data.DateProvider;
import com.balddeveloper.proteinfibertracker.data.FoodCatalog;
import com.balddeveloper.proteinfibertracker.data.LogStore;
import com.balddeveloper.proteinfibertracker.model.DayLog;
import com.balddeveloper.proteinfibertracker.model.SummaryCalculator;

import java.util.concurrent.Executor;

/**
 * State and actions shared by the screens that show today's log (Today and Foods).
 * Database work runs on the injected executor; results are published through {@link #getToday()}.
 */
public class TodayViewModel extends ViewModel {

    private final LogStore store;
    private final FoodCatalog catalog;
    private final DateProvider dates;
    private final Executor io;
    private final MutableLiveData<DayLog> today = new MutableLiveData<>();

    public TodayViewModel(@NonNull LogStore store, @NonNull FoodCatalog catalog,
                          @NonNull DateProvider dates, @NonNull Executor io) {
        this.store = store;
        this.catalog = catalog;
        this.dates = dates;
        this.io = io;
    }

    @NonNull
    public LiveData<DayLog> getToday() {
        return today;
    }

    /** Re-reads the log for the current date, so a screen resumed after midnight shows the new day. */
    public void refresh() {
        io.execute(this::publish);
    }

    public void addServing(@NonNull String foodId) {
        io.execute(() -> {
            store.incrementFoodServing(dates.today(), foodId);
            publish();
        });
    }

    public void removeServing(@NonNull String foodId) {
        io.execute(() -> {
            store.decrementFoodServing(dates.today(), foodId);
            publish();
        });
    }

    public void removeFood(@NonNull String foodId) {
        io.execute(() -> {
            store.removeFood(dates.today(), foodId);
            publish();
        });
    }

    public void saveGoals(double proteinG, double fiberG) {
        io.execute(() -> {
            store.updateDailyGoals(proteinG, fiberG);
            publish();
        });
    }

    private void publish() {
        String date = dates.today();
        today.postValue(SummaryCalculator.buildDayLog(date, store.getLogForDate(date),
                catalog.getFoodsById(), store.getDailyGoals()));
    }
}
