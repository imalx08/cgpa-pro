# Deploy (free tiers; check each provider's current limits)
## 1. Backend + database on Render
1. Push this repo to GitHub (render.yaml must be at the repo root).
2. Render dashboard > New > Blueprint > pick the repo. It creates the Postgres database and the `cgpa-api` web service.
3. When asked for CORS_ORIGIN, enter a temporary placeholder such as `http://localhost:5173` (there is no wildcard any more). Wait for the first deploy, then copy the service URL (https://cgpa-api-xxxx.onrender.com).
## 2. Frontend on Vercel
1. Vercel > Add New > Project > import the repo. Set **Root Directory** to `frontend`.
2. Add environment variable `VITE_API_URL` = `https://<your-render-url>/api`. Deploy.
## 3. Lock down CORS
In Render > cgpa-api > Environment, set CORS_ORIGIN to your Vercel URL (no trailing slash; several origins can be comma-separated) and let it redeploy. JWT_SECRET is generated for you by render.yaml.
## Notes
Free Render services sleep when idle (first request can take ~1 minute) and free databases may expire, so keep backups (Reports > Backup JSON).

The frontend adds `/v1` itself, so `VITE_API_URL` stays `https://<render-url>/api`. API docs live at `https://<render-url>/swagger-ui.html`.
