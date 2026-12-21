package com.fpldata.ingestor.position;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PositionRepository extends JpaRepository<Position, Integer> {

    Optional<Position> findBySingularNameShortIgnoreCase(String singularNameShort);
}
