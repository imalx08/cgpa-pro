<div align="center">

# 🎓 CGPA Pro

**Calculate, predict and plan your academic performance, with your own account and saved history.**

![CI](https://github.com/imalx08/cgpa-pro/actions/workflows/ci.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-5-646CFF?logo=vite&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-migrations-CC0200?logo=flyway&logoColor=white)

[**🌐 Live demo**](https://your-app.vercel.app) · [Features](#-features) · [Quick start](#-quick-start) · [API](#-api) · [Security](#-security) · [Deploy](#-deployment)

</div>

---

<!-- Add screenshots to a docs/ folder, then remove the comment markers:
![Dashboard](docs/dashboard.png)
![Analytics](docs/analytics.png)
-->

## ✨ Features

| | |
|---|---|
| 🔐 **Accounts** | Register and log in. Every student sees only their own data. Forgot-password emails with single-use links. |
| 📊 **Dashboard** | Cumulative CGPA, progress toward your target, best and lowest semester, SGPA vs CGPA trend, grade distribution and achievement badges. |
| 🧮 **Live calculator** | SGPA and CGPA update as you type. Different credits per subject, perfect-10 detection, an **All O** shortcut and **Quick wins** that show which subject to improve for the biggest gain. |
| 🔮 **Prediction** | The SGPA you need to hit a target CGPA, best case, worst case and predicted final CGPA. |
| 🎯 **Goal planner** | Pick a target and the number of remaining semesters to get the average SGPA you need, with a what-if slider and projection chart. |
| 🧪 **Grade combos** | Try grades per subject, or search for the easiest mix of grades that still reaches your target. |
| 📚 **Semesters** | Add, edit in place and delete semesters with subjects, credits and grades. Paged API with sorting. |
| 📈 **Analytics** | Credit completion, CGPA trend, strongest and weakest subjects, grade mix and a written summary. |
| ⚖️ **Compare** | Put two semesters side by side: SGPA change, credits, top subject and grade distribution. |
| ♻️ **Backlogs** | Track failed subjects and clear them. The backlog rule updates your saved semesters: the cleared grade **replaces** the failed one, or **both attempts count** with the retake added as a new subject. |
| ⚙️ **Configurable grading** | Built-in Standard 10-point, JNTUH and 4.0 scales, or define your own. Grade points are always computed on the server. Credit rules: choose whether failed subjects count toward CGPA and set the pass mark. Recalculate saved grades after switching scale. |
| 🔗 **Share link** | A read-only public page with your name, degree, CGPA and semester results. Never your email, subjects or grades. Rotate or switch off at any time. |
| 📄 **Reports** | PDF report, CSV for Excel, JSON backup and restore, and print. |
| 🌓 **Light and dark theme** | Remembers your choice and follows your system setting at first. |

## 🧠 How the maths works

```text
SGPA            = Σ(credits × grade points) ÷ Σ credits
Updated CGPA    = (previous CGPA × previous credits + semester points) ÷ total credits
Required SGPA   = (target × (done + remaining) − CGPA × done) ÷ remaining
```

With **Count failed subjects' credits** switched off, subjects below the pass mark are left out of SGPA and CGPA.

## 🏗️ Architecture

```mermaid
flowchart LR
  B["Browser<br/>React + Vite"] -->|"/api (same site)"| V["Vercel rewrite<br/>or Vite dev proxy"]
  V --> A["Spring Boot API /api/v1"]
  A --> S["Spring Security<br/>JWT filter, rate limit"]
  A --> C["Services<br/>validation, calculation"]
  C --> J["Spring Data JPA"]
  J --> D[("PostgreSQL<br/>Flyway migrations")]
  C -.-> M["SMTP<br/>reset emails"]
```

Controller → Service → Repository, with DTOs at the edge, Bean Validation on every request, one `@RestControllerAdvice` for errors, `@Transactional` services and JSON logs in production.

**Tables:** `app_user`, `semester`, `subject_row`, `backlog`, `grade_scale`, `refresh_token`, `password_reset`.

## 🧰 Tech stack

| Layer | Technology |
|---|---|
| Frontend | React 18, Vite, React Router, Recharts, jsPDF + AutoTable, plain CSS |
| Backend | Java 17, Spring Boot 3.3, Spring Web, Spring Security, Spring Data JPA, Bean Validation, Spring Mail |
| Auth | Short-lived JWT access tokens, rotating refresh tokens in an HttpOnly cookie, BCrypt |
| Database | PostgreSQL 16, Flyway migrations |
| API docs | springdoc OpenAPI (Swagger UI) |
| Testing | JUnit 5, MockMvc with H2, Vitest and Testing Library |
| CI/CD | GitHub Actions, Docker, Render (API + database), Vercel (frontend) |

## 🚀 Quick start

**Prerequisites:** JDK 17+, Maven, Node.js 18+, PostgreSQL 16.

```bash
# 1. Clone
git clone https://github.com/imalx08/cgpa-pro.git
cd cgpa-pro

# 2. Database (Homebrew on macOS shown; Docker works too)
brew install postgresql@16 && brew services start postgresql@16
createdb -U postgres cgpa          # default user/password: postgres / postgres

# 3. Backend  ->  http://localhost:8080  (Flyway creates the tables)
cd backend
mvn spring-boot:run

# 4. Frontend (new terminal)  ->  http://localhost:5173
cd frontend
npm install
npm run dev
```

Open <http://localhost:5173>, create an account and add your first semester. In development Vite proxies `/api` to `localhost:8080`, so no extra setting is needed.

<details>
<summary><b>Using Docker for PostgreSQL instead</b></summary>

```bash
docker run -d --name pg -e POSTGRES_DB=cgpa -e POSTGRES_PASSWORD=postgres -p 5432:5432 postgres:16
```
</details>

<details>
<summary><b>Testing the forgot-password flow without an email server</b></summary>

Without SMTP settings the reset email is written to the backend log. Search the log for `mail.not_configured` and open the `#/reset/...` address it contains.
</details>

## ⚙️ Configuration

| Variable | Where | Default | Purpose |
|---|---|---|---|
| `DB_HOST` `DB_PORT` `DB_NAME` | backend | `localhost` `5432` `cgpa` | PostgreSQL connection |
| `DB_USER` `DB_PASS` | backend | `postgres` `postgres` | Database credentials |
| `JWT_SECRET` | backend | random per run | **Set a long random value (32+ characters) in production** |
| `COOKIE_SECURE` | backend | `false` | Set `true` over HTTPS |
| `COOKIE_SAMESITE` | backend | `Strict` | Keep `Strict` when site and API share one domain |
| `APP_URL` | backend | `http://localhost:5173` | Public frontend address, used in reset emails |
| `MAIL_FROM`, `SPRING_MAIL_*` | backend | log only | SMTP settings for real emails |
| `CORS_ORIGIN` | backend | `http://localhost:5173` | Comma-separated exact origins |
| `RATE_LIMIT` | backend | `10` | Auth attempts per IP per minute |
| `SPRING_PROFILES_ACTIVE` | backend | none | `prod` switches logs to JSON |

See `.env.example`. Never commit real secrets.

## 🔌 API

All endpoints live under `/api/v1`. Interactive docs: `/swagger-ui.html` on the backend.

<details>
<summary><b>Show endpoints</b></summary>

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/auth/register` · `/auth/login` | – | Returns an access token and sets the refresh cookie |
| POST | `/auth/refresh` | cookie | Rotates the refresh token, returns a new access token |
| POST | `/auth/logout` | cookie | Revokes the session and clears the cookie |
| POST | `/auth/forgot` · `/auth/reset` | – | Request a reset email, then set a new password |
| POST | `/analyze` | – | SGPA, CGPA, required SGPA and predictions |
| GET | `/summary` · `/analytics` | ✅ | Per-semester results, trend, subject stats, credit progress |
| GET / POST | `/semesters` | ✅ | List (`page`, `size`, `sort`) or create |
| GET / PUT / DELETE | `/semesters/{id}` | ✅ | Read, update or delete a semester |
| POST | `/semesters/recalculate` | ✅ | Refresh stored grade points from your current grading system |
| GET | `/subjects` | ✅ | Paged list of all subjects |
| GET / POST | `/backlogs` | ✅ | List or create backlogs |
| PUT / DELETE | `/backlogs/{id}` | ✅ | Update or delete a backlog |
| POST | `/backlogs/{id}/clear` | ✅ | Clear a backlog and apply your backlog rule |
| GET / PUT | `/profile` | ✅ | Read or update your profile and credit rules |
| PUT | `/profile/password` | ✅ | Change password |
| GET / POST / DELETE | `/scales` · `/scales/{id}` | ✅ | List, create or delete grading systems |
| GET / POST / DELETE | `/share` | ✅ | Read, create or switch off your share link |
| GET | `/public/{token}` | – | Public, read-only shared results |

Send the access token as `Authorization: Bearer <token>`. Errors share one shape: `{status, error, message, fields}`.
</details>

## 🔒 Security

- BCrypt password hashing. Access tokens last 15 minutes and are checked for signature, expiry, issuer and type.
- Refresh tokens are random, stored only as a hash, rotated on every use, and reuse revokes every session of that user. They travel in an HttpOnly, SameSite=Strict cookie, and the page keeps the access token in memory only.
- Every record is checked against its owner on the server. Another student's data returns 404.
- Rate limiting on sign-in, register, refresh, reset and password change. No wildcard CORS. Reset links are single-use, expire after 30 minutes and never reveal whether an email is registered.
- Expired tokens are deleted daily.

## 🧪 Tests and CI

```bash
cd backend && mvn test        # 29 tests: calculations, security, ownership, validation, resets, sharing
cd frontend && npm test       # 35 tests: pages, forms, token refresh, predictor maths
```

GitHub Actions builds and tests both parts on every push.

## ☁️ Deployment

The repo includes `render.yaml`, a backend `Dockerfile` and `frontend/vercel.json`.

1. **Render:** New, then Blueprint, pick this repo. It creates the API and the database.
2. **Vercel:** In `frontend/vercel.json` put your Render address, then import the repo with root directory `frontend`. Do not set `VITE_API_URL`.
3. **Render:** Set `APP_URL` to your Vercel address.

Vercel forwards `/api` to Render, so the browser sees one site and the cookie stays first-party. Full steps, including SMTP, are in [DEPLOY.md](DEPLOY.md). Backup and restore: [docs/BACKUP.md](docs/BACKUP.md).

## 📁 Project structure

```text
cgpa-pro/
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/cgpa/
│       │   ├── dto/        request and response records
│       │   ├── exception/  central error handling
│       │   ├── model/      JPA entities and repositories
│       │   ├── security/   tokens, JWT filter, rate limit, CORS
│       │   ├── service/    business logic
│       │   └── web/        REST controllers
│       └── resources/db/migration/   Flyway SQL
├── frontend/
│   ├── vercel.json
│   └── src/
│       ├── pages/          Dashboard, Calculator, Semesters, Analytics, Planner,
│       │                   Predictor, Compare, Backlogs, Reports, Profile, PublicView
│       ├── api.js          fetch helper with token refresh
│       └── App.jsx         layout and routes
├── docs/                   upgrade notes and backup guide
├── .github/workflows/      CI
├── render.yaml
└── DEPLOY.md
```

## 🗺️ Roadmap

- [ ] Email verification at sign-up
- [ ] "Log out of all devices" button
- [ ] CSV import of semesters
- [ ] Send emails in the background

## 🤝 Contributing

Issues and pull requests are welcome. For a larger change, please open an issue first.

---

<div align="center">

Built by [@imalx08](https://github.com/imalx08)

⭐ If this helped you, give the repo a star!

</div>
