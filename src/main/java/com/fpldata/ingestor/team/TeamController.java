package com.fpldata.ingestor.team;


import java.util.List;

import com.fpldata.ingestor.ingest.BootstrapStaticIngestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;
    private final BootstrapStaticIngestService ingestService;

    @GetMapping
    public List<Team> getTeams() {
        return teamService.getAllTeams();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Team> getTeam(@PathVariable Integer id) {
        Team team = teamService.getTeamById(id);
        //dto? mapping
        return ResponseEntity.ok(team);
    }

    //standings:
    @GetMapping("/league-table")
    public List<Team> getLeagueTable() {

        return null;
    }

    //manually update the team table
    @PostMapping
    public ResponseEntity<String> updateTeamTable() {
        int teams = ingestService.ingest();
        return ResponseEntity.ok("Successfully updated "+ teams +" teams in the table.");
    }




}
