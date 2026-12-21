package com.fpldata.ingestor.ingest.bootstrap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BootstrapStaticIngestScheduler {

    private static final Logger log = LoggerFactory.getLogger(BootstrapStaticIngestScheduler.class);

    private final BootstrapStaticIngestService ingestService;

    public BootstrapStaticIngestScheduler(BootstrapStaticIngestService ingestService) {
        this.ingestService = ingestService;
    }

    @Scheduled(cron = "${fpl.ingest.bootstrap-cron}", zone = "Europe/London")
    public void run() {
        log.info("bootstrap-static ingest starting");
        BootstrapStaticCounts counts = ingestService.ingest();
        log.info("bootstrap-static ingest finished: {}", counts);
    }
}
