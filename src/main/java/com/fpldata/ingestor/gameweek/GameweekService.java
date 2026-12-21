package com.fpldata.ingestor.gameweek;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.OffsetDateTime;

@Service
public class GameweekService {

    private final GameweekRepository gameweekRepository;
    private final Clock clock;

    public GameweekService(GameweekRepository gameweekRepository, Clock clock) {
        this.gameweekRepository = gameweekRepository;
        this.clock = clock;
    }

    public int getCurrentGameweek() {
        return gameweekRepository
                .findFirstByDeadlineTimeLessThanEqualOrderByDeadlineTimeDesc(OffsetDateTime.now(clock))
                .or(() -> gameweekRepository.findByCurrentTrue())   // pre-season fallback
                .map(Gameweek::getId)
                .orElseThrow(() -> new IllegalStateException("no current gameweek"));
    }
}
