package com.fpldata.ingestor.manager;

import jakarta.persistence.Column;
import jakarta.persistence.Id;

import java.time.OffsetDateTime;
import java.time.OffsetTime;

/* create table managers (
    id                     integer      not null,
    joined_time            timestamp(6) with time zone not null,
    started_event          integer      not null,
    favourite_team_id      integer,
    player_first_name      varchar(100) not null,
    player_last_name       varchar(100) not null,
    player_region_name     varchar(100),
    summary_overall_points integer,
    summary_overall_rank   integer,
    constraint pk_managers primary key (id),
    constraint fk_managers_favourite_team
        foreign key (favourite_team_id) references teams (id)
);
 */
public class Manager {


    @Id
    private Integer id;

    private OffsetDateTime joinedTime;
    private Integer startedEvent;

    @Column(name="favourite_team_id")
    private int favouriteTeamId;

    @Column(name="player_first_name")
    private String firstName;

    @Column(name="player_last_name")
    private String lastName;

    @Column(name="player_region_name")
    private String regionName;

    @Column(name="summary_overall_points")
    private int overallPoints;

    @Column(name="summary_overall_rank")
    private int overallRank;


}
