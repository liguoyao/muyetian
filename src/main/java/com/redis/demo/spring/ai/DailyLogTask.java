package com.redis.demo.spring.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DailyLogTask {

    private static final Logger log = LoggerFactory.getLogger(DailyLogTask.class);

    @Scheduled(cron = "0 0 9 * * *", zone = "Asia/Shanghai")
    public void logDaily() {
        log.info("Daily 09:00 Asia/Shanghai log task triggered");
    }
}
