# Fantasy Premier League API — unofficial reference

> Unofficial and reverse-engineered. Not affiliated with or endorsed by the Premier League or Fantasy Premier League. The API is the one used by the FPL web client. It has no published contract, versioning, or SLA, and fields change between seasons.

**Verified:** 2026-11-08 against gameweek 10 (in progress).
**Base URL:** `https://fantasy.premierleague.com/api`
**Scope:** unauthenticated endpoints. `me/` and `my-team/{id}/` require a session and are not covered.

## Basics

### Requests

- Methods: `GET`, `HEAD`, `OPTIONS`.
- Response format: JSON.
- Authentication: none for the endpoints below.
- Unknown query parameters are ignored (observed).

### Caching and rate

- `cache-control: max-age=300, stale-while-revalidate=3600, stale-if-error=3600`.
- No published rate limit. Self-impose about one request per second.
- Poll `bootstrap-static` every 5–10 minutes, not faster than the cache window.
- The service sits behind a CDN (`server: openresty`). Respect the cache headers.
- No CORS headers are returned. Call the API from a backend, not from browser JavaScript.

### Errors

- Errors return JSON with a `detail` field: `{"detail":"..."}`.
- `404` for unknown IDs and for data that does not exist yet, such as picks before the deadline.
- `403` for some league paths without the required suffix, such as `/leagues-classic/{id}/`.
- Unknown league IDs are not consistently `404` (an unverified ID returned `200`). Validate IDs against data you already hold.

### IDs and seasons

- `elements[].id` is season-scoped. `elements[].code` is stable across seasons.
- `teams[].id` is season-scoped.
- The payload does not carry a season identifier. Derive it from the fetch date or a configured season label.

## Endpoint index

| Endpoint | Returns | Suggested poll |
| --- | --- | --- |
| `/bootstrap-static/` | Full current snapshot: elements, teams, events, types, phases, settings | 5–10 min |
| `/elements/` | Array of element objects | On demand |
| `/fixtures/` | All fixtures | Daily, or after deadlines |
| `/fixtures/?event={gw}` | Fixtures for one gameweek | Per gameweek |
| `/element-summary/{element_id}/` | Per-player gameweek history, upcoming fixtures, past seasons | On demand |
| `/event/{gw}/live/` | Per-player stats and points explain for one gameweek | 60 s while live |
| `/event-status/` | Provisional bonus status | Matchdays |
| `/leagues-classic/{league_id}/standings/` | Classic league table | On demand |
| `/entry/{entry_id}/` | Manager profile and league memberships | On demand |
| `/entry/{entry_id}/history/` | Season and gameweek history | On demand |
| `/entry/{entry_id}/event/{gw}/picks/` | Picks for one gameweek | After the deadline |
| `/entry/{entry_id}/transfers/` | Transfer history | On demand |
| `/dream-team/` | Latest finished gameweek dream team | Per gameweek |
| `/dream-team/{gw}/` | Dream team for one gameweek | Per gameweek |

## Objects

### Bootstrap payload

Observed shape on 2026-11-08:

```json
{
  "chips": [],
  "element_stats": [],
  "element_types": [],
  "elements": [],
  "events": [],
  "game_config": {},
  "game_settings": {},
  "phases": [],
  "teams": [],
  "total_players": 11266747
}
```

Observed counts: 672 elements, 20 teams, 38 events, 4 element types, 11 phases, 8 chips, 26 element stats.

`total_players` is the number of FPL entries, not the number of elements.

### Element (player)

Identity and availability:

- `id` (number) — season-scoped element ID.
- `code` (number) — stable across seasons.
- `first_name`, `second_name`, `web_name`, `known_name`, `photo` (string).
- `team`, `team_code` (number).
- `element_type` (number) — `1` goalkeeper, `2` defender, `3` midfielder, `4` forward.
- `squad_number` (number or null).
- `status` (string) — commonly `a` available, `d` doubtful, `i` injured, `s` suspended, `u` unavailable.
- `news` (string), `news_added` (string or null).
- `chance_of_playing_next_round`, `chance_of_playing_this_round` (number or null). Null means no news; otherwise a percentage.
- `can_transact`, `can_select`, `removed`, `special` (boolean).
- `team_join_date`, `birth_date` (date string), `region` (number), `has_temporary_code` (boolean), `opta_code` (string).

Price and ownership:

