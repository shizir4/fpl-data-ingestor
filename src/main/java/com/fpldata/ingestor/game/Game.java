package com.fpldata.ingestor.game;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

@Entity
@Table(name = "games")
public class Game {

    @Id
    private Integer id;

    private int code;

    @Column(name = "gameweek_id")
    private Integer gameweekId;

    @Column(name = "kickoff_time")
    private OffsetDateTime kickoffTime;

    private boolean started;

    private boolean finished;

    @Column(name = "finished_provisional")
    private boolean finishedProvisional;

    private int minutes;

    @Column(name = "home_team_id")
    private int homeTeamId;

    @Column(name = "away_team_id")
    private int awayTeamId;

    @Column(name = "home_score")
    private Integer homeScore;

    @Column(name = "away_score")
    private Integer awayScore;

    /*The kickoff time may change
        true → the kickoff_time is provisional and may still move (slot not confirmed).
        false → the kickoff time is not marked provisional; treat it as the scheduled time.
     */
    @Column(name = "provisional_start_time")
    private boolean provisionalStartTime;

    public Game() {
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public void setGameweekId(Integer gameweekId) {
        this.gameweekId = gameweekId;
    }

    public void setKickoffTime(OffsetDateTime kickoffTime) {
        this.kickoffTime = kickoffTime;
    }

    public void setStarted(boolean started) {
        this.started = started;
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    public void setFinishedProvisional(boolean finishedProvisional) {
        this.finishedProvisional = finishedProvisional;
    }

    public void setMinutes(int minutes) {
        this.minutes = minutes;
    }

    public void setHomeTeamId(int homeTeamId) {
        this.homeTeamId = homeTeamId;
    }

    public void setAwayTeamId(int awayTeamId) {
        this.awayTeamId = awayTeamId;
    }

    public void setHomeScore(Integer homeScore) {
        this.homeScore = homeScore;
    }

    public void setAwayScore(Integer awayScore) {
        this.awayScore = awayScore;
    }

    public void setProvisionalStartTime(boolean provisionalStartTime) {
        this.provisionalStartTime = provisionalStartTime;
    }

    public Integer getId() {
        return id;
    }

    public Integer getGameweekId() {
        return gameweekId;
    }

    public boolean getFinishedProvisional() {
        return finishedProvisional;
    }

    public boolean getFinished() {
        return finished;
    }

    public OffsetDateTime getKickoffTime() {
        return kickoffTime;
    }

    public int getCode() {
        return code;
    }

    public boolean isStarted() {
        return started;
    }

    public int getMinutes() {
        return minutes;
    }

    public int getHomeTeamId() {
        return homeTeamId;
    }

    public int getAwayTeamId() {
        return awayTeamId;
    }

    public Integer getHomeScore() {
        return homeScore;
    }

    public Integer getAwayScore() {
        return awayScore;
    }

    public boolean isProvisionalStartTime() {
        return provisionalStartTime;
    }
}
