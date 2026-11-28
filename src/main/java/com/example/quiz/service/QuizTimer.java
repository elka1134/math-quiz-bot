package com.example.quiz.service;

import java.util.Map;
import java.util.concurrent.*;

public class QuizTimer {
    private final ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(2);
    private final Map<Long, ScheduledFuture<?>> timers = new ConcurrentHashMap<>();

    public void start(long chatId, Runnable onTimeout) {
        cancel(chatId);
        ScheduledFuture<?> future = scheduler.schedule(
                onTimeout, 10, TimeUnit.MINUTES);
        timers.put(chatId, future);
    }

    public void cancel(long chatId) {
        ScheduledFuture<?> future = timers.remove(chatId);
        if (future != null && !future.isDone()) {
            future.cancel(false);
        }
    }

    public void shutdown() {
        scheduler.shutdownNow();
    }
}