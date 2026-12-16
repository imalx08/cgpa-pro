# CGPA Pro (Spring Boot + React)
## Run
1. Database: `docker run -d --name pg -e POSTGRES_DB=cgpa -e POSTGRES_PASSWORD=postgres -p 5432:5432 postgres:16`
2. Backend: `cd backend && mvn spring-boot:run` (tests: `mvn test`) -> http://localhost:8080
3. Frontend: `cd frontend && npm install && npm run dev` -> http://localhost:5173
## Deploy
Backend on Render (env: DB_URL, DB_USER, DB_PASS, CORS_ORIGIN). Frontend on Vercel (env: VITE_API_URL=https://<render-url>/api).
## API
POST /api/analyze | GET/POST /api/records | DELETE /api/records/{id}
## Accounts
Register on first launch; each account only sees its own semesters. Set `JWT_SECRET` (32+ chars) in production.
## v3
Pages: Dashboard, Calculator, Semesters (edit in place), Reports (PDF/CSV/JSON/print), Profile. Data lives in `semester`, `subject_row` and `app_user` tables. Records saved with v2 (table `saved`) are not migrated.
## v4
Goal planner (required SGPA per remaining semester, what-if slider) and Backlogs (attempts, cleared grade, replace-or-both rule in Profile). Deployment files: render.yaml, backend/Dockerfile, DEPLOY.md.
## v5
Compare two semesters, achievements on the dashboard, "quick wins" suggestions in the calculator, and restore from a JSON backup.
