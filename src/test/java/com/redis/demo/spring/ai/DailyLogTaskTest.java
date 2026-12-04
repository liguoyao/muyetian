package com.redis.demo.spring.ai;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronExpression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DailyLogTaskTest {

    @Test
    void schedulesAtNineInShanghaiEveryDay() throws Exception {
        Scheduled scheduled = DailyLogTask.class.getMethod("logDaily").getAnnotation(Scheduled.class);
        assertEquals("Asia/Shanghai", scheduled.zone());
        CronExpression cron = CronExpression.parse(scheduled.cron());
        ZonedDateTime before = Instant.parse("2026-12-04T00:59:59Z").atZone(ZoneId.of(scheduled.zone()));
        ZonedDateTime first = cron.next(before);
        assertEquals(Instant.parse("2026-12-04T01:00:00Z"), first.toInstant());
        assertEquals(Instant.parse("2026-12-05T01:00:00Z"), cron.next(first).toInstant());
    }

    @Test
    void logsWhenInvoked() {
        Logger logger = (Logger) LoggerFactory.getLogger(DailyLogTask.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            new DailyLogTask().logDaily();
            assertTrue(appender.list.stream().anyMatch(event ->
                    event.getFormattedMessage().contains("Daily 09:00 Asia/Shanghai log task triggered")));
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }
    }
}
