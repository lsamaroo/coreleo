package com.coreleo.util.pool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("deprecation")
class ObjectPoolTest {

    /** A pool of StringBuilders that records what it created and expired. */
    static class TestPool extends ObjectPool<StringBuilder> {
        final AtomicInteger created = new AtomicInteger();
        final List<StringBuilder> expired = new ArrayList<>();
        volatile boolean valid = true;
        volatile boolean failCreate;

        TestPool(final long idle, final long life, final long reap, final int min, final int max) {
            super("test-pool", idle, life, reap, min, max);
        }

        TestPool(final boolean unnamed) {
            super(0, 0, 1000, 0, 5);
        }

        @Override
        protected StringBuilder create() throws Exception {
            if (this.failCreate) {
                throw new Exception("cannot create");
            }
            return new StringBuilder("obj" + this.created.incrementAndGet());
        }

        @Override
        protected boolean validate(final StringBuilder obj) {
            return this.valid;
        }

        @Override
        protected void expire(final StringBuilder obj) {
            this.expired.add(obj);
        }

        void init(final int n) throws Exception {
            initializeObjects(n);
        }

        void clean() {
            cleanUp();
        }

        void doRelease() {
            release();
        }
    }

    private TestPool pool;

    @AfterEach
    void closePool() {
        if (this.pool != null) {
            this.pool.close();
        }
    }

    private static void waitFor(final BooleanSupplier condition) throws InterruptedException {
        final long deadline = System.currentTimeMillis() + 5000;
        while (!condition.getAsBoolean() && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
        assertTrue(condition.getAsBoolean(), "condition not reached in time");
    }

    @Test
    void reportsItsSettings() {
        this.pool = new TestPool(100, 200, 300, 1, 4);
        assertEquals("test-pool", this.pool.getName());
        assertEquals(100, this.pool.getObjectIdleTimeOut());
        assertEquals(100, this.pool.getExpire());
        assertEquals(200, this.pool.getObjectLife());
        assertEquals(300, this.pool.getReapTime());
        assertEquals(1, this.pool.getMinimumObjectsInPool());
        assertEquals(4, this.pool.getMaximumObjectsInPool());
        assertTrue(this.pool.toString().contains("objectIdleTimeOut=100"));
        assertTrue(this.pool.getLastCheckOutTime() > 0);
        final TestPool unnamed = new TestPool(true);
        assertTrue(unnamed.getName().startsWith("Pool"));
        unnamed.close();
    }

    @Test
    void createsOnDemandAndReusesCheckedInObjects() throws Exception {
        this.pool = new TestPool(0, 0, 1000, 0, 5);
        final StringBuilder first = this.pool.checkOut();
        assertEquals(1, this.pool.getNumberOfObjectsLocked());
        assertEquals(0, this.pool.getNumberOfObjectsUnLocked());
        this.pool.checkIn(first);
        assertEquals(0, this.pool.getNumberOfObjectsLocked());
        assertEquals(1, this.pool.getNumberOfObjectsUnLocked());
        assertSame(first, this.pool.checkOut());
        assertEquals(1, this.pool.created.get());
    }

    @Test
    void initializesObjectsUpFront() throws Exception {
        this.pool = new TestPool(0, 0, 1000, 0, 5);
        this.pool.init(3);
        assertEquals(3, this.pool.getNumberOfObjectsUnLocked());
        this.pool.checkOut();
        this.pool.checkOut();
        assertEquals(3, this.pool.created.get());
    }

    @Test
    void replacesInvalidObjects() throws Exception {
        this.pool = new TestPool(0, 0, 1000, 0, 5);
        this.pool.init(2);
        this.pool.valid = false;
        final StringBuilder fresh = this.pool.checkOut();
        assertEquals(2, this.pool.expired.size());
        assertEquals("obj3", fresh.toString());
    }

    @Test
    void ignoresBadCheckIns() throws Exception {
        this.pool = new TestPool(0, 0, 1000, 0, 5);
        this.pool.checkIn(null);
        this.pool.checkIn(new StringBuilder("stranger"));
        assertEquals(0, this.pool.getNumberOfObjectsUnLocked());
        final StringBuilder o = this.pool.checkOut();
        this.pool.checkIn(o);
        this.pool.checkIn(o);
        assertEquals(1, this.pool.getNumberOfObjectsUnLocked());
    }

    @Test
    void expiresObjectsBeyondTheMaximum() throws Exception {
        this.pool = new TestPool(0, 0, 1000, 0, 1);
        final StringBuilder a = this.pool.checkOut();
        final StringBuilder b = this.pool.checkOut();
        final StringBuilder c = this.pool.checkOut();
        this.pool.checkIn(a);
        this.pool.checkIn(b);
        this.pool.checkIn(c);
        // the object being returned still counts toward the total, so the first two are expired
        assertEquals(2, this.pool.expired.size());
        assertEquals(1, this.pool.getNumberOfObjectsUnLocked());
    }

    @Test
    void zeroMaximumMeansUnlimited() throws Exception {
        this.pool = new TestPool(0, 0, 1000, 0, 0);
        final List<StringBuilder> all = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            all.add(this.pool.checkOut());
        }
        all.forEach(this.pool::checkIn);
        assertEquals(5, this.pool.getNumberOfObjectsUnLocked());
        assertTrue(this.pool.expired.isEmpty());
    }

