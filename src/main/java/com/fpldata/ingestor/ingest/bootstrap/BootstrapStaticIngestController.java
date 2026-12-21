package com.fpldata.ingestor.ingest.bootstrap;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
public class BootstrapStaticIngestController {

    private final BootstrapStaticIngestService ingestService;

    public BootstrapStaticIngestController(BootstrapStaticIngestService ingestService) {
        this.ingestService = ingestService;
    }

    @PostMapping("/foundation")
    public BootstrapStaticCounts buildFoundation() {
        return ingestService.ingest();
    }
}
