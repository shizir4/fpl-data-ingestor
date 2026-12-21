package com.fpldata.ingestor.ingest.bootstrap;

//returns the row counts after ingest is complete.
public record BootstrapStaticCounts(
        int positions,
        int teams,
        int gameweeks,
        int players,
        int chips,
        int phases) {
}
