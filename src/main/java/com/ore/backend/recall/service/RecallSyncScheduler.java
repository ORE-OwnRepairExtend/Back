package com.ore.backend.recall.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RecallSyncScheduler {

    private final RecallSyncService recallSyncService;

    @Scheduled(cron = "${safety-korea.recall-sync-cron}", zone = "Asia/Seoul")
    public void syncRecalls() {
        recallSyncService.syncAllProducts();
    }
}
