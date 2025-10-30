"use client"

import { useState } from "react"

export type Filters = { location?: string; skills?: string; experience?: number }
export default function SearchFilters({ onChange }: { onChange: (f: Filters) => void }) {
  const [location, setLocation] = useState("")
  const [skills, setSkills] = useState("")
  const [experience, setExperience] = useState<number>(0)

  return (
    <div className="grid gap-3 rounded border bg-background p-4">
      <div className="grid gap-1 md:grid-cols-3 md:items-end md:gap-3">
        <label className="grid gap-1">
          <span className="text-sm">Location</span>
          <input
            className="rounded border bg-background px-3 py-2"
            value={location}
            onChange={(e) => setLocation(e.target.value)}
            placeholder="e.g., Remote"
          />
        </label>
        <label className="grid gap-1">
          <span className="text-sm">Skills (comma-separated)</span>
          <input
            className="rounded border bg-background px-3 py-2"
            value={skills}
            onChange={(e) => setSkills(e.target.value)}
            placeholder="java,react,sql"
          />
        </label>
        <label className="grid gap-1">
          <span className="text-sm">Min Experience (years)</span>
          <input
            type="number"
            min={0}
            className="rounded border bg-background px-3 py-2"
            value={experience}
            onChange={(e) => setExperience(Number(e.target.value || 0))}
          />
        </label>
      </div>
      <div className="flex justify-end">
        <button
          className="inline-flex items-center justify-center rounded bg-foreground px-4 py-2 text-background"
          onClick={() => onChange({ location, skills, experience })}
        >
          Apply Filters
        </button>
      </div>
    </div>
  )
}
