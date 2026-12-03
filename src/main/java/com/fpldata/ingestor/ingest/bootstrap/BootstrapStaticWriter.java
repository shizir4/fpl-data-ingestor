package com.fpldata.ingestor.ingest.bootstrap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fpldata.ingestor.chip.ChipRepository;
import com.fpldata.ingestor.gameweek.GameweekRepository;
import com.fpldata.ingestor.phase.PhaseRepository;
import com.fpldata.ingestor.player.PlayerRepository;
import com.fpldata.ingestor.position.PositionRepository;
import com.fpldata.ingestor.team.TeamRepository;

@Service
public class BootstrapStaticWriter {

    private final PositionRepository positionRepository;
    private final TeamRepository teamRepository;
    private final GameweekRepository gameweekRepository;
    private final PlayerRepository playerRepository;
    private final ChipRepository chipRepository;
    private final PhaseRepository phaseRepository;

    public BootstrapStaticWriter(PositionRepository positionRepository,
                                 TeamRepository teamRepository,
                                 GameweekRepository gameweekRepository,
                                 PlayerRepository playerRepository,
                                 ChipRepository chipRepository,
                                 PhaseRepository phaseRepository) {
        this.positionRepository = positionRepository;
        this.teamRepository = teamRepository;
        this.gameweekRepository = gameweekRepository;
        this.playerRepository = playerRepository;
        this.chipRepository = chipRepository;
        this.phaseRepository = phaseRepository;
    }

    @Transactional
    public void write(BootstrapStaticSnapshot snapshot) {
        positionRepository.saveAllAndFlush(snapshot.positions());
        teamRepository.saveAllAndFlush(snapshot.teams());
        gameweekRepository.saveAllAndFlush(snapshot.gameweeks());
        playerRepository.saveAllAndFlush(snapshot.players());
        chipRepository.saveAllAndFlush(snapshot.chips());
        phaseRepository.saveAllAndFlush(snapshot.phases());
    }
}
