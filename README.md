# Live Match Data Aggregator

This app takes live cricket match data from two providers and gives one score and one commentary list to the client.

- **Provider A** is push based, it sends webhook events to our app.
- **Provider B** is poll based, our app calls its APIs every few seconds.

Both providers are mocks and they run inside the same Spring Boot app. When app starts, mock generates 4 cricket
matches (one after another) and both providers send that data to the aggregator. Aggregator stores everything in
Postgres and client APIs read from there.

## Tech used

- Java 17
- Spring Boot 4
- PostgreSQL 16
- Gradle
- Docker / Docker Compose
- JUnit 5 + Testcontainers for tests

## What you need

- Docker (Docker Desktop, Rancher Desktop, Colima etc. anything is fine)
- JDK 17 only if you want to run app or tests without docker

## Run everything with Docker (easiest)

```bash
docker compose up --build
```

This will first start Postgres, wait till it is healthy and then start the app. No need to install Java for this.

App will be up on `http://localhost:8088/data-aggregator`

To stop

```bash
docker compose down
```

To stop and also delete the DB data

```bash
docker compose down -v
```

If port 8088 or 5432 is already used on your machine you can change it

```bash
APP_PORT=9090 POSTGRES_PORT=5433 docker compose up --build
```

## Run app locally (from IDE or terminal)

1. Start only Postgres

```bash
docker compose up -d postgres
```

2. Start the app

```bash
./gradlew bootRun
```

or run `LiveMatchDataAggregatorApplication` from IntelliJ.

DB details are in `src/main/resources/application.properties` (db `aggregator`, user `SANDBOX`, password `PASSWORD`),
same as docker compose.

## Run tests

Tests start their own Postgres container using Testcontainers, so Docker should be running. No need to start the DB
yourself.

```bash
./gradlew test
```

Report will be in `build/reports/tests/test/index.html`

Tests which are there

- ordered ingestion
- duplicate push delivery (same deliveryId)
- older snapshot coming after newer one, late ball still comes in correct sequence
- commentary correction (higher revision)
- score correction (higher snapshot revision)
- same poll response multiple times
- stale poll (old sequence with new timestamp)
- provider B error (503) keeps last good data
- restart of app with same DB
- match status and provider fallback
- two providers creating same match at same time

Note: on my machine I use Rancher Desktop, its docker socket is in `~/.rd/docker.sock` so I have added a small check in
`build.gradle` for it. On other machines it is skipped and nothing extra is needed.

## Verify it works

1. Start everything

```bash
docker compose up --build
```

Wait till you see `Started LiveMatchDataAggregatorApplication` in the logs. Mock starts sending match data
automatically.

2. Check app is up

```bash
curl http://localhost:8088/data-aggregator/actuator/health
```

You should get `{"status":"UP"}`

3. Get the matches (wait ~30 seconds after start so some balls are bowled)

```bash
curl http://localhost:8088/data-aggregator/matches
```

You should see a match with status and score. Note the `id` of the match.

4. Check score and commentary (use the id from step 3, below I used 1)

```bash
curl http://localhost:8088/data-aggregator/matches/1/score
curl http://localhost:8088/data-aggregator/matches/1/commentary
```

Call them again after few seconds, runs and overs go up and new balls are added in sequence order. `source` tells which
provider data you are seeing.

5. Check provider B data is also stored

```bash
curl "http://localhost:8088/data-aggregator/matches/1/score?provider=PROVIDER_B"
```

Provider B is polled every 10 seconds, so its score can be a little behind provider A.

6. Try a duplicate webhook

