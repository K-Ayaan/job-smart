"use client"

import useSWR from "swr"
import { useEffect, useState } from "react"
import { apiFetch } from "@/lib/api"
import SearchFilters, { type Filters } from "@/components/search-filters"
import { JobList, RecommendedList } from "@/components/job-list"
import SkillsUpdateForm from "@/components/skills-update-form"

type Job = {
  id: number
  title: string
  company: string
  location: string
  experienceRequired: number
  skillsCsv: string
  description: string
}

export default function DashboardPage() {
  const [filters, setFilters] = useState<Filters>({})
  const {
    data: jobs,
    error: jobsError,
    isLoading: jobsLoading,
  } = useSWR<Job[]>(["/api/jobs/search", filters] as any, () => {
    const params = new URLSearchParams()
    if (filters.location) params.set("location", filters.location)
    if (filters.skills) params.set("skills", filters.skills)
    if (typeof filters.experience === "number") params.set("experience", String(filters.experience))
    return apiFetch<Job[]>(`/api/jobs/search?${params.toString()}`)
  })

  const {
    data: recs,
    error: recsError,
    isLoading: recsLoading,
  } = useSWR<{ job: Job; score: number }[]>("/api/jobs/recommendations", () =>
    apiFetch<{ job: Job; score: number }[]>(`/api/jobs/recommendations`),
  )

  // Simple guard: if no token, nudge back to home
  useEffect(() => {
    if (typeof window !== "undefined" && !localStorage.getItem("jobsmart_token")) {
      window.location.href = "/"
    }
  }, [])

  return (
    <main className="min-h-dvh bg-background text-foreground">
      <div className="mx-auto max-w-6xl px-6 py-10 grid gap-8">
        <header className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-semibold">Dashboard</h1>
            <p className="text-sm opacity-80">Search jobs and see personalized recommendations.</p>
          </div>
          <button
            className="rounded border px-3 py-2"
            onClick={() => {
              localStorage.removeItem("jobsmart_token")
              localStorage.removeItem("jobsmart_user")
              window.location.href = "/"
            }}
          >
            Sign out
          </button>
        </header>

        <SearchFilters onChange={setFilters} />

        <SkillsUpdateForm />

        <div className="grid gap-8 md:grid-cols-2">
          <section className="grid gap-3">
            {recsLoading ? (
              <p className="text-sm opacity-70">Loading recommendations...</p>
            ) : recsError ? (
              <p className="text-sm text-red-600">Failed to load recommendations</p>
            ) : (
              <RecommendedList items={recs || []} />
            )}
          </section>

          <section className="grid gap-3">
            {jobsLoading ? (
              <p className="text-sm opacity-70">Loading jobs...</p>
            ) : jobsError ? (
              <p className="text-sm text-red-600">Failed to load jobs</p>
            ) : (
              <JobList jobs={jobs || []} title="Search Results" />
            )}
          </section>
        </div>
      </div>
    </main>
  )
}
