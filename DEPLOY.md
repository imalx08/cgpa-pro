# Deploy (free tiers; check each provider's current limits)

**How it fits together.** The browser only ever talks to your Vercel address. Vercel forwards every `/api/...` request to the Render backend (a rewrite in `frontend/vercel.json`). To the browser the API looks like part of the same site, so the HttpOnly refresh cookie works everywhere, including Safari on iPhone.

## 1. Backend and database on Render
1. Push this repo to GitHub (`render.yaml` must be at the repo root).
2. Render dashboard > New > Blueprint > pick the repo. It creates the Postgres database and the `cgpa-api` web service.
3. When asked, set `CORS_ORIGIN` and `APP_URL` to `http://localhost:5173` for now (you will change them in step 4). `JWT_SECRET` is generated for you and `COOKIE_SECURE` is already `true`.
4. Wait for the first deploy and copy the service host, for example `cgpa-api-abcd.onrender.com`.

## 2. Point the frontend at the backend
Open `frontend/vercel.json` and replace `REPLACE-WITH-YOUR-RENDER-URL` with your Render host (keep `.onrender.com`). Commit and push.

## 3. Frontend on Vercel
Add New > Project > import the repo, set **Root Directory** to `frontend`, and deploy. **Do not set `VITE_API_URL`**: the app uses relative `/api` paths on purpose.

## 4. Tell the backend its public address
In Render > cgpa-api > Environment, set `APP_URL` to your Vercel URL (no trailing slash). This is the address used in password-reset emails. `CORS_ORIGIN` can stay as it is: the browser never calls Render directly.

## 5. Email for password resets (optional but recommended)
Without SMTP settings the reset link is only written to the backend log, which is fine for development. For a real site add these in Render > Environment (Gmail with an app password, Brevo, Resend or Mailgun SMTP all work; check their free limits):

| Variable | Example |
|---|---|
| `SPRING_MAIL_HOST` | `smtp.gmail.com` |
| `SPRING_MAIL_PORT` | `587` |
| `SPRING_MAIL_USERNAME` | your address or API user |
| `SPRING_MAIL_PASSWORD` | app password or API key |
| `SPRING_MAIL_PROPERTIES_MAIL_SMTP_AUTH` | `true` |
| `SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE` | `true` |
| `MAIL_FROM` | the address you send from |

## Check it worked
1. Open the Vercel link, register, then reload the page: you should stay logged in.
2. Open the browser's developer tools > Application > Cookies: `refresh_token` must be marked **HttpOnly** and **Secure**, and there must be no tokens in Local Storage.
3. Profile > Share your progress > open the link in a private window.
4. Log out, choose "Forgot password?", and check your inbox.

## Notes
- Free Render services sleep when idle (the first request can take about a minute) and free databases may expire, so keep backups (`docs/BACKUP.md`).
- The rate limiter sees the address of the request it receives. Behind the Vercel proxy that can be a shared Vercel address, so `RATE_LIMIT` is set to 30 in `render.yaml`. Raise it if real users hit "Too many attempts".
- API docs: `https://<your-vercel-url>/api/swagger-ui.html` is not proxied by default; use `https://<render-host>/swagger-ui.html`.
