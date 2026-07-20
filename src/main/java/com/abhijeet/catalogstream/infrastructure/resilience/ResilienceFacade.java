package com.abhijeet.catalogstream.infrastructure.resilience;

import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Generic, reusable resilience facade that decorates any outbound call with the full stack of
 * fault-tolerance policies — bulkhead, rate limiter, circuit breaker, retry and time limiter — in
 * one place, keyed by a logical name. Adapters call {@link #execute} instead of reimplementing
 * these patterns, so every external boundary in the service is uniformly protected.
 */
@Component
public class ResilienceFacade implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(ResilienceFacade.class);

    private final CircuitBreakerRegistry circuitBreakers = CircuitBreakerRegistry.ofDefaults();
    private final RetryRegistry retries = RetryRegistry.ofDefaults();
    private final RateLimiterRegistry rateLimiters = RateLimiterRegistry.ofDefaults();
    private final BulkheadRegistry bulkheads = BulkheadRegistry.ofDefaults();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
    private final ExecutorService worker = Executors.newVirtualThreadPerTaskExecutor();

    /**
     * Executes {@code action} under the named resilience stack, returning {@code fallback} if the
     * call fails, times out, or the circuit is open.
     *
     * @param name     logical name identifying the policy set (e.g. "llm-enricher")
     * @param timeout  maximum wall-clock time to wait for the action
     * @param action   the guarded operation
     * @param fallback value supplier used when the action cannot complete successfully
     * @param <T>      result type
     * @return the action's result, or the fallback value
     */
    public <T> T execute(String name, Duration timeout, Supplier<T> action, Supplier<T> fallback) {
        CircuitBreaker circuitBreaker = circuitBreakers.circuitBreaker(name);
        Retry retry = retries.retry(name);
        RateLimiter rateLimiter = rateLimiters.rateLimiter(name);
        Bulkhead bulkhead = bulkheads.bulkhead(name);
        TimeLimiter timeLimiter = TimeLimiter.of(name,
                TimeLimiterConfig.custom().timeoutDuration(timeout).build());

        Supplier<T> guarded = Bulkhead.decorateSupplier(bulkhead,
                RateLimiter.decorateSupplier(rateLimiter,
                        CircuitBreaker.decorateSupplier(circuitBreaker,
                                Retry.decorateSupplier(retry, action))));

        try {
            return timeLimiter.executeFutureSupplier(
                    () -> CompletableFuture.supplyAsync(guarded, worker));
        } catch (Exception ex) {
            log.warn("resilient call '{}' failed ({}), applying fallback", name, ex.toString());
            return fallback.get();
        }
    }

    @Override
    public void close() {
        scheduler.shutdownNow();
        worker.shutdownNow();
    }
}
