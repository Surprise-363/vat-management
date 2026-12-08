package com.vat.batch.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BatchScheduler {

    private final BatchJobService batchJobService;

    @Value("${app.batch.scheduler-enabled:true}")
    private boolean enabled;

    @Scheduled(fixedDelay = 30000, initialDelay = 30000)
    public void tick() {
        if (!enabled) {
            return;
        }
        try {
            batchJobService.runDueJobs();
        } catch (Exception e) {
            log.error("Batch scheduler tick failed", e);
        }
    }
}