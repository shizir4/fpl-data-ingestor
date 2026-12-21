package com.fpldata.ingestor.standing;

public record StandingResponse(
        int position,
        int teamId,
        String teamName,
        int played,
        int win,
        int draw,
        int loss,
        int goalsFor,
        int goalsAgainst,
        int goalDifference,
        int points,
        Integer asOfGameweek,
        boolean finalized,
        boolean inPlay
) {
}
