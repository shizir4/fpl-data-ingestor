package com.fpldata.ingestor.ingest.fixtures;

import static com.fpldata.ingestor.ingest.JsonFields.integer;
import static com.fpldata.ingestor.ingest.JsonFields.bool;
import static com.fpldata.ingestor.ingest.JsonFields.time;
import static com.fpldata.ingestor.ingest.JsonFields.mapArray;

import java.util.List;

import com.fpldata.ingestor.game.Game;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

@Component
public class FixturesMapper {

    public List<Game> toList(JsonNode root) {
        return mapArray(root, this::toGame);
    }

    Game toGame(JsonNode node) {
        Game game = new Game();
        game.setId(integer(node, "id"));
        game.setCode(integer(node, "code"));
        game.setGameweekId(integer(node, "event"));
        game.setKickoffTime(time(node, "kickoff_time"));
        game.setStarted(bool(node, "started"));
        game.setFinished(bool(node, "finished"));
        game.setFinishedProvisional(bool(node, "finished_provisional"));
        game.setMinutes(integer(node, "minutes"));
        game.setHomeTeamId(integer(node, "team_h"));
        game.setAwayTeamId(integer(node, "team_a"));
        game.setHomeScore(integer(node, "team_h_score"));
        game.setAwayScore(integer(node, "team_a_score"));
        game.setProvisionalStartTime(bool(node, "provisional_start_time"));
        return game;
    }

}
