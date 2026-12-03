package com.example.course2tp.core;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public final class AppExecutors {
    private static final ExecutorService IO = Executors.newFixedThreadPool(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private AppExecutors() { }

    public static void io(Runnable task) {
        IO.execute(task);
    }

    public static void main(Runnable task) {
        MAIN.post(task);
    }

    public static <T> void run(Callable<T> work, Consumer<T> onResult) {
        run(work, onResult, null);
    }

    public static <T> void run(Callable<T> work, Consumer<T> onResult,
                               Consumer<Exception> onError) {
        IO.execute(() -> {
            try {
                T value = work.call();
                MAIN.post(() -> onResult.accept(value));
            } catch (Exception e) {
                Log.e("AppExecutors", "Background task failed", e);
                if (onError != null) MAIN.post(() -> onError.accept(e));
            }
        });
    }
}