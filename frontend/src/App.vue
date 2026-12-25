<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from './stores/auth'

const auth = useAuthStore()
const router = useRouter()

function signOut() {
  auth.logout()
  router.push({ name: 'login' })
}
</script>

<template>
  <div v-if="auth.user" class="shell">
    <header class="topbar">
      <RouterLink to="/" class="brand">
        <img src="/favicon.svg" alt="" width="26" height="26" />
        StockFlow
      </RouterLink>
      <nav class="nav">
        <RouterLink to="/">Dashboard</RouterLink>
        <RouterLink to="/products">Products</RouterLink>
        <RouterLink v-if="auth.isAdmin" to="/categories">Categories</RouterLink>
      </nav>
      <div class="account">
        <span class="muted">{{ auth.user.fullName }}</span>
        <span class="badge" :class="auth.isAdmin ? 'badge-blue' : 'badge-grey'">{{ auth.user.role }}</span>
        <button class="btn btn-ghost" @click="signOut">Sign out</button>
      </div>
    </header>
    <main class="content">
      <RouterView />
    </main>
  </div>
  <RouterView v-else />
</template>
