package com.finndog.moogs_structures.utils;

import com.google.common.base.Throwables;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.google.common.util.concurrent.Uninterruptibles;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Supplier;

/**
 * Threads that upgrade structure data from older Minecraft versions, so that worldgen threads don't.
 *
 * <p>When two threads need the same upgrade step at once, the data fixer makes one wait for the other with
 * {@code CompletableFuture.join()}. On a worldgen thread that wait runs other queued chunk tasks, and one of those can
 * load a structure that waits for the very step it interrupted, so the world never finishes generating. On these
 * threads it only waits.
 */
public final class TemplateLoadThreads {
    // Starts a thread whenever none is free, so there are never more than the callers waiting and no task queues.
    private static final ExecutorService EXECUTOR = Executors.newCachedThreadPool(new ThreadFactoryBuilder()
            .setNameFormat("moogs_structures-template-loader-%d")
            .setDaemon(true)
            .build());

    private TemplateLoadThreads() {}

    /** Runs the task on one of these threads and waits for its result. Anything it throws is thrown to the caller. */
    public static <T> T call(Supplier<T> task) {
        // Not a CompletableFuture: waiting for one would run chunk tasks here too.
        Future<T> result = EXECUTOR.submit(task::get);
        try {
            return Uninterruptibles.getUninterruptibly(result);
        } catch (ExecutionException e) {
            Throwables.throwIfUnchecked(e.getCause());
            throw new IllegalStateException(e.getCause());
        }
    }
}
