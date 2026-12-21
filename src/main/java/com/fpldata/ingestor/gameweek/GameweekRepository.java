package com.fpldata.ingestor.gameweek;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.Optional;

public interface GameweekRepository extends JpaRepository<Gameweek, Integer> {

    Optional<Gameweek> findByCurrentTrue(); //finds current gameweek

    Optional<Gameweek> findFirstByDeadlineTimeLessThanEqualOrderByDeadlineTimeDesc(OffsetDateTime now);
}
