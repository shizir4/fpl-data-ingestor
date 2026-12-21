package com.fpldata.ingestor.standing;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/standings")
public class StandingController {

    private final StandingService standingService;

    public StandingController(StandingService standingService) {
        this.standingService = standingService;
    }

    //standings table based on completed games
    @GetMapping
    public List<StandingResponse> getStandings() {
        List<Standing> standings = standingService.getStandings();
        return standingService.getStandingResponseList(standings, false);
    }

    //standings table based on live game scores
    @GetMapping("/live")
    public List<StandingResponse> getLiveStandings() {
        List<Standing> liveStandings = standingService.getLiveStandings();
        return standingService.getStandingResponseList(liveStandings, true);
    }

}
