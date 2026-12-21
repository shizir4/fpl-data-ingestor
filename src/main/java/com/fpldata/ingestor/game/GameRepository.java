package com.fpldata.ingestor.game;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface GameRepository extends JpaRepository<Game, Integer> {

    @Query("""
        select new com.fpldata.ingestor.game.GameView(
            g.id, g.gameweekId, g.homeTeamId, h.name, g.awayTeamId, a.name,
            g.homeScore, g.awayScore, g.kickoffTime)
        from Game g
        join Team h on h.id = g.homeTeamId
        join Team a on a.id = g.awayTeamId
        order by g.kickoffTime nulls last
        """)
    List<GameView> findAllGameViews();

    @Query("""
        select new com.fpldata.ingestor.game.GameView(
            g.id, g.gameweekId, g.homeTeamId, h.name, g.awayTeamId, a.name,
            g.homeScore, g.awayScore, g.kickoffTime)
        from Game g
        join Team h on h.id = g.homeTeamId
        join Team a on a.id = g.awayTeamId
        where g.gameweekId = :gameweekId
        order by g.kickoffTime nulls last
        """)
    List<GameView> findGameViewsByGameweekId(@Param("gameweekId") int gameweekId);

    @Query("select max(g.gameweekId) from Game g where g.finishedProvisional = true")
    Integer findLatestGameweekWithResult();

    long countByGameweekIdAndFinishedFalse(int gameweekId);

    List<Game> findGamesByGameweekId(@Param("gameweekId") int gameweekId);

    @Query("""
    select count(g) from Game g
    where g.gameweekId = :gameweekId
      and g.started = true
      and g.finishedProvisional = false
      and (g.homeTeamId = :teamId or g.awayTeamId = :teamId)
    """)
    long isTeamInPlay(@Param("teamId") int teamId, @Param("gameweekId") int gameweekId);


    //find matchdays -> whether a given London date has at least one scheduled fixture
    boolean existsByKickoffTimeGreaterThanEqualAndKickoffTimeLessThan(
            OffsetDateTime start, OffsetDateTime end);
}