- `now_cost` (number) — tenths of a million: `62` is £6.2m.
- `cost_change_event`, `cost_change_start`, `cost_change_event_fall`, `cost_change_start_fall` (number) — tenths.
- `price_change_percent` (string), `price_change_hourly_rate` (number).
- `price_change_projections` (array) — objects with `offset`, `projected_percent`, `likelihood`.
- `price_change_locked_until` (string or null), `price_change_calibrating` (boolean).
- `selected_by_percent` (string) — parse to a decimal.
- `transfers_in`, `transfers_out`, `transfers_in_event`, `transfers_out_event` (number).
- `value_form`, `value_season` (string).
- `now_cost_rank`, `now_cost_rank_type`, `selected_rank`, `selected_rank_type` (number).

Season totals and form:

- `event_points`, `total_points` (number).
- `form`, `points_per_game`, `ep_next`, `ep_this` (string) — parse to decimals.
- `minutes`, `goals_scored`, `assists`, `clean_sheets`, `goals_conceded`, `own_goals`, `penalties_saved`, `penalties_missed`, `yellow_cards`, `red_cards`, `saves`, `bonus`, `bps`, `starts` (number).
- `influence`, `creativity`, `threat`, `ict_index` (string) — parse to decimals.
- `expected_goals`, `expected_assists`, `expected_goal_involvements`, `expected_goals_conceded` (string).
- `clearances_blocks_interceptions`, `recoveries`, `tackles`, `defensive_contribution` (number).
- `expected_goals_per_90`, `saves_per_90`, `expected_assists_per_90`, `expected_goal_involvements_per_90`, `expected_goals_conceded_per_90`, `goals_conceded_per_90`, `starts_per_90`, `clean_sheets_per_90`, `defensive_contribution_per_90` (number).
- `influence_rank`, `creativity_rank`, `threat_rank`, `ict_index_rank`, `form_rank`, `points_per_game_rank`, `now_cost_rank`, `selected_rank`, plus the matching `*_rank_type` fields (number).
- `corners_and_indirect_freekicks_order` (number or null), `corners_and_indirect_freekicks_text` (string).
- `direct_freekicks_order`, `direct_freekicks_text`, `penalties_order`, `penalties_text`.
- `scout_risks` (array), `scout_news_link` (string).
- `dreamteam_count` (number), `in_dreamteam` (boolean).

### Team

- `code` (number) — stable team code, not the three-letter short name.
- `short_name` (string), `name` (string).
- `id` (number), `pulse_id` (number).
- `played`, `points`, `position`, `win`, `draw`, `loss` (number).
- `form` (string or null).
- `strength`, `team_division` (number or null).
- `strength_overall_home`, `strength_overall_away`, `strength_attack_home`, `strength_attack_away`, `strength_defence_home`, `strength_defence_away` (number).
- `unavailable` (boolean), `link_url` (string).

Known quirk: in the 2026-11-08 fetch, every team returned `played`, `points`, `win`, `draw`, `loss`, and `form` as `0` or `null`. `position` and `strength_overall_*` had values; attack and defence strengths were `0`. Do not treat these team totals as reliable standings.

### Event (gameweek)

- `id` (number), `name` (string).
- `deadline_time` (ISO timestamp string), `deadline_time_epoch` (number), `deadline_time_game_offset` (number).
- `release_time` (string or null).
- `finished`, `data_checked`, `is_previous`, `is_current`, `is_next` (boolean).
- `cup_leagues_created`, `h2h_ko_matches_created`, `can_enter`, `can_manage`, `released` (boolean).
- `average_entry_score`, `highest_score`, `highest_scoring_entry`, `ranked_count`, `transfers_made` (number).
- `most_selected`, `most_transferred_in`, `top_element`, `most_captained`, `most_vice_captained` (number or null).
- `top_element_info` (object or null) — `{"id": number, "points": number}`.
- `overrides` (object) — contains `rules`, `scoring`, `element_types`, `pick_multiplier`.
- `chip_plays` (array) — objects with `chip_name`, `num_played`.

### Element type

- `id` (number) — `1` goalkeeper, `2` defender, `3` midfielder, `4` forward.
- `singular_name`, `singular_name_short`, `plural_name`, `plural_name_short` (string).
- `squad_select`, `squad_min_select`, `squad_max_select`, `squad_min_play`, `squad_max_play` (number or null).
- `ui_shirt_specific` (boolean), `sub_positions_locked` (array of numbers), `element_count` (number).

