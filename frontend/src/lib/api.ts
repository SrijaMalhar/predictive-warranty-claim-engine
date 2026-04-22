export type PartCategory = 'ENGINE' | 'HYDRAULIC' | 'TRANSMISSION'

export type ValidationStatus = 'ELIGIBLE' | 'HIGH_RISK' | 'REJECTED'

export type ClaimRequest = {
  serialNumber: string
  partCategory: PartCategory
  purchaseDate: string // yyyy-mm-dd
  claimDate: string // yyyy-mm-dd
}

export type ValidationResult = {
  eligible: boolean
  highRisk: boolean
  status: ValidationStatus
  riskScore: number
}

export type SubmissionResponse = {
  claimId: string
  serialNumber: string
  partCategory: PartCategory
  purchaseDate: string
  claimDate: string
  riskScore: number
  eligible: boolean
  highRisk: boolean
  status: ValidationStatus
}

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080'

async function http<T>(path: string, init: RequestInit): Promise<T> {
  const res = await fetch(`${API_BASE}${path}`, {
    headers: { 'content-type': 'application/json', ...(init.headers ?? {}) },
    ...init,
  })
  if (!res.ok) {
    const text = await res.text()
    throw new Error(text || `HTTP ${res.status}`)
  }
  return (await res.json()) as T
}

export function validateClaim(req: ClaimRequest): Promise<ValidationResult> {
  return http<ValidationResult>('/api/claims/validate', {
    method: 'POST',
    body: JSON.stringify(req),
  })
}

export function submitClaim(req: ClaimRequest): Promise<SubmissionResponse> {
  return http<SubmissionResponse>('/api/claims', {
    method: 'POST',
    body: JSON.stringify(req),
  })
}

