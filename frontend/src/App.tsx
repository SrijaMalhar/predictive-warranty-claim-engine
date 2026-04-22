import { useEffect, useMemo, useState } from 'react'
import {
  type ClaimRequest,
  type PartCategory,
  type SubmissionResponse,
  type ValidationResult,
  submitClaim,
  validateClaim,
} from './lib/api'

type BadgeTone = 'green' | 'yellow' | 'red'

function toneFrom(result?: ValidationResult): BadgeTone {
  if (!result) return 'yellow'
  if (result.status === 'REJECTED') return 'red'
  if (result.status === 'HIGH_RISK') return 'yellow'
  return 'green'
}

function labelFrom(result?: ValidationResult): string {
  if (!result) return 'Preliminary eligibility'
  if (result.status === 'REJECTED') return `REJECTED • score ${result.riskScore.toFixed(2)}`
  if (result.status === 'HIGH_RISK') return `HIGH_RISK • score ${result.riskScore.toFixed(2)}`
  return `ELIGIBLE • score ${result.riskScore.toFixed(2)}`
}

function badgeClass(tone: BadgeTone): string {
  const base =
    'inline-flex items-center gap-2 rounded-full border px-3 py-1 text-sm font-medium tracking-wide'
  if (tone === 'green') return `${base} border-emerald-500/40 bg-emerald-500/10 text-emerald-200`
  if (tone === 'red') return `${base} border-rose-500/40 bg-rose-500/10 text-rose-200`
  return `${base} border-amber-500/40 bg-amber-500/10 text-amber-100`
}

const todayIso = () => new Date().toISOString().slice(0, 10)

