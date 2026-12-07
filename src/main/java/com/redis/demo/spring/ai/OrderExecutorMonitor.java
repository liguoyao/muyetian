package com.redis.demo.spring.ai;

import java.time.Instant;
import java.util.concurrent.ThreadPoolExecutor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderExecutorMonitor {
    private static final Logger log = LoggerFactory.getLogger(OrderExecutorMonitor.class);
    private final ThreadPoolExecutor executor;

    public OrderExecutorMonitor(@Qualifier("orderExecutor") ThreadPoolExecutor executor) {
        this.executor = executor;
    }

    @Scheduled(fixedRate = 10000)
    public void logMetrics() {
        try {
            // Collect every value before logging so a failed read never emits a partial sample.
            Instant timestamp = Instant.now();
            int poolSize = executor.getPoolSize();
            int activeCount = executor.getActiveCount();
            int corePoolSize = executor.getCorePoolSize();
            int maximumPoolSize = executor.getMaximumPoolSize();
            int queueSize = executor.getQueue().size();
            long completedTaskCount = executor.getCompletedTaskCount();
            log.info("executor={} timestamp={} poolSize={} activeCount={} corePoolSize={} maximumPoolSize={} queueSize={} completedTaskCount={}",
                    "orderExecutor", timestamp, poolSize, activeCount, corePoolSize, maximumPoolSize,
                    queueSize, completedTaskCount);
        } catch (Exception ex) {
            log.warn("executor={} metrics unavailable", "orderExecutor", ex);
        }
    }
}
