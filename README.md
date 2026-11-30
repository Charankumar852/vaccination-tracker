# Vaccination Tracker & Reminder System

Monolith: **Spring Boot 3 (Java 17)** serves the REST API *and* the compiled **React + Tailwind** app from one process on one port.
MySQL via JPA/Hibernate, stateless JWT auth with Spring Security, daily scheduled reminders.

```
pom.xml, src/main/java/...      Spring Boot backend
frontend/                       React + Vite + Tailwind (built into the jar by the Dockerfile)
Dockerfile                      3-stage build: node -> maven -> small JRE image
docker-compose.yml              local MySQL + app
render.yaml                     Render blueprint
```

## Roles

| Role | Can do |
|---|---|
| Patient (self-registers) | See own dose history, next doses due, and reminders |
| Doctor (created by admin) | Search patients, record / edit / delete doses, see all upcoming + overdue doses |
| Admin | Everything a doctor can, plus manage users (add doctor/admin, disable), manage the vaccine catalogue, view stats, run the reminder job |

Public sign-up only ever creates **patients**. A first admin is created on startup from `ADMIN_EMAIL` / `ADMIN_PASSWORD`.

## How scheduling and reminders work

* A vaccine has `totalDoses` and `intervalDays`. When a dose is recorded, the **latest** dose gets `nextDueDate = date given + intervalDays` (null when the series is complete).
  Editing or deleting a dose, or changing a vaccine's schedule, recalculates this automatically.
* The reminder job runs **daily at 08:00** (`REMINDER_CRON`, in `APP_TIMEZONE`) and **once on every startup** (so a host that sleeps doesn't miss reminders).
  It creates a reminder for every dose due within `REMINDER_DAYS_BEFORE` days (default 7), or overdue.
* **No duplicates:** a database unique key on (patient, vaccine, dose, due date), plus an existence check. The row is saved *before* any email is sent, so a duplicate can never cause a second email, even with two instances running.
* Reminders always appear in the patient's dashboard. Emails are optional (below).

## Run locally

**Easiest (needs Docker):**
```bash
docker compose up --build
# open http://localhost:8080  -> sign in as admin@example.com / Admin@12345
```

**Dev mode with hot reload (needs JDK 17, Maven, Node 20, MySQL):**
```bash
mvn spring-boot:run              # backend on :8080 (uses localhost MySQL root/root, creates the DB)
cd frontend && npm install && npm run dev    # frontend on :5173, proxies /api to :8080
```

## Deploy on Render

Netlify cannot run Java (static/serverless only). Render can, using the Dockerfile.
Render does not offer managed MySQL, so you need an external MySQL database first.

1. **Create a MySQL database** with any provider (e.g. Aiven, Railway, TiDB Cloud, or your own server; check current free-tier terms). Note host, port, database name, user, password.
2. Push this folder to a **GitHub repo**.
3. In Render: **New > Blueprint** (uses `render.yaml`) or **New > Web Service**, pick the repo, runtime **Docker**.
4. Set environment variables:

| Variable | Value |
|---|---|
| `DB_URL` | `jdbc:mysql://HOST:PORT/DBNAME?sslMode=REQUIRED` (most hosted MySQL requires SSL; for a DB without SSL use `?useSSL=false&allowPublicKeyRetrieval=true`) |
| `DB_USERNAME` / `DB_PASSWORD` | your DB credentials |
| `JWT_SECRET` | 32+ random characters (the blueprint generates one). Changing it signs everyone out |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | first admin login. Use a strong password; it is only used when no admin exists yet |
| `APP_TIMEZONE` | default `Asia/Kolkata`; used for "today" and the 08:00 job |

5. Deploy. Health check path is `/actuator/health`. Open the service URL and sign in as the admin.

Notes for the free plan: the service sleeps after inactivity (first request is slow, ~30-60 s) and has 512 MB RAM (the image is tuned for that). The startup catch-up run covers reminders missed while asleep. For emails to go out on time, use an always-on plan.

## Optional: email reminders

Set `APP_MAIL_ENABLED=true`, `APP_MAIL_FROM`, and the standard Spring SMTP variables
`SPRING_MAIL_HOST`, `SPRING_MAIL_PORT` (587), `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD`.
Failed emails are logged and shown as "not emailed"; the in-app reminder still exists.

## All configuration

`DB_URL, DB_USERNAME, DB_PASSWORD, DB_POOL_SIZE, DDL_AUTO (default update), JWT_SECRET, JWT_EXPIRATION_MS (24h), APP_TIMEZONE, REMINDER_CRON, REMINDER_DAYS_BEFORE, ADMIN_EMAIL, ADMIN_PASSWORD, ADMIN_NAME, APP_MAIL_ENABLED, APP_MAIL_FROM, PORT`

## REST API (all under /api, JSON, `Authorization: Bearer <token>`)

| Method & path | Who |
|---|---|
| `POST /auth/register`, `POST /auth/login` | public |
| `GET /auth/me` | any signed-in user |
| `GET /vaccines` | any signed-in user |
| `POST/PUT/DELETE /vaccines[/{id}]` | admin |
| `GET /patients?q=`, `GET /patients/{id}` | doctor, admin |
| `GET /vaccinations/me` | patient |
| `GET /vaccinations/patient/{id}`, `GET /vaccinations/upcoming?days=30` | doctor, admin |
| `POST /vaccinations`, `PUT/DELETE /vaccinations/{id}` | doctor, admin |
| `GET /reminders/me` | patient |
| `GET /admin/stats`, `GET/POST /admin/users`, `PATCH /admin/users/{id}/enabled`, `POST /admin/reminders/run` | admin |

## Production notes

* `DDL_AUTO=update` creates and evolves tables automatically, which is convenient for a first deploy. For long-term production consider Flyway migrations and `DDL_AUTO=validate`.
* There is no login rate limiting; put the app behind your host's protections or add Bucket4j if exposed publicly.
* The JWT is kept in `localStorage`. This is fine for an internal/clinic app; for a public app consider httpOnly cookies.
