Short URL

A full-stack URL shorten application. Create short links with optional expiry dates, share them, and watch click analytics update live on a dashboard.

Built with **Spring Boot**, **PostgreSQL**, **Redis** and **React**, and runs with a single `docker compose up`.

## Features

- **Shorten links**, with an optional custom alias and an optional expiry date/time
- **Unique, unguessable short codes**: 7-character Base62 codes generated from a unique ID, scrambled with a secret key
- **Analytics dashboard**: clicks per day (last 30 days), plus device, browser and referrer breakdowns for each link
- **Click tracking**: every redirect is recorded (time, IP, device, browser, referrer)
- **User accounts**: register and log in with JWT authentication; each user sees only their own links
- **Live updates**: the dashboard refreshes automatically every few seconds
- **Expired links** return `410 Gone`, and are cleaned up automatically

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java, Spring Boot 4, Spring Security (JWT), Spring Data JPA |
| Database | PostgreSQL 16 |
| Cache | Redis 7 |
| Frontend | React (Vite), React Router, Axios, Recharts |
| Serving | nginx (serves the React build and proxies `/api` and `/r` to the backend) |
| Tooling | Docker Compose, GitHub Actions |


## Architecture

The diagram shows how a request travels through the system. Everything runs as four containers under Docker Compose: nginx (serving the React build), the Spring Boot backend, PostgreSQL and Redis.

**Every request passes nginx and one stateless API before the data stores**

![architecture](./shortener-ui/public/architecture.png)


## How it works

- **Short codes**: when you create a link without a custom alias, a **unique ID generator** (a dedicated PostgreSQL sequence, which is atomic and safe across multiple backend instances) produces a new number. That number is **scrambled with a secret key** (a keyed one-to-one mapping built from a Feistel network with HMAC-SHA256), then converted to a **7-character Base62** code. Because the mapping is one-to-one, two IDs can never produce the same code, and without the secret key the codes can't be predicted from one another. Custom aliases (3 to 30 letters, digits, `-` or `_`) are also supported.
- **Redirects** (`GET /r/{code}`): the link is looked up in Redis first, falling back to PostgreSQL on a cache miss. Expiry is checked on every request, even for cached links. The response is a `302` to the original URL.
- **Click recording** happens asynchronously on a background thread pool, so redirects don't wait for a database write.
- **Rate limiting** (in-memory sliding window): login/register 10 per minute per IP, link creation 20 per minute per user, redirects 120 per minute per IP. Exceeding a limit returns `429` with a `Retry-After` header.
- **Scheduled cleanup**: expired links are marked inactive every 5 minutes, and links expired for more than 30 days are permanently deleted (with their click data) daily at 3 AM.
- **Error handling**: a global exception handler returns consistent JSON errors (`status`, `error`, `message`, and `fieldErrors` for validation problems).

## Run with Docker (recommended)

**Requirements:** Docker Desktop (or Docker Engine with the Compose plugin).

1. Clone the repository:

   ```bash
   git clone https://github.com/<your-username>/<your-repo>.git
   cd <your-repo>
   ```

2. Create your environment file from the example:

   ```bash
   cp .env.example .env
   ```

   Open `.env` and set real values:

   ```env
   POSTGRES_PASSWORD=choose-a-strong-password
   JWT_SECRET=a-random-string-of-at-least-32-characters
   CODE_SECRET=a-random-string-of-at-least-16-characters
   ```

   Avoid the `$` character in these values. To generate a secret: `openssl rand -base64 48`.

   Keep `CODE_SECRET` private and don't change it once you have links you care about. The backend refuses to start without it.

3. Build and start everything:

   ```bash
   docker compose up --build
   ```

4. Open **http://localhost:3000**, register an account, and create your first link. Short links look like `http://localhost:3000/r/4QYDwms`.

### Optional: connect pgAdmin or another SQL client

PostgreSQL is published on host port **5433**:

| Setting | Value |
|---|---|
| Host | `localhost` |
| Port | `5433` |
| Database | `urlshortener` |
| Username | `postgres` |
| Password | the `POSTGRES_PASSWORD` from your `.env` |

The tables (`users`, `short_urls`, `click_events`) and the ID sequence (`short_url_code_seq`) are created when the backend first starts.

### Useful commands

```bash
docker compose up -d --build     # start in the background (rebuild after code changes)
docker compose logs -f backend   # follow backend logs
docker compose ps                # status of all services
docker compose down              # stop, keeping your data
docker compose down -v           # stop and delete the database
```

## Run locally for development

**Requirements:** JDK 22 or newer, Maven (or IntelliJ), Node.js (current LTS), PostgreSQL, Redis.

1. **Database:** create an empty database named `urlshortener` in your local PostgreSQL.
2. **Redis:** start one locally, for example `docker run -d -p 6379:6379 redis:7`.
3. **Backend** (`shortener/`): set these values as environment variables (in IntelliJ: *Run configuration → Environment variables*) and run the application:

   ```
   SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/urlshortener
   SPRING_DATASOURCE_USERNAME=postgres
   SPRING_DATASOURCE_PASSWORD=your-local-db-password
   APP_JWT_SECRET=a-random-string-of-at-least-32-characters
   APP_CODE_SECRET=a-random-string-of-at-least-16-characters
   ```

   The API runs on **http://localhost:8080**.
4. **Frontend** (`shortener-ui/`):

   ```bash
   npm install
   npm run dev
   ```

   The app runs on **http://localhost:5173**.


## API overview

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/register` | no | Create an account, returns a JWT |
| POST | `/api/auth/login` | no | Log in, returns a JWT |
| POST | `/api/urls` | yes | Create a short link (`originalUrl`, optional `customAlias`, optional `expiresAt`) |
| GET | `/api/urls` | yes | List your links |
| DELETE | `/api/urls/{id}` | yes | Delete one of your links and its click data |
| GET | `/api/analytics/summary` | yes | Total links and total clicks |
| GET | `/api/analytics/{id}` | yes | Daily clicks plus device, browser and referrer breakdowns |
| GET | `/r/{code}` | no | Public redirect (`302`, or `404` / `410` if unknown / expired) |

Authenticated requests send the token as `Authorization: Bearer <token>`.

## Project structure

```
.
├── docker-compose.yml      # Postgres, Redis, backend, frontend
├── .env.example            # copy to .env and fill in
├── .github/workflows/      # CI: builds backend, frontend and Docker images
├── shortener/              # Spring Boot backend (Maven)
│   └── src/main/java/...   # controllers, services, repositories, security, config, util
└── shortener-ui/           # React frontend (Vite) + nginx config
```

## Security notes

- Passwords are hashed with BCrypt; the API is stateless and uses signed JWTs.
- Short codes are not sequential or guessable: they are generated from a unique ID and scrambled with a secret key. With about 3.5 trillion possible 7-character codes, plus rate limiting on redirects, guessing other people's links is impractical.
- Secrets are never committed.  `.env` is in git-ignored, and the Docker setup reads secrets from it at runtime.
- Each user can only list, delete and view analytics for their own links.

## Possible improvements
- Include automated tests
- Editing a link's destination or expiry from the dashboard
- Database Schema is managed by `ddl-auto=update`. Do Database migrations with Flyway migrations.
- Currently, queued click events are lost if the application crashes before processing. Introducing a persistent message queue will guarantee message delivery and fault tolerance.
- Rate limits currently live in single-instance memory. Moving rate-limit counters from local instance memory to Redis to support horizontal scaling across multiple backend instances.
