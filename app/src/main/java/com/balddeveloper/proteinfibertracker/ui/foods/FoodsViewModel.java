package com.balddeveloper.proteinfibertracker.ui.foods;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.balddeveloper.proteinfibertracker.data.FoodCatalog;
import com.balddeveloper.proteinfibertracker.model.FoodItem;

import java.util.ArrayList;
import java.util.List;

/** Holds the selected category (surviving rotation) and the catalog filtered by it. */
public class FoodsViewModel extends ViewModel {

    private final FoodCatalog catalog;
    private final MutableLiveData<String> selectedCategory = new MutableLiveData<>(null);
    private final MutableLiveData<List<FoodItem>> visibleFoods = new MutableLiveData<>();

    public FoodsViewModel(@NonNull FoodCatalog catalog) {
        this.catalog = catalog;
        visibleFoods.setValue(filter(catalog.getFoods(), null));
    }

    /** The selected category, or null for "All". */
    @NonNull
    public LiveData<String> getSelectedCategory() {
        return selectedCategory;
    }

    @NonNull
    public LiveData<List<FoodItem>> getVisibleFoods() {
        return visibleFoods;
    }

    @NonNull
    public List<String> getCategories() {
        return catalog.getCategories();
    }

    public void selectCategory(@Nullable String category) {
        selectedCategory.setValue(category);
        visibleFoods.setValue(filter(catalog.getFoods(), category));
    }

    @NonNull
    static List<FoodItem> filter(@NonNull List<FoodItem> foods, @Nullable String category) {
        List<FoodItem> visible = new ArrayList<>();
        for (FoodItem food : foods) {
            if (category == null || category.equals(food.getCategory())) {
                visible.add(food);
            }
        }
        return visible;
    }
}
