package com.fpldata.ingestor.ingest.bootstrap;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import org.springframework.stereotype.Component;

import com.fpldata.ingestor.chip.Chip;
import com.fpldata.ingestor.gameweek.Gameweek;
import com.fpldata.ingestor.phase.Phase;
import com.fpldata.ingestor.player.Player;
import com.fpldata.ingestor.position.Position;
import com.fpldata.ingestor.team.Team;

import tools.jackson.databind.JsonNode;

@Component
public class BootstrapStaticMapper {

    public BootstrapStaticSnapshot toSnapshot(JsonNode root) {
        return new BootstrapStaticSnapshot(
                map(root.get("element_types"), this::toPosition),
                map(root.get("teams"), this::toTeam),
                map(root.get("events"), this::toGameweek),
                map(root.get("elements"), this::toPlayer),
                map(root.get("chips"), this::toChip),
                map(root.get("phases"), this::toPhase));
    }

    private <T> List<T> map(JsonNode array, Function<JsonNode, T> mapper) {
        List<T> result = new ArrayList<>();
        if (array != null && !array.isNull()) {
            for (JsonNode node : array) {
                result.add(mapper.apply(node));
            }
        }
        return result;
    }

    /** element_types -> positions. */
    Position toPosition(JsonNode node) {
        Position position = new Position();
        position.setId(integer(node, "id"));
        position.setSingularName(text(node, "singular_name"));
        position.setSingularNameShort(text(node, "singular_name_short"));
        position.setPluralName(text(node, "plural_name"));
        position.setPluralNameShort(text(node, "plural_name_short"));
        position.setSquadSelect(intOrZero(node, "squad_select"));
        position.setSquadMinSelect(integer(node, "squad_min_select"));
        position.setSquadMaxSelect(integer(node, "squad_max_select"));
        position.setSquadMinPlay(intOrZero(node, "squad_min_play"));
        position.setSquadMaxPlay(intOrZero(node, "squad_max_play"));
        position.setUiShirtSpecific(bool(node, "ui_shirt_specific"));
        position.setElementCount(intOrZero(node, "element_count"));
        return position;
    }

    /** teams -> teams; the payload calls the league position "position". */
    Team toTeam(JsonNode node) {
        Team team = new Team();
        team.setId(integer(node, "id"));
        team.setCode(integer(node, "code"));
        team.setDraw(integer(node, "draw"));
        team.setForm(text(node, "form"));
        team.setLoss(integer(node, "loss"));
        team.setName(text(node, "name"));
        team.setPlayed(integer(node, "played"));
        team.setPoints(integer(node, "points"));
        team.setLeaguePosition(integer(node, "position"));
        team.setShortName(text(node, "short_name"));
        team.setStrength(integer(node, "strength"));
        team.setTeamDivision(integer(node, "team_division"));
        team.setUnavailable(bool(node, "unavailable"));
        team.setWin(integer(node, "win"));
        team.setLinkUrl(text(node, "link_url"));
        team.setStrengthOverallHome(integer(node, "strength_overall_home"));
        team.setStrengthOverallAway(integer(node, "strength_overall_away"));
        team.setStrengthAttackHome(integer(node, "strength_attack_home"));
        team.setStrengthAttackAway(integer(node, "strength_attack_away"));
        team.setStrengthDefenceHome(integer(node, "strength_defence_home"));
        team.setStrengthDefenceAway(integer(node, "strength_defence_away"));
        team.setPulseId(integer(node, "pulse_id"));
        return team;
    }

