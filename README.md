# Weather Aggregator

Fetches current weather for a city from [Open-Meteo](https://open-meteo.com), stores each reading
in PostgreSQL, and serves the stored readings over a REST API and a small React page.

Built with Quarkus (Java 21), PostgreSQL and React, using hexagonal architecture (ports and adapters).

```bash
./mvnw test        # every test suite: unit, Pact, Testcontainers, WireMock, Cucumber, React
```

---

## Running the application

**Prerequisites:** JDK 21 or newer, Docker (for tests and dev mode). Node.js is optional, because
Maven downloads a project-local copy to build the UI. On Windows PowerShell, set `JAVA_HOME` to
your JDK before running `mvnw`.

### Dev mode (quickest)

```bash
./mvnw quarkus:dev
```

- UI: http://localhost:8080
- Swagger UI: http://localhost:8080/q/swagger-ui
- Database: Quarkus Dev Services starts a throwaway PostgreSQL in Docker. Data is lost on restart.

The page has one city field and three actions, one per endpoint:
- **Fetch weather** (POST, then shows the new reading plus the city's full history)
- **Show stored readings** (GET list)
- **Latest reading** (GET latest)

For hot-reloading UI work, also run `npm run dev` in `frontend/` and open http://localhost:5173.
It proxies `/weather` to `127.0.0.1:8080`. If the app runs on another port, set
`API_TARGET=http://127.0.0.1:<port>` first.

### Packaged app with your own PostgreSQL

```bash
# one-time: create the database (any PostgreSQL 14+)
psql -U postgres -c "CREATE USER weather WITH PASSWORD 'weather';" -c "CREATE DATABASE weather OWNER weather;"

./mvnw package -DskipTests
java -jar target/quarkus-app/quarkus-run.jar
```

The UI and API are both served at http://localhost:8080. Override the connection with
`DB_URL` (default `jdbc:postgresql://localhost:5432/weather`), `DB_USERNAME` and `DB_PASSWORD`.
The table is created on first start.

### API

| Method | Path | Success | Errors |
|---|---|---|---|
| `POST` | `/weather/fetch?city={city}` | `200`, the saved reading | `400` city missing, `404` city unknown, `502` Open-Meteo failed or timed out |
| `GET` | `/weather/{city}` | `200`, all readings, most recent first (`[]` if none) | none |
| `GET` | `/weather/{city}/latest` | `200`, the most recent reading | `404` no readings |

```bash
curl -X POST "http://localhost:8080/weather/fetch?city=Timisoara"
# {"id":1,"city":"Timișoara","temperatureCelsius":16.4,"windSpeedKmh":7.6,
#  "weatherDescription":"Mainly clear","fetchedAt":"2026-09-22T18:36:43.92Z"}
curl http://localhost:8080/weather/timisoara/latest
```

All errors share one body shape: `{"error": "..."}`.

---

## Tests

`./mvnw test` runs every suite below, which is what CI runs. To run one suite on its own, use the
commands below. `-Dskip.npm` skips the UI build and tests. Keep the quotes: without them,
PowerShell splits `-D` arguments at the first dot.

| Suite | Command | What it covers | Infrastructure |
|---|---|---|---|
| Unit (TDD) | `./mvnw test '-Dtest=com/example/weather/domain/**' '-Dskip.npm'` | `WeatherService` with both ports mocked (success and store, provider failure, city not found), WMO code table, city-name matching | None: no framework, DB or HTTP |
| Architecture | `./mvnw test '-Dtest=HexagonalArchitectureTest' '-Dskip.npm'` | 4 ArchUnit rules on the compiled classes: domain uses only plain Java, domain never uses adapters or config, the REST adapter goes through the input port (never `WeatherService`), output adapters implement output ports | None |
| Contract (Pact) | `./mvnw test '-Dtest=*PactTest' '-Dskip.npm'` | Consumer tests define and generate the contract for both Open-Meteo APIs. Provider tests replay it against a stub serving recorded real responses | Pact mock server, WireMock |
| Integration | `./mvnw test '-Dtest=DatabaseAdapterIntegrationTest' '-Dskip.npm'` | `DatabaseAdapter`: save, find by city (ordering, case and accent-insensitive), find latest | Testcontainers PostgreSQL |
| Component | `./mvnw test '-Dtest=WeatherComponentTest' '-Dskip.npm'` | Full app: HTTP in → Open-Meteo (stubbed) → DB → HTTP out, including 400/404/502 and timeout | Testcontainers PostgreSQL, WireMock |
| BDD | `./mvnw test '-Dtest=RunCucumberTest' '-Dskip.npm'` | 5 Gherkin scenarios in `src/test/resources/features/weather.feature` | **The same** PostgreSQL container and WireMock server as the component tests |
| React UI | `./mvnw generate-resources frontend:npm@npm-test` (or `npm test` in `frontend/`) | All three actions (fetch → latest + history, history only, latest only), empty history, API errors, disabled buttons | jsdom, `fetch` mocked |

Test layout:

```
src/test/java/com/example/weather/
├── architecture/                     HexagonalArchitectureTest (ArchUnit)
├── domain/                           unit tests
├── adapter/output/openmeteo/         *ConsumerPactTest, *ProviderPactTest, OpenMeteoProviderStub
├── adapter/output/persistence/       DatabaseAdapterIntegrationTest
├── component/                        WeatherComponentTest
├── bdd/                              RunCucumberTest, CucumberSuite, WeatherSteps
└── support/                          PostgresTestResource, WireMockOpenMeteoResource, OpenMeteoStubs
src/test/resources/
├── pacts/                            the generated contract (committed)
├── openmeteo/                        Open-Meteo responses recorded from the real API
└── features/weather.feature
```

---

## Architecture

```
            driving adapters                  domain (the hexagon)                  driven adapters
 ┌────────────────────────────┐     ┌──────────────────────────────────┐     ┌──────────────────────────────┐
 │ adapter/input/rest          │     │ port/input                       │     │ adapter/output/openmeteo      │
 │  WeatherResource  (JAX-RS)  │────▶│   FetchWeatherUseCase            │     │  OpenMeteoAdapter ────────────┼──▶ Open-Meteo
 │  ErrorMapper, response DTOs │     │ service                          │     │  (JDK HttpClient)             │
 └────────────────────────────┘     │   WeatherService (plain Java)    │     ├──────────────────────────────┤
          ▲                          │ model                            │     │ adapter/output/persistence    │
          │ HTTP (same origin)       │   WeatherReading, City, CityKey, │     │  DatabaseAdapter ─────────────┼──▶ PostgreSQL
 ┌────────┴───────────────────┐     │   WmoWeatherCode, exceptions     │     │  PanacheReadingEntity         │
 │ React UI (frontend/)        │     │ port/output                      │◀────┤  (implement the output ports) │
 └────────────────────────────┘     │   WeatherProviderPort            │     └──────────────────────────────┘
                                     │   WeatherRepositoryPort          │
                                     └──────────────────────────────────┘
          config/WeatherServiceProducer: builds WeatherService from the port implementations (CDI)
```

Dependencies point inward only. `HexagonalArchitectureTest` enforces this on every build:

- **Domain** (`com.example.weather.domain`) imports only `java.*`: no Quarkus, JAX-RS, JPA,
  Jackson or HTTP client. `WeatherService` has no annotations. It is created with `new` in
  `config/WeatherServiceProducer`, the Quarkus equivalent of a Spring `@Bean` method.
- **REST adapter** depends on the `FetchWeatherUseCase` input port, not on `WeatherService`.
  It owns everything HTTP-specific: status codes, JSON shape, the `400` for a missing `city`,
  and mapping `CityNotFoundException → 404` and `WeatherProviderException → 502`.
- **Output adapters** implement the output ports and keep their own types to themselves. The
  Open-Meteo JSON DTOs and the JPA entity are translated to domain types at the adapter
  boundary and never reach the domain.

---

## Decisions and tradeoffs

**City names are matched ignoring case and accents.** Open-Meteo returns a canonical name
(`timisoara` → `Timișoara`), which is what gets stored. Lookups compare a normalised key
(`CityKey`: lowercase, accents stripped, whitespace collapsed), so `GET /weather/TIMISOARA`
finds it. The rule lives in the domain, and the DB adapter stores it as an indexed `city_key`
column. *Limitation:* aliases aren't resolved (`munchen` is stored as `Munich`), because the GET
endpoints deliberately don't call the external API. The UI sidesteps this by listing readings
under the name the backend returned.

**Plain JDK `HttpClient` instead of the MicroProfile REST Client.** The adapter can be built
with any base URL and no running container, so the same class is exercised against Pact's mock
server, WireMock and the real API. The cost is about 20 lines of hand-written error handling.
Every failure (network, timeout, non-2xx, bad JSON) becomes a `WeatherProviderException`. Calls
time out after `weather-provider.timeout` (10s, 1s in tests).

**Pact files are committed** in `src/test/resources/pacts`, standing in for a broker. The
consumer tests regenerate them on every run, and CI fails if they differ from what's committed,
so contract changes show up in review. The consumer asks only for the fields it reads, using
type matchers.

**The provider stub replays recorded real responses,** including fields we ignore and the real
`Content-Type`. This caught a real bug: the contract originally required `"results": []` for an
unknown city, but Open-Meteo omits `results` entirely. *Tradeoff:* recordings can drift from the
live API. In a real setup, the provider team would run the verification against the real service.

**One Testcontainers PostgreSQL and one WireMock for the whole run.** Both are Quarkus test
resources declared by the integration, component and BDD tests. Quarkus starts each resource
once, so the app boots once and Cucumber reuses exactly the component tests' infrastructure.
Dev Services is used only in dev mode.

**Cucumber runs inside a `@QuarkusTest`,** launched through the JUnit Platform Launcher, so the
scenarios hit the running app. Surefire excludes the Cucumber engine to avoid a second run with no
app underneath. Step classes load under a different classloader, so ports are passed via system
properties (explained in `RunCucumberTest`).

**Maven builds and tests the UI** (`frontend-maven-plugin`, project-local Node). `./mvnw test`
covers React too, and the jar serves the UI from the same origin as the API, so no CORS is needed.

**`fetchedAt` is our clock, not Open-Meteo's `time`.** The requirement is "timestamp of when it
was fetched". Open-Meteo's `time` is the start of its 15-minute observation interval. A `Clock`
is injected for testability.

**Unmapped WMO codes are stored as `"Unknown"`** rather than failing the fetch.

**Kept simple on purpose:**
- **Schema:** managed by Hibernate (`update`; `drop-and-create` in tests). Production would use Flyway migrations.
- **Use cases:** one input port covers both the fetch command and the two queries. It could be split into command and query ports.
- **Paging:** no pagination on `GET /weather/{city}`.

---

## CI

`.github/workflows/ci.yml` runs on every push to `main` and on pull requests. It sets up JDK 21,
runs `./mvnw -B test` (Docker is available on the runner for Testcontainers), checks that the pact
files are committed, and uploads the Surefire reports.
