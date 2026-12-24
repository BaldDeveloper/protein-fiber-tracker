package com.balddeveloper.proteinfibertracker.data;

import androidx.annotation.NonNull;

import java.time.LocalDate;

/** Single source of "today" as an ISO-8601 date (YYYY-MM-DD), replaceable in tests. */
public interface DateProvider {

    @NonNull
    String today();

    DateProvider SYSTEM = () -> LocalDate.now().toString();
}
