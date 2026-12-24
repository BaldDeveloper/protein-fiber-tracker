package com.balddeveloper.proteinfibertracker.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SummaryCalculatorTest {

    private static FoodItem food(String id, double protein, double fiber) {
        return new FoodItem(id, id, "Cat", "1 cup", protein, fiber, protein + "g", fiber + "g", "food_01");
    }

    private static Map<String, FoodItem> catalog() {
        Map<String, FoodItem> foods = new HashMap<>();
        foods.put("a", food("a", 19, 9));
        foods.put("b", food("b", 10, 2));
        return foods;
    }

    @Test
    public void singleItemReducesRemainingGoals() {
        List<DailyLogEntry> entries = SummaryCalculator.buildEntries(Collections.singletonMap("a", 1), catalog());
        DailySummary summary = SummaryCalculator.calculateRemainingMacros(entries, 60, 40);
        assertEquals(41, summary.getProteinRemainingG(), 0.001);
        assertEquals(31, summary.getFiberRemainingG(), 0.001);
    }

    @Test
    public void quantityMultipliesItemTotals() {
        List<DailyLogEntry> entries = SummaryCalculator.buildEntries(Collections.singletonMap("a", 2), catalog());
        assertEquals(38, entries.get(0).getTotalProteinG(), 0.001);
        assertEquals(18, entries.get(0).getTotalFiberG(), 0.001);
        DailySummary summary = SummaryCalculator.calculateRemainingMacros(entries, 60, 40);
        assertEquals(22, summary.getProteinRemainingG(), 0.001);
    }

    @Test
    public void remainingNeverGoesBelowZero() {
        List<DailyLogEntry> entries = SummaryCalculator.buildEntries(Collections.singletonMap("a", 5), catalog());
        DailySummary summary = SummaryCalculator.calculateRemainingMacros(entries, 60, 40);
        assertEquals(0, summary.getProteinRemainingG(), 0.001);
        assertEquals(95, summary.getProteinConsumedG(), 0.001);
    }

    @Test
    public void unknownFoodsAndZeroQuantitiesAreSkipped() {
        Map<String, Integer> log = new HashMap<>();
        log.put("missing", 1);
        log.put("b", 0);
        assertTrue(SummaryCalculator.buildEntries(log, catalog()).isEmpty());
    }
}
