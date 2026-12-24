package com.balddeveloper.proteinfibertracker.ui.foods;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.balddeveloper.proteinfibertracker.testing.Fakes;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class FoodsViewModelTest {

    @Rule public InstantTaskExecutorRule instantTasks = new InstantTaskExecutorRule();

    private FoodsViewModel viewModel;

    @Before
    public void setUp() {
        viewModel = new FoodsViewModel(new Fakes.FakeCatalog(
                Fakes.food("a", "Beans", 19, 9), Fakes.food("b", "Grains", 5, 4), Fakes.food("c", "Beans", 8, 7)));
    }

    @Test
    public void startsWithAllFoods() {
        assertNull(viewModel.getSelectedCategory().getValue());
        assertEquals(3, viewModel.getVisibleFoods().getValue().size());
    }

    @Test
    public void selectingCategoryFiltersAndAllRestores() {
        viewModel.selectCategory("Beans");
        assertEquals("Beans", viewModel.getSelectedCategory().getValue());
        assertEquals(2, viewModel.getVisibleFoods().getValue().size());

        viewModel.selectCategory(null);
        assertEquals(3, viewModel.getVisibleFoods().getValue().size());
    }
}
