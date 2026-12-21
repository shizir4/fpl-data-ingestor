package com.fpldata.ingestor.game;

import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class GameService {

    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public List<GameView> getGames() {
        return gameRepository.findAllGameViews();
    }

    public List<GameView> getGamesForGameweek(int gameweekId) {
        return gameRepository.findGameViewsByGameweekId(gameweekId);
    }

    public List<Game> findGamesByGameweek(int gameweek) {
        return gameRepository.findGamesByGameweekId(gameweek);
    }

    public Integer findLatestGameweekWithResult() {
        return gameRepository.findLatestGameweekWithResult();
    }

    public long countByGameweekIdAndFinishedFalse(Integer gameweek) {
        return gameRepository.countByGameweekIdAndFinishedFalse(gameweek);
    }

    public long isTeamInPlay(int teamId, int gameweekId) {
        return gameRepository.isTeamInPlay(teamId, gameweekId);
    }

    public boolean findFixtures(OffsetDateTime start, OffsetDateTime end) {
        return gameRepository.existsByKickoffTimeGreaterThanEqualAndKickoffTimeLessThan(start, end);
    }

}
