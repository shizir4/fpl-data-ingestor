package com.fpldata.ingestor.ingest;

import java.util.List;

import com.fpldata.ingestor.game.Game;
import com.fpldata.ingestor.game.GameRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FixturesWriter {

    private final GameRepository gameRepository;

    public FixturesWriter(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    @Transactional
    public void write(List<Game> games) {
        gameRepository.saveAllAndFlush(games);
    }
}
