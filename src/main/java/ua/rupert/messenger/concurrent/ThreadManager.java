package ua.rupert.messenger.concurrent;

import lombok.Getter;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadManager {

    @Getter
    private static final ExecutorService executor = Executors.newFixedThreadPool(
            Runtime.getRuntime().availableProcessors()
    );

    public static void run(Runnable runnable) {
        executor.submit(runnable);
    }

}
