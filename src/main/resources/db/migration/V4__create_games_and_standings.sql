-- ============================================================================
-- V4 - games and standings
--
-- Both tables hold the CURRENT season only. There is deliberately no season
-- column: at the end of a season the rows are copied to a history table and
-- these are rebuilt, so (id) and (team_id) alone stay unambiguous.
--
--   games      <- /api/fixtures/?event={gameweek}   (FPL calls these "fixtures")
--   standings  <- derived from games, recomputed, never edited by hand
--
-- games
--   * id is the FPL fixture id and is assigned, so ingestion is an upsert.
--   * Sports scores are null until kick-off, so both are nullable and always
--     null or not null together (see ck_games_scores).
--   * gameweek_id is nullable on purpose: a postponed fixture has no event.
--   * finished and finished_provisional are separate because FPL publishes the
--     decided result before bonus points are confirmed.
--   * code is unique: FPL can re-create a fixture with a new id when it is
--     rescheduled, and the code is what identifies the same match.
--   * team_h_difficulty / team_a_difficulty are not stored: FPL fixture
--     difficulty is an editorial rating with no consumer, and it can be added
--     later as a nullable column if one appears.
--
-- standings
--   * No position column. Position is a function of the row set (points, then
--     goal difference, then goals for, then name) and is computed when the
--     table is read, so it can never disagree with the ordering rule.
--   * played and points are stored even though both are arithmetic on the
--     other columns: every consumer wants them, and the check constraints below
--     make the redundancy self-verifying instead of a source of drift.
--   * goal difference is not stored; it is goals_for - goals_against.
--
-- This file must run on both PostgreSQL and H2 in PostgreSQL compatibility
-- mode, because ./mvnw test applies migrations to H2.
-- ============================================================================

-- ---------------------------------------------------------------------------
-- games: one row per fixture of the current season.
-- ---------------------------------------------------------------------------
create table games (
    id                     integer      not null,
    code                   integer      not null,
    gameweek_id            integer,
    kickoff_time           timestamp(6) with time zone not null,
    started                boolean      not null default false,
    finished               boolean      not null default false,
    finished_provisional   boolean      not null default false,
    minutes                integer      not null default 0,
    home_team_id           integer      not null,
    away_team_id           integer      not null,
    home_score             integer,
    away_score             integer,
    provisional_start_time boolean      not null default false,
    constraint pk_games primary key (id),
    constraint uq_games_code unique (code),
    constraint fk_games_gameweek foreign key (gameweek_id) references gameweeks (id),
    constraint fk_games_home foreign key (home_team_id) references teams (id),
    constraint fk_games_away foreign key (away_team_id) references teams (id),
    constraint ck_games_scores
        check ((home_score is null and away_score is null)
            or (home_score is not null and away_score is not null)),
    constraint ck_games_teams check (home_team_id <> away_team_id)
);

-- Postgres does not index foreign keys automatically.
create index idx_games_home on games (home_team_id);
create index idx_games_away on games (away_team_id);

-- ---------------------------------------------------------------------------
-- standings: one row per team, recomputed from games.
-- ---------------------------------------------------------------------------
create table standings (
    team_id       integer not null,
    played        integer not null default 0,
    win           integer not null default 0,
    draw          integer not null default 0,
    loss          integer not null default 0,
    goals_for     integer not null default 0,
    goals_against integer not null default 0,
    points        integer not null default 0,
    constraint pk_standings primary key (team_id),
    constraint fk_standings_team foreign key (team_id) references teams (id),
    constraint ck_standings_played check (played = win + draw + loss),
    constraint ck_standings_points check (points = 3 * win + draw)
);
