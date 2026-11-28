package com.fpldata.ingestor.ingest;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fpldata.ingestor.ingest.fpl.BootstrapStaticSnapshot;
import com.fpldata.ingestor.team.TeamRepository;

@Service
public class BootstrapStaticWriter {

    private final TeamRepository teamRepository;
    //others:
    //private final PlayerRepository playerRepository;

    public BootstrapStaticWriter(TeamRepository teamRepository) {
        this.teamRepository = teamRepository;
    }

    @Transactional
    public int write(BootstrapStaticSnapshot snapshot) {
        teamRepository.saveAll(snapshot.teams());
        teamRepository.flush();
        return snapshot.teams().size();
    }

    //TODO: for other tables
}
