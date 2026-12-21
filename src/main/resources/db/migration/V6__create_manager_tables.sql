-- ============================================================================
-- Manager tables - on-demand cache of FPL entry endpoints
--
-- FPL calls a manager's team entry an "entry"; in our schema it is a manager.
-- The id is the FPL entry id.
--
--   managers                <- /entry/{entry_id}/
--   manager_leagues         <- leagues embedded in /entry/{entry_id}/
--   manager_gameweek_history <- /entry/{entry_id}/history/ (current)
--   manager_season_history  <- /entry/{entry_id}/history/ (past)
--   manager_chips           <- /entry/{entry_id}/history/ (chips)
--   manager_gameweek_picks  <- /entry/{entry_id}/event/{gw}/picks/ (header)
--   manager_picks           <- /entry/{entry_id}/event/{gw}/picks/ (squad)
--   manager_transfers       <- /entry/{entry_id}/transfers/
--   manager_fetch_state     <- freshness per cached resource
--
-- Conventions (same as V1-V5):
--   * FPL ids are the primary keys where FPL provides one.
--   * Money (bank, squad value, transfer costs) is in tenths of a million,
--     exactly as returned by FPL. Never divide it in the database.
--   * Child tables hold the CURRENT season only; FPL does not expose past
--     seasons for picks/transfers/history.current. manager_season_history is
--     the exception because /history/ returns past seasons.
--   * On-demand ingest is read-through: on a miss or stale resource, fetch
--     from FPL and replace the resource's rows for that manager in one
--     transaction, then update manager_fetch_state.
--   * Collections are replaced (delete + insert) so leagues the manager left
--     or stale picks/transfers don't linger; singles are upserted.
--   * entry_history from the picks response is stored in
--     manager_gameweek_history, not duplicated.
--   * Must run on both PostgreSQL and H2 in PostgreSQL compatibility mode,
--     because ./mvnw test applies migrations to H2.
-- ============================================================================

