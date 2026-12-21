package com.fpldata.ingestor.ingest.fixtures;

import com.fpldata.ingestor.game.Game;
import com.fpldata.ingestor.gameweek.GameweekService;
import com.fpldata.ingestor.ingest.FplApiClient;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
public class FixturesIngestService {

    private final FplApiClient client;
    private final ObjectMapper json;
    private final FixturesMapper mapper;
    private final FixturesWriter writer;
    private final GameweekService gameweekService;

    private static final Logger log = LoggerFactory.getLogger(FixturesIngestService.class);

    public FixturesIngestService (FplApiClient client,
                                  ObjectMapper json,
                                  FixturesMapper mapper,
                                  FixturesWriter writer,
                                  GameweekService gameweekService) {
        this.client = client;
        this.json = json;
        this.mapper = mapper;
        this.writer = writer;
        this.gameweekService = gameweekService;
    }

    public int ingest() {
        long startNanos = System.nanoTime();
        try {
            JsonNode root = json.readTree(client.fetchFixtures());
            List<Game> games = mapper.toList(root);


            int written = writer.write(games);

            log.info("wrote {} fixtures (full sync)", written);

            return written;
        } finally {
            long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000;
            log.info("full fixtures ingest took {} ms", elapsedMs); //full fixtures ingest took 67872 ms
        }
    }

    public FixturesRefreshResult refreshGames() {
        int gameweek = gameweekService.getCurrentGameweek();
        log.info("refreshing fixtures for gameweek {}", gameweek);

        JsonNode root = json.readTree(client.fetchCurrentFixtures(gameweek));
        List<Game> games = mapper.toList(root);


        int written = writer.write(games);


        log.info("wrote {} fixtures for gameweek {}", written, gameweek);

        return new FixturesRefreshResult(gameweek, written);
    }

}
