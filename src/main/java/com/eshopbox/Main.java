package com.eshopbox;


import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {

    public static void main(String[] args)
            throws InterruptedException {

        RateLimiter rateLimiter = new RateLimiter(5);

        ExecutorService executor =
                Executors.newFixedThreadPool(10);

        for (int i = 1; i <= 10; i++) {

            final int requestId = i;

            executor.submit(() -> {

                boolean allowed = rateLimiter.allowRequest();

                if (allowed) {
                    System.out.println(
                            "Request " + requestId + " allowed");
                } else {
                    System.out.println(
                            "Request " + requestId + " rejected");
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);
    }
}
