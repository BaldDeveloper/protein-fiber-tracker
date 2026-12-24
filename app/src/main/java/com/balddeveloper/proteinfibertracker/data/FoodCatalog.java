package com.balddeveloper.proteinfibertracker.data;

import androidx.annotation.NonNull;

import com.balddeveloper.proteinfibertracker.model.FoodItem;

import java.util.List;
import java.util.Map;

/** Read-only food catalog. Throws {@link FoodRepository.CatalogLoadException} if the catalog is unusable. */
public interface FoodCatalog {

    @NonNull
    List<FoodItem> getFoods();

    @NonNull
    List<String> getCategories();

    @NonNull
    Map<String, FoodItem> getFoodsById();
}
