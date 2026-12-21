package com.fpldata.ingestor.team;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "teams")
public class Team {

    @Id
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

    public Team() {
    }

    public void setId(Integer id) { this.id = id; }
    public void setCode(Integer code) { this.code = code; }
    public void setDraw(Integer draw) { this.draw = draw; }
    public void setForm(String form) { this.form = form; }
    public void setLoss(Integer loss) { this.loss = loss; }
    public void setName(String name) { this.name = name; }
    public void setPlayed(Integer played) { this.played = played; }
    public void setPoints(Integer points) { this.points = points; }
    public void setLeaguePosition(Integer leaguePosition) { this.leaguePosition = leaguePosition; }
    public void setShortName(String shortName) { this.shortName = shortName; }
    public void setStrength(Integer strength) { this.strength = strength; }
    public void setTeamDivision(Integer teamDivision) { this.teamDivision = teamDivision; }
    public void setUnavailable(Boolean unavailable) { this.unavailable = unavailable; }
    public void setWin(Integer win) { this.win = win; }
    public void setLinkUrl(String linkUrl) { this.linkUrl = linkUrl; }
    public void setStrengthOverallHome(Integer strengthOverallHome) { this.strengthOverallHome = strengthOverallHome; }
    public void setStrengthOverallAway(Integer strengthOverallAway) { this.strengthOverallAway = strengthOverallAway; }
    public void setStrengthAttackHome(Integer strengthAttackHome) { this.strengthAttackHome = strengthAttackHome; }
    public void setStrengthAttackAway(Integer strengthAttackAway) { this.strengthAttackAway = strengthAttackAway; }
    public void setStrengthDefenceHome(Integer strengthDefenceHome) { this.strengthDefenceHome = strengthDefenceHome; }
    public void setStrengthDefenceAway(Integer strengthDefenceAway) { this.strengthDefenceAway = strengthDefenceAway; }
    public void setPulseId(Integer pulseId) { this.pulseId = pulseId; }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

}
