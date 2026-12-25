export type Role = 'ADMIN' | 'STAFF'

export interface User {
  id: number
  email: string
  fullName: string
  role: Role
}

export interface AuthResponse {
  token: string
  expiresInSeconds: number
  user: User
}

export interface Category {
  id: number
  name: string
}

export interface Product {
  id: number
  sku: string
  name: string
  description: string | null
  categoryId: number | null
  categoryName: string | null
  unitPrice: number
  quantity: number
  reorderLevel: number
  lowStock: boolean
  updatedAt: string
}

export interface ProductInput {
  sku: string
  name: string
  description: string | null
  categoryId: number | null
  unitPrice: number
  initialQuantity: number
  reorderLevel: number
}

export type MovementType = 'IN' | 'OUT'

export interface Movement {
  id: number
  productId: number
  productSku: string
  productName: string
  type: MovementType
  quantity: number
  resultingQuantity: number
  note: string | null
  performedBy: string
  createdAt: string
}

export interface Page<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface Dashboard {
  totalProducts: number
  totalUnits: number
  inventoryValue: number
  lowStockCount: number
  recentMovements: Movement[]
}
