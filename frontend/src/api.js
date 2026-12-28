export const API = (import.meta.env.VITE_API_URL || 'http://localhost:8080/api') + '/v1'
export const getToken = () => localStorage.getItem('cgpa-token')
export const hdr = () => ({ 'Content-Type': 'application/json', ...(getToken() ? { Authorization: 'Bearer ' + getToken() } : {}) })
export const saveTokens = d => { localStorage.setItem('cgpa-token', d.accessToken); localStorage.setItem('cgpa-refresh', d.refreshToken) }
export const clearTokens = () => { localStorage.removeItem('cgpa-token'); localStorage.removeItem('cgpa-refresh') }

let pending = null
/** Swaps the refresh token for a new access token. Concurrent callers share one request. */
function refresh() {
  const rt = localStorage.getItem('cgpa-refresh')
  if (!rt) return Promise.resolve(false)
  pending = pending || fetch(API + '/auth/refresh', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ refreshToken: rt }) })
    .then(async r => { if (!r.ok) return false; saveTokens(await r.json()); return true })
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