    /**
     * events -> gameweeks. is_* -> current/next/previous, and top_element_points comes from the
     * nested top_element_info.points.
     */
    Gameweek toGameweek(JsonNode node) {
        Gameweek gameweek = new Gameweek();
        gameweek.setId(integer(node, "id"));
        gameweek.setName(text(node, "name"));
        gameweek.setDeadlineTime(time(node, "deadline_time"));
        gameweek.setReleaseTime(time(node, "release_time"));
        gameweek.setDeadlineTimeEpoch(longValue(node, "deadline_time_epoch"));
        gameweek.setDeadlineTimeGameOffset(integer(node, "deadline_time_game_offset"));
        gameweek.setAverageEntryScore(integer(node, "average_entry_score"));
        gameweek.setHighestScore(integer(node, "highest_score"));
        gameweek.setHighestScoringEntry(integer(node, "highest_scoring_entry"));
        gameweek.setRankedCount(integer(node, "ranked_count"));
        gameweek.setTransfersMade(longValue(node, "transfers_made"));
        gameweek.setFinished(bool(node, "finished"));
        gameweek.setDataChecked(bool(node, "data_checked"));
        gameweek.setReleased(bool(node, "released"));
        gameweek.setCanEnter(bool(node, "can_enter"));
        gameweek.setCanManage(bool(node, "can_manage"));
        gameweek.setCupLeaguesCreated(bool(node, "cup_leagues_created"));
        gameweek.setH2hKoMatchesCreated(bool(node, "h2h_ko_matches_created"));
        gameweek.setCurrent(bool(node, "is_current"));
        gameweek.setNext(bool(node, "is_next"));
        gameweek.setPrevious(bool(node, "is_previous"));
        gameweek.setMostSelected(integer(node, "most_selected"));
        gameweek.setMostTransferredIn(integer(node, "most_transferred_in"));
        gameweek.setMostCaptained(integer(node, "most_captained"));
        gameweek.setMostViceCaptained(integer(node, "most_vice_captained"));
        gameweek.setTopElement(integer(node, "top_element"));
        gameweek.setTopElementPoints(topElementPoints(node));
        return gameweek;
    }

    /** elements -> players; elements.team -> teamId, elements.element_type -> positionId. */
    Player toPlayer(JsonNode node) {
        Player player = new Player();
        player.setId(integer(node, "id"));
        player.setCode(intOrZero(node, "code"));
        player.setFirstName(text(node, "first_name"));
        player.setSecondName(text(node, "second_name"));
        player.setWebName(text(node, "web_name"));
        player.setKnownName(text(node, "known_name"));
        player.setPhoto(text(node, "photo"));
        player.setOptaCode(text(node, "opta_code"));
        player.setBirthDate(date(node, "birth_date"));
        player.setRegion(integer(node, "region"));
        player.setSquadNumber(integer(node, "squad_number"));
        player.setTeamJoinDate(date(node, "team_join_date"));
        player.setTeamId(intOrZero(node, "team"));
        player.setTeamCode(integer(node, "team_code"));
        player.setPositionId(intOrZero(node, "element_type"));
        player.setStatus(text(node, "status"));
        player.setNews(text(node, "news"));
        player.setNewsAdded(time(node, "news_added"));
        player.setChanceOfPlayingNextRound(integer(node, "chance_of_playing_next_round"));
        player.setChanceOfPlayingThisRound(integer(node, "chance_of_playing_this_round"));
        player.setSpecial(bool(node, "special"));
        player.setInDreamteam(bool(node, "in_dreamteam"));
        player.setRemoved(bool(node, "removed"));
        player.setCanSelect(bool(node, "can_select"));
        player.setCanTransact(bool(node, "can_transact"));
        player.setHasTemporaryCode(bool(node, "has_temporary_code"));
        player.setNowCost(intOrZero(node, "now_cost"));
        player.setCostChangeEvent(intOrZero(node, "cost_change_event"));
        player.setCostChangeEventFall(intOrZero(node, "cost_change_event_fall"));
        player.setCostChangeStart(intOrZero(node, "cost_change_start"));
        player.setCostChangeStartFall(intOrZero(node, "cost_change_start_fall"));
        player.setValueForm(decimal(node, "value_form"));
        player.setValueSeason(decimal(node, "value_season"));
        player.setSelectedByPercent(decimal(node, "selected_by_percent"));
        player.setTransfersIn(longOrZero(node, "transfers_in"));
        player.setTransfersOut(longOrZero(node, "transfers_out"));
        player.setTransfersInEvent(intOrZero(node, "transfers_in_event"));
        player.setTransfersOutEvent(intOrZero(node, "transfers_out_event"));
        player.setDreamteamCount(intOrZero(node, "dreamteam_count"));
        player.setMinutes(intOrZero(node, "minutes"));
        player.setStarts(intOrZero(node, "starts"));
        player.setGoalsScored(intOrZero(node, "goals_scored"));
        player.setAssists(intOrZero(node, "assists"));
        player.setCleanSheets(intOrZero(node, "clean_sheets"));
        player.setGoalsConceded(intOrZero(node, "goals_conceded"));
        player.setOwnGoals(intOrZero(node, "own_goals"));
        player.setPenaltiesMissed(intOrZero(node, "penalties_missed"));
        player.setPenaltiesSaved(intOrZero(node, "penalties_saved"));
        player.setYellowCards(intOrZero(node, "yellow_cards"));
        player.setRedCards(intOrZero(node, "red_cards"));
        player.setSaves(intOrZero(node, "saves"));
        player.setBonus(intOrZero(node, "bonus"));
        player.setBps(intOrZero(node, "bps"));
        player.setTotalPoints(intOrZero(node, "total_points"));
        player.setEventPoints(intOrZero(node, "event_points"));
        player.setInfluence(decimal(node, "influence"));
        player.setCreativity(decimal(node, "creativity"));
        player.setThreat(decimal(node, "threat"));
        player.setIctIndex(decimal(node, "ict_index"));
        player.setClearancesBlocksInterceptions(intOrZero(node, "clearances_blocks_interceptions"));
        player.setRecoveries(intOrZero(node, "recoveries"));
        player.setTackles(intOrZero(node, "tackles"));
        player.setDefensiveContribution(intOrZero(node, "defensive_contribution"));
        player.setExpectedGoals(decimal(node, "expected_goals"));
        player.setExpectedAssists(decimal(node, "expected_assists"));
        player.setExpectedGoalInvolvements(decimal(node, "expected_goal_involvements"));
        player.setExpectedGoalsConceded(decimal(node, "expected_goals_conceded"));
        player.setForm(decimal(node, "form"));
        player.setPointsPerGame(decimal(node, "points_per_game"));
        player.setEpNext(decimal(node, "ep_next"));
        player.setEpThis(decimal(node, "ep_this"));
        player.setCornersAndIndirectFreekicksOrder(integer(node, "corners_and_indirect_freekicks_order"));
        player.setCornersAndIndirectFreekicksText(text(node, "corners_and_indirect_freekicks_text"));
        player.setDirectFreekicksOrder(integer(node, "direct_freekicks_order"));
        player.setDirectFreekicksText(text(node, "direct_freekicks_text"));
        player.setPenaltiesOrder(integer(node, "penalties_order"));
        player.setPenaltiesText(text(node, "penalties_text"));
        return player;
    }

