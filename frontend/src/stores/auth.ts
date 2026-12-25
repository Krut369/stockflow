import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { api, tokenStore } from '../api/client'
import type { AuthResponse, User } from '../api/types'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<User | null>(null)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')

  function accept(response: AuthResponse) {
    tokenStore.set(response.token)
    user.value = response.user
  }

  async function login(email: string, password: string) {
    accept(await api.login(email, password))
  }

  async function register(email: string, password: string, fullName: string) {
    accept(await api.register(email, password, fullName))
  }

  /** Restores the session after a page reload, if the stored token is still valid. */
  async function restore() {
    if (!tokenStore.get()) return
    try {
      user.value = await api.me()
    } catch {
      logout()
    }
  }

  function logout() {
    tokenStore.clear()
    user.value = null
  }

  return { user, isAdmin, login, register, restore, logout }
})
