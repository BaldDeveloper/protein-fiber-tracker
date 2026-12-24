package com.balddeveloper.proteinfibertracker.ui;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.balddeveloper.proteinfibertracker.data.AppExecutors;
import com.balddeveloper.proteinfibertracker.data.DatabaseHelper;
import com.balddeveloper.proteinfibertracker.data.DateProvider;
import com.balddeveloper.proteinfibertracker.data.FoodRepository;
import com.balddeveloper.proteinfibertracker.ui.foods.FoodsViewModel;
import com.balddeveloper.proteinfibertracker.ui.history.HistoryViewModel;
import com.balddeveloper.proteinfibertracker.ui.today.TodayViewModel;

/** Wires production dependencies into the ViewModels; tests construct the ViewModels directly. */
public final class AppViewModelFactory implements ViewModelProvider.Factory {

    private final Context appContext;

    public AppViewModelFactory(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        DatabaseHelper database = DatabaseHelper.getInstance(appContext);
        FoodRepository foods = FoodRepository.getInstance(appContext);
        if (modelClass.isAssignableFrom(TodayViewModel.class)) {
            return (T) new TodayViewModel(database, foods, DateProvider.SYSTEM, AppExecutors.diskIo());
        }
        if (modelClass.isAssignableFrom(FoodsViewModel.class)) {
            return (T) new FoodsViewModel(foods);
        }
        if (modelClass.isAssignableFrom(HistoryViewModel.class)) {
            return (T) new HistoryViewModel(database, foods, AppExecutors.diskIo());
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}
