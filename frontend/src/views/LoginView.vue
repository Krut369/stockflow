<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ApiError } from '../api/client'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()

const mode = ref<'login' | 'register'>('login')
const email = ref('')
const password = ref('')
const fullName = ref('')
const error = ref('')
const busy = ref(false)

async function submit() {
  error.value = ''
  busy.value = true
  try {
    if (mode.value === 'login') await auth.login(email.value, password.value)
    else await auth.register(email.value, password.value, fullName.value)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    router.replace(redirect)
  } catch (e) {
    if (e instanceof ApiError) {
      const fields = Object.entries(e.fieldErrors).map(([field, msg]) => `${field} ${msg}`)
      error.value = fields.length ? fields.join(', ') : e.message
    } else {
      error.value = 'Cannot reach the server. Is the API running?'
    }
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <form class="card auth-card" @submit.prevent="submit">
      <div class="brand brand-lg">
        <img src="/favicon.svg" alt="" width="34" height="34" />
        StockFlow
      </div>
      <p class="muted">Inventory management for small teams</p>

      <label v-if="mode === 'register'">
        Full name
        <input v-model="fullName" required autocomplete="name" />
      </label>
      <label>
        Email
        <input v-model="email" type="email" required autocomplete="email" />
      </label>
      <label>
        Password
        <input v-model="password" type="password" required :minlength="mode === 'register' ? 8 : undefined"
               :autocomplete="mode === 'login' ? 'current-password' : 'new-password'" />
      </label>

      <p v-if="error" class="error" role="alert">{{ error }}</p>

      <button class="btn btn-primary btn-block" :disabled="busy">
        {{ mode === 'login' ? 'Sign in' : 'Create account' }}
      </button>
      <button type="button" class="btn btn-link" @click="mode = mode === 'login' ? 'register' : 'login'">
        {{ mode === 'login' ? 'New here? Create a staff account' : 'Already have an account? Sign in' }}
      </button>
    </form>
  </div>
</template>
