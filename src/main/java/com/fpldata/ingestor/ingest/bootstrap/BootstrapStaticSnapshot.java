package com.fpldata.ingestor.ingest.bootstrap;

import java.util.List;

import com.fpldata.ingestor.chip.Chip;
import com.fpldata.ingestor.gameweek.Gameweek;
import com.fpldata.ingestor.phase.Phase;
import com.fpldata.ingestor.player.Player;
import com.fpldata.ingestor.position.Position;
import com.fpldata.ingestor.team.Team;

//snapshot of entities-> to sent them to the writer
public record BootstrapStaticSnapshot(
        List<Position> positions,
        List<Team> teams,
        List<Gameweek> gameweeks,
        List<Player> players,
        List<Chip> chips,
        List<Phase> phases) {
}
