<div align="center">

# 🎓 CGPA Pro

**Calculate, predict and plan your academic performance — with your own account and saved history.**

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-5-646CFF?logo=vite&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![JWT](https://img.shields.io/badge/Auth-JWT-black?logo=jsonwebtokens)

[**🌐 Live demo**](https://your-app.vercel.app) · [Features](#-features) · [Quick start](#-quick-start) · [API](#-api) · [Deploy](#-deployment)

</div>

---

## ✨ Features

| | |
|---|---|
| 🔐 **Accounts** | Register and log in. Every student sees only their own data (JWT + BCrypt). |
| 📊 **Dashboard** | Cumulative CGPA, progress toward your target, best and lowest semester, SGPA vs CGPA trend chart, grade distribution and achievement badges. |
| 🧮 **Live calculator** | SGPA and CGPA update as you type. Different credits per subject, grade-to-point conversion, perfect-10 detection and an **All O** shortcut. |
| 🔮 **Prediction engine** | The SGPA you need to hit a target CGPA, best case, worst case and predicted final CGPA, plus **Quick wins** that show which subject to improve for the biggest gain. |
| 📚 **Semesters** | Add, edit in place and delete semesters with their subjects, credits and grades. |
| 🎯 **Goal planner** | Pick a target and the number of remaining semesters. It returns the average SGPA you need, with a what-if slider and projection chart. |
| ⚖️ **Compare** | Put two semesters side by side: SGPA change, credits, top subject, grade distribution and subject tables. |
| ♻️ **Backlogs** | Track failed subjects and attempts, and see your CGPA after clearing them. Choose whether a cleared grade **replaces** the failed one or **both attempts count**. |
| 📄 **Reports** | Download a **PDF** report and a **CSV** for Excel, take a **JSON backup**, **restore** from it, or print the page. |
| ⚙️ **Profile** | Name, degree, branch, target CGPA, grading system (Standard 10-point or JNTUH) and password change. |

## 🧠 How the maths works

```text
SGPA            = Σ(credits × grade points) ÷ Σ credits
Updated CGPA    = (previous CGPA × previous credits + semester points) ÷ total credits
Required SGPA   = (target × (done + remaining) − CGPA × done) ÷ remaining
```

Grade points come from the grading system you choose in your profile, so the same formulas work for different universities.

## 🏗️ Architecture

```mermaid
flowchart LR
  B["Browser<br/>React + Vite"] -->|"REST + JWT"| A["Spring Boot API"]
  A --> S["Spring Security<br/>JWT filter"]
  A --> C["Calculation service"]
  A --> J["Spring Data JPA"]
  J --> D[("PostgreSQL")]
```

**Tables:** `app_user`, `semester`, `subject_row`, `backlog`. The calculation endpoint is stateless. Everything else is scoped to the logged-in user.

## 🧰 Tech stack

| Layer | Technology |
|---|---|
| Frontend | React 18, Vite, React Router, Recharts, jsPDF + AutoTable, plain CSS |
| Backend | Java 17, Spring Boot 3.3, Spring Web, Spring Security, Spring Data JPA |
| Auth | JWT (jjwt) with BCrypt password hashing |
| Database | PostgreSQL 16 |
| Testing | JUnit 5 |
| Deployment | Docker, Render (API + database), Vercel (frontend) |

## 🚀 Quick start

**Prerequisites:** JDK 17+, Maven, Node.js 18+, PostgreSQL 16.

```bash
# 1. Clone
git clone https://github.com/imalx08/cgpa-pro.git
cd cgpa-pro

# 2. Database (Homebrew on macOS shown; Docker works too)
brew install postgresql@16 && brew services start postgresql@16
createdb -U postgres cgpa          # default user/password: postgres / postgres

# 3. Backend  ->  http://localhost:8080
cd backend
mvn spring-boot:run

# 4. Frontend (new terminal)  ->  http://localhost:5173
cd frontend
npm install
npm run dev
```

Open <http://localhost:5173>, create an account and add your first semester.

<details>
<summary><b>Using Docker for PostgreSQL instead</b></summary>

```bash
docker run -d --name pg -e POSTGRES_DB=cgpa -e POSTGRES_PASSWORD=postgres -p 5432:5432 postgres:16
```
</details>

## ⚙️ Configuration

| Variable | Where | Default | Purpose |
|---|---|---|---|
| `DB_HOST` `DB_PORT` `DB_NAME` | backend | `localhost` `5432` `cgpa` | PostgreSQL connection |
| `DB_USER` `DB_PASS` | backend | `postgres` `postgres` | Database credentials |
| `JWT_SECRET` | backend | dev placeholder | **Set a long random value (32+ characters) in production** |
| `CORS_ORIGIN` | backend | `*` | Your frontend URL, with no trailing slash |
| `VITE_API_URL` | frontend | `http://localhost:8080/api` | Where the frontend finds the API |

## 🔌 API

<details>
<summary><b>Show endpoints</b></summary>

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/register` | – | Create an account, returns a JWT |
| POST | `/api/auth/login` | – | Log in, returns a JWT |
| POST | `/api/analyze` | – | SGPA, CGPA, required SGPA and predictions |
| GET | `/api/summary` | ✅ | Per-semester SGPA, running CGPA, best and lowest |
| GET / POST | `/api/semesters` | ✅ | List or create semesters |
| PUT / DELETE | `/api/semesters/{id}` | ✅ | Update or delete a semester |
| GET / POST | `/api/backlogs` | ✅ | List or create backlogs |
| PUT / DELETE | `/api/backlogs/{id}` | ✅ | Update or delete a backlog |
| GET / PUT | `/api/profile` | ✅ | Read or update your profile |
| PUT | `/api/profile/password` | ✅ | Change password |

Send the token as `Authorization: Bearer <token>`.
</details>

## 🧪 Tests

```bash
cd backend && mvn test
```

The unit tests check the calculation service against a worked example (SGPA 8.65, CGPA 7.95) and the all-O case, which must give a perfect 10.

## ☁️ Deployment

The repo includes `render.yaml` and a backend `Dockerfile`.

1. **Render:** New, then Blueprint, pick this repo. It creates the API and the database.
2. **Vercel:** Import the repo, set the root directory to `frontend` and add `VITE_API_URL=https://<your-render-url>/api`.
3. **Render:** Set `CORS_ORIGIN` to your Vercel URL.

Full steps are in [DEPLOY.md](DEPLOY.md).

## 📁 Project structure

```text
cgpa-pro/
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/cgpa/
│       ├── dto/        request and response records
│       ├── model/      JPA entities and repositories
│       ├── security/   JWT service, filter and security config
│       ├── service/    calculation and summary logic
│       └── web/        REST controllers
├── frontend/
│   └── src/
│       ├── pages/      Dashboard, Calculator, Semesters, Planner,
│       │               Compare, Backlogs, Reports, Profile
│       ├── App.jsx     layout and routes
│       └── api.js      authenticated fetch helper
├── render.yaml
└── DEPLOY.md
```

## 🗺️ Roadmap

- [ ] Dark and light theme toggle
- [ ] Shareable read-only progress link
- [ ] Forgot-password flow
- [ ] Grade-combination predictor (for example A in one subject and B in another)
- [ ] Custom grading systems saved per account

## 🤝 Contributing

Issues and pull requests are welcome. For a larger change, please open an issue first to discuss it.

---

<div align="center">

Built by [@imalx08](https://github.com/imalx08)

⭐ If this helped you, give the repo a star!

</div>
