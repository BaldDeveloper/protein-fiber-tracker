package com.balddeveloper.proteinfibertracker.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.balddeveloper.proteinfibertracker.model.DailyGoals;

import org.junit.Test;

import java.time.LocalDate;

public class DateAndGoalsTest {

    @Test
    public void systemProviderReturnsIsoDate() {
        String today = DateProvider.SYSTEM.today();
        assertEquals(today, LocalDate.parse(today).toString());
    }

    @Test
    public void defaultGoalsMatchSchemaDefaults() {
        assertEquals(60.0, DailyGoals.DEFAULT.getProteinG(), 0.0);
        assertEquals(40.0, DailyGoals.DEFAULT.getFiberG(), 0.0);
    }

    @Test
    public void goalsHaveValueEquality() {
        assertEquals(new DailyGoals(70, 30), new DailyGoals(70, 30));
        assertTrue(new DailyGoals(70, 30).hashCode() == new DailyGoals(70, 30).hashCode());
    }
}
