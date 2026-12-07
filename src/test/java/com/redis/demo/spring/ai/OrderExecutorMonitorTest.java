package com.redis.demo.spring.ai;

import java.time.Instant;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderExecutorMonitorTest {
    @Test
    void logsCompleteSnapshotWithUtcTimestamp() {
        ThreadPoolExecutor executor = mock(ThreadPoolExecutor.class);
        when(executor.getPoolSize()).thenReturn(4);
        when(executor.getActiveCount()).thenReturn(2);
        when(executor.getCorePoolSize()).thenReturn(3);
        when(executor.getMaximumPoolSize()).thenReturn(8);
        when(executor.getQueue()).thenReturn(new LinkedBlockingQueue<>());
        when(executor.getCompletedTaskCount()).thenReturn(19L);
        Logger logger = (Logger) LoggerFactory.getLogger(OrderExecutorMonitor.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            Instant before = Instant.now();
            new OrderExecutorMonitor(executor).logMetrics();
            Instant after = Instant.now();
            assertEquals(1, appender.list.size());
            ILoggingEvent event = appender.list.get(0);
            assertEquals(Level.INFO, event.getLevel());
            String message = event.getFormattedMessage();
            assertTrue(message.matches("executor=orderExecutor timestamp=\\S+ poolSize=4 activeCount=2 corePoolSize=3 maximumPoolSize=8 queueSize=0 completedTaskCount=19"));
            Instant timestamp = Instant.parse(message.split(" ")[1].substring("timestamp=".length()));
            assertFalse(timestamp.isBefore(before));
            assertFalse(timestamp.isAfter(after));
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }
    }

    @Test
    void reportsUnavailableWithoutPartialMetrics() {
        ThreadPoolExecutor executor = mock(ThreadPoolExecutor.class);
        when(executor.getQueue()).thenThrow(new IllegalStateException("failed"));
        Logger logger = (Logger) LoggerFactory.getLogger(OrderExecutorMonitor.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            new OrderExecutorMonitor(executor).logMetrics();
            assertEquals(1, appender.list.size());
            assertEquals(Level.WARN, appender.list.get(0).getLevel());
            assertEquals("executor=orderExecutor metrics unavailable", appender.list.get(0).getFormattedMessage());
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }
    }

    @Test
    void declaresTenSecondFixedRate() throws Exception {
        assertEquals(10000, OrderExecutorMonitor.class.getMethod("logMetrics")
                .getAnnotation(Scheduled.class).fixedRate());
    }
}
