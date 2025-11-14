const BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080/api";

async function request(path, opts={}) {
  const res = await fetch(`${BASE}${path}`, {
    credentials: "include",
    headers: { "Content-Type":"application/json", ...(opts.headers||{}) },
    ...opts
  });
  if (!res.ok) {
    let body; try { body = await res.json(); } catch (e) { body = await res.text(); }
    throw new Error(body?.message || body || res.statusText);
  }
  return res.status === 204 ? null : res.json().catch(()=>null);
}

export async function apiGet(path) { return request(path); }
export async function apiPost(path, body) { return request(path, { method: "POST", body: JSON.stringify(body) }); }
export async function apiPut(path, body) { return request(path, { method: "PUT", body: JSON.stringify(body) }); }
export default { apiGet, apiPost, apiPut };
