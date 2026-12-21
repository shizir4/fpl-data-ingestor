# AGENTS.md

FPL data-ingestion service. Spring Boot **4.1.2**, **Java 17**, Maven wrapper (`./mvnw`).
Root package `com.fpldata.ingestor`, organized package-by-feature: one package per entity
(`game/`, `gameweek/`, `team/`, `player/`, `position/`, `chip/`, `phase/`) plus `ingest/`,
which holds shared HTTP transport at the root and one subpackage per source document
(`ingest/bootstrap/` now, `ingest/fixtures/` with #4).

The service pulls the public Fantasy Premier League API into PostgreSQL (Aurora in
production, H2 in tests) and will expose derived data — standings — on top. The API's field
names and quirks are documented in `docs/fpl-api.md`; check it before guessing a payload shape.

## Commands

- All tests: `./mvnw test`
- One test class / method: `./mvnw -Dtest=ClassName test` /
  `./mvnw -Dtest=ClassName#method test`
- Run locally (H2, in-memory): `./mvnw spring-boot:run`
- Run against Aurora: `AWS_PROFILE=fpl-rds ./mvnw spring-boot:run -Dspring-boot.run.profiles=aurora`
- Build jar: `./mvnw -DskipTests package`

There is **no** linter, formatter, checkstyle, or spotless step. Do not add or assume one.
The first `./mvnw` invocation downloads Maven into the wrapper cache; that is expected and slow.

## Spring Boot 4 gotchas

Verify package and artifact names against `pom.xml` or the dependency tree before using them.

- Test slice annotations live in `org.springframework.boot.webmvc.test.autoconfigure`
  (`WebMvcTest`, `AutoConfigureMockMvc`). The Boot 3 path
  `org.springframework.boot.test.autoconfigure.web.servlet.*` no longer exists.
- The web starter is `spring-boot-starter-webmvc`. Test support is split into per-feature
  starters (`spring-boot-starter-webmvc-test`, `-data-jpa-test`, `-flyway-test`, ...)
  instead of one `spring-boot-starter-test`.
- Parent versions carry **no** `.RELEASE` suffix: `4.1.2`, not `4.1.2.RELEASE`.
- `RestClient` is built with the static builder; the auto-configured `RestClient.Builder`
  lives in a starter this service does not depend on (see `FplApiClient`).

## Data and schema rules

- Flyway owns the schema; Hibernate is `ddl-auto: validate`. Migrations live in
  `src/main/resources/db/migration`.
- **Never edit a migration that has been applied.** V4 is already applied on Aurora; schema
  changes go in a new `V5__...sql`.
- Every migration must run on **both** PostgreSQL and H2 in PostgreSQL compatibility mode,
  because `./mvnw test` applies them to H2.
- Live tables hold the **current season only**; there is deliberately no `season` column.
  Copy to history at season end is a separate, planned step.
- **Assigned IDs:** `@Id Integer id`, never `@GeneratedValue`. IDs come from the payload, so
  `save()` merges (SELECT, then UPDATE or INSERT) instead of generating duplicates.
- **Nullability decides the Java type:** nullable column -> wrapper/object
  (`Integer`, `Long`, `OffsetDateTime`); `NOT NULL` column -> primitive (`int`, `boolean`).
- **Never write `0` to satisfy a missing required value.** Use a strict read that fails with
  field and row context: `0` in a foreign key is a deferred FK violation, not a default.
  `intOrZero` is only for columns where `0` is a real value (`minutes`, `element_count`).
- **No Lombok.** Entities are hand-written: fields, an explicit no-arg constructor, setters
  only. No getters, no `equals`/`hashCode`/`toString`. Records are fine and get those for free.
- Writes are **upserts**; rows that disappear upstream are never deleted.

## Ingest conventions

Flow: `FplApiClient` returns the raw JSON `String` -> the service parses it to `JsonNode` ->
the mapper builds entities -> the writer persists them.

- The **service is not `@Transactional`**: fetch, parse, and map happen outside any
  transaction. Holding a database connection across an HTTP call is the thing to avoid.
- The **writer is `@Transactional`** and receives the fully mapped result, so a malformed
  payload fails before the database is touched.
- Write order is FK order:
  `positions -> teams -> gameweeks -> players -> chips -> phases`. `saveAllAndFlush` per
  group makes that order explicit instead of leaving it to Hibernate.
- `saveAll` on assigned IDs is `merge`: one SELECT plus one UPDATE/INSERT per row. It is an
  upsert, not a batched write — expect roughly two round trips per entity on Aurora.
- Mappers resolve the payload/schema mismatches (`element_types` -> positions,
  `elements` -> players, `events` -> gameweeks, `teams[].position` -> `leaguePosition`,
  `elements.team` -> `teamId`, `element_type` -> `positionId`, nested
  `top_element_info.points` -> `topElementPoints`).
- `ingest/bootstrap/` holds the bootstrap-static flow. `FplApiClient` stays in `ingest/`
  as shared transport. Fixtures get `ingest/fixtures/` with #4.
- JSON helpers (`integer`, `intOrZero`, `text`, `bool`, `time`, ...) are still private to
  `BootstrapStaticMapper`; extracting them for use by the fixtures mapper is deferred.
- Admin endpoints are **unauthenticated**. Treat that as a known limitation, not a pattern
  to copy.

## Configuration

- Default profile: H2 in-memory (`jdbc:h2:mem:fpl`, PostgreSQL mode) — data is thrown away
  on restart. A scheduler run in this profile writes to a throwaway database.
- `prod`: plain PostgreSQL from `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`.
- `aurora`: Aurora PostgreSQL through the AWS JDBC wrapper with IAM auth. Needs
  `AWS_PROFILE=fpl-rds`; no password. Flyway `baseline-on-migrate: true`,
  `baseline-version: 3`.
- Scheduling is enabled by `@EnableScheduling`. The cron is `${fpl.ingest.cron}` (default
  midnight, `Europe/London`) and only fires while the process is running — a sleeping Render
  instance will miss it. `fpl.teams.check-cron` is orphaned; nothing reads it.
- `gameweeks.is_current` flips at the FPL deadline, not at midnight, so a daily bootstrap can
  leave it stale for #4's fixtures ingest. Derive the gameweek from `deadline_time` or run
  bootstrap more often.

## Testing

- Only `contextLoads` is committed. There are no mapper or writer tests yet.
- Mapper methods are **package-private** so a test in the same package can call them.
- Entities have no getters: assert persisted state through a repository count or
  `JdbcTemplate`, not by reading fields off the mapped entity.
- H2 applies every Flyway migration at test startup; a migration that only works on
  PostgreSQL will fail here.

## Git and review

- One branch per issue. Dependency chain: **#2 -> #4 -> #3**.
- Stack branches while the base is unmerged: create #4's branch from #2, open its PR against
  #2, and retarget to `main` once #2 merges. Rebase onto the base branch, don't merge it in.
- Reference the issue in the commit subject and put `Closes #N` in the PR body.
- `main` has no branch protection; "review before merge" is a convention, not enforced.
- Keep pure refactors (moves/renames) in their own commit, separate from behaviour changes.
- Uncommitted work belongs to the author: never discard or overwrite it to make a task easier.

## Known gaps (as of this writing)

- Endpoint path drift: issue #2 says `/build-foundation`, the code has
  `/api/v1/admin/foundation`.
- `ingest_runs` exists (V1) but is never written — no audit row per run.
- `element_stats` exists (V3) but nothing populates it.
- `games.kickoff_time` is `NOT NULL` in V4 while the API can return null for it.
- Issue #3 still describes a V5 migration for `standings`, but V4 already creates it.

## Benign test noise

Mockito prints self-attaching / dynamic-agent warnings. They are warnings, not failures.