### Phase

- `id` (number), `name` (string).
- `start_event`, `stop_event` (number).
- `highest_score` (number or null).

### Game settings

A flat object. Useful keys include `league_join_private_max`, `league_join_public_max`, `league_max_size_public_classic`, `league_max_size_public_h2h`, `league_max_size_private_h2h`, `league_max_ko_rounds_private_h2h`, `squad_squadplay`, `squad_squadsize`, `squad_team_limit`, `squad_total_spend`, `transfers_cap`, `transfers_sell_on_fee`, `max_extra_free_transfers`, `stats_form_days`, and `timezone`.

### Element stats

Array of `{"label": string, "name": string}`. `label` is human-readable; `name` is the machine key.

### Chips

- `id` (number), `name` (string), `number` (number).
- `start_event`, `stop_event` (number).
- `chip_type` (string).
- `overrides` (object).

### Game config

Grouped view of settings and rules:

- `settings` — `entry_per_event`, `timezone`, `static_content_url`, `price_change_deadlines`.
- `rules` — league, squad, transfer, and H2H rules, plus `percentile_ranks`.
- `status` — status flags.
- `scoring` — scoring rules.

## Endpoints

### GET /bootstrap-static/

Returns the full current snapshot. This is the primary catalog feed.

Response keys: `chips`, `element_stats`, `element_types`, `elements`, `events`, `game_config`, `game_settings`, `phases`, `teams`, `total_players`.

Notes:

- The full response was about 1.8 MB on 2026-11-08.
- It contains season-to-date aggregates, not per-gameweek history.
- It changes continuously: prices, status, news, ownership, and event state.
- It does not include fixtures.

### GET /elements/

Returns an array of element objects with the same shape as `bootstrap-static.elements`. Observed 672 items. This endpoint is not known to be used by the FPL web client; treat it as unofficial and verify it before depending on it.

### GET /fixtures/

Returns all fixtures. Use `?event={gw}` to filter to one gameweek.

Fixture fields:

- `id` (number), `code` (number), `pulse_id` (number).
- `event` (number or null) — null for postponed or unscheduled fixtures.
- `kickoff_time` (string or null), `provisional_start_time` (boolean), `started` (boolean).
- `finished`, `finished_provisional` (boolean).
- `minutes` (number).
- `team_h`, `team_a` (number), `team_h_score`, `team_a_score` (number or null).
- `team_h_difficulty`, `team_a_difficulty` (number).
- `stats` (array) — objects with `identifier`, and `h` and `a` arrays of `{"value": number, "element": number}`.

Observed `stats` identifiers include `goals_scored`, `assists`, `own_goals`, `penalties_saved`, `penalties_missed`, `yellow_cards`, `red_cards`, `saves`, `bonus`, `bps`, and `defensive_contribution`.

### GET /element-summary/{element_id}/

Returns one player's detail. Response keys:

- `fixtures` — the player's upcoming and current fixtures.
- `history` — one row per gameweek played.
- `history_past` — one row per previous season.

`fixtures[]` fields: `id`, `code`, `team_h`, `team_h_score`, `team_a`, `team_a_score`, `event`, `finished`, `minutes`, `provisional_start_time`, `kickoff_time`, `event_name`, `is_home`, `difficulty`.

`history[]` fields: `element`, `fixture`, `opponent_team`, `total_points`, `was_home`, `kickoff_time`, `team_h_score`, `team_a_score`, `round`, `modified`, `minutes`, `goals_scored`, `assists`, `clean_sheets`, `goals_conceded`, `own_goals`, `penalties_saved`, `penalties_missed`, `yellow_cards`, `red_cards`, `saves`, `bonus`, `bps`, `influence`, `creativity`, `threat`, `ict_index`, `clearances_blocks_interceptions`, `recoveries`, `tackles`, `defensive_contribution`, `starts`, `expected_goals`, `expected_assists`, `expected_goal_involvements`, `expected_goals_conceded`, `value`, `transfers_balance`, `selected`, `transfers_in`, `transfers_out`.

`history[].value` is in tenths of a million. `history[].selected` is the number of managers who owned the player.

