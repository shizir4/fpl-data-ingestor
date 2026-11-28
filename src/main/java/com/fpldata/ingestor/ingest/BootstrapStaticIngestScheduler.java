package com.fpldata.ingestor.ingest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;


@Component
@RequiredArgsConstructor
public class BootstrapStaticIngestScheduler {

    private static final Logger log = LoggerFactory.getLogger(BootstrapStaticIngestScheduler.class);

    private final BootstrapStaticIngestService bootstrapStaticIngestService;

    @Scheduled(cron = "${fpl.ingest.cron}", zone = "Europe/London") //at midnight every day
    public void load() {
        log.info("scheduled bootstrap-static refresh starting");
        int teams = bootstrapStaticIngestService.ingest();
        log.info("scheduled bootstrap-static refresh finished ({} teams)", teams);
    }
}
