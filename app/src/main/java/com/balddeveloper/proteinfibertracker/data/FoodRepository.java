package com.balddeveloper.proteinfibertracker.data;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.balddeveloper.proteinfibertracker.model.FoodItem;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Loads and caches the food catalog from assets/foods.json. */
public final class FoodRepository implements FoodCatalog {
    private static final String TAG = "FoodRepository";
    private static final String ASSET_NAME = "foods.json";

    public static final class CatalogLoadException extends RuntimeException {
        CatalogLoadException(@NonNull Throwable cause) {
            super("Unable to load food catalog", cause);
        }
    }

    private static FoodRepository instance;

    private final Context context;
    private final String assetName;
    private List<FoodItem> foods;
    private List<String> categories;
    private Map<String, FoodItem> foodsById;

    public FoodRepository(@NonNull Context context) {
        this(context, ASSET_NAME);
    }

    FoodRepository(@NonNull Context context, @NonNull String assetName) {
        this.context = context.getApplicationContext();
        this.assetName = assetName;
    }

    @NonNull
    public static synchronized FoodRepository getInstance(@NonNull Context context) {
        if (instance == null) {
            instance = new FoodRepository(context);
        }
        return instance;
    }

    @NonNull
    public synchronized List<FoodItem> getFoods() {
        load();
        return foods;
    }

    @NonNull
    public synchronized List<String> getCategories() {
        load();
        return categories;
    }

    @Nullable
    public synchronized FoodItem getFoodById(@NonNull String id) {
        load();
        return foodsById.get(id);
    }

    @NonNull
    public synchronized Map<String, FoodItem> getFoodsById() {
        load();
        return foodsById;
    }

    private void load() {
        if (foods != null) {
            return;
        }
        List<FoodItem> loadedFoods = new ArrayList<>();
        List<String> loadedCategories = new ArrayList<>();
        Map<String, FoodItem> byId = new LinkedHashMap<>();
        try {
            JSONObject root = new JSONObject(readAsset());
            JSONArray cats = root.optJSONArray("categories");
            if (cats != null) {
                for (int i = 0; i < cats.length(); i++) {
                    loadedCategories.add(cats.getString(i));
                }
            }
            JSONArray array = root.getJSONArray("foods");
            for (int i = 0; i < array.length(); i++) {
                FoodItem item = parse(array.getJSONObject(i));
                if (item == null || byId.containsKey(item.getId())) {
                    throw new JSONException("Invalid or duplicate food at index " + i);
                }
                byId.put(item.getId(), item);
                loadedFoods.add(item);
            }
        } catch (IOException | JSONException e) {
            Log.e(TAG, "Unable to load food catalog", e);
            throw new CatalogLoadException(e);
        }
        foods = Collections.unmodifiableList(loadedFoods);
        categories = Collections.unmodifiableList(loadedCategories);
        foodsById = Collections.unmodifiableMap(byId);
    }

    /** Returns null for entries missing required fields or with invalid nutrient values. */
    private static FoodItem parse(JSONObject o) {
        String id = o.optString("id", "").trim();
        String name = o.optString("name", "").trim();
        double protein = o.optDouble("protein_g", Double.NaN);
        double fiber = o.optDouble("fiber_g", Double.NaN);
        if (id.isEmpty() || name.isEmpty() || !Double.isFinite(protein) || !Double.isFinite(fiber)
                || protein < 0 || fiber < 0) {
            return null;
        }
        return new FoodItem(
                id,
                name,
                o.optString("category", ""),
                o.optString("portion", ""),
                protein,
                fiber,
                o.optString("protein_display", formatGrams(protein)),
                o.optString("fiber_display", formatGrams(fiber)),
                o.optString("icon", ""));
    }

    private static String formatGrams(double g) {
        return (g == Math.rint(g) ? String.valueOf((long) g) : String.valueOf(g)) + "g";
    }

    private String readAsset() throws IOException {
        try (InputStream in = context.getAssets().open(assetName)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }
}
