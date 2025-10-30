"use client"

import type React from "react"

import { useState } from "react"
import { useRouter } from "next/navigation"
import { API_BASE } from "@/lib/api"

type Mode = "login" | "register"

export default function AuthForm() {
  const [mode, setMode] = useState<Mode>("login")
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const router = useRouter()

  async function onSubmit(e: React.FormEvent<HTMLFormElement>) {
    e.preventDefault()
    setError(null)
    setLoading(true)

    const form = new FormData(e.currentTarget)
    const email = String(form.get("email") || "")
    const password = String(form.get("password") || "")
    const name = String(form.get("name") || "")
    const location = String(form.get("location") || "")
    const skills = String(form.get("skills") || "")
      .split(",")
      .map((s) => s.trim())
      .filter(Boolean)

    try {
      if (mode === "register") {
        const res = await fetch(`${API_BASE}/api/auth/register`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ username:name, email, password, location, skills }),
        })
        if (!res.ok) {
          const j = await res.json().catch(() => ({}))
          throw new Error(j.error || "Registration failed")
        }
      }
      const loginRes = await fetch(`${API_BASE}/api/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, password }),
      })
      if (!loginRes.ok) {
        const j = await loginRes.json().catch(() => ({}))
        throw new Error(j.error || "Login failed")
      }
      const data = await loginRes.json()
      if (typeof window !== "undefined") {
        localStorage.setItem("jobsmart_token", data.token)
        localStorage.setItem("jobsmart_user", JSON.stringify(data.user))
      }
      router.push("/dashboard")
    } catch (err: any) {
      setError(err.message || "Something went wrong")
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="w-full max-w-md rounded-lg border bg-background p-6 shadow-sm">
      <div className="mb-4 flex items-center gap-2">
        <button
          className={`px-3 py-2 rounded ${mode === "login" ? "bg-foreground text-background" : "border"}`}
          onClick={() => setMode("login")}
          type="button"
          aria-pressed={mode === "login"}
        >
          Login
        </button>
        <button
          className={`px-3 py-2 rounded ${mode === "register" ? "bg-foreground text-background" : "border"}`}
          onClick={() => setMode("register")}
          type="button"
          aria-pressed={mode === "register"}
        >
          Register
        </button>
      </div>

      <form onSubmit={onSubmit} className="grid gap-3">
        {mode === "register" && (
          <>
            <label className="grid gap-1">
              <span className="text-sm">Name</span>
              <input name="name" required className="rounded border px-3 py-2 bg-background" />
            </label>
            <label className="grid gap-1">
              <span className="text-sm">Location</span>
              <input
                name="location"
                placeholder="e.g., San Francisco, CA"
                className="rounded border px-3 py-2 bg-background"
              />
            </label>
            <label className="grid gap-1">
              <span className="text-sm">Skills (comma-separated)</span>
              <input name="skills" placeholder="java,spring,sql" className="rounded border px-3 py-2 bg-background" />
            </label>
          </>
        )}
        <label className="grid gap-1">
          <span className="text-sm">Email</span>
          <input type="email" name="email" required className="rounded border px-3 py-2 bg-background" />
        </label>
        <label className="grid gap-1">
          <span className="text-sm">Password</span>
          <input
            type="password"
            name="password"
            minLength={6}
            required
            className="rounded border px-3 py-2 bg-background"
          />
        </label>

        {error && (
          <p className="text-sm text-red-600" role="alert">
            {error}
          </p>
        )}

        <button
          type="submit"
          disabled={loading}
          className="mt-2 inline-flex items-center justify-center rounded bg-foreground px-4 py-2 text-background disabled:opacity-60"
        >
          {loading ? "Please wait..." : mode === "login" ? "Login" : "Create account"}
        </button>
      </form>
    </div>
  )
}