Send the sample webhook from [Provider A webhook](#provider-a-webhook-called-by-mock-provider-a) section two times.
First response is `{"status":"acknowledged"}` and second is `{"status":"duplicate"}`.

7. Run the tests

```bash
./gradlew test
```

All tests should pass. They cover the assignment scenarios (duplicates, late and older data, corrections, stale poll,
provider error, restart).

## Client APIs

Base url: `http://localhost:8088/data-aggregator`

You can also try all APIs from Swagger, see [Swagger](#swagger) section below.

### Get all matches

```bash
curl http://localhost:8088/data-aggregator/matches
```

### Get one match

```bash
curl http://localhost:8088/data-aggregator/matches/1
```

### Get score of a match

```bash
curl http://localhost:8088/data-aggregator/matches/1/score
```

### Get commentary of a match

```bash
curl http://localhost:8088/data-aggregator/matches/1/commentary
```

By default commentary is in sequence order (ASC) and all balls are returned. Some optional params

```bash
# last 5 balls
curl "http://localhost:8088/data-aggregator/matches/1/commentary?lastN=5"

# latest first
curl "http://localhost:8088/data-aggregator/matches/1/commentary?sortDirection=DESC"
```

### Which provider data client gets

Provider A is primary. If provider A has not sent any data for the match yet then provider B data is returned. Score,
commentary and status always come from the same provider. `source` field in the response tells which provider was used.

All the match APIs also take an optional `provider` param if you want to see data of a specific provider

```bash
curl "http://localhost:8088/data-aggregator/matches/1/score?provider=PROVIDER_B"
```

Match status values: `SCHEDULED`, `LIVE`, `INNINGS_BREAK`, `COMPLETED`, `ABANDONED`

## Provider APIs

### Provider A webhook (called by mock provider A)

```bash
curl -X POST http://localhost:8088/data-aggregator/webhook/live-match-data \
  -H "Content-Type: application/json" \
  -d '{
    "team1": "IND",
    "team2": "AUS",
    "provider": "provider-a",
    "deliveryId": "d-1042",
    "occurredAt": "2026-10-22T14:03:11.000Z",
    "providerMatchId": "a-match-1001",
    "snapshot": {"sequence": 42, "revision": 1, "status": "LIVE", "innings": 1, "runs": 98, "wickets": 2, "overs": "12.4"},
    "commentary": {"ballId": "inn1-12.4", "sequence": 42, "revision": 1, "innings": 1, "over": 12, "ball": 4, "text": "Full and straight, driven to long-on for four."}
  }'
```

Response

- `200 {"status":"acknowledged"}` data is saved
- `200 {"status":"duplicate"}` this deliveryId was already processed, nothing changed
- `400` provider or deliveryId missing, don't retry
- any `5xx` or no response, provider should retry with same deliveryId

We send the response only after data is committed in DB. So if app crashes before that, provider retries and it gets
processed normally. If app crashes after commit but before response, the retry is detected as duplicate. So retry is
always safe.

### Provider B mock (polled by our app)

```bash
# list of provider B match ids
curl http://localhost:8088/data-aggregator/provider/matches

# score
curl http://localhost:8088/data-aggregator/provider/matches/b-match-xxxx/score

# commentary
curl http://localhost:8088/data-aggregator/provider/matches/b-match-xxxx/commentary
```

Use the id you get from the list API in place of `b-match-xxxx`.

## Swagger

Once the app is running you can open Swagger and try all the APIs from browser.

- Swagger UI: http://localhost:8088/data-aggregator/swagger-ui/index.html
- Client APIs: http://localhost:8088/data-aggregator/swagger-ui/index.html#/Client%20APIs
- Provider A webhook: http://localhost:8088/data-aggregator/swagger-ui/index.html#/Provider%20A%20Webhook
- Provider B mock: http://localhost:8088/data-aggregator/swagger-ui/index.html#/Provider%20B%20Mock
- OpenAPI json: http://localhost:8088/data-aggregator/v3/api-docs
- OpenAPI yaml: http://localhost:8088/data-aggregator/v3/api-docs.yaml

If you changed `APP_PORT` in docker compose then use that port in the links.

Tip: first call `GET /matches` to get the match ids, then use them in score and commentary APIs.

## Config

All in `application.properties`, can be overridden with env variables in docker compose.

| Property                        | What it does                         | Default                                                         |
|---------------------------------|--------------------------------------|-----------------------------------------------------------------|
| `provider-a.webhook-url`        | where mock provider A sends webhook  | `http://localhost:8088/data-aggregator/webhook/live-match-data` |
| `provider-b.base-url`           | provider B base url used by poller   | `http://localhost:8088/data-aggregator/provider/matches`        |
| `poller.provider-b.enabled`     | turn provider B polling on/off       | `true`                                                          |
| `poller.provider-b.interval-ms` | poll interval                        | `10000`                                                         |
| `mock.generator.enabled`        | turn the mock match generator on/off | `true`                                                          |
| `cricket.match.match-over`      | overs per innings in mock match      | `5`                                                             |
| `cricket.match.ball-delay`      | delay between balls in mock (ms)     | `3000`                                                          |

## Project structure

```
controller/match      client APIs
controller/provider   provider A webhook
job                   provider B poller
service               ingestion and read logic
repository            DB queries (upsert queries are here)
model                 DB entities
mock                  mock match generator, provider A and provider B
```

## Assumptions

- App runs as a single instance.
- Provider A is the primary provider.
- Only the latest snapshot per provider is kept, there is no history of old snapshots.
- Provider B full commentary list is polled every time, there is no cursor. On client side `lastN` option is given to
  fetch only the recent commentaries.
- Provider B matches are found from its match list endpoint (`GET /provider/matches`), so match ids are not kept
  constant and app stays dynamic.

## Key design decisions

- Conditional upserts (`INSERT ... ON CONFLICT ... WHERE`) are used to insert/update snapshot and commentary, so the DB
  itself makes sure only a newer sequence / revision is saved. Match is created with
  `INSERT ... ON CONFLICT (name) DO NOTHING` so only one match row is created even if both providers send the first
  event together.
- For snapshot, commentary and deliveryId this is a single DB call instead of get and then insert/update, and it also
  handles the race condition when both providers or retries write at the same time. (Provider-to-match mapping still
  uses `save()`, see TODO.)
- Duplicate push events are checked with `deliveryId` in the same transaction as the data update.
- Webhook response is sent only after data is committed in DB, so provider retry is always safe.
- Precedence: primary provider data is returned, if primary has no data yet then secondary. Score, commentary and status
  always come from the same provider.

## TODO

### To run this app on multiple instances

- Provider B poller should run with ShedLock or a flag in cache, so multiple instances don't poll the same match at the
  same time.
- Provider-to-match mapping should use `INSERT ... ON CONFLICT` instead of `save()` to avoid race condition.
- Use caching for snapshot and match details. Cache can be updated after the DB update and every GET call from client
  side uses the same cache value.

### For high number of matches

- Use Kafka to store the incoming provider events in a queue (partition by match id so events of one match stay in
  order).
- Distribute the polling work, assign N matches to each instance. Use cache to find if a match is already being polled
  by other instance and keep a lock until the poll is completed. Maintain last polling time for each match so the time
  period between polls is maintained.
- Use SSE events to keep sending updates to the clients (UI) instead of clients calling the REST APIs again and again.
