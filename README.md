# StockFlow

[![CI](https://github.com/Krut369/stockflow/actions/workflows/ci.yml/badge.svg)](https://github.com/Krut369/stockflow/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 3.5](https://img.shields.io/badge/Spring%20Boot-3.5-6db33f)
![Vue 3](https://img.shields.io/badge/Vue-3-42b883)
![License: MIT](https://img.shields.io/badge/License-MIT-blue)

Inventory management for small teams: a product catalogue, stock in and out with a full audit trail, low-stock alerts and a dashboard. It's a full-stack project built with **Spring Boot** and **Vue 3**.

![Dashboard](docs/dashboard.jpg)

<details>
<summary>Product page</summary>

![Product page with the stock movement form](docs/product.jpg)

</details>

## Features

- **Products and categories:** search, filter by category and page through the catalogue.
- **Stock movements:** record stock in and out. Each movement stores who made it, a note and the quantity left afterwards. Stock can never go negative, and concurrent updates to the same product are serialised with a row lock.
- **Low-stock alerts:** products at or below their reorder level are flagged on the list and counted on the dashboard.
- **Dashboard:** product count, units in stock, inventory value and the latest movements.
- **Roles:** `ADMIN` manages the catalogue; `STAFF` (anyone who registers) can view it and record movements. Rules are enforced on the server with Spring Security method security.
- **Stateless JWT auth**, with clear JSON errors (`401`, `403`, `404`, `409`, and `400` with per-field messages).
- **OpenAPI docs** at `/swagger-ui.html`.

## Tech stack

| Layer | Tools |
|---|---|
| Backend | Java 21, Spring Boot 3.5, Spring Security, Spring Data JPA, Flyway, JJWT |
| Database | PostgreSQL 16 (H2 in memory for local dev and tests) |
| Frontend | Vue 3, TypeScript, Vite, Pinia, Vue Router |
| Testing | JUnit 5, Mockito, MockMvc, Vitest, Vue Test Utils |
| Delivery | Docker, Docker Compose, Nginx, GitHub Actions |

## Architecture

```
Vue 3 SPA  ──/api──▶  Spring Boot REST API  ──JPA──▶  PostgreSQL
(Nginx)               JWT filter → controllers         Flyway migrations
                      → services → repositories
```

The backend is organised by feature (`auth`, `product`, `stock`, `category`, `dashboard`), not by layer. Product quantity changes only through stock movements, so the history always explains the current stock.

## Run it

### With Docker (recommended)

```bash
cp .env.example .env
docker compose up --build
```

Open http://localhost:8081 and sign in with the demo admin account: `admin@stockflow.dev` / `admin123`. Change `ADMIN_PASSWORD` and `JWT_SECRET` in `.env` before deploying anywhere public.

### Without Docker

Backend (uses an in-memory H2 database, seeded with demo data):

```bash
cd backend
mvn spring-boot:run
```

Frontend (proxies `/api` to `localhost:8080`):

```bash
cd frontend
npm install
npm run dev
```

Then open http://localhost:5173.

## Tests

```bash
cd backend && mvn verify      # unit and integration tests
cd frontend && npm test       # component and API client tests
```

CI runs both suites and builds the Docker images on every push and pull request.

## API overview

| Method | Path | Who |
|---|---|---|
| `POST` | `/api/auth/register`, `/api/auth/login` | Anyone |
| `GET` | `/api/auth/me` | Signed in |
| `GET` | `/api/dashboard` | Signed in |
| `GET` | `/api/products?search=&categoryId=&lowStock=&page=` | Signed in |
| `POST` `PUT` `DELETE` | `/api/products`, `/api/products/{id}` | Admin |
| `GET` `POST` | `/api/products/{id}/movements` | Signed in |
| `GET` | `/api/categories` | Signed in |
| `POST` `DELETE` | `/api/categories`, `/api/categories/{id}` | Admin |

Full schema: run the backend and open `/swagger-ui.html`.

## Configuration

| Variable | Default | Purpose |
|---|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | H2 in memory | Database connection |
| `JWT_SECRET` | dev-only value | HMAC key for tokens, at least 32 bytes |
| `JWT_EXPIRATION_MINUTES` | `120` | Token lifetime |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | `admin@stockflow.dev` / `admin123` | First admin, created on an empty database |
| `SEED_DEMO_DATA` | `true` | Adds a demo catalogue on an empty database |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Allowed browser origins |

## License

MIT, see [LICENSE](LICENSE).
