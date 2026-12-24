package com.balddeveloper.proteinfibertracker.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.AssetManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.balddeveloper.proteinfibertracker.model.FoodItem;
import com.balddeveloper.proteinfibertracker.R;
import com.balddeveloper.proteinfibertracker.ui.UiUtils;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RunWith(AndroidJUnit4.class)
public class FoodRepositoryTest {
    @Test
    public void missingCatalogReportsFailureInsteadOfReturningEmptyData() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        FoodRepository repository = new FoodRepository(context, "missing_catalog_for_test.json");
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                repository.getFoods();
                fail("A missing catalog must report a failure");
            } catch (FoodRepository.CatalogLoadException expected) {
                assertNotNull(expected.getCause());
            }
        }
    }

    @Test
    public void missingCatalogShowsErrorInScreen() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        FoodRepository repository = new FoodRepository(context, "missing_catalog_for_test.json");
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            FrameLayout screen = new FrameLayout(context);
            assertTrue(UiUtils.showCatalogErrorIfNeeded(screen, repository));
            assertEquals(1, screen.getChildCount());
            assertEquals(context.getString(R.string.catalog_load_error),
                    ((TextView) screen.getChildAt(0)).getText().toString());
        });
    }

    @Test
    public void malformedAndDuplicateCatalogsReportFailure() {
        Context testContext = InstrumentationRegistry.getInstrumentation().getContext();
        Context targetContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Context testAssetsContext = new ContextWrapper(targetContext) {
            @Override
            public Context getApplicationContext() {
                return this;
            }

            @Override
            public AssetManager getAssets() {
                return testContext.getAssets();
            }
        };
        for (String asset : new String[]{"malformed_catalog.json", "duplicate_catalog.json"}) {
            try {
                new FoodRepository(testAssetsContext, asset).getFoods();
                fail("Invalid catalog must report a failure: " + asset);
            } catch (FoodRepository.CatalogLoadException expected) {
                assertNotNull(expected.getCause());
            }
        }
    }

    @Test
    public void catalogContainsValidUniqueFoodsAndResolvableImages() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        FoodRepository repository = new FoodRepository(context);
        List<FoodItem> foods = repository.getFoods();
        Set<String> ids = new HashSet<>();

        assertEquals(60, foods.size());
        assertEquals(6, repository.getCategories().size());
        assertEquals(60, repository.getFoodsById().size());
        for (FoodItem food : foods) {
            assertTrue(ids.add(food.getId()));
            assertTrue(!food.getId().isEmpty() && !food.getName().isEmpty());
            assertTrue(repository.getCategories().contains(food.getCategory()));
            assertTrue(Double.isFinite(food.getProteinG()) && food.getProteinG() >= 0);
            assertTrue(Double.isFinite(food.getFiberG()) && food.getFiberG() >= 0);
            assertTrue(context.getResources().getIdentifier(
                    food.getIconName(), "drawable", context.getPackageName()) != 0);
            assertNotNull(repository.getFoodById(food.getId()));
            assertEquals(food, repository.getFoodById(food.getId()));
        }
    }
}
