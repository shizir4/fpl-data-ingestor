package com.fpldata.ingestor.player;

import java.math.BigDecimal;

public record PlayerView(
        Integer id,
        String firstName,
        String secondName,
        String webName,
        int teamId,
        String teamName,
        int positionId,
        String position,
        String status,
        String news,
        BigDecimal nowCost,
        BigDecimal form,
        BigDecimal selectedByPercent,
        BigDecimal pointsPerGame,
        int totalPoints,
        int eventPoints,
        int minutes,
        int goalsScored,
        int assists,
        int cleanSheets,
        int bonus,
        Integer chanceOfPlayingNextRound
) {
}