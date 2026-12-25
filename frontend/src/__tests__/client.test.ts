import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { ApiError, api, setUnauthorizedHandler, tokenStore } from '../api/client'

function respond(status: number, body?: unknown) {
  return vi.fn().mockResolvedValue({
    status,
    ok: status >= 200 && status < 300,
    json: () => (body === undefined ? Promise.reject(new Error('no body')) : Promise.resolve(body)),
  })
}

describe('api client', () => {
  beforeEach(() => localStorage.clear())
  afterEach(() => vi.unstubAllGlobals())

  it('sends the stored token and builds query strings without empty values', async () => {
    tokenStore.set('abc')
    const fetchMock = respond(200, { content: [], page: 0, size: 20, totalElements: 0, totalPages: 0 })
    vi.stubGlobal('fetch', fetchMock)

    await api.products({ search: 'mouse', categoryId: null, lowStock: true })

    const [url, init] = fetchMock.mock.calls[0]
    expect(url).toBe('/api/products?search=mouse&lowStock=true&size=20')
    expect(init.headers.Authorization).toBe('Bearer abc')
  })

  it('turns error responses into ApiError with field errors', async () => {
    vi.stubGlobal('fetch', respond(400, { message: 'Validation failed', fieldErrors: { sku: 'must not be blank' } }))

    const error = await api.createProduct({
      sku: '', name: 'x', description: null, categoryId: null, unitPrice: 1, initialQuantity: 0, reorderLevel: 0,
    }).catch((e) => e)

    expect(error).toBeInstanceOf(ApiError)
    expect(error.status).toBe(400)
    expect(error.fieldErrors.sku).toBe('must not be blank')
  })

  it('calls the unauthorized handler when a signed-in request gets 401', async () => {
    tokenStore.set('expired')
    const handler = vi.fn()
    setUnauthorizedHandler(handler)
    vi.stubGlobal('fetch', respond(401, { message: 'Sign in to continue' }))

    await expect(api.dashboard()).rejects.toBeInstanceOf(ApiError)
    expect(handler).toHaveBeenCalledOnce()
  })

  it('returns undefined for 204 responses', async () => {
    vi.stubGlobal('fetch', respond(204))
    await expect(api.deleteProduct(1)).resolves.toBeUndefined()
  })
})
