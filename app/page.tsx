import AuthForm from "@/components/auth-form"

export default function Page() {
  return (
    <main className="min-h-dvh bg-background text-foreground">
      <section className="mx-auto flex max-w-5xl flex-col items-center gap-8 px-6 py-16">
        <header className="text-center">
          <h1 className="text-balance text-3xl font-semibold tracking-tight">JobSmart</h1>
          <p className="text-pretty mt-2 max-w-prose text-sm opacity-80">
            Find jobs that match your skills and location with simple, personalized recommendations.
          </p>
        </header>
        <AuthForm />
      </section>
    </main>
  )
}
