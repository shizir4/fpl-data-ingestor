package com.fpldata.ingestor.ingest;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.fpldata.ingestor.game.Game;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

@Component
public class FixturesMapper {

    private <T> List<T> map(JsonNode array, Function<JsonNode, T> mapper) {
        List<T> result = new ArrayList<>();
        if (array != null && !array.isNull()) {
            for (JsonNode node : array) {
                result.add(mapper.apply(node));
            }
        }
        return result;
    }

    Game toGame(JsonNode node) {
        Game game = new Game();
        //TODO
        return game;
    }
}
