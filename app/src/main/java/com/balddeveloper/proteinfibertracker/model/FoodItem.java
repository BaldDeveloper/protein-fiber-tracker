package com.balddeveloper.proteinfibertracker.model;

import androidx.annotation.NonNull;

public final class FoodItem {
    private final String id;
    private final String name;
    private final String category;
    private final String portion;
    private final double proteinG;
    private final double fiberG;
    private final String proteinDisplay;
    private final String fiberDisplay;
    private final String iconName;

    public FoodItem(@NonNull String id, @NonNull String name, @NonNull String category,
                    @NonNull String portion, double proteinG, double fiberG,
                    @NonNull String proteinDisplay, @NonNull String fiberDisplay,
                    @NonNull String iconName) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.portion = portion;
        this.proteinG = proteinG;
        this.fiberG = fiberG;
        this.proteinDisplay = proteinDisplay;
        this.fiberDisplay = fiberDisplay;
        this.iconName = iconName;
    }

    @NonNull public String getId() { return id; }
    @NonNull public String getName() { return name; }
    @NonNull public String getCategory() { return category; }
    @NonNull public String getPortion() { return portion; }
    public double getProteinG() { return proteinG; }
    public double getFiberG() { return fiberG; }
    @NonNull public String getProteinDisplay() { return proteinDisplay; }
    @NonNull public String getFiberDisplay() { return fiberDisplay; }
    @NonNull public String getIconName() { return iconName; }
}
