package com.ratelimiter;

import com.eshopbox.RateLimiter;
import org.junit.jupiter.api.Test;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class RateLimiterTest {

    @Test
    void shouldAllowRequestsWithinLimit() {

        RateLimiter limiter = new RateLimiter(3);

        assertTrue(limiter.allowRequest());
        assertTrue(limiter.allowRequest());
        assertTrue(limiter.allowRequest());
    }

    @Test
    void shouldRejectRequestsAfterLimit() {

        RateLimiter limiter = new RateLimiter(2);

        long start = System.currentTimeMillis() / 1000;

        assertTrue(limiter.allowRequest());
        assertTrue(limiter.allowRequest());

        boolean result = limiter.allowRequest();

        assumeTrue(start == System.currentTimeMillis() / 1000);

        assertFalse(result);
    }

    @Test
    void shouldResetLimitAfterOneSecond()
            throws InterruptedException {

        RateLimiter limiter = new RateLimiter(1);

        long start = System.currentTimeMillis() / 1000;

        assertTrue(limiter.allowRequest());

        boolean result = limiter.allowRequest();

        assumeTrue(start == System.currentTimeMillis() / 1000);

        assertFalse(result);

        Thread.sleep(1100);

        assertTrue(limiter.allowRequest());
    }

    @Test
    void shouldRejectInvalidLimit() {

        assertThrows(IllegalArgumentException.class,
                () -> new RateLimiter(0));

        assertThrows(IllegalArgumentException.class,
                () -> new RateLimiter(-5));
    }

    @Test
    void shouldHandleConcurrentRequests()
            throws InterruptedException {

        int limit = 10;
        int totalRequests = 100;

        RateLimiter limiter = new RateLimiter(limit);

        ExecutorService executor =
                Executors.newFixedThreadPool(20);

        AtomicInteger allowed = new AtomicInteger(0);
        AtomicInteger rejected = new AtomicInteger(0);

        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch =
                new CountDownLatch(totalRequests);

        try {
            for (int i = 0; i < totalRequests; i++) {

                executor.submit(() -> {
                    try {
                        startLatch.await();

                        if (limiter.allowRequest()) {
                            allowed.incrementAndGet();
                        } else {
                            rejected.incrementAndGet();
                        }

                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        doneLatch.countDown();
                    }
                });
            }

            long start = System.currentTimeMillis() / 1000;

            startLatch.countDown();

            assertTrue(doneLatch.await(5, TimeUnit.SECONDS));

            long end = System.currentTimeMillis() / 1000;

            // Only compare against one window's limit
            // if all requests ran in the same second.
            assumeTrue(start == end);

            assertEquals(limit, allowed.get());
            assertEquals(totalRequests - limit, rejected.get());

        } finally {
            executor.shutdownNow();
        }
    }
}
