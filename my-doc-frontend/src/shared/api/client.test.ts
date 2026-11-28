import { afterEach, describe, expect, it, vi } from 'vitest'
import { ApiError, apiClient } from './client'

function jsonResponse(body: unknown, status = 200): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { 'Content-Type': 'application/json' },
  })
}

describe('apiClient', () => {
  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('returns data when backend code is 0', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(
      jsonResponse({ code: 0, message: 'success', data: { service: 'my-doc-backend', status: 'UP' } }),
    ))

    await expect(apiClient<{ service: string; status: string }>('/')).resolves.toEqual({
      service: 'my-doc-backend',
      status: 'UP',
    })
  })

  it('throws ApiError carrying code and message when code is non-zero', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(
      jsonResponse({ code: 1001, message: 'business failed', data: null }),
    ))

    const error = await apiClient('/').catch((caught) => caught)
    expect(error).toBeInstanceOf(ApiError)
    expect(error).toMatchObject({ code: 1001, message: 'business failed' })
  })

  it('throws ApiError with HTTP status when response is not ok', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response(null, { status: 401 })))

    const error = await apiClient('/').catch((caught) => caught)
    expect(error).toBeInstanceOf(ApiError)
    expect(error).toMatchObject({ code: 401 })
  })
})
