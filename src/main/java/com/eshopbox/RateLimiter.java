package com.eshopbox;


public class RateLimiter {

    private final int maxRequests;
    private int requestCount;
    private long currentSecond;

    public RateLimiter(int maxRequests) {
        if (maxRequests <= 0) {
            throw new IllegalArgumentException(
                    "Request limit must be greater than zero");
        }

        this.maxRequests = maxRequests;
        this.requestCount = 0;
        this.currentSecond = System.currentTimeMillis() / 1000;
    }

    public synchronized boolean allowRequest() {

        long now = System.currentTimeMillis() / 1000;

        // Reset the counter when a new second starts
        if (now > currentSecond) {
            currentSecond = now;
            requestCount = 0;
        }

        if (requestCount < maxRequests) {
            requestCount++;
            return true;
        }

        return false;
    }
}
