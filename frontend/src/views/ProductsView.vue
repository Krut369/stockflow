<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '../api/client'
import type { Category, Page, Product, ProductInput } from '../api/types'
import Modal from '../components/Modal.vue'
import ProductForm from '../components/ProductForm.vue'
import { formatMoney } from '../format'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()

const search = ref(typeof route.query.search === 'string' ? route.query.search : '')
const categoryId = ref<number | null>(route.query.categoryId ? Number(route.query.categoryId) : null)
const lowStock = ref(route.query.lowStock === 'true')
const page = ref(0)

const result = ref<Page<Product> | null>(null)
const categories = ref<Category[]>([])
const loading = ref(false)
const creating = ref(false)
const form = ref<InstanceType<typeof ProductForm> | null>(null)

let debounce: ReturnType<typeof setTimeout> | undefined

async function load() {
  loading.value = true
  try {
    result.value = await api.products({
      search: search.value, categoryId: categoryId.value, lowStock: lowStock.value, page: page.value,
    })
  } finally {
    loading.value = false
  }
}

watch([categoryId, lowStock], () => {
  page.value = 0
  syncQuery()
  load()
})

watch(search, () => {
  clearTimeout(debounce)
  debounce = setTimeout(() => {
    page.value = 0
    syncQuery()
    load()
  }, 250)
})

function syncQuery() {
  router.replace({
    query: {
      search: search.value || undefined,
      categoryId: categoryId.value ?? undefined,
      lowStock: lowStock.value ? 'true' : undefined,
    },
  })
}

function goTo(next: number) {
  page.value = next
  load()
}

async function create(input: ProductInput) {
  try {
    const product = await api.createProduct(input)
    creating.value = false
    router.push(`/products/${product.id}`)
  } catch (e) {
    form.value?.showError(e)
  }
}

onMounted(async () => {
  categories.value = await api.categories()
  await load()
})
</script>

<template>
  <div class="page-head">
    <h1>Products</h1>
    <button v-if="auth.isAdmin" class="btn btn-primary" @click="creating = true">New product</button>
  </div>

  <div class="card filters">
    <input v-model="search" type="search" placeholder="Search by name or SKU" aria-label="Search products" />
    <select v-model="categoryId" aria-label="Filter by category">
      <option :value="null">All categories</option>
      <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
    </select>
    <label class="check">
      <input v-model="lowStock" type="checkbox" />
      Low stock only
    </label>
  </div>

  <section class="card">
    <table class="table">
      <thead>
        <tr><th>SKU</th><th>Name</th><th>Category</th><th class="num">Price</th><th class="num">In stock</th><th>Status</th></tr>
      </thead>
      <tbody>
        <tr v-for="p in result?.content" :key="p.id" class="clickable" @click="router.push(`/products/${p.id}`)">
          <td class="mono">{{ p.sku }}</td>
          <td><RouterLink :to="`/products/${p.id}`" @click.stop>{{ p.name }}</RouterLink></td>
          <td class="muted">{{ p.categoryName ?? '—' }}</td>
          <td class="num">{{ formatMoney(p.unitPrice) }}</td>
          <td class="num">{{ p.quantity }}</td>
          <td>
            <span v-if="p.lowStock" class="badge badge-amber">Reorder</span>
            <span v-else class="badge badge-green">OK</span>
          </td>
        </tr>
      </tbody>
    </table>
    <p v-if="result && !result.content.length && !loading" class="muted empty">No products match these filters.</p>

    <div v-if="result && result.totalPages > 1" class="pager">
      <button class="btn btn-ghost" :disabled="page === 0" @click="goTo(page - 1)">Previous</button>
      <span class="muted">Page {{ page + 1 }} of {{ result.totalPages }}</span>
      <button class="btn btn-ghost" :disabled="page + 1 >= result.totalPages" @click="goTo(page + 1)">Next</button>
    </div>
  </section>

  <Modal v-if="creating" title="New product" @close="creating = false">
    <ProductForm ref="form" :categories="categories" @save="create" @cancel="creating = false" />
  </Modal>
</template>
