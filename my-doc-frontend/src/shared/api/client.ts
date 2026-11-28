interface Result<T> {
  code: number
  message: string
  data: T
}

const BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api'

export class ApiError extends Error {
  readonly code: number

  constructor(code: number, message: string) {
    super(message)
    this.name = 'ApiError'
    this.code = code
  }
}

export async function apiClient<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${BASE_URL}${path}`, init)
  if (!response.ok) {
    throw new ApiError(response.status, `HTTP ${response.status}`)
  }

  const result = await response.json() as Result<T>
  if (result.code !== 0) {
    throw new ApiError(result.code, result.message)
  }
  return result.data
}