    @Test
    void createFailuresPropagate() {
        this.pool = new TestPool(0, 0, 1000, 0, 5);
        this.pool.failCreate = true;
        assertThrows(Exception.class, () -> this.pool.checkOut());
    }

    @Test
    void cleanUpExpiresIdleObjects() throws Exception {
        this.pool = new TestPool(1, 0, 1000, 0, 5);
        this.pool.init(2);
        Thread.sleep(30);
        this.pool.clean();
        assertEquals(2, this.pool.expired.size());
        assertEquals(0, this.pool.getNumberOfObjectsUnLocked());
    }

    @Test
    void cleanUpExpiresOldObjects() throws Exception {
        this.pool = new TestPool(0, 1, 1000, 0, 5);
        this.pool.init(2);
        Thread.sleep(30);
        this.pool.clean();
        assertEquals(2, this.pool.expired.size());
    }

    @Test
    void cleanUpKeepsTheMinimumAndYoungObjects() throws Exception {
        this.pool = new TestPool(1, 0, 1000, 2, 5);
        this.pool.init(2);
        Thread.sleep(30);
        this.pool.clean();
        assertTrue(this.pool.expired.isEmpty(), "pool is at its minimum");

        final TestPool young = new TestPool(60_000, 60_000, 1000, 0, 5);
        young.init(2);
        young.clean();
        assertTrue(young.expired.isEmpty());
        young.close();

        final TestPool never = new TestPool(1, 0, 1000, Integer.MAX_VALUE, 5);
        never.init(2);
        Thread.sleep(30);
        never.clean();
        assertTrue(never.expired.isEmpty());
        never.close();
    }

    @Test
    void releaseExpiresOnlyUnlockedObjects() throws Exception {
        this.pool = new TestPool(0, 0, 1000, 0, 5);
        this.pool.init(2);
        final StringBuilder held = this.pool.checkOut();
        this.pool.doRelease();
        assertEquals(1, this.pool.expired.size());
        assertNotSame(held, this.pool.expired.get(0));
        assertEquals(0, this.pool.getNumberOfObjectsUnLocked());
    }

    @Test
    void closeExpiresIdleObjects() throws Exception {
        this.pool = new TestPool(0, 0, 1000, 0, 5);
        this.pool.init(2);
        this.pool.close();
        assertEquals(2, this.pool.expired.size());
    }

    @Test
    void reaperCleansUpOnItsSchedule() throws Exception {
        this.pool = new TestPool(1, 0, 10, 0, 5);
        this.pool.init(2);
        this.pool.startObjectReaper();
        waitFor(() -> this.pool.expired.size() == 2);
    }

    @Test
    void reaperDefaultsABadInterval() {
        this.pool = new TestPool(0, 0, 1000, 0, 5);
        assertEquals(30 * 60 * 1000, new ObjectReaper(this.pool, 0).getSleepInterval());
        assertEquals(30 * 60 * 1000, new ObjectReaper(this.pool, -5).getSleepInterval());
        assertEquals(50, new ObjectReaper(this.pool, 50).getSleepInterval());
    }

    @Test
    void reaperStopsWhenInterrupted() throws Exception {
        this.pool = new TestPool(0, 0, 1000, 0, 5);
        final Thread thread = new Thread(new ObjectReaper(this.pool, 60_000));
        thread.start();
        thread.interrupt();
        thread.join(5000);
        assertTrue(!thread.isAlive());
        assertNotEquals(0, this.pool.getId());
    }
}
