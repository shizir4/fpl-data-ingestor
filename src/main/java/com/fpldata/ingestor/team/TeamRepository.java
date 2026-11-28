package com.fpldata.ingestor.team;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface TeamRepository extends JpaRepository<Team, Integer> {
}
