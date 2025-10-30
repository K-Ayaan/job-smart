# TODO: Add AI Insights and Skills Update Feature

## Backend Changes
- [x] Add Google Generative AI dependency to pom.xml (version 0.8.0)
- [x] Add Gemini API key to application.properties
- [x] Create GeminiService class for AI integration
- [x] Add endpoint in AuthController for updating user skills (/api/auth/update-skills)
- [x] Add endpoint in JobController for AI insights (/api/jobs/insights/{jobId})

## Frontend Changes
- [x] Add skills update form to dashboard page
- [x] Add AI insights button to job cards in job-list.tsx
- [x] Create component for displaying AI insights

## Testing
- [x] Test skills update functionality
- [x] Test AI insights generation
- [x] Verify frontend integration
- [x] Fix job search endpoint to handle null experience parameter
