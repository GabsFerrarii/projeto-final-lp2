export interface HealthResponse {
  status: string
  application: string
}

export async function getHealth(signal?: AbortSignal): Promise<HealthResponse> {
  const response = await fetch('/api/health', { signal })

  if (!response.ok) {
    throw new Error(`API respondeu com HTTP ${response.status}`)
  }

  return response.json() as Promise<HealthResponse>
}
