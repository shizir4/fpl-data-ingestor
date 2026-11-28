-- ============================================================================
-- V3 - FPL bootstrap lookup tables
--
-- The three small lookup resources from bootstrap-static that the read API
-- will want, complementing the core tables in V2:
--
--   chips          <- bootstrap.chips
--   phases         <- bootstrap.phases
--   element_stats  <- bootstrap.element_stats
--
-- Primary keys are the FPL ids (chips/phases) or the stat key (element_stats),
-- so ingestion is the same idempotent upsert as V2.
--
-- chips.overrides is a nested rules JSON object and is deliberately not stored;
-- add it only if a feature needs per-chip scoring overrides.
--
-- Runs on both PostgreSQL and H2 in PostgreSQL compatibility mode, like V2.
-- ============================================================================

-- ---------------------------------------------------------------------------
-- chips: the 8 chips/wildcards, scoped to the event range they apply to.
-- ---------------------------------------------------------------------------
create table chips (
    id          integer     not null,
    name        varchar(20) not null,
    chip_type   varchar(20) not null,
    number      integer,
    start_event integer     not null,
    stop_event  integer     not null,
    constraint pk_chips primary key (id),
    constraint fk_chips_start_event foreign key (start_event) references gameweeks (id),
    constraint fk_chips_stop_event  foreign key (stop_event)  references gameweeks (id)
);

-- ---------------------------------------------------------------------------
-- phases: monthly/overall scoring phases within the season.
-- ---------------------------------------------------------------------------
create table phases (
    id            integer     not null,
    name          varchar(20) not null,
    start_event   integer     not null,
    stop_event    integer     not null,
    highest_score integer,
    constraint pk_phases primary key (id),
    constraint fk_phases_start_event foreign key (start_event) references gameweeks (id),
    constraint fk_phases_stop_event  foreign key (stop_event)  references gameweeks (id)
);

-- ---------------------------------------------------------------------------
-- element_stats: labels for the stat keys used in player gameweek summaries.
-- `name` is the machine key ("goals_scored"), `label` the display text.
-- ---------------------------------------------------------------------------
create table element_stats (
    name  varchar(50) not null,
    label varchar(50) not null,
    constraint pk_element_stats primary key (name)
);
