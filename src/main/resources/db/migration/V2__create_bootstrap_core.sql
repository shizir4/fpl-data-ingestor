-- ============================================================================
-- V2 - FPL bootstrap core
--
-- Canonical, season-scoped copy of four resources from
-- https://fantasy.premierleague.com/api/bootstrap-static/
--
--   teams      <- bootstrap.teams
--   positions  <- bootstrap.element_types   (FPL calls these "element types")
--   gameweeks  <- bootstrap.events          (FPL calls these "events")
--   players    <- bootstrap.elements        (FPL calls these "elements")
--
-- Primary keys are the FPL ids, so ingestion is a plain upsert:
--   insert ... on conflict (id) do update set ...
--
-- Column names follow the API payload (snake_case) with three deliberate
-- renames to avoid ambiguity:
--   teams.position        -> teams.league_position
--   elements.team         -> players.team_id
--   elements.element_type -> players.position_id
--
-- Money is stored in tenths of a million, exactly as FPL returns it, so
-- now_cost = 62 means GBP 6.2m. Never divide it in the database.
--
-- Deliberately not stored because they are derived or volatile and can be
-- recomputed from upstream at any time:
--   * every *_rank and *_rank_type column
--   * every *_per_90 column
--   * price_change_calibrating / _hourly_rate / _locked_until / _percent /
--     _projections (experimental pricing feed)
--   * scout_risks / scout_news_link
--   * events.overrides (nested rules JSON)
--
-- Deliberately deferred until the read API needs them:
--   * events.chip_plays (array)  -> future gameweek_chip_plays child table
--   * element_types.sub_positions_locked (array)
--
-- This file must run on both PostgreSQL and H2 in PostgreSQL compatibility
-- mode, because `./mvnw test` applies migrations to H2.
-- ============================================================================

-- ---------------------------------------------------------------------------
-- teams: the 20 clubs. `code` is stable across seasons; `id` is not.
-- ---------------------------------------------------------------------------
create table teams (
    id                     integer      not null,
    code                   integer      not null,
    name                   varchar(100) not null,
    short_name             varchar(10)  not null,
    league_position        integer,
    played                 integer      not null default 0,
    win                    integer      not null default 0,
    draw                   integer      not null default 0,
    loss                   integer      not null default 0,
    points                 integer      not null default 0,
    form                   varchar(20),
    strength               integer,
    strength_overall_home  integer,
    strength_overall_away  integer,
    strength_attack_home   integer,
    strength_attack_away   integer,
    strength_defence_home  integer,
    strength_defence_away  integer,
    unavailable            boolean      not null default false,
    team_division          integer,
    pulse_id               integer,
    link_url               varchar(255),
    constraint pk_teams primary key (id),
    constraint uq_teams_code unique (code)
);

-- ---------------------------------------------------------------------------
-- positions: GK / DEF / MID / FWD plus squad-selection rules.
-- ---------------------------------------------------------------------------
create table positions (
    id                   integer     not null,
    singular_name        varchar(50) not null,
    singular_name_short  varchar(5)  not null,
    plural_name          varchar(50) not null,
    plural_name_short    varchar(5)  not null,
    squad_select         integer     not null,
    squad_min_select     integer,
    squad_max_select     integer,
    squad_min_play       integer     not null,
    squad_max_play       integer     not null,
    ui_shirt_specific    boolean     not null default false,
    element_count        integer     not null default 0,
    constraint pk_positions primary key (id)
);

-- ---------------------------------------------------------------------------
-- gameweeks: one row per gameweek in the current season.
-- `deadline_time_epoch` is bigint on purpose: integer would overflow in 2038.
-- ---------------------------------------------------------------------------
create table gameweeks (
    id                        integer      not null,
    name                      varchar(50)  not null,
    deadline_time             timestamp(6) with time zone,
    release_time              timestamp(6) with time zone,
    deadline_time_epoch       bigint,
    deadline_time_game_offset integer,
    average_entry_score       integer,
    highest_score             integer,
    highest_scoring_entry     integer,
    ranked_count              integer,
    transfers_made            bigint,
    finished                  boolean not null default false,
    data_checked              boolean not null default false,
    released                  boolean not null default false,
    can_enter                 boolean not null default false,
    can_manage                boolean not null default false,
    cup_leagues_created       boolean not null default false,
    h2h_ko_matches_created    boolean not null default false,
    is_current                boolean not null default false,
    is_next                   boolean not null default false,
    is_previous               boolean not null default false,
    most_selected             integer,
    most_transferred_in       integer,
    most_captained            integer,
    most_vice_captained       integer,
    top_element               integer,
    top_element_points        integer,
    constraint pk_gameweeks primary key (id)
);

