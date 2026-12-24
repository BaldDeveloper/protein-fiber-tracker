package com.balddeveloper.proteinfibertracker.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;

import androidx.annotation.NonNull;

import com.balddeveloper.proteinfibertracker.model.DailyGoals;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper implements LogStore {

    private static final String DB_NAME = "protein_fiber_tracker.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_GOALS = "user_goals";
    public static final String TABLE_LOG_ITEMS = "daily_log_items";

    private static DatabaseHelper instance;

    public DatabaseHelper(@NonNull Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @NonNull
    public static synchronized DatabaseHelper getInstance(@NonNull Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_GOALS + " (" +
                "id INTEGER PRIMARY KEY CHECK (id = 1), " +
                "protein_goal_g REAL NOT NULL DEFAULT 60.0, " +
                "fiber_goal_g REAL NOT NULL DEFAULT 40.0)");

        db.execSQL("INSERT INTO " + TABLE_GOALS + " (id, protein_goal_g, fiber_goal_g) VALUES (1, 60.0, 40.0)");

        db.execSQL("CREATE TABLE " + TABLE_LOG_ITEMS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "log_date TEXT NOT NULL, " +
                "food_id TEXT NOT NULL, " +
                "quantity INTEGER NOT NULL DEFAULT 1, " +
                "UNIQUE(log_date, food_id))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Future schema migrations go here
    }

    @NonNull
    @Override
    public DailyGoals getDailyGoals() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT protein_goal_g, fiber_goal_g FROM " + TABLE_GOALS + " WHERE id = 1", null)) {
            if (c.moveToFirst()) {
                return new DailyGoals(c.getDouble(0), c.getDouble(1));
            }
        }
        return DailyGoals.DEFAULT;
    }

    @Override
    public void updateDailyGoals(double proteinGoalG, double fiberGoalG) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("protein_goal_g", proteinGoalG);
        values.put("fiber_goal_g", fiberGoalG);
        db.update(TABLE_GOALS, values, "id = 1", null);
    }

    /** Adds 1 serving or increments quantity if foodId is already logged on logDate. */
    public void incrementFoodServing(@NonNull String logDate, @NonNull String foodId) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            try (SQLiteStatement statement = db.compileStatement("UPDATE " + TABLE_LOG_ITEMS +
                    " SET quantity = quantity + 1 WHERE log_date = ? AND food_id = ?")) {
                statement.bindString(1, logDate);
                statement.bindString(2, foodId);
                if (statement.executeUpdateDelete() == 0) {
                    db.execSQL("INSERT INTO " + TABLE_LOG_ITEMS +
                                    " (log_date, food_id, quantity) VALUES (?, ?, 1)",
                            new Object[]{logDate, foodId});
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /** Decrements quantity by 1, removing the row if quantity reaches 0. */
    public void decrementFoodServing(@NonNull String logDate, @NonNull String foodId) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.execSQL("UPDATE " + TABLE_LOG_ITEMS + " SET quantity = quantity - 1 WHERE log_date = ? AND food_id = ?",
                    new Object[]{logDate, foodId});
            db.delete(TABLE_LOG_ITEMS, "log_date = ? AND food_id = ? AND quantity <= 0",
                    new String[]{logDate, foodId});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /** Removes a food item completely for the given date. */
    public void removeFood(@NonNull String logDate, @NonNull String foodId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_LOG_ITEMS, "log_date = ? AND food_id = ?", new String[]{logDate, foodId});
    }

    /** Returns distinct ISO dates that have logged items, newest first. */
    @NonNull
    public List<String> getLoggedDates() {
        List<String> dates = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT DISTINCT log_date FROM " + TABLE_LOG_ITEMS + " ORDER BY log_date DESC", null)) {
            while (c.moveToNext()) {
                dates.add(c.getString(0));
            }
        }
        return dates;
    }

    /** Returns a map of food_id -> quantity for a given ISO date ('YYYY-MM-DD'). */
    @NonNull
    public Map<String, Integer> getLogForDate(@NonNull String logDate) {
        Map<String, Integer> result = new LinkedHashMap<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT food_id, quantity FROM " + TABLE_LOG_ITEMS + " WHERE log_date = ? ORDER BY id ASC",
                new String[]{logDate})) {
            while (c.moveToNext()) {
                result.put(c.getString(0), c.getInt(1));
            }
        }
        return result;
    }

    @NonNull
    @Override
    public Map<String, Map<String, Integer>> getLogsByDate(int limit, int offset) {
        Map<String, Map<String, Integer>> result = new LinkedHashMap<>();
        SQLiteDatabase db = getReadableDatabase();
        // limit/offset are ints, so inlining them is injection-safe.
        try (Cursor cursor = db.rawQuery(
                "SELECT log_date, food_id, quantity FROM " + TABLE_LOG_ITEMS +
                        " WHERE log_date IN (SELECT DISTINCT log_date FROM " + TABLE_LOG_ITEMS +
                        " ORDER BY log_date DESC LIMIT " + Math.max(0, limit) + " OFFSET " + Math.max(0, offset) + ")" +
                        " ORDER BY log_date DESC, id ASC", null)) {
            while (cursor.moveToNext()) {
                String date = cursor.getString(0);
                Map<String, Integer> entries = result.get(date);
                if (entries == null) {
                    entries = new LinkedHashMap<>();
                    result.put(date, entries);
                }
                entries.put(cursor.getString(1), cursor.getInt(2));
            }
        }
        return result;
    }
}