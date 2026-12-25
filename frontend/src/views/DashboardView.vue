<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api } from '../api/client'
import type { Dashboard } from '../api/types'
import StatCard from '../components/StatCard.vue'
import { formatDateTime, formatMoney, formatNumber } from '../format'

const data = ref<Dashboard | null>(null)
const error = ref('')

onMounted(async () => {
  try {
    data.value = await api.dashboard()
  } catch {
    error.value = 'Could not load the dashboard.'
  }
})
</script>

<template>
  <h1>Dashboard</h1>
  <p v-if="error" class="error">{{ error }}</p>
  <template v-if="data">
    <div class="stats">
      <StatCard label="Products" :value="formatNumber(data.totalProducts)" />
      <StatCard label="Units in stock" :value="formatNumber(data.totalUnits)" />
      <StatCard label="Inventory value" :value="formatMoney(data.inventoryValue)" />
      <RouterLink :to="{ name: 'products', query: { lowStock: 'true' } }" class="stat-link">
        <StatCard label="Low stock" :value="formatNumber(data.lowStockCount)"
                  :tone="data.lowStockCount ? 'warn' : undefined" />
      </RouterLink>
    </div>

    <section class="card">
      <h2>Recent stock movements</h2>
      <p v-if="!data.recentMovements.length" class="muted">No movements yet. Record one from a product page.</p>
      <table v-else class="table">
        <thead>
          <tr><th>When</th><th>Product</th><th>Type</th><th class="num">Qty</th><th class="num">After</th><th>By</th></tr>
        </thead>
        <tbody>
          <tr v-for="m in data.recentMovements" :key="m.id">
            <td>{{ formatDateTime(m.createdAt) }}</td>
            <td><RouterLink :to="`/products/${m.productId}`">{{ m.productSku }} · {{ m.productName }}</RouterLink></td>
            <td><span class="badge" :class="m.type === 'IN' ? 'badge-green' : 'badge-amber'">{{ m.type }}</span></td>
            <td class="num">{{ m.quantity }}</td>
            <td class="num">{{ m.resultingQuantity }}</td>
            <td class="muted">{{ m.performedBy }}</td>
          </tr>
        </tbody>
      </table>
    </section>
  </template>
</template>
