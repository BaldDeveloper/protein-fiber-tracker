package com.balddeveloper.proteinfibertracker.model;

import androidx.annotation.NonNull;

/** A food logged for a day: the catalog item plus how many servings were added. */
public final class DailyLogEntry {
    private final FoodItem food;
    private final int quantity;

    public DailyLogEntry(@NonNull FoodItem food, int quantity) {
        this.food = food;
        this.quantity = quantity;
    }

    @NonNull public FoodItem getFood() { return food; }
    public int getQuantity() { return quantity; }
    public double getTotalProteinG() { return food.getProteinG() * quantity; }
    public double getTotalFiberG() { return food.getFiberG() * quantity; }
}
