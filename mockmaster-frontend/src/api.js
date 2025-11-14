// src/api.js

const BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080/api";

/**
 * Generic GET request
 */
export async function apiGet(path) {
  const res = await fetch(`${BASE}${path}`, {
    credentials: "include",
  });
  if (!res.ok) throw new Error("GET request failed");
  return res.json();
}

/**
 * Generic POST request
 */
export async function apiPost(path, body) {
  const res = await fetch(`${BASE}${path}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
    credentials: "include",
  });
  if (!res.ok) throw new Error("POST request failed");
  return res.json();
}

/**
 * Generic PUT request
 */
export async function apiPut(path, body) {
  const res = await fetch(`${BASE}${path}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
    credentials: "include",
  });
  if (!res.ok) throw new Error("PUT request failed");
  return res.json();
}

/**
 * Generic DELETE request
 */
export async function apiDelete(path) {
  const res = await fetch(`${BASE}${path}`, {
    method: "DELETE",
    credentials: "include",
  });
  if (!res.ok) throw new Error("DELETE request failed");
  return res.json();
}

// Convenience wrapper for auth
export const api = {
  get: apiGet,
  post: apiPost,
  put: apiPut,
  delete: apiDelete,
};

export default api;
