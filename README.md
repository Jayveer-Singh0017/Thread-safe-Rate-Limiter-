# Thread-Safe Rate Limiter

A simple Java-based rate limiter developed for the Eshopbox Backend Engineering Test. It limits the number of requests allowed per second, even when multiple threads access the same rate limiter.

## Approach

The implementation uses the Fixed Window algorithm. It maintains a request counter for the current second. When a new second starts, the counter is reset. The `allowRequest()` method returns `true` when the request is within the configured limit and `false` when the limit is reached.

## Thread Safety

The `allowRequest()` method uses the `synchronized` keyword. This ensures that only one thread at a time can check and update the counter on the shared RateLimiter instance. Checking the time, resetting the counter and incrementing it happen under the same lock, preventing race conditions.

## Technologies

- Java 21
- Maven
- JUnit 5

## Project Structure

```text
rate-limiter/
├── src/main/java/com/eshopbox/
│   ├── Main.java
│   └── RateLimiter.java
├── src/test/java/com/ratelimiter/
│   └── RateLimiterTest.java
├── pom.xml
├── .gitignore
└── README.md
```

## How to Run

Compile the project:

```bash
mvn clean compile
```

Run the application:

```bash
java -cp target/classes com.eshopbox.Main
```

Run the tests:

```bash
mvn clean test
```

## Complexity

- Time: O(1) per request, excluding lock waiting time.
- Space: O(1).

## Assumptions and Limitations

I interpreted "current second" as a fixed one-second window rather than a rolling 1000-millisecond interval. Requests near a window boundary can therefore create a burst across two windows. All threads must share the same RateLimiter instance. The implementation is intended for a single JVM and assumes the system clock progresses normally. Time-dependent tests may be skipped if execution crosses a second boundary.
