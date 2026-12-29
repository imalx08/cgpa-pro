// Same-origin by default: the browser only talks to its own site, and /api is proxied to the backend
// (Vite in development, a Vercel rewrite in production). That keeps the refresh cookie first-party.
export const API = (import.meta.env.VITE_API_URL || '/api') + '/v1'

// The access token lives only in memory. The long-lived refresh token is an HttpOnly cookie that
// JavaScript cannot read, so a script injected into the page cannot steal a lasting session.
let accessToken = null
export const setAccessToken = t => { accessToken = t }
export const hdr = () => ({ 'Content-Type': 'application/json', ...(accessToken ? { Authorization: 'Bearer ' + accessToken } : {}) })

let pending = null
/** Asks the server for a new access token using the refresh cookie. Concurrent callers share one request. */
export function refresh() {
  pending = pending || fetch(API + '/auth/refresh', { method: 'POST' })
    .then(async r => { if (!r.ok) return false; accessToken = (await r.json()).accessToken; return true })
    .catch(() => false)
    .finally(() => { pending = null })
  return pending
}

/** JSON helper: sends the token, refreshes it once on 401, logs out if that fails, throws Error(message) otherwise. */
export async function api(path, method = 'GET', body, retried = false) {
  const r = await fetch(API + path, { method, headers: hdr(), body: body === undefined ? undefined : JSON.stringify(body) })
  if (r.status === 401 || r.status === 403) {
    if (!retried && await refresh()) return api(path, method, body, true)
    window.dispatchEvent(new Event('logout'))
    throw new Error('Session expired')
  }
  const t = await r.text(), d = t ? JSON.parse(t) : null
  if (!r.ok) throw new Error(d?.message || 'Request failed')
  return d
}
