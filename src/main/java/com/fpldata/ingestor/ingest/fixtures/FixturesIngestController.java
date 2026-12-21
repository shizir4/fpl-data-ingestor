package com.fpldata.ingestor.ingest.fixtures;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
public class FixturesIngestController {

    private FixturesIngestService ingestService;

    public FixturesIngestController(FixturesIngestService ingestService) {
        this.ingestService = ingestService;
    }

    //write all fixtures: gw1 to gw38
    @PostMapping("/ingest-games")
    public ResponseEntity<String> ingestGames() {
        int count = ingestService.ingest();
        return ResponseEntity.ok(count + " games added or updated");
    }

    //update current gameweek games
    @PostMapping("/refresh-games")
    public FixturesRefreshResult  refreshGames() {
        return ingestService.refreshGames();
    }

}
