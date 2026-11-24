export const API = import.meta.env.VITE_API_URL || 'http://localhost:8080/api'
export const getToken = () => localStorage.getItem('cgpa-token')
export const hdr = () => ({ 'Content-Type': 'application/json', ...(getToken() ? { Authorization: 'Bearer ' + getToken() } : {}) })

/** JSON helper: sends the token, logs out on 401/403, throws Error(message) on failures. */
export async function api(path, method = 'GET', body) {
  const r = await fetch(API + path, { method, headers: hdr(), body: body === undefined ? undefined : JSON.stringify(body) })
  if (r.status === 401 || r.status === 403) { window.dispatchEvent(new Event('logout')); throw new Error('Session expired') }
  const t = await r.text(), d = t ? JSON.parse(t) : null
  if (!r.ok) throw new Error(d?.message || 'Request failed')
  return d
}
