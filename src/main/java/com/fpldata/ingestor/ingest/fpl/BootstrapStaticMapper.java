package com.fpldata.ingestor.ingest.fpl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.fpldata.ingestor.team.Team;

import tools.jackson.databind.JsonNode;

/**
 * Maps the bootstrap-static JSON tree onto entities.
 *
 * Teams only for now. Only the fields the schema stores are read, so new
 * upstream fields cannot break ingestion. The single rename is
 * teams.position -> league_position.
 */
@Component
public class BootstrapStaticMapper {

    public BootstrapStaticSnapshot toSnapshot(JsonNode root) {
        JsonNode array = root.path("teams");
        if (!array.isArray()) {
            throw new IllegalStateException("bootstrap-static is missing the 'teams' array");
        }

        List<Team> teams = new ArrayList<>(array.size());
        for (JsonNode node : array) {
            teams.add(toTeam(node)); //convert and add to list
        }
        return new BootstrapStaticSnapshot(teams);
    }

    private Team toTeam(JsonNode node) {
        Team team = new Team();
        team.setId(requiredInt(node, "id"));
        team.setCode(requiredInt(node, "code"));
        team.setName(text(node, "name"));
        team.setShortName(text(node, "short_name"));
        team.setLeaguePosition(integer(node, "position"));
        team.setPlayed(intOrZero(node, "played"));
        team.setWin(intOrZero(node, "win"));
        team.setDraw(intOrZero(node, "draw"));
        team.setLoss(intOrZero(node, "loss"));
        team.setPoints(intOrZero(node, "points"));
        team.setForm(textOrNull(node, "form"));
        team.setStrength(integer(node, "strength"));
        team.setStrengthOverallHome(integer(node, "strength_overall_home"));
        team.setStrengthOverallAway(integer(node, "strength_overall_away"));
        team.setStrengthAttackHome(integer(node, "strength_attack_home"));
        team.setStrengthAttackAway(integer(node, "strength_attack_away"));
        team.setStrengthDefenceHome(integer(node, "strength_defence_home"));
        team.setStrengthDefenceAway(integer(node, "strength_defence_away"));
        team.setUnavailable(bool(node, "unavailable"));
        team.setTeamDivision(integer(node, "team_division"));
        team.setPulseId(integer(node, "pulse_id"));
        team.setLinkUrl(textOrNull(node, "link_url"));
        return team;
    }

    // ---------------------------------------------------------------- JSON ---

    private static JsonNode value(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value;
    }

    private static int requiredInt(JsonNode node, String field) {
        JsonNode value = value(node, field);
        if (value == null) {
            throw new IllegalStateException("missing required integer '" + field + "'");
        }
        return value.asInt();
    }

    private static Integer integer(JsonNode node, String field) {
        JsonNode value = value(node, field);
        return value == null ? null : value.asInt();
    }

    private static int intOrZero(JsonNode node, String field) {
        Integer value = integer(node, field);
        return value == null ? 0 : value;
    }

    private static String text(JsonNode node, String field) {
        String value = textOrNull(node, field);
        return value == null ? "" : value;
    }

    private static String textOrNull(JsonNode node, String field) {
        JsonNode value = value(node, field);
        return value == null ? null : value.asText();
    }

    private static boolean bool(JsonNode node, String field) {
        JsonNode value = value(node, field);
        return value != null && value.asBoolean();
    }
}
