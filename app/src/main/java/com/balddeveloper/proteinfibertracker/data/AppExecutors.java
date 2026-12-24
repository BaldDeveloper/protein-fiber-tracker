package com.balddeveloper.proteinfibertracker.data;

import androidx.annotation.NonNull;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/** Shared executors. Database work is serialized on one thread so writes and the reads after them stay ordered. */
public final class AppExecutors {

    private static final Executor DISK_IO = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "database-io");
        thread.setDaemon(true);
        return thread;
    });

    private AppExecutors() {
    }

    @NonNull
    public static Executor diskIo() {
        return DISK_IO;
    }
}
