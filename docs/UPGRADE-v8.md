# Upgrade notes (v8)

## Sessions: HttpOnly cookie
- `POST /auth/login`, `/auth/register` and `/auth/refresh` now return `{accessToken, email}` and set the refresh token in a **HttpOnly, SameSite=Strict** cookie (`Path=/api/v1/auth`, 14 days, `Secure` when `COOKIE_SECURE=true`). The body no longer contains the refresh token.
- `POST /auth/refresh` and `/auth/logout` read the cookie. Rotation and reuse detection are unchanged.
- The page keeps the access token in memory only and restores the session on load with one refresh call. Nothing is stored in localStorage.
- The frontend calls a relative `/api`: Vite proxies it to `localhost:8080` in development and `frontend/vercel.json` forwards it to Render in production. Because the browser sees one site, the cookie is first-party. Do not set `VITE_API_URL` unless the API really is on another origin (cookies then need `COOKIE_SAMESITE=None`, which Safari and some browsers block).
- Everyone is logged out once after upgrading.

## Share link
- `POST /share` creates (or replaces) a random link token, `DELETE /share` turns sharing off, `GET /share` shows the state.
- `GET /public/{token}` needs no login and returns the name, degree, branch and semester results only. No email, subjects or grades. A new link retires the old one. Public reads are rate-limited.
- Page: `#/share/<token>`. Controls: Profile > Share your progress.

## Forgot password
- `POST /auth/forgot {email}` always answers 204. If the email exists, a single-use link valid for 30 minutes is mailed (`APP_URL/#/reset/<token>`). Only a hash of the token is stored.
- `POST /auth/reset {token, newPassword}` sets the password, marks the token used and signs out every session.
- Without `SPRING_MAIL_HOST` the email is written to the backend log (development only: do not run production like that, the log would contain live reset links).

## Database
`V3__share_and_password_reset.sql` adds `app_user.share_token` and the `password_reset` table.

## Not done
- Sending the reset email happens inside the request, so a response can be a few milliseconds slower for registered addresses.
- No email verification at sign-up and no "log out of all devices" button (a password change or reset does it).
