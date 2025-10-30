export const API_BASE = process.env.NEXT_PUBLIC_API_BASE || "http://localhost:8080"

export function getToken() {
  if (typeof window === "undefined") return null
  return localStorage.getItem("jobsmart_token")
}

export async function apiFetch<T>(path: string, init: RequestInit = {}): Promise<T> {
  const token = getToken()
  const headers = new Headers(init.headers || {})
  headers.set("Content-Type", "application/json")
  if (token) headers.set("X-Auth-Token", token)
  const res = await fetch(`${API_BASE}${path}`, { ...init, headers, cache: "no-store" })
  if (!res.ok) {
    const err = await res.json().catch(() => ({}))
    throw new Error(err.error || `Request failed: ${res.status}`)
  }
  return res.json()
}
