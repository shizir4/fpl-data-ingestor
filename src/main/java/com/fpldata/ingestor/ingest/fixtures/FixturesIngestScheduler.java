package com.fpldata.ingestor.ingest.fixtures;

import com.fpldata.ingestor.game.GameService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.*;

@Component
public class FixturesIngestScheduler {

    private static final Logger log = LoggerFactory.getLogger(FixturesIngestScheduler.class);
    private static final ZoneId LONDON = ZoneId.of("Europe/London");

    private final Clock clock;
    private final FixturesIngestService ingestService;
    private final GameService gameService;

    public FixturesIngestScheduler(FixturesIngestService ingestService,
                                   Clock clock,
                                   GameService gameService) {
        this.ingestService = ingestService;
        this.clock = clock;
        this.gameService = gameService;
    }

    //hourly - only updates the current gameweek
    @Scheduled(cron = "${fpl.ingest.fixtures-cron}", zone = "Europe/London")
    public void refreshCurrentGameweek() {
        ZonedDateTime now = getTime();
        if (!hasFixtureAround(now)) {
            ingestService.refreshGames();
        }
    }

    //daily - all games (for postponed games, changes etc)
    @Scheduled(cron = "${fpl.ingest.fixtures-full-cron}", zone = "Europe/London")
    public void reconcileAllFixtures() {
        int count = ingestService.ingest();
        log.info("scheduled full fixtures sync: {} fixtures", count);
    }


    @Scheduled(cron = "${fpl.ingest.fixtures-live-cron}", zone = "Europe/London")
    public void refreshDuringMatchWindow() {
        ZonedDateTime now = getTime();
        if (!hasFixtureAround(now)) {
            return;
        }
        ingestService.refreshGames();
    }

    // A fixture is relevant from 30 min before kickoff until 3 hours after it
    private boolean hasFixtureAround(ZonedDateTime now) {
        OffsetDateTime from = now.toOffsetDateTime().minusHours(3);
        OffsetDateTime to = now.toOffsetDateTime().plusMinutes(30);
        return gameService.findFixtures(from, to);
    }

    private ZonedDateTime getTime() {
        return ZonedDateTime.now(clock).withZoneSameInstant(LONDON);
    }
}
