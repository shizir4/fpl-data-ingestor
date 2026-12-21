package com.fpldata.ingestor.standing;

import com.fpldata.ingestor.game.Game;
import com.fpldata.ingestor.game.GameService;
import com.fpldata.ingestor.gameweek.GameweekService;
import com.fpldata.ingestor.team.Team;
import com.fpldata.ingestor.team.TeamService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class StandingService {

    private final StandingRepository standingRepository;
    private final TeamService teamService;
    private final GameweekService gameweekService;
    private final GameService gameService;

    public StandingService(StandingRepository standingRepository,
                           TeamService teamService,
                           GameweekService gameweekService,
                           GameService gameService) {
        this.standingRepository = standingRepository;
        this.teamService = teamService;
        this.gameweekService = gameweekService;
        this.gameService = gameService;
    }

    public List<Standing> getStandings() {
        return sortStandings(standingRepository.findAll());
    }

    public List<Standing> getLiveStandings() {
        //get current gameweek
        int currentGameweek = gameweekService.getCurrentGameweek();

        //get the standing list with finished games:
        List<Standing> standings = standingRepository.findAll();

        //add live game results:
        List<Game> currentGames = gameService.findGamesByGameweek(currentGameweek);
        List<Standing> liveStandings  = calculateLiveStandings(standings, currentGames);
        return sortStandings(liveStandings);
    }

    public List<Standing> calculateLiveStandings(List<Standing> standings, List<Game> currentGames) {
        List<Standing> liveStandings = new ArrayList<>();
        for (Game game : currentGames) { //all games of the gameweek
            Standing homeStanding = getOrCreateLiveStanding(game.getHomeTeamId());
            Standing awayStanding = getOrCreateLiveStanding(game.getAwayTeamId());

            //apply match result for both teams if the game is in play
            if (isInPlay(homeStanding, game.getGameweekId())) {
                applyResult(homeStanding, game.getHomeScore(), game.getAwayScore());
                applyResult(awayStanding, game.getAwayScore(), game.getHomeScore());
            }

            liveStandings.add(homeStanding);
            liveStandings.add(awayStanding);
        }

        liveStandings = addMissingTeams(standings, liveStandings);
        return liveStandings;
    }

    public Integer getAsOfGameweek() {
        return gameService.findLatestGameweekWithResult();
    }

    public boolean isFinalized(Integer gameweekId) {
        if (gameweekId == null) {
            return false;
        }
        return gameService.countByGameweekIdAndFinishedFalse(gameweekId) == 0;
    }

    public boolean isInPlay(Standing standing, int gameweekId) {
        int teamId = standing.getId();
        return gameService.isTeamInPlay(teamId, gameweekId) > 0;
    }
    
    //Ties resolve by goal difference, then goals for, then team name.
    public List<Standing> sortStandings(List<Standing> standings) {
        Map<Integer, String> teamNames = teamService.getAllTeams().stream()
                .collect(Collectors.toMap(Team::getId, Team::getName));

        return standings.stream()
                .sorted(standingsOrder(teamNames))
                .toList();
    }

    static Comparator<Standing> standingsOrder(Map<Integer, String> teamNames) {
        return Comparator
                .comparingInt(Standing::getPoints).reversed()
                .thenComparing(Comparator.comparingInt(Standing::goalDifference).reversed())
                .thenComparing(Comparator.comparingInt(Standing::getGoalsFor).reversed())
                .thenComparing(s -> teamNames.get(s.getId()));
    }

    public List<Standing> calculateStandings(List<Game> games) {
        List<Standing> standings = new ArrayList<>();

        //remove everything in the table and compute again everytime games are updated
        standingRepository.deleteAllInBatch();

        for(Game game : games) {
            if (game.getFinishedProvisional()) { //check if the game is completed
                //check if the team exists in standings table:
                int homeId = game.getHomeTeamId();
                int awayId = game.getAwayTeamId();

                Standing homeStanding = getOrCreateStanding(homeId);
                Standing awayStanding = getOrCreateStanding(awayId);

                //apply match result for both teams
                int homeScore = game.getHomeScore();
                int awayScore = game.getAwayScore();

                applyResult(homeStanding, homeScore, awayScore);
                applyResult(awayStanding, awayScore, homeScore);

            }
        }
        standings = standingRepository.findAll();
        return standings;
    }

    private Standing getOrCreateStanding(int id) {
        return standingRepository.findById(id).orElseGet(() -> createStanding(id));
    }

    public String getTeamNameById(Integer id) {
       return teamService.getTeamNameById(id);
    }

    private Standing createStanding(int id) {
        return standingRepository.save(newStanding(id));
    }

    private Standing getOrCreateLiveStanding(int teamId) {
        return standingRepository.findById(teamId)
                .orElseGet(() -> newStanding(teamId));
    }

    private Standing newStanding(int teamId) {
        Standing standing = new Standing();
        standing.setId(teamId);
        standing.setPlayed(0);
        standing.setWin(0);
        standing.setDraw(0);
        standing.setLoss(0);
        standing.setGoalsFor(0);
        standing.setGoalsAgainst(0);
        standing.setPoints(0);
        return standing;
    }

    private void applyResult(Standing standing, int scored, int conceded) {
        standing.setPlayed(standing.getPlayed() + 1);
        standing.setGoalsFor(standing.getGoalsFor() + scored);
        standing.setGoalsAgainst(standing.getGoalsAgainst() + conceded);

        if (scored > conceded) { //win
            standing.setWin(standing.getWin() + 1);
            standing.setPoints(standing.getPoints() + 3);
        } else if (scored == conceded) { //draw
            standing.setDraw(standing.getDraw() + 1);
            standing.setPoints(standing.getPoints() + 1);
        } else { //loss
            standing.setLoss(standing.getLoss() + 1);
        }
    }

    public List<StandingResponse> getStandingResponseList(List<Standing> standings, boolean isLive) {
        Integer asOfGameweek = isLive ? gameweekService.getCurrentGameweek() : getAsOfGameweek();
        boolean finalized = isFinalized(asOfGameweek);
        List<StandingResponse> standingResponses = new ArrayList<>();

        int position = 1;
        for (Standing standing : standings) {
            String teamName = getTeamNameById(standing.getId());
            boolean inPlay = isLive && isInPlay(standing, asOfGameweek);

            StandingResponse response = new StandingResponse(
                    position,
                    standing.getId(),
                    teamName,
                    standing.getPlayed(),
                    standing.getWin(),
                    standing.getDraw(),
                    standing.getLoss(),
                    standing.getGoalsFor(),
                    standing.getGoalsAgainst(),
                    standing.goalDifference(),
                    standing.getPoints(),
                    asOfGameweek,
                    finalized,
                    inPlay

            );
            standingResponses.add(response);
            position++;
        }
        return standingResponses;
    }


    //if a team is missing in the current gameweek games(for ex: postponed game), get that team for the liveStandings table
    public List<Standing> addMissingTeams(List<Standing> standings, List<Standing> liveStandings) {
        Set<Integer> liveIds = liveStandings.stream()
                .map(Standing::getId)
                .collect(Collectors.toSet());
        Map<Integer, Standing> persistedByTeam = standings.stream()
                .collect(Collectors.toMap(Standing::getId, s -> s));

        for (Team team : teamService.getAllTeams()) {
            if (liveIds.contains(team.getId())) {
                continue;
            }
            Standing persisted = persistedByTeam.get(team.getId());
            liveStandings.add(persisted != null ? persisted : newStanding(team.getId()));
        }
        return liveStandings;
    }
}
