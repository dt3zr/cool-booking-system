# Cool Booking System

An event website for Singapore. Phase 1 covers event discovery and event
publishing. Ticket booking and payments are Phase 2.

- [Software requirements](docs/requirements/cool-booking-system-srs.md)
- [Technical requirements](docs/requirements/cool-booking-system-technical-requirements.md)
- [Implementation plan](docs/implementation-plan.md)
- [Acceptance matrix](docs/acceptance-matrix.md)
- [Architecture decision records](docs/adr)

| Folder | Contents |
| --- | --- |
| `backend/cbsapiservice` | Java 21 and Spring Boot API |
| `frontend/cool-booking-system` | React and TypeScript single-page application |

## Prerequisites

- JDK 21 or later (CI uses 21)
- Node.js 24 LTS (see `.node-version`) and pnpm 12
- Docker, running

## Develop

Run each block in its own terminal. The commands work in PowerShell and POSIX
shells; on macOS and Linux, write `./mvnw` for `.\mvnw`.

Local services (PostgreSQL, MinIO, Mailpit):

```sh
docker compose up -d
```

API on <http://localhost:8080>:

```sh
cd backend/cbsapiservice
.\mvnw spring-boot:run "-Dspring-boot.run.profiles=local"
```

Web application on <http://localhost:5173>, which proxies `/api` to the API:

```sh
cd frontend/cool-booking-system
pnpm install
pnpm dev
```

| Local tool | Address |
| --- | --- |
| API documentation | <http://localhost:8080/api/docs/ui> |
| Mailpit inbox | <http://localhost:8025> |
| MinIO console | <http://localhost:9001> |

`docker compose down` stops the services. Add `-v` to delete their data.

## Test

| What | Where | Command |
| --- | --- | --- |
| Lint | `frontend/cool-booking-system` | `pnpm lint` |
| Type check and build | `frontend/cool-booking-system` | `pnpm build` |
| Frontend unit tests | `frontend/cool-booking-system` | `pnpm test` |
| Backend tests (needs Docker) | `backend/cbsapiservice` | `.\mvnw verify` |

### End-to-end tests

Playwright runs against the packaged application, where one origin serves both
the web application and the API. With the local services running, from the
repository root (POSIX shell):

```sh
(cd frontend/cool-booking-system && pnpm install && pnpm build)
rm -rf backend/cbsapiservice/src/main/resources/static
mkdir -p backend/cbsapiservice/src/main/resources/static
cp -r frontend/cool-booking-system/dist/. backend/cbsapiservice/src/main/resources/static/
(cd backend/cbsapiservice && ./mvnw package -DskipTests)
java -jar backend/cbsapiservice/target/*.jar --spring.profiles.active=local
```

Then, in another terminal:

```sh
cd frontend/cool-booking-system
pnpm exec playwright install chromium   # first time only
pnpm e2e
```

## Configuration

Choose a Spring profile explicitly: `local`, `test` or `prod`. The `prod`
profile has no fallback values and needs `CBS_DB_URL`, `CBS_DB_USERNAME`,
`CBS_DB_PASSWORD`, `CBS_SMTP_HOST`, `CBS_SMTP_PORT`, `CBS_SMTP_USERNAME` and
`CBS_SMTP_PASSWORD`. Never commit secrets. Overrides for the local services are
listed in `.env.example`.