`history_past[]` fields: `season_name`, `element_code`, `start_cost`, `end_cost`, `total_points`, `minutes`, `goals_scored`, `assists`, `clean_sheets`, `goals_conceded`, `own_goals`, `penalties_saved`, `penalties_missed`, `yellow_cards`, `red_cards`, `saves`, `bonus`, `bps`, `influence`, `creativity`, `threat`, `ict_index`, `clearances_blocks_interceptions`, `recoveries`, `tackles`, `defensive_contribution`, `starts`, `expected_goals`, `expected_assists`, `expected_goal_involvements`, `expected_goals_conceded`.

Unknown ID returns `404` with `{"detail":"No Element matches the given query."}`.

### GET /event/{gw}/live/

Returns live data for one gameweek.

Response: `{"elements": [...]}`.

Each element:

- `id` (number).
- `stats` (object) — `minutes`, `goals_scored`, `assists`, `clean_sheets`, `goals_conceded`, `own_goals`, `penalties_saved`, `penalties_missed`, `yellow_cards`, `red_cards`, `saves`, `bonus`, `bps`, `influence`, `creativity`, `threat`, `ict_index`, `clearances_blocks_interceptions`, `recoveries`, `tackles`, `defensive_contribution`, `starts`, `expected_goals`, `expected_assists`, `expected_goal_involvements`, `expected_goals_conceded`, `total_points`, `in_dreamteam`, `played`.
- `explain` (array) — objects with `fixture` and `stats`. Each stat has `identifier`, `points`, `value`, `points_modification`.
- `modified` (boolean).

This is the endpoint for per-gameweek points. It updates during matches.

### GET /event-status/

Returns provisional bonus status.

Response: `{"status": [...], "leagues": ""}`.

Each status row: `bonus_added` (boolean), `date` (string), `event` (number), `points` (string).

Observed `points` value: `"p"` (provisional). Treat this as provisional bonus data, not final.

### GET /leagues-classic/{league_id}/standings/

Returns a classic league table.

Response keys: `league`, `standings`, `last_updated_data`, `new_entries`.

`league`: `admin_entry`, `closed`, `code_privacy`, `created`, `cup_league`, `has_cup`, `id`, `league_type`, `max_entries`, `name`, `rank`, `scoring`, `start_event`.

`standings`: `has_next`, `page`, `results`.

Each result: `club_badge_src`, `entry`, `entry_name`, `event_total`, `last_rank`, `player_name`, `rank`, `rank_sort`, `total`.

Pagination:

- Use `?page_standings={n}` with 1-based pages.
- 50 results per page (observed).
- Stop when `standings.has_next` is false.

`new_entries` has the same `has_next`, `page`, `results` shape and was empty in the observed response.

### GET /entry/{entry_id}/

Returns a manager's profile.

Fields: `id`, `joined_time`, `started_event`, `favourite_team`, `player_first_name`, `player_last_name`, `player_region_id`, `player_region_name`, `player_region_iso_code_short`, `player_region_iso_code_long`, `years_active`, `current_event`, `leagues`, `name`, `name_change_blocked`, `entered_events`, `kit`, `last_deadline_bank`, `last_deadline_value`, `last_deadline_total_transfers`, `club_badge_src`, `summary_overall_points`, `summary_event_points`, `summary_event_rank`, `summary_overall_rank`.

`leagues` contains `classic`, `h2h`, `cup`, `cup_matches`, and `event`.

`last_deadline_bank` and `last_deadline_value` are in tenths of a million.

### GET /entry/{entry_id}/history/

Returns the manager's history.

Response keys: `current`, `past`, `chips`.

`current[]` fields: `event`, `points`, `total_points`, `rank`, `rank_sort`, `overall_rank`, `percentile_rank`, `overall_rank_percentage`, `bank`, `value`, `event_transfers`, `event_transfers_cost`, `points_on_bench`.

`bank` and `value` are in tenths of a million. `points_on_bench` can be `-1`.

`past[]` contains per-season summaries. It can be `null` for a first-season entry. When present, it includes `season_name` plus the season totals and ranks.

`chips[]` contains `name`, `event`, and `time` for each chip used.

### GET /entry/{entry_id}/event/{gw}/picks/

Returns a manager's picks for one gameweek.

Response keys: `active_chip`, `automatic_subs`, `entry_history`, `picks`.

