package com.coreleo.util.thread;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class ThreadPoolTest {

    private ThreadPool pool;

    @AfterEach
    void close() {
        if (this.pool != null) {
            this.pool.close();
        }
    }

    @Test
    void runsTasksOnWorkerThreads() throws Exception {
        this.pool = new ThreadPool();
        final CountDownLatch done = new CountDownLatch(3);
        final Set<String> threads = ConcurrentHashMap.newKeySet();
        final AtomicInteger total = new AtomicInteger();
        for (int i = 0; i < 3; i++) {
            this.pool.runTask(() -> {
                threads.add(Thread.currentThread().getName());
                total.incrementAndGet();
                done.countDown();
            });
        }
        assertTrue(done.await(5, TimeUnit.SECONDS));
        assertEquals(3, total.get());
        assertFalse(threads.contains(Thread.currentThread().getName()));
    }

    @Test
    void workersAreReturnedAndReused() throws Exception {
        this.pool = new ThreadPool();
        final CountDownLatch first = new CountDownLatch(1);
        this.pool.runTask(first::countDown);
        assertTrue(first.await(5, TimeUnit.SECONDS));
        waitUntil(() -> this.pool.getNumberOfObjectsUnLocked() == 1);

        final WorkerThread worker = this.pool.borrowWorker();
        assertSame(this.pool, worker.getOwner());
        assertFalse(worker.isStopped());
        assertTrue(this.pool.validate(worker));
        this.pool.returnWorker(worker);
    }

    @Test
    void aFailingTaskDoesNotKillTheWorker() throws Exception {
        this.pool = new ThreadPool();
        final CountDownLatch bad = new CountDownLatch(1);
        this.pool.runTask(() -> {
            bad.countDown();
            throw new IllegalStateException("task failed on purpose");
        });
        assertTrue(bad.await(5, TimeUnit.SECONDS));
        waitUntil(() -> this.pool.getNumberOfObjectsUnLocked() == 1);
        final CountDownLatch good = new CountDownLatch(1);
        this.pool.runTask(good::countDown);
        assertTrue(good.await(5, TimeUnit.SECONDS));
    }

    @Test
    void stoppedAndMissingWorkersAreInvalid() throws Exception {
        this.pool = new ThreadPool();
        assertFalse(this.pool.validate(null));
        final WorkerThread worker = this.pool.create();
        assertTrue(this.pool.validate(worker));
        this.pool.expire(worker);
        assertTrue(worker.isStopped());
        assertFalse(this.pool.validate(worker));
        worker.join(5000);
        assertFalse(worker.isAlive());
        this.pool.expire(null);
    }

    private static void waitUntil(final java.util.function.BooleanSupplier condition) throws InterruptedException {
        final long deadline = System.currentTimeMillis() + 5000;
        while (!condition.getAsBoolean() && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
        assertTrue(condition.getAsBoolean(), "condition not reached in time");
    }
}
