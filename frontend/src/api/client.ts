import type {
  AuthResponse, Category, Dashboard, Movement, MovementType, Page, Product, ProductInput, User,
} from './types'

const TOKEN_KEY = 'stockflow.token'
const BASE = import.meta.env.VITE_API_URL ?? ''

export class ApiError extends Error {
  constructor(
    public readonly status: number,
    message: string,
    public readonly fieldErrors: Record<string, string> = {},
  ) {
    super(message)
  }
}

export const tokenStore = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (token: string) => localStorage.setItem(TOKEN_KEY, token),
  clear: () => localStorage.removeItem(TOKEN_KEY),
}

let onUnauthorized: () => void = () => {}

/** Lets the app react (sign out, go to login) when the server rejects the token. */
export function setUnauthorizedHandler(handler: () => void) {
  onUnauthorized = handler
}

async function request<T>(method: string, path: string, body?: unknown): Promise<T> {
  const headers: Record<string, string> = { Accept: 'application/json' }
  const token = tokenStore.get()
  if (token) headers.Authorization = `Bearer ${token}`
  if (body !== undefined) headers['Content-Type'] = 'application/json'

  const response = await fetch(`${BASE}${path}`, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
  })

  if (response.status === 401 && token) onUnauthorized()
  if (response.status === 204) return undefined as T

  const data = await response.json().catch(() => null)
  if (!response.ok) {
    throw new ApiError(response.status, data?.message ?? `Request failed (${response.status})`,
      data?.fieldErrors ?? {})
  }
  return data as T
}

function query(params: Record<string, string | number | boolean | null | undefined>) {
  const search = new URLSearchParams()
  for (const [key, value] of Object.entries(params)) {
    if (value !== null && value !== undefined && value !== '') search.set(key, String(value))
  }
  const text = search.toString()
  return text ? `?${text}` : ''
}

export const api = {
  login: (email: string, password: string) =>
    request<AuthResponse>('POST', '/api/auth/login', { email, password }),
  register: (email: string, password: string, fullName: string) =>
    request<AuthResponse>('POST', '/api/auth/register', { email, password, fullName }),
  me: () => request<User>('GET', '/api/auth/me'),

  dashboard: () => request<Dashboard>('GET', '/api/dashboard'),

  categories: () => request<Category[]>('GET', '/api/categories'),
  createCategory: (name: string) => request<Category>('POST', '/api/categories', { name }),
  deleteCategory: (id: number) => request<void>('DELETE', `/api/categories/${id}`),

  products: (params: { search?: string; categoryId?: number | null; lowStock?: boolean; page?: number }) =>
    request<Page<Product>>('GET', `/api/products${query({ ...params, size: 20 })}`),
  product: (id: number) => request<Product>('GET', `/api/products/${id}`),
  createProduct: (input: ProductInput) => request<Product>('POST', '/api/products', input),
  updateProduct: (id: number, input: ProductInput) => request<Product>('PUT', `/api/products/${id}`, input),
  deleteProduct: (id: number) => request<void>('DELETE', `/api/products/${id}`),

  movements: (productId: number, page = 0) =>
    request<Page<Movement>>('GET', `/api/products/${productId}/movements${query({ page })}`),
  recordMovement: (productId: number, type: MovementType, quantity: number, note: string) =>
    request<Movement>('POST', `/api/products/${productId}/movements`, { type, quantity, note }),
}
