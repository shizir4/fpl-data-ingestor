package com.fpldata.ingestor.game;

import java.time.OffsetDateTime;

public record GameView(
        Integer id,
        Integer gameweekId,
        int homeTeamId,
        String homeTeamName,
        int awayTeamId,
        String awayTeamName,
        Integer homeScore,
        Integer awayScore,
        OffsetDateTime kickoffTime) {
}
