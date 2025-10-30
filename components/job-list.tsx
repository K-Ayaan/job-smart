"use client"

import { useState } from "react"
import { apiFetch } from "@/lib/api"

type Job = {
  id: number
  title: string
  company: string
  location: string
  experienceRequired: number
  skillsCsv: string
  description: string
}

function AIInsights({ jobId }: { jobId: number }) {
  const [insights, setInsights] = useState<string | null>(null)
  const [isLoading, setIsLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const fetchInsights = async () => {
    setIsLoading(true)
    setError(null)
    try {
      const data = await apiFetch<{ jobId: number; insights: string }>(`/api/jobs/insights/${jobId}`)
      setInsights(data.insights)
    } catch (err) {
      setError("Failed to load insights")
    } finally {
      setIsLoading(false)
    }
  }

  return (
    <div className="mt-2">
      <button
        onClick={fetchInsights}
        disabled={isLoading}
        className="text-xs px-2 py-1 bg-purple-600 text-white rounded hover:bg-purple-700 disabled:opacity-50"
      >
        {isLoading ? "Loading..." : "AI Insights"}
      </button>
      {insights && (
        <div className="mt-2 p-2 bg-purple-50 border rounded text-sm">
          <p>{insights}</p>
        </div>
      )}
      {error && <p className="mt-1 text-xs text-red-600">{error}</p>}
    </div>
  )
}

export function JobList({ jobs, title = "Results" }: { jobs: Job[]; title?: string }) {
  return (
    <section aria-label={title} className="grid gap-3">
      <h3 className="text-lg font-medium">{title}</h3>
      <ul className="grid gap-3">
        {jobs.map((j) => (
          <li key={j.id} className="rounded border bg-background p-4">
            <div className="flex items-center justify-between">
              <h4 className="text-base font-semibold">{j.title}</h4>
              <span className="text-xs opacity-75">{j.location}</span>
            </div>
            <p className="text-sm opacity-90">{j.company}</p>
            <p className="mt-2 text-sm">Experience: {j.experienceRequired}+ yrs</p>
            <p className="mt-1 text-sm">Skills: {j.skillsCsv}</p>
            {j.description && <p className="mt-2 text-sm opacity-80">{j.description}</p>}
            <AIInsights jobId={j.id} />
          </li>
        ))}
        {jobs.length === 0 && <li className="text-sm opacity-70">No jobs found.</li>}
      </ul>
    </section>
  )
}

export function RecommendedList({ items }: { items: { job: Job; score: number }[] }) {
  return (
    <section aria-label="Recommended for you" className="grid gap-3">
      <h3 className="text-lg font-medium">Recommended for you</h3>
      <ul className="grid gap-3">
        {items.map(({ job, score }) => (
          <li key={job.id} className="rounded border bg-background p-4">
            <div className="flex items-center justify-between">
              <h4 className="text-base font-semibold">{job.title}</h4>
              <span className="text-xs opacity-75">Match Score: {score}</span>
            </div>
            <p className="text-sm opacity-90">
              {job.company} • {job.location}
            </p>
            <p className="mt-1 text-sm">Skills: {job.skillsCsv}</p>
            <AIInsights jobId={job.id} />
          </li>
        ))}
        {items.length === 0 && <li className="text-sm opacity-70">No recommendations yet.</li>}
      </ul>
    </section>
  )
}
