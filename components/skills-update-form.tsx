"use client"

import { useState } from "react"
import { apiFetch } from "@/lib/api"

export default function SkillsUpdateForm() {
  const [skills, setSkills] = useState<string>("")
  const [isUpdating, setIsUpdating] = useState(false)
  const [message, setMessage] = useState<string>("")

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setIsUpdating(true)
    setMessage("")

    try {
      const skillsArray = skills.split(",").map(s => s.trim()).filter(s => s.length > 0)
      await apiFetch("/api/auth/update-skills", {
        method: "PUT",
        body: JSON.stringify({ skills: skillsArray }),
      })
      setMessage("Skills updated successfully!")
      setSkills("")
    } catch (error) {
      setMessage("Failed to update skills. Please try again.")
    } finally {
      setIsUpdating(false)
    }
  }

  return (
    <section className="grid gap-3">
      <h2 className="text-lg font-semibold">Update Your Skills</h2>
      <form onSubmit={handleSubmit} className="grid gap-3">
        <div>
          <label htmlFor="skills" className="block text-sm font-medium mb-1">
            Skills (comma-separated)
          </label>
          <input
            id="skills"
            type="text"
            value={skills}
            onChange={(e) => setSkills(e.target.value)}
            placeholder="e.g., Java, React, SQL"
            className="w-full px-3 py-2 border rounded"
            required
          />
        </div>
        <button
          type="submit"
          disabled={isUpdating}
          className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 disabled:opacity-50"
        >
          {isUpdating ? "Updating..." : "Update Skills"}
        </button>
      </form>
      {message && (
        <p className={`text-sm ${message.includes("successfully") ? "text-green-600" : "text-red-600"}`}>
          {message}
        </p>
      )}
    </section>
  )
}
