package com.balddeveloper.proteinfibertracker.ui.today;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.balddeveloper.proteinfibertracker.model.DayLog;
import com.balddeveloper.proteinfibertracker.testing.Fakes;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class TodayViewModelTest {

    @Rule public InstantTaskExecutorRule instantTasks = new InstantTaskExecutorRule();

    private final Fakes.FakeStore store = new Fakes.FakeStore();
    private final String[] date = {"2026-03-01"};
    private TodayViewModel viewModel;

    @Before
    public void setUp() {
        Fakes.FakeCatalog catalog = new Fakes.FakeCatalog(Fakes.food("a", "Beans", 19, 9));
        viewModel = new TodayViewModel(store, catalog, () -> date[0], Runnable::run);
    }

    @Test
    public void addAndRemoveServingsUpdateSummary() {
        viewModel.addServing("a");
        viewModel.addServing("a");
        DayLog day = viewModel.getToday().getValue();
        assertNotNull(day);
        assertEquals("2026-03-01", day.getDate());
        assertEquals(38, day.getSummary().getProteinConsumedG(), 0.001);

        viewModel.removeServing("a");
        assertEquals(19, viewModel.getToday().getValue().getSummary().getProteinConsumedG(), 0.001);

        viewModel.removeFood("a");
        assertTrue(viewModel.getToday().getValue().getEntries().isEmpty());
    }

    @Test
    public void refreshFollowsTheDateProviderAcrossMidnight() {
        viewModel.addServing("a");
        date[0] = "2026-03-02";
        viewModel.refresh();
        DayLog day = viewModel.getToday().getValue();
        assertEquals("2026-03-02", day.getDate());
        assertTrue(day.getEntries().isEmpty());
        assertEquals(1, store.getLogForDate("2026-03-01").get("a").intValue());
    }

    @Test
    public void savingGoalsRepublishesSummary() {
        viewModel.saveGoals(80, 25);
        assertEquals(80, viewModel.getToday().getValue().getSummary().getProteinGoalG(), 0.001);
        assertEquals(25, viewModel.getToday().getValue().getSummary().getFiberGoalG(), 0.001);
    }

    @Test
    public void orphanedFoodIdsAreCountedNotCrashing() {
        store.incrementFoodServing("2026-03-01", "retired-food");
        store.incrementFoodServing("2026-03-01", "a");
        viewModel.refresh();
        DayLog day = viewModel.getToday().getValue();
        assertEquals(1, day.getEntries().size());
        assertEquals(1, day.getUnknownItemCount());
    }
}
