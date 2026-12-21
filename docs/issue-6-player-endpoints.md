# Issue #6 — Player detail from element-summary and player comparison

## Goal

Go beyond bootstrap data. Cache FPL's `/element-summary/{element_id}/` data per player and expose two player-facing endpoints:

1. `GET /api/v1/players/{playerId}` — a full player page: current bootstrap snapshot plus recent gameweek history, upcoming fixtures, and past seasons.
2. `GET /api/v1/players/compare?ids=1,2,3&gameweeks=5` — side-by-side comparison of 2–4 players over their last N gameweeks and next N fixtures.

Bootstrap `players` rows are not enough for either: gameweek history, player fixtures, and past seasons only exist in `/element-summary/{element_id}/`.

## Scope

### Schema — `V7__create_player_summary_tables.sql`

Must run on PostgreSQL and H2 in PostgreSQL compatibility mode. Money stays in tenths of a million in the DB.

- `player_gameweek_history`
  - Key: `(player_id, fixture_id)` — **not** `(player_id, gameweek_id)`, because double gameweeks produce two rows for the same player and gameweek.
  - Columns: `gameweek_id`, `opponent_team_id`, `was_home`, `kickoff_time`, `minutes`, `total_points`, `goals_scored`, `assists`, `clean_sheets`, `goals_conceded`, `bonus`, `bps`, `price` (tenths), `selected`, `transfers_in`, `transfers_out`.
  - FKs: `player_id -> players(id)`, `gameweek_id -> gameweeks(id)`, `opponent_team_id -> teams(id)`.
  - Index on `(player_id, gameweek_id)` for recent-history queries.
- `player_fixtures`
  - Key: `(player_id, fixture_id)`.
  - Columns: `gameweek_id`, `opponent_team_id`, `is_home`, `difficulty`, `kickoff_time`, `finished`.
  - `difficulty` and `is_home` come from the element-summary payload (they are player/team-perspective values, not in our `games` table).
- `player_season_history`
  - Key: `(player_id, season_name)` — `season_name` like `'2024/25'`.
  - Columns: `total_points`, `minutes`, `goals_scored`, `assists`, `clean_sheets`, `bonus`, `start_cost`, `end_cost` (tenths).
- `player_fetch_state`
  - Key: `(player_id, resource)`, `fetched_at`.
  - `resource = 'summary'` for `/element-summary/{id}/`. Same freshness-table reason as `manager_fetch_state`: an empty history/fixtures result still needs a timestamp, and a failed fetch must not look fresh.

### On-demand ingest

- Add FPL client method for `/element-summary/{element_id}/`.
- Read-through cache: when history/fixtures/past seasons are missing or `player_fetch_state` is older than the TTL, fetch the summary, replace that player's rows in one transaction, then upsert `fetched_at`.
- Collections for that player are replaced (delete + insert) so removed/updated fixtures or corrected history don't linger; parent rows don't exist here, the player row already comes from bootstrap.
- `404` from FPL for unknown element → 404 from our API with the bad id in the message.
- Do not fetch all 672 summaries in a background job; fetch only players requested by these endpoints.
- Avoid holding a DB transaction open while calling FPL; network call first, then one transactional write.

## Endpoints

### 1. `GET /api/v1/players/{playerId}`

Returns a player page combining:

- Current bootstrap snapshot (`PlayerView`: names, team, position, formatted cost in millions, form, ownership, status, news, chance of playing).
- `recentGameweeks`: the last N `player_gameweek_history` rows for the player (default 5, query param `recent`, range 1–10), ordered by gameweek desc, each with opponent team name, home/away, points, minutes, goals, assists, bonus.
- `upcomingFixtures`: the next N `player_fixtures` rows not yet finished (default 5, query param `upcoming`, range 1–10), ordered by kickoff/gameweek, with opponent name, home/away, difficulty, kickoff time. TBC kickoff time is allowed (V5 behaviour).
- `pastSeasons`: `player_season_history` rows (may be empty for a first-season player).
- Unknown player id → 404; non-numeric id is a 400 naturally from Spring.

### 2. `GET /api/v1/players/compare?ids=1,2,3&gameweeks=5`

Compares 2–4 players side by side.

