# Live Match Data Aggregator

This app takes live cricket match data from two providers and gives one score and one commentary list to the client.

- **Provider A** is push based, it sends webhook events to our app.
- **Provider B** is poll based, our app calls its APIs every few seconds.

Both providers are mocks and they run inside the same Spring Boot app. When app starts, mock generates 4 cricket matches (one after another) and both providers send that data to the aggregator. Aggregator stores everything in Postgres and client APIs read from there.

For design details check `DESIGN.md`.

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

DB details are in `src/main/resources/application.properties` (db `aggregator`, user `SANDBOX`, password `PASSWORD`), same as docker compose.

## Run tests

Tests start their own Postgres container using Testcontainers, so Docker should be running. No need to start the DB yourself.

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

Note: on my machine I use Rancher Desktop, its docker socket is in `~/.rd/docker.sock` so I have added a small check in `build.gradle` for it. On other machines it is skipped and nothing extra is needed.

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

Provider A is primary. If provider A has not sent any data for the match yet then provider B data is returned. Score, commentary and status always come from the same provider. `source` field in the response tells which provider was used.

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

We send the response only after data is committed in DB. So if app crashes before that, provider retries and it gets processed normally. If app crashes after commit but before response, the retry is detected as duplicate. So retry is always safe.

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

| Property | What it does | Default |
| --- | --- | --- |
| `provider-a.webhook-url` | where mock provider A sends webhook | `http://localhost:8088/data-aggregator/webhook/live-match-data` |
| `provider-b.base-url` | provider B base url used by poller | `http://localhost:8088/data-aggregator/provider/matches` |
| `poller.provider-b.enabled` | turn provider B polling on/off | `true` |
| `poller.provider-b.interval-ms` | poll interval | `10000` |
| `mock.generator.enabled` | turn the mock match generator on/off | `true` |
| `cricket.match.match-over` | overs per innings in mock match | `5` |
| `cricket.match.ball-delay` | delay between balls in mock (ms) | `3000` |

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