-- ---------------------------------------------------------------------------
-- managers: one row per manager (FPL entry).
-- summary_* are profile snapshots and stay null until the profile is fetched.
-- ---------------------------------------------------------------------------
create table managers (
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

-- ---------------------------------------------------------------------------
-- manager_leagues: league memberships embedded in the profile response.
-- league_id is not a foreign key: leagues are not mirrored in their own table.
-- league_type: classic - a normal points league ordered by total points;
-- h2h - head-to-head, managers are paired each gameweek for win/draw/loss.
-- ---------------------------------------------------------------------------
create table manager_leagues (
    manager_id   integer      not null,
    league_id    integer      not null,
    league_type  varchar(10)  not null,
    name         varchar(200) not null,
    size         integer,
    manager_rank integer,
    constraint pk_manager_leagues primary key (manager_id, league_id),
    constraint fk_manager_leagues_manager
        foreign key (manager_id) references managers (id),
    constraint ck_manager_leagues_type
        check (league_type in ('classic', 'h2h'))
);

-- ---------------------------------------------------------------------------
-- manager_gameweek_history: per-gameweek scoring history, current season.
-- Also receives entry_history from the picks response (single source of truth).
-- bank/squad_value are in tenths of a million. The column is not called
-- "value" because VALUE is a reserved keyword in H2.
-- ---------------------------------------------------------------------------
create table manager_gameweek_history (
    manager_id            integer not null,
    gameweek_id           integer not null,
    points                integer not null default 0,
    total_points          integer not null,
    overall_rank          integer,
    bank                  integer not null default 0,
    squad_value           integer not null default 0,
    event_transfers       integer not null default 0,
    event_transfers_cost  integer not null default 0,
    points_on_bench       integer not null default 0,
    constraint pk_manager_gameweek_history primary key (manager_id, gameweek_id),
    constraint fk_manager_gameweek_history_manager
        foreign key (manager_id) references managers (id),
    constraint fk_manager_gameweek_history_gameweek
        foreign key (gameweek_id) references gameweeks (id)
);

-- ---------------------------------------------------------------------------
-- manager_season_history: history.past rows. Past seasons never change.
-- season_name is FPL's label, e.g. '2024/25'.
-- ---------------------------------------------------------------------------
create table manager_season_history (
    manager_id   integer     not null,
    season_name  varchar(20) not null,
    total_points integer     not null,
    rank         integer,
    constraint pk_manager_season_history primary key (manager_id, season_name),
    constraint fk_manager_season_history_manager
        foreign key (manager_id) references managers (id)
);

-- ---------------------------------------------------------------------------
-- manager_chips: chips played by the manager in the current season.
-- A chip can be played more than once per season (two chip sets per half),
-- so the key includes gameweek_id, not just (manager_id, name).
-- ---------------------------------------------------------------------------
create table manager_chips (
    manager_id  integer     not null,
    gameweek_id integer     not null,
    name        varchar(20) not null,
    constraint pk_manager_chips primary key (manager_id, gameweek_id, name),
    constraint fk_manager_chips_manager
        foreign key (manager_id) references managers (id),
    constraint fk_manager_chips_gameweek
        foreign key (gameweek_id) references gameweeks (id)
);

-- ---------------------------------------------------------------------------
-- manager_gameweek_picks: picks header for one manager and gameweek.
-- Exists only after the gameweek deadline has passed.
-- ---------------------------------------------------------------------------
create table manager_gameweek_picks (
    manager_id  integer     not null,
    gameweek_id integer     not null,
    active_chip varchar(20),
    constraint pk_manager_gameweek_picks primary key (manager_id, gameweek_id),
    constraint fk_manager_gameweek_picks_manager
        foreign key (manager_id) references managers (id),
    constraint fk_manager_gameweek_picks_gameweek
        foreign key (gameweek_id) references gameweeks (id)
);

-- ---------------------------------------------------------------------------
-- manager_picks: the 15 picked players for a gameweek (1-11 starters, 12-15
-- bench, so position carries bench order for automatic substitutions).
-- ---------------------------------------------------------------------------
create table manager_picks (
    manager_id      integer not null,
    gameweek_id     integer not null,
    player_id       integer not null,
    position        integer not null,
    multiplier      integer not null default 1,
    is_captain      boolean not null default false,
    is_vice_captain boolean not null default false,
    constraint pk_manager_picks primary key (manager_id, gameweek_id, player_id),
    constraint uq_manager_picks_position
        unique (manager_id, gameweek_id, position),
    constraint fk_manager_picks_header
        foreign key (manager_id, gameweek_id)
        references manager_gameweek_picks (manager_id, gameweek_id),
    constraint fk_manager_picks_player
        foreign key (player_id) references players (id),
    constraint ck_manager_picks_position check (position between 1 and 15)
);

-- ---------------------------------------------------------------------------
-- manager_transfers: all transfers of a manager in the current season.
-- FPL's payload has no transfer id, so use a surrogate key and replace all
-- rows for the manager on refresh. Costs are in tenths of a million.
-- ---------------------------------------------------------------------------
create table manager_transfers (
    id            bigint  generated by default as identity primary key,
    manager_id    integer not null,
    gameweek_id   integer not null,
    player_in_id  integer not null,
    player_out_id integer not null,
    in_cost       integer not null,
    out_cost      integer not null,
    made_at       timestamp(6) with time zone not null,
    constraint fk_manager_transfers_manager
        foreign key (manager_id) references managers (id),
    constraint fk_manager_transfers_gameweek
        foreign key (gameweek_id) references gameweeks (id),
    constraint fk_manager_transfers_player_in
        foreign key (player_in_id) references players (id),
    constraint fk_manager_transfers_player_out
        foreign key (player_out_id) references players (id)
);

create index idx_manager_transfers_manager
    on manager_transfers (manager_id, gameweek_id);

-- ---------------------------------------------------------------------------
-- manager_fetch_state: when each cached resource for a manager was last
-- fetched. Separate from the data tables because an empty result (no
-- transfers, no leagues) has no row to carry a fetched_at.
-- resource examples: 'profile', 'history', 'transfers', 'picks:12'.
-- ---------------------------------------------------------------------------
create table manager_fetch_state (
    manager_id integer     not null,
    resource   varchar(32) not null,
    fetched_at timestamp(6) with time zone not null,
    constraint pk_manager_fetch_state primary key (manager_id, resource),
    constraint fk_manager_fetch_state_manager
        foreign key (manager_id) references managers (id)
);
