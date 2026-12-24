package com.balddeveloper.proteinfibertracker.model;

/** Immutable daily protein and fiber targets, in grams. */
public final class DailyGoals {

    public static final double DEFAULT_PROTEIN_G = 60.0;
    public static final double DEFAULT_FIBER_G = 40.0;
    public static final DailyGoals DEFAULT = new DailyGoals(DEFAULT_PROTEIN_G, DEFAULT_FIBER_G);

    private final double proteinG;
    private final double fiberG;

    public DailyGoals(double proteinG, double fiberG) {
        this.proteinG = proteinG;
        this.fiberG = fiberG;
    }

    public double getProteinG() {
        return proteinG;
    }

    public double getFiberG() {
        return fiberG;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DailyGoals)) {
            return false;
        }
        DailyGoals other = (DailyGoals) o;
        return Double.compare(proteinG, other.proteinG) == 0 && Double.compare(fiberG, other.fiberG) == 0;
    }

    @Override
    public int hashCode() {
        return 31 * Double.hashCode(proteinG) + Double.hashCode(fiberG);
    }
}
