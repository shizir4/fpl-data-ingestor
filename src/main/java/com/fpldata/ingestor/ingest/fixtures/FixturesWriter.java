package com.fpldata.ingestor.ingest.fixtures;

import java.util.List;

import com.fpldata.ingestor.game.Game;
import com.fpldata.ingestor.game.GameRepository;
import com.fpldata.ingestor.standing.StandingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FixturesWriter {

    private final GameRepository gameRepository;
    private final StandingService standingService;

    public FixturesWriter(GameRepository gameRepository,
                          StandingService standingService) {
        this.gameRepository = gameRepository;
        this.standingService = standingService;
    }

    @Transactional
    public int write(List<Game> games) {
        int written = gameRepository.saveAllAndFlush(games).size();
        standingService.calculateStandings(gameRepository.findAll());
        return written;
    }

}
