package com.redis.demo.spring.ai;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.ScheduledAnnotationBeanPostProcessor;
import org.springframework.scheduling.config.ScheduledTask;
import org.springframework.scheduling.support.ScheduledMethodRunnable;

import static org.junit.jupiter.api.Assertions.*;

class OrderExecutorMonitorSchedulingTest {
    @Test
    void registersAndRunsOnSpringScheduler() throws Exception {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(Config.class)) {
            ScheduledAnnotationBeanPostProcessor processor = context.getBean(ScheduledAnnotationBeanPostProcessor.class);
            assertTrue(processor.getScheduledTasks().stream().map(ScheduledTask::getTask)
                    .map(task -> task.getRunnable()).anyMatch(runnable -> runnable instanceof ScheduledMethodRunnable
                            && ((ScheduledMethodRunnable) runnable).getTarget() == context.getBean(OrderExecutorMonitor.class)));
            // Spring's first fixed-rate execution is immediate; observe the executor read.
            ObservedExecutor executor = context.getBean(ObservedExecutor.class);
            assertTrue(executor.read.await(5, TimeUnit.SECONDS));
        }
    }

    @Configuration
    @EnableScheduling
    @Import(OrderExecutorMonitor.class)
    static class Config {
        @Bean(destroyMethod = "shutdown")
        ObservedExecutor orderExecutor() {
            return new ObservedExecutor();
        }
    }

    static class ObservedExecutor extends ThreadPoolExecutor {
        final java.util.concurrent.CountDownLatch read = new java.util.concurrent.CountDownLatch(1);

        ObservedExecutor() {
            super(1, 1, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>());
        }

        @Override
        public int getPoolSize() {
            read.countDown();
            return super.getPoolSize();
        }
    }
}
