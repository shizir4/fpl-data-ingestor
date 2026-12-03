package com.fpldata.ingestor.gameweek;

import org.springframework.data.jpa.repository.JpaRepository;

public interface GameweekRepository extends JpaRepository<Gameweek, Integer> {
}