export default function App() {
  const [form, setForm] = useState<ClaimRequest>({
    serialNumber: 'SN-10001',
    partCategory: 'ENGINE',
    purchaseDate: '2025-01-01',
    claimDate: todayIso(),
  })

  const [preview, setPreview] = useState<ValidationResult | undefined>(undefined)
  const [submitting, setSubmitting] = useState(false)
  const [loadingPreview, setLoadingPreview] = useState(false)
  const [lastSaved, setLastSaved] = useState<SubmissionResponse | undefined>(undefined)
  const [error, setError] = useState<string | undefined>(undefined)

  const canPreview = useMemo(() => {
    return (
      form.serialNumber.trim().length > 0 &&
      !!form.partCategory &&
      !!form.purchaseDate &&
      !!form.claimDate
    )
  }, [form])

  useEffect(() => {
    if (!canPreview) {
      setPreview(undefined)
      return
    }

    const t = setTimeout(async () => {
      try {
        setLoadingPreview(true)
        setError(undefined)
        const r = await validateClaim(form)
        setPreview(r)
      } catch (e) {
        setPreview(undefined)
        setError(e instanceof Error ? e.message : String(e))
      } finally {
        setLoadingPreview(false)
      }
    }, 250)

    return () => clearTimeout(t)
  }, [canPreview, form])

  async function onSubmit() {
    try {
      setSubmitting(true)
      setError(undefined)
      const saved = await submitClaim(form)
      setLastSaved(saved)
    } catch (e) {
      setLastSaved(undefined)
      setError(e instanceof Error ? e.message : String(e))
    } finally {
      setSubmitting(false)
    }
  }

  const tone = toneFrom(preview)

  return (
    <div className="min-h-screen bg-zinc-950 text-zinc-100">
      <div className="mx-auto max-w-5xl px-6 py-10">
        <header className="mb-8 flex flex-col gap-3">
          <div className="flex items-center justify-between gap-4">
            <h1 className="text-2xl font-semibold tracking-tight">
              Claim Submission Dashboard
            </h1>
            <span className={badgeClass(tone)}>
              <span
                className={`h-2 w-2 rounded-full ${
                  tone === 'green'
                    ? 'bg-emerald-300'
                    : tone === 'red'
                      ? 'bg-rose-300'
                      : 'bg-amber-200'
                }`}
              />
              {loadingPreview ? 'Checking…' : labelFrom(preview)}
            </span>
          </div>
          <p className="text-sm text-zinc-400">
            Real-time warranty validation (24-month age limit + high-frequency claim detection).
          </p>
        </header>

        <main className="grid gap-6 md:grid-cols-3">
          <section className="md:col-span-2 rounded-xl border border-zinc-800 bg-zinc-950/40 p-6 shadow-sm">
            <div className="grid gap-5">
              <div className="grid gap-2">
                <label className="text-sm text-zinc-300">Serial number</label>
                <input
                  className="w-full rounded-lg border border-zinc-800 bg-zinc-900 px-3 py-2 text-sm outline-none ring-0 focus:border-zinc-600"
                  value={form.serialNumber}
                  onChange={(e) => setForm((f) => ({ ...f, serialNumber: e.target.value }))}
                  placeholder="SN-12345"
                />
              </div>

              <div className="grid gap-2">
                <label className="text-sm text-zinc-300">Part category</label>
                <select
                  className="w-full rounded-lg border border-zinc-800 bg-zinc-900 px-3 py-2 text-sm outline-none focus:border-zinc-600"
                  value={form.partCategory}
                  onChange={(e) =>
                    setForm((f) => ({ ...f, partCategory: e.target.value as PartCategory }))
                  }
                >
                  <option value="ENGINE">Engine</option>
                  <option value="HYDRAULIC">Hydraulic</option>
                  <option value="TRANSMISSION">Transmission</option>
                </select>
              </div>

              <div className="grid gap-4 md:grid-cols-2">
                <div className="grid gap-2">
                  <label className="text-sm text-zinc-300">Purchase date</label>
                  <input
                    type="date"
                    className="w-full rounded-lg border border-zinc-800 bg-zinc-900 px-3 py-2 text-sm outline-none focus:border-zinc-600"
                    value={form.purchaseDate}
                    onChange={(e) => setForm((f) => ({ ...f, purchaseDate: e.target.value }))}
                  />
                </div>
                <div className="grid gap-2">
                  <label className="text-sm text-zinc-300">Claim date</label>
                  <input
                    type="date"
                    className="w-full rounded-lg border border-zinc-800 bg-zinc-900 px-3 py-2 text-sm outline-none focus:border-zinc-600"
                    value={form.claimDate}
                    onChange={(e) => setForm((f) => ({ ...f, claimDate: e.target.value }))}
                  />
                </div>
              </div>

              <div className="flex items-center justify-between gap-4 border-t border-zinc-800 pt-5">
                <div className="text-xs text-zinc-500">
                  Endpoint: <span className="text-zinc-300">POST /api/claims/validate</span>
                </div>
                <button
                  className="rounded-lg bg-zinc-100 px-4 py-2 text-sm font-semibold text-zinc-950 disabled:opacity-50"
                  onClick={onSubmit}
                  disabled={submitting || preview?.status === 'REJECTED'}
                >
                  {submitting ? 'Submitting…' : 'Submit claim'}
                </button>
              </div>

              {error ? (
                <div className="rounded-lg border border-rose-500/30 bg-rose-500/10 p-3 text-sm text-rose-200">
                  {error}
                </div>
              ) : null}
            </div>
          </section>

          <aside className="rounded-xl border border-zinc-800 bg-zinc-950/40 p-6">
            <h2 className="mb-3 text-sm font-semibold text-zinc-200">Last submission</h2>
            {lastSaved ? (
              <div className="space-y-2 text-sm text-zinc-300">
                <div className="text-xs text-zinc-500">Claim ID</div>
                <div className="font-mono text-xs break-all text-zinc-200">{lastSaved.claimId}</div>
                <div className="mt-4 grid gap-2">
                  <div className="flex items-center justify-between">
                    <span className="text-zinc-400">Status</span>
                    <span className="text-zinc-200">{lastSaved.status}</span>
                  </div>
                  <div className="flex items-center justify-between">
                    <span className="text-zinc-400">Risk score</span>
                    <span className="text-zinc-200">{lastSaved.riskScore.toFixed(2)}</span>
                  </div>
                </div>
              </div>
            ) : (
              <div className="text-sm text-zinc-500">No claim submitted yet.</div>
            )}
          </aside>
        </main>

        <footer className="mt-10 text-xs text-zinc-500">
          Tip: start the backend first, then run the frontend dev server.
        </footer>
      </div>
    </div>
  )
}
