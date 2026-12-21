# Issue #5 — Manager cache tables and two on-demand manager endpoints

## Goal

Migrate the `manager_*` tables, populate them on demand from FPL's `/entry/{entry_id}/...` endpoints, and expose two read endpoints backed by those tables:

1. `GET /api/v1/managers/{managerId}/picks/{gameweekId}` — a manager's picks for one gameweek.
2. `GET /api/v1/managers/{managerId}/transfers` — a manager's transfer history for the current season.

FPL calls a manager's team an "entry"; in our code and schema it is a **manager**, and `managerId` is the FPL entry id.

## Scope

### Schema

- Promote `src/main/resources/db_manager` to `src/main/resources/db/migration/V6__create_manager_tables.sql`.
- Tables: `managers`, `manager_leagues`, `manager_gameweek_history`, `manager_season_history`, `manager_chips`, `manager_gameweek_picks`, `manager_picks`, `manager_transfers`, `manager_fetch_state`.
- Must run on PostgreSQL and H2 in PostgreSQL compatibility mode.
- Money columns (`bank`, `squad_value`, `in_cost`, `out_cost`) stay in tenths of a million in the database, like `players.now_cost`.

### On-demand ingest

- Add FPL client methods for:
  - `/entry/{entry_id}/` (profile + leagues)
  - `/entry/{entry_id}/history/` (gameweek/season history + chips)
  - `/entry/{entry_id}/event/{gw}/picks/`
  - `/entry/{entry_id}/transfers/`
- Read-through cache pattern: check `manager_fetch_state` for `(manager_id, resource)`; on miss or stale TTL, fetch from FPL, write in one transaction, then upsert `fetched_at`. Never update `fetched_at` on a failed fetch.
- `resource` values: `profile`, `history`, `transfers`, `picks:{gameweekId}`.
- Collections are replaced for that manager/scope (delete + insert) so removed leagues, changed picks, or stale transfers don't linger; `managers` and history rows are upserted.
- `entry_history` from the picks response is stored in `manager_gameweek_history`, not duplicated.
- No scheduled ingestion for managers; fetching happens on demand.

## Endpoints

### 1. `GET /api/v1/managers/{managerId}/picks/{gameweekId}`

- Returns the manager's picks for that gameweek: `gameweekId`, `activeChip`, and a list of picks with player id, web name, team name, position short name, squad position (1–15), multiplier, `isCaptain`, `isViceCaptain`.
- Before the gameweek deadline (`gameweeks.deadline_time` compared with `Clock`), return 404 with a clear message and do **not** call FPL.
- After the deadline, read through the cache with a TTL while the gameweek is still `finished = false`; once the gameweek is `finished = true`, cache permanently (or use a very long TTL).
- Unknown manager, unknown gameweek, or no cached picks after refresh → 404, not 500.

### 2. `GET /api/v1/managers/{managerId}/transfers`

- Returns the manager's transfers for the current season ordered by gameweek and time: player in/out ids and names, in/out costs, gameweek id, made time.
- Read through `manager_transfers` / `manager_fetch_state`; refresh when missing or older than the TTL.
- An empty transfer list is a valid cached result (this is why `manager_fetch_state` exists).
- Unknown manager → 404; upstream failure with cached data → serve cached data (optionally flagged stale), otherwise 503/502.

## Requirements / notes

- Response models are view records, not JPA entities.
- Avoid N+1 queries: resolve player/team names via joins or preloaded maps, not one query per row.
- Paging validation rules from players do not apply here (picks is a small fixed list; transfers is a per-season list), but reject invalid ids with 404/400 with the offending value in the message.
- Keep controllers thin: HTTP binding/status only, logic in services; transactional writes in a writer/service.
- Profile, history, and league endpoints are not part of this issue even though the tables exist.

## Example response shapes

`GET /api/v1/managers/123456/picks/17`

```json
{
  "gameweekId": 17,
  "activeChip": null,
  "picks": [
    {
      "playerId": 1,
      "webName": "Raya",
      "teamName": "Arsenal",
      "position": "GKP",
      "positionIndex": 1,
      "multiplier": 1,
      "captain": false,
      "viceCaptain": false
    }
  ]
}
```

`GET /api/v1/managers/123456/transfers`

```json
[
  {
    "gameweekId": 12,
    "playerInId": 45,
    "playerInName": "Mbeumo",
    "playerOutId": 88,
    "playerOutName": "Salah",
    "inCost": 7.5,
    "outCost": 13.0,
    "madeAt": "2026-11-28T10:15:00Z"
  }
]
```

## Acceptance criteria

- [ ] `V6__create_manager_tables.sql` applies cleanly to a fresh H2 test database and to Aurora.
- [ ] First request for a manager's picks after the deadline fetches from FPL, persists, and returns the picks; second request within TTL makes no FPL call.
- [ ] Request for picks before the deadline returns 404 and makes no FPL call.
- [ ] Repeated ingest does not duplicate picks/transfers; removed/changed data is replaced, not appended.
- [ ] A failed FPL fetch does not overwrite good cached rows and does not update `fetched_at`.
- [ ] Manager with zero transfers returns `[]` with 200 and still records freshness (no refetch loop).
- [ ] Unknown manager returns 404, not 500.
- [ ] Money fields are exposed in millions (BigDecimal), stored as tenths.
- [ ] `./mvnw test` passes.

## Out of scope

- Auth / private FPL session endpoints (`my-team`).
- Scheduled manager ingestion.
- Profile (`/managers/{id}`), history, league list endpoints (separate issue if wanted).
- Automatic substitutions / live manager points.

## Depends on

- #2 — `teams`, `positions`, `gameweeks`, `players` populated.
- #4 — games/standings ingest (for deadline/gameweek finished state).
- #3 — standings patterns (view records, read-time derivation).
