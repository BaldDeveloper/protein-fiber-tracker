package com.balddeveloper.proteinfibertracker.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.ContextWrapper;
import android.database.DatabaseErrorHandler;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.balddeveloper.proteinfibertracker.model.DailyGoals;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@RunWith(AndroidJUnit4.class)
public class DatabaseHelperTest {
    private Context context;
    private String databaseName;
    private DatabaseHelper helper;

    @Before
    public void setUp() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        databaseName = "database_helper_test_" + UUID.randomUUID() + ".db";
        context = new ContextWrapper(appContext) {
            @Override
            public File getDatabasePath(String name) {
                return super.getDatabasePath(databaseName);
            }

            @Override
            public SQLiteDatabase openOrCreateDatabase(String name, int mode,
                    SQLiteDatabase.CursorFactory factory, DatabaseErrorHandler errorHandler) {
                return super.openOrCreateDatabase(databaseName, mode, factory, errorHandler);
            }

            @Override
            public SQLiteDatabase openOrCreateDatabase(String name, int mode,
                    SQLiteDatabase.CursorFactory factory) {
                return super.openOrCreateDatabase(databaseName, mode, factory);
            }
        };
        assertNotEquals(appContext.getDatabasePath("protein_fiber_tracker.db"),
                context.getDatabasePath("protein_fiber_tracker.db"));
        helper = new DatabaseHelper(context);
    }

    @After
    public void tearDown() {
        if (helper != null) {
            helper.close();
        }
        if (context != null) {
            context.deleteDatabase(databaseName);
        }
    }

    @Test
    public void goalsAndLogPersistAfterReopening() {
        assertEquals(new DailyGoals(60.0, 40.0), helper.getDailyGoals());
        helper.updateDailyGoals(85.0, 30.0);
        helper.incrementFoodServing("2026-01-02", "lentils");
        helper.incrementFoodServing("2026-01-02", "lentils");
        helper.incrementFoodServing("2026-01-01", "lentils");
        helper.close();

        helper = new DatabaseHelper(context);
        assertEquals(new DailyGoals(85.0, 30.0), helper.getDailyGoals());
        assertEquals(Collections.singletonMap("lentils", 2), helper.getLogForDate("2026-01-02"));
        assertEquals(Collections.singletonMap("lentils", 1), helper.getLogForDate("2026-01-01"));
        assertEquals(Arrays.asList("2026-01-02", "2026-01-01"), helper.getLoggedDates());
    }

    @Test
    public void decrementAndRemoveOnlyAffectSelectedFoodAndDate() {
        helper.incrementFoodServing("2026-01-02", "lentils");
        helper.incrementFoodServing("2026-01-02", "lentils");
        helper.incrementFoodServing("2026-01-02", "chickpeas");
        helper.incrementFoodServing("2026-01-01", "lentils");

        helper.decrementFoodServing("2026-01-02", "lentils");
        assertEquals(Integer.valueOf(1), helper.getLogForDate("2026-01-02").get("lentils"));
        helper.decrementFoodServing("2026-01-02", "lentils");
        helper.decrementFoodServing("2026-01-02", "lentils");
        assertEquals(Collections.singletonMap("chickpeas", 1), helper.getLogForDate("2026-01-02"));
        assertEquals(Collections.singletonMap("lentils", 1), helper.getLogForDate("2026-01-01"));

        helper.removeFood("2026-01-02", "chickpeas");
        assertTrue(helper.getLogForDate("2026-01-02").isEmpty());
        assertEquals(Collections.singletonList("2026-01-01"), helper.getLoggedDates());
    }

    @Test
    public void groupedLogsPreserveDateAndInsertionOrder() {
        helper.incrementFoodServing("2026-01-01", "lentils");
        helper.incrementFoodServing("2026-01-02", "chickpeas");
        helper.incrementFoodServing("2026-01-02", "lentils");
        helper.incrementFoodServing("2026-01-02", "chickpeas");

        Map<String, Map<String, Integer>> logs = helper.getLogsByDate(10, 0);
        assertEquals(Collections.singletonList("2026-01-02"),
                new ArrayList<>(helper.getLogsByDate(1, 0).keySet()));
        assertEquals(Collections.singletonList("2026-01-01"),
                new ArrayList<>(helper.getLogsByDate(1, 1).keySet()));
        assertEquals(Arrays.asList("2026-01-02", "2026-01-01"),
                Arrays.asList(logs.keySet().toArray(new String[0])));
        assertEquals(Arrays.asList("chickpeas", "lentils"),
                Arrays.asList(logs.get("2026-01-02").keySet().toArray(new String[0])));
        assertEquals(Integer.valueOf(2), logs.get("2026-01-02").get("chickpeas"));
        assertEquals(helper.getLogForDate("2026-01-01"), logs.get("2026-01-01"));
    }

    @Test
    public void concurrentIncrementsDoNotLoseServings() throws Exception {
        ExecutorService workers = Executors.newFixedThreadPool(4);
        try {
            List<Future<?>> tasks = new ArrayList<>();
            for (int worker = 0; worker < 4; worker++) {
                tasks.add(workers.submit(() -> {
                    for (int serving = 0; serving < 20; serving++) {
                        helper.incrementFoodServing("2026-01-02", "lentils");
                    }
                }));
            }
            for (Future<?> task : tasks) {
                task.get(20, TimeUnit.SECONDS);
            }
            assertEquals(Integer.valueOf(80), helper.getLogForDate("2026-01-02").get("lentils"));
        } finally {
            workers.shutdownNow();
            assertTrue(workers.awaitTermination(20, TimeUnit.SECONDS));
        }
    }

    @Test
    public void runtimeSchemaMatchesReferenceDdl() throws IOException {
        Context testContext = InstrumentationRegistry.getInstrumentation().getContext();
        try (SQLiteDatabase reference = SQLiteDatabase.create(null)) {
            String[] assets = testContext.getAssets().list("");
            assertNotEquals(null, assets);
            int schemaFiles = 0;
            for (String asset : assets) {
                if (asset.endsWith(".sql")) {
                    try (InputStream input = testContext.getAssets().open(asset);
                         ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                        byte[] buffer = new byte[4096];
                        int count;
                        while ((count = input.read(buffer)) != -1) {
                            output.write(buffer, 0, count);
                        }
                        reference.execSQL(output.toString(StandardCharsets.UTF_8.name()));
                        schemaFiles++;
                    }
                }
            }
            assertTrue("No reference DDL files were packaged", schemaFiles > 0);
            assertEquals(readTableDefinitions(reference), readTableDefinitions(helper.getWritableDatabase()));
        }
    }

    private static Map<String, String> readTableDefinitions(SQLiteDatabase db) {
        Map<String, String> tables = new LinkedHashMap<>();
        try (Cursor cursor = db.rawQuery(
                "SELECT name, sql FROM sqlite_master WHERE type = ? AND name NOT LIKE ? ORDER BY name",
                new String[]{"table", "sqlite_%"})) {
            while (cursor.moveToNext()) {
                tables.put(cursor.getString(0), cursor.getString(1).replaceAll("\\s+", " ").trim());
            }
        }
        return tables;
    }
}
