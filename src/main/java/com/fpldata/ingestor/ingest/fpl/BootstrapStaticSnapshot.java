package com.fpldata.ingestor.ingest.fpl;

import java.util.List;

import com.fpldata.ingestor.team.Team;


public record BootstrapStaticSnapshot(List<Team> teams) {
}
