package com.fpldata.ingestor.team;
import lombok.Data;

@Data
public class TeamDTO {

    private Integer id;
    private Integer code;
    private Integer draw;
    private String form;
    private Integer loss;
    private String name;
    private Integer played;
    private Integer points;
    private Integer leaguePosition;
    private String shortName;
    private Integer strength;
    private Integer teamDivision;
    private Boolean unavailable;
    private Integer win;
    private String linkUrl;
    private Integer strengthOverallHome;
    private Integer strengthOverallAway;
    private Integer strengthAttackHome;
    private Integer strengthAttackAway;
    private Integer strengthDefenceHome;
    private Integer strengthDefenceAway;
    private Integer pulseId;

    public TeamDTO(Integer id, Integer code, Integer draw, String form, Integer loss, String name, Integer played, Integer points, Integer leaguePosition, String shortName, Integer strength, Integer teamDivision, Boolean unavailable, Integer win, String linkUrl, Integer strengthOverallHome, Integer strengthOverallAway, Integer strengthAttackHome, Integer strengthAttackAway, Integer strengthDefenceHome, Integer strengthDefenceAway, Integer pulseId) {
        this.id = id;
        this.code = code;
        this.draw = draw;
        this.form = form;
        this.loss = loss;
        this.name = name;
        this.played = played;
        this.points = points;
        this.leaguePosition = leaguePosition;
        this.shortName = shortName;
        this.strength = strength;
        this.teamDivision = teamDivision;
        this.unavailable = unavailable;
        this.win = win;
        this.linkUrl = linkUrl;
        this.strengthOverallHome = strengthOverallHome;
        this.strengthOverallAway = strengthOverallAway;
        this.strengthAttackHome = strengthAttackHome;
        this.strengthAttackAway = strengthAttackAway;
        this.strengthDefenceHome = strengthDefenceHome;
        this.strengthDefenceAway = strengthDefenceAway;
        this.pulseId = pulseId;
    }

    public void copy(Team team) {
        team.setId(id);
        team.setCode(code);
        team.setDraw(draw);
        team.setForm(form);
        team.setLoss(loss);
        team.setName(name);
        team.setPlayed(played);
        team.setPoints(points);
        team.setLeaguePosition(leaguePosition);
        team.setShortName(shortName);
        team.setStrength(strength);
        team.setTeamDivision(teamDivision);
        team.setUnavailable(unavailable);
        team.setWin(win);
        team.setLinkUrl(linkUrl);
        team.setStrengthOverallHome(strengthOverallHome);
        team.setStrengthOverallAway(strengthOverallAway);
        team.setStrengthAttackHome(strengthAttackHome);
        team.setStrengthAttackAway(strengthAttackAway);
        team.setStrengthDefenceHome(strengthDefenceHome);
        team.setStrengthDefenceAway(strengthDefenceAway);
        team.setPulseId(pulseId);
    }

}