-- ---------------------------------------------------------------------------
-- players: one row per selectable player in the current season.
-- `code` is stable across seasons; `id` is reassigned every season.
-- ---------------------------------------------------------------------------
create table players (
    id                             integer       not null,
    code                           integer       not null,
    first_name                     varchar(100)  not null,
    second_name                    varchar(100)  not null,
    web_name                       varchar(100)  not null,
    known_name                     varchar(100),
    photo                          varchar(50),
    opta_code                      varchar(20),
    birth_date                     date,
    region                         integer,
    squad_number                   integer,
    team_join_date                 date,
    team_id                        integer       not null,
    team_code                      integer,
    position_id                    integer       not null,
    status                         varchar(1)    not null,
    news                           varchar(1000) not null default '',
    news_added                     timestamp(6) with time zone,
    chance_of_playing_next_round   integer,
    chance_of_playing_this_round   integer,
    special                        boolean not null default false,
    in_dreamteam                   boolean not null default false,
    removed                        boolean not null default false,
    can_select                     boolean not null default true,
    can_transact                   boolean not null default true,
    has_temporary_code             boolean not null default false,
    now_cost                       integer not null,
    cost_change_event              integer not null default 0,
    cost_change_event_fall         integer not null default 0,
    cost_change_start              integer not null default 0,
    cost_change_start_fall         integer not null default 0,
    value_form                     numeric(5, 2),
    value_season                   numeric(5, 2),
    selected_by_percent            numeric(5, 2),
    transfers_in                   bigint  not null default 0,
    transfers_out                  bigint  not null default 0,
    transfers_in_event             integer not null default 0,
    transfers_out_event            integer not null default 0,
    dreamteam_count                integer not null default 0,
    minutes                        integer not null default 0,
    starts                         integer not null default 0,
    goals_scored                   integer not null default 0,
    assists                        integer not null default 0,
    clean_sheets                   integer not null default 0,
    goals_conceded                 integer not null default 0,
    own_goals                      integer not null default 0,
    penalties_missed               integer not null default 0,
    penalties_saved                integer not null default 0,
    yellow_cards                   integer not null default 0,
    red_cards                      integer not null default 0,
    saves                          integer not null default 0,
    bonus                          integer not null default 0,
    bps                            integer not null default 0,
    total_points                   integer not null default 0,
    event_points                   integer not null default 0,
    influence                      numeric(7, 2),
    creativity                     numeric(7, 2),
    threat                         numeric(7, 2),
    ict_index                      numeric(7, 2),
    clearances_blocks_interceptions integer not null default 0,
    recoveries                     integer not null default 0,
    tackles                        integer not null default 0,
    defensive_contribution         integer not null default 0,
    expected_goals                 numeric(7, 2),
    expected_assists               numeric(7, 2),
    expected_goal_involvements     numeric(7, 2),
    expected_goals_conceded        numeric(7, 2),
    form                           numeric(5, 2),
    points_per_game                numeric(5, 2),
    ep_next                        numeric(5, 2),
    ep_this                        numeric(5, 2),
    corners_and_indirect_freekicks_order integer,
    corners_and_indirect_freekicks_text  varchar(100),
    direct_freekicks_order         integer,
    direct_freekicks_text          varchar(100),
    penalties_order                integer,
    penalties_text                 varchar(100),
    constraint pk_players primary key (id),
    constraint uq_players_code unique (code),
    constraint fk_players_team foreign key (team_id) references teams (id),
    constraint fk_players_position foreign key (position_id) references positions (id)
);

-- Postgres does not index foreign keys automatically.
create index idx_players_team_id on players (team_id);
create index idx_players_position_id on players (position_id);
create index idx_gameweeks_deadline_time on gameweeks (deadline_time);
