package com.balddeveloper.proteinfibertracker.ui.history;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.balddeveloper.proteinfibertracker.testing.Fakes;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.Locale;

public class HistoryViewModelTest {

    @Rule public InstantTaskExecutorRule instantTasks = new InstantTaskExecutorRule();

    private final Fakes.FakeStore store = new Fakes.FakeStore();
    private HistoryViewModel viewModel;

    @Before
    public void setUp() {
        Fakes.FakeCatalog catalog = new Fakes.FakeCatalog(Fakes.food("a", "Beans", 19, 9));
        viewModel = new HistoryViewModel(store, catalog, Runnable::run);
    }

    @Test
    public void emptyLogProducesEmptyLoadedState() {
        viewModel.refresh();
        HistoryViewModel.State state = viewModel.getState().getValue();
        assertTrue(state.getDays().isEmpty());
        assertFalse(state.isLoading());
        assertFalse(state.hasMore());
    }

    @Test
    public void loadsOnePageThenMoreNewestFirst() {
        int total = HistoryViewModel.PAGE_SIZE + 5;
        for (int day = 1; day <= total; day++) {
            store.incrementFoodServing(String.format(Locale.US, "2026-02-%02d", day), "a");
        }
        viewModel.refresh();
        HistoryViewModel.State first = viewModel.getState().getValue();
        assertEquals(HistoryViewModel.PAGE_SIZE, first.getDays().size());
        assertTrue(first.hasMore());
        assertEquals("2026-02-35", first.getDays().get(0).getDate());

        viewModel.loadMore();
        HistoryViewModel.State all = viewModel.getState().getValue();
        assertEquals(total, all.getDays().size());
        assertFalse(all.hasMore());
    }

    @Test
    public void orphanedFoodsAreFlaggedAndExcludedFromTotals() {
        store.incrementFoodServing("2026-01-01", "gone");
        store.incrementFoodServing("2026-01-01", "a");
        viewModel.refresh();
        assertEquals(1, viewModel.getState().getValue().getDays().get(0).getUnknownItemCount());
        assertEquals(19, viewModel.getState().getValue().getDays().get(0)
                .getSummary().getProteinConsumedG(), 0.001);
    }
}