    Chip toChip(JsonNode node) {
        Chip chip = new Chip();
        chip.setId(integer(node, "id"));
        chip.setName(text(node, "name"));
        chip.setChipType(text(node, "chip_type"));
        chip.setNumber(integer(node, "number"));
        chip.setStartEvent(intOrZero(node, "start_event"));
        chip.setStopEvent(intOrZero(node, "stop_event"));
        return chip;
    }

    Phase toPhase(JsonNode node) {
        Phase phase = new Phase();
        phase.setId(integer(node, "id"));
        phase.setName(text(node, "name"));
        phase.setStartEvent(intOrZero(node, "start_event"));
        phase.setStopEvent(intOrZero(node, "stop_event"));
        phase.setHighestScore(integer(node, "highest_score"));
        return phase;
    }

    /* takes "top_element_info": { "id": 115, "points": 17}
     * returns the value of points
     */
    private static Integer topElementPoints(JsonNode node) {
        JsonNode info = node.get("top_element_info");
        return info == null || info.isNull() ? null : integer(info, "points");
    }

    //"an Integer or null, never a primitive and never an exception"
    private static Integer integer(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asInt();
    }

    private static Long longValue(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asLong();
    }

    private static BigDecimal decimal(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : new BigDecimal(value.asString());
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asString();
    }

    private static boolean bool(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value != null && value.asBoolean();
    }

    private static OffsetDateTime time(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : OffsetDateTime.parse(value.asString());
    }

    private static LocalDate date(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : LocalDate.parse(value.asString());
    }

    private static int intOrZero(JsonNode node, String field) {
        Integer value = integer(node, field);
        return value == null ? 0 : value;
    }

    private static long longOrZero(JsonNode node, String field) {
        Long value = longValue(node, field);
        return value == null ? 0L : value;
    }
}
