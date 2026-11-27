# Deploy (free tiers; check each provider's current limits)
## 1. Backend + database on Render
1. Push this repo to GitHub (render.yaml must be at the repo root).
2. Render dashboard > New > Blueprint > pick the repo. It creates the Postgres database and the `cgpa-api` web service.
3. When asked for CORS_ORIGIN, enter `*` for now. Wait for the first deploy, then copy the service URL (https://cgpa-api-xxxx.onrender.com).
## 2. Frontend on Vercel
1. Vercel > Add New > Project > import the repo. Set **Root Directory** to `frontend`.
2. Add environment variable `VITE_API_URL` = `https://<your-render-url>/api`. Deploy.
## 3. Lock down CORS
In Render > cgpa-api > Environment, set CORS_ORIGIN to your Vercel URL (no trailing slash) and let it redeploy.
## Notes
Free Render services sleep when idle (first request can take ~1 minute) and free databases may expire, so keep backups (Reports > Backup JSON).