- `ids`: required comma-separated list of player ids, 2 to 4 **distinct** ids. Invalid count, duplicates, or non-positive ids → 400 with the offending input in the message. Unknown id → 404 naming the id.
- `gameweeks`: optional integer 1–10, default 5, how many recent gameweeks to aggregate. `gameweeks=0` or `gameweeks=11` → 400 with the offending value (a classic off-by-one trap: decide inclusive bounds and test them).
- For each player return:
  - bootstrap snapshot fields: id, web name, team, position, cost in millions, form, ownership, status.
  - `recentPoints`: sum of `total_points` over the last `gameweeks` gameweeks (handle double gameweeks by summing all fixtures in those gameweeks — do not just take N rows).
  - `recentMinutes`, `recentGoals`, `recentAssists`, `recentBonus` over the same range.
  - `pointsPerMillion`: recentPoints / cost in millions (BigDecimal, define rounding and what happens if cost is 0 — cost is never 0 in practice but don't divide blindly).
  - `nextFixturesDifficulty`: average difficulty (or list of difficulties) of the player's next N fixtures, along with opponent names.
- Each requested player's summary must be ensured through the same read-through service as endpoint 1, so comparing uncached players triggers at most one fetch per player and reuses cache on repeat calls.
- Preserve the request's id order in the response; don't return a map with unstable JSON key order.
- Build the response with a small number of queries (`where player_id in (:ids)`), not one query per player/gameweek.

## Requirements / notes

- Keep `PlayerView` as the base API contract; add new view records for the history/fixture/compare shapes rather than exposing entities.
- Fix the existing N+1 in `PlayerService.toResponseList` while here (or at least in these endpoints) by joining/preloading teams and positions.
- Reuse the paging validation style for the new numeric params: reject bad values with 400 and the actual value, don't silently clamp.
- Controllers stay thin; resolution, aggregation, and cache orchestration live in a service; transactional persistence in a writer.
- Use `Clock` for "next fixtures" / staleness comparisons so behavior is testable.

## Example response shapes

`GET /api/v1/players/366?recent=3&upcoming=2`

```json
{
  "player": {
    "id": 366,
    "webName": "Wirtz",
    "teamName": "Liverpool",
    "position": "MID",
    "nowCost": 8.5,
    "form": "4.3",
    "status": "a",
    "chanceOfPlayingNextRound": 100
  },
  "recentGameweeks": [
    {
      "gameweekId": 17,
      "opponentTeamName": "Arsenal",
      "wasHome": true,
      "totalPoints": 8,
      "minutes": 90,
      "goalsScored": 1,
      "assists": 0,
      "bonus": 2
    }
  ],
  "upcomingFixtures": [
    {
      "gameweekId": 18,
      "opponentTeamName": "Brighton",
      "isHome": false,
      "difficulty": 3,
      "kickoffTime": "2026-12-27T15:00:00Z"
    }
  ],
  "pastSeasons": []
}
```

`GET /api/v1/players/compare?ids=366,68&gameweeks=5`

```json
[
  {
    "playerId": 366,
    "webName": "Wirtz",
    "teamName": "Liverpool",
    "position": "MID",
    "nowCost": 8.5,
    "recentPoints": 27,
    "recentMinutes": 450,
    "recentGoals": 2,
    "recentAssists": 3,
    "recentBonus": 4,
    "pointsPerMillion": 3.18,
    "nextFixturesDifficulty": [3, 2, 4]
  }
]
```

## Acceptance criteria

- [ ] `V7__create_player_summary_tables.sql` applies cleanly to fresh H2 and to Aurora.
- [ ] First request for a player's page fetches `/element-summary/{id}/`, persists history/fixtures/past seasons, and returns them; second request within TTL makes no FPL call.
- [ ] Unknown player id returns 404; failed FPL fetch doesn't wipe cached rows or update `fetched_at`.
- [ ] Double-gameweek player: `recentGameweeks` contains both fixtures and `compare.recentPoints` sums both; the query does not collapse to one row per gameweek.
- [ ] Upcoming fixtures exclude finished fixtures and order by gameweek/kickoff; TBC kickoff time doesn't NPE or drop the fixture.
- [ ] `compare` validates ids (2–4 distinct) and `gameweeks` (1–10 inclusive) with 400 naming the bad value.
- [ ] `compare` recomputes points/minutes/goals/assists/bonus correctly over the selected gameweek range, including double gameweeks.
- [ ] `compare` preserves requested id order and uses `IN` queries, not N+1 per player.
- [ ] Cost/money fields in responses are BigDecimal in millions; DB remains tenths.
- [ ] `./mvnw test` passes.

## Out of scope

- Bulk ingest of all 672 element summaries.
- Live gameweek points, projected price changes, `scout_risks`.
- Gameweek dream team, player ranking across the whole league, transfer recommendations.
- Auth.

## Depends on

- #2 — bootstrap `players`, `teams`, `positions`, `gameweeks`.
- #5 — establish the read-through cache/fetch-state pattern (this issue repeats it for players with `player_fetch_state`).
- Existing `PlayerView`, paged `PlayerController`/`PlayerService`, `PositionService`.