- `active_chip` (string or null).
- `automatic_subs` (array) — objects with `element_in`, `element_out`, and `event`.
- `entry_history` — the same shape as a `history.current` row.
- `picks` — 15 rows with `element`, `position` (1–15), `multiplier` (0, 1, 2, or 3), `is_captain`, `is_vice_captain`, and `element_type`.

Before the gameweek deadline, or when the data is not available, this returns `404` with `{"detail":"Not found."}`.

### GET /entry/{entry_id}/transfers/

Returns the manager's transfers as an array.

Each transfer: `element_in`, `element_in_cost`, `element_out`, `element_out_cost`, `entry`, `event`, `time`.

Costs are in tenths of a million. The response was not paginated in the observed sample.

### GET /dream-team/{gw}/

Returns the dream team for one gameweek.

Response: `{"top_player": {"id": number, "points": number}, "team": [...]}`.

`team` has 11 rows with `element`, `points`, and `position` (1–11).

### GET /dream-team/

Returns a dream team without a gameweek. Observed to return the most recent finished gameweek; verify before relying on that behavior.

## Head-to-head leagues

These patterns are known from community usage but were not verified in this pass:

- `GET /leagues-h2h/{league_id}/standings/`
- `GET /leagues-h2h-matches/league/{league_id}/?page={n}`

Both returned `403` when called with a classic league ID. Use a valid H2H league ID and verify the response shape before depending on it.

## Unavailable or out of scope

Verified `404`:

- `/team/{id}/`
- `/stats/`
- `/game-settings/`
- `/phases/`
- `/bootstrap-dynamic/`
- `/entry/{id}/event/{gw}/`
- `/entry/{id}/cup/`

`403` without the required suffix:

- `/leagues-classic/{id}/`
- `/leagues-h2h/{id}/`

Require authentication and are out of scope:

- `/me/`
- `/my-team/{entry_id}/`

## Data quirks

- `now_cost`, `value`, `bank`, `start_cost`, `end_cost`, and transfer costs are tenths of a million. `62` means £6.2m.
- `selected_by_percent`, `form`, `points_per_game`, `ep_next`, `ep_this`, `value_form`, `value_season`, `influence`, `creativity`, `threat`, `ict_index`, `expected_goals`, `expected_assists`, `expected_goal_involvements`, and `expected_goals_conceded` are strings. Parse them at ingest.
- `chance_of_playing_next_round` and `chance_of_playing_this_round` are `null` when there is no news.
- `elements[].id` is season-scoped; `elements[].code` is stable.
- `teams[].code` is a number. `short_name` is the three-letter name.
- Team standings fields (`played`, `points`, `win`, `draw`, `loss`, `form`, `strength`) were zero or null in the 2026-11-08 fetch. Do not rely on them.
- `total_players` is the global FPL entry count, not the element count.
- `fixtures[].event` can be null.
- `event-status` `points` was `"p"` in the observed payload. Treat it as provisional.
- `entry_history.points_on_bench` can be `-1`.
- Picks return `404` before the deadline.
- League standings are 50 per page with `standings.has_next`.
- No CORS headers. Proxy through a backend.
- The 2026/27 element payload includes `price_change_projections`, `price_change_percent`, `price_change_hourly_rate`, `price_change_locked_until`, `price_change_calibrating`, `scout_risks`, `defensive_contribution`, `recoveries`, `tackles`, and `starts`.

## Examples

```bash
curl -s https://fantasy.premierleague.com/api/bootstrap-static/ | jq '.events[] | select(.is_current)'
```

```bash
curl -s "https://fantasy.premierleague.com/api/fixtures/?event=10" | jq '.[0] | {team_h, team_a, kickoff_time}'
```

```bash
curl -s https://fantasy.premierleague.com/api/element-summary/1/ | jq '.history[0]'
```

```bash
curl -s https://fantasy.premierleague.com/api/event/10/live/ | jq '.elements[0].stats.total_points'
```

```bash
curl -s "https://fantasy.premierleague.com/api/leagues-classic/314/standings/?page_standings=1" | jq '.standings.results[0]'
```

## See also

- [FPL Assist on Postman](https://www.postman.com/fplassist/fpl-assist/documentation/zqlmv01/fantasy-premier-league-api)
- [FPL APIs Explained](https://www.oliverlooney.com/blogs/FPL-APIs-Explained)
- [vaastav/Fantasy-Premier-League](https://github.com/vaastav/Fantasy-Premier-League)
