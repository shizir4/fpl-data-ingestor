package com.fpldata.ingestor.player;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/players")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping()
    public Page<PlayerView> getPlayers(@RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size) {
        return playerService.findPlayers(page, size);
    }


    @GetMapping("/position/{position}")
    public Page<PlayerView> getPlayersByPosition(@PathVariable String position,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        return playerService.findPlayersByPosition(position, page, size);
    }

}

