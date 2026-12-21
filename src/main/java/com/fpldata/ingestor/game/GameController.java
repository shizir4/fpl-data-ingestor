package com.fpldata.ingestor.game;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    //lists all games gw1 to gw38
    @GetMapping
    public ResponseEntity<List<GameView>> getGames() {
        List<GameView> games = gameService.getGames();
        return ResponseEntity.ok(games);
    }

    @GetMapping("/{gameweekId}")
    public ResponseEntity<List<GameView>> getGamesForGameweek(@PathVariable int gameweekId) {
        List<GameView> games = gameService.getGamesForGameweek(gameweekId);
        return ResponseEntity.ok(games);
    }

}
