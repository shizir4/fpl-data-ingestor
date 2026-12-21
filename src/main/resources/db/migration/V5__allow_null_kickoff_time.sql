-- ============================================================================
-- V5 - a fixture may have no confirmed kickoff time
--
-- FPL can return kickoff_time: null for a fixture whose date is not scheduled
-- (postponed, or awaiting a new slot). V4 made the column NOT NULL, which made
-- such a fixture impossible to store: the insert failed at flush and rolled
-- back the whole gameweek's transaction.
--
-- Null now means "date to be confirmed", the same way a null home_score /
-- away_score means "not played yet". Readers must treat a null kickoff time as
-- TBC rather than as a missing value.
--
-- Metadata-only change on PostgreSQL; there is no index on kickoff_time.
-- Must also run on H2 in PostgreSQL compatibility mode (./mvnw test).
-- ============================================================================

alter table games alter column kickoff_time drop not null;
