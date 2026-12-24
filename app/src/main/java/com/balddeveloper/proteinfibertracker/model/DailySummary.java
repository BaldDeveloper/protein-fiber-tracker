package com.balddeveloper.proteinfibertracker.model;

/** Goals versus consumed protein/fiber for one day. Remaining values never go below zero. */
public final class DailySummary {
    private final double proteinGoalG;
    private final double fiberGoalG;
    private final double proteinConsumedG;
    private final double fiberConsumedG;

    public DailySummary(double proteinGoalG, double fiberGoalG,
                        double proteinConsumedG, double fiberConsumedG) {
        this.proteinGoalG = proteinGoalG;
        this.fiberGoalG = fiberGoalG;
        this.proteinConsumedG = proteinConsumedG;
        this.fiberConsumedG = fiberConsumedG;
    }

    public double getProteinGoalG() { return proteinGoalG; }
    public double getFiberGoalG() { return fiberGoalG; }
    public double getProteinConsumedG() { return proteinConsumedG; }
    public double getFiberConsumedG() { return fiberConsumedG; }
    public double getProteinRemainingG() { return Math.max(0, proteinGoalG - proteinConsumedG); }
    public double getFiberRemainingG() { return Math.max(0, fiberGoalG - fiberConsumedG); }
}
