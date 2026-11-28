package com.fpldata.ingestor.team;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "teams")
@Data
@NoArgsConstructor
@AllArgsConstructor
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

    @Column(name = "league_position")
    private Integer leaguePosition;

    @Column(name = "short_name")
    private String shortName;

    private Integer strength;

    @Column(name = "team_division")
    private Integer teamDivision;

    private Boolean unavailable;

    private Integer win;

    @Column(name = "link_url")
    private String linkUrl;

    @Column(name = "strength_overall_home")
    private Integer strengthOverallHome;

    @Column(name = "strength_overall_away")
    private Integer strengthOverallAway;

    @Column(name = "strength_attack_home")
    private Integer strengthAttackHome;

    @Column(name = "strength_attack_away")
    private Integer strengthAttackAway;

    @Column(name = "strength_defence_home")
    private Integer strengthDefenceHome;

    @Column(name = "strength_defence_away")
    private Integer strengthDefenceAway;

    @Column(name = "pulse_id")
    private Integer pulseId;

}
