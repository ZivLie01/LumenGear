package com.lumengear.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OverdueScanJob {

    private static final Logger log = LoggerFactory.getLogger(OverdueScanJob.class);

    private final OverdueService overdueService;

    public OverdueScanJob(OverdueService overdueService) {
        this.overdueService = overdueService;
    }

    @Scheduled(fixedDelay = 60_000, initialDelay = 20_000)
    public void scan() {
        int created = overdueService.scan();
        if (created > 0) {
            log.info("Created {} overdue reminders", created);
        }
    }
}
