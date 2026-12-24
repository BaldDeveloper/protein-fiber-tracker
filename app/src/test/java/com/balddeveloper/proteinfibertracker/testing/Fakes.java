package com.balddeveloper.proteinfibertracker.testing;

import com.balddeveloper.proteinfibertracker.data.FoodCatalog;
import com.balddeveloper.proteinfibertracker.data.LogStore;
import com.balddeveloper.proteinfibertracker.model.DailyGoals;
import com.balddeveloper.proteinfibertracker.model.FoodItem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** In-memory fakes shared by the JVM ViewModel tests. */
public final class Fakes {

    private Fakes() {
    }

    public static FoodItem food(String id, String category, double protein, double fiber) {
        return new FoodItem(id, id, category, "1 cup", protein, fiber, protein + "g", fiber + "g", "food_01");
    }

    public static final class FakeCatalog implements FoodCatalog {
        private final Map<String, FoodItem> byId = new LinkedHashMap<>();

        public FakeCatalog(FoodItem... foods) {
            for (FoodItem food : foods) {
                byId.put(food.getId(), food);
            }
        }

        @Override public List<FoodItem> getFoods() { return new ArrayList<>(byId.values()); }
        @Override public List<String> getCategories() { return Arrays.asList("Beans", "Grains"); }
        @Override public Map<String, FoodItem> getFoodsById() { return byId; }
    }

    public static final class FakeStore implements LogStore {
        public DailyGoals goals = DailyGoals.DEFAULT;
        // Keyed newest-first to mirror the real queries.
        public final Map<String, Map<String, Integer>> logs = new TreeMap<>(Collections.reverseOrder());

        @Override public DailyGoals getDailyGoals() { return goals; }

        @Override public void updateDailyGoals(double proteinGoalG, double fiberGoalG) {
            goals = new DailyGoals(proteinGoalG, fiberGoalG);
        }

        @Override public void incrementFoodServing(String logDate, String foodId) {
            Map<String, Integer> day = logs.computeIfAbsent(logDate, d -> new LinkedHashMap<>());
            day.merge(foodId, 1, Integer::sum);
        }

        @Override public void decrementFoodServing(String logDate, String foodId) {
            Map<String, Integer> day = logs.get(logDate);
            if (day != null && day.merge(foodId, -1, Integer::sum) <= 0) {
                removeFood(logDate, foodId);
            }
        }

        @Override public void removeFood(String logDate, String foodId) {
            Map<String, Integer> day = logs.get(logDate);
            if (day != null) {
                day.remove(foodId);
                if (day.isEmpty()) {
                    logs.remove(logDate);
                }
            }
        }

        @Override public Map<String, Integer> getLogForDate(String logDate) {
            Map<String, Integer> day = logs.get(logDate);
            return day == null ? Collections.emptyMap() : new LinkedHashMap<>(day);
        }

        @Override public Map<String, Map<String, Integer>> getLogsByDate(int limit, int offset) {
            Map<String, Map<String, Integer>> page = new LinkedHashMap<>();
            int index = 0;
            for (Map.Entry<String, Map<String, Integer>> day : logs.entrySet()) {
                if (index >= offset && page.size() < limit) {
                    page.put(day.getKey(), new LinkedHashMap<>(day.getValue()));
                }
                index++;
            }
            return page;
        }

        @Override public List<String> getLoggedDates() { return new ArrayList<>(logs.keySet()); }
    }
}
