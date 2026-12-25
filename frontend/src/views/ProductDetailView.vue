<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ApiError, api } from '../api/client'
import type { Category, Movement, MovementType, Page, Product, ProductInput } from '../api/types'
import Modal from '../components/Modal.vue'
import ProductForm from '../components/ProductForm.vue'
import { formatDateTime, formatMoney } from '../format'
import { useAuthStore } from '../stores/auth'

const props = defineProps<{ id: string }>()
const auth = useAuthStore()
const router = useRouter()

const product = ref<Product | null>(null)
const history = ref<Page<Movement> | null>(null)
const categories = ref<Category[]>([])
const notFound = ref(false)

const movementType = ref<MovementType>('IN')
const quantity = ref(1)
const note = ref('')
const movementError = ref('')
const saving = ref(false)

const editing = ref(false)
const form = ref<InstanceType<typeof ProductForm> | null>(null)

async function load() {
  try {
    const id = Number(props.id)
    ;[product.value, history.value] = await Promise.all([api.product(id), api.movements(id)])
  } catch (e) {
    if (e instanceof ApiError && e.status === 404) notFound.value = true
    else throw e
  }
}

async function recordMovement() {
  if (!product.value) return
  movementError.value = ''
  saving.value = true
  try {
    await api.recordMovement(product.value.id, movementType.value, quantity.value, note.value)
    quantity.value = 1
    note.value = ''
    await load()
  } catch (e) {
    movementError.value = e instanceof ApiError ? e.message : 'Could not record the movement.'
  } finally {
    saving.value = false
  }
}

async function save(input: ProductInput) {
  if (!product.value) return
  try {
    product.value = await api.updateProduct(product.value.id, input)
    editing.value = false
  } catch (e) {
    form.value?.showError(e)
  }
}

async function remove() {
  if (!product.value || !confirm(`Delete ${product.value.name}? Its stock history is deleted too.`)) return
  await api.deleteProduct(product.value.id)
  router.push('/products')
}

onMounted(async () => {
  await load()
  if (auth.isAdmin) categories.value = await api.categories()
})
</script>

<template>
  <p v-if="notFound" class="muted">This product does not exist. <RouterLink to="/products">Back to products</RouterLink></p>

  <template v-if="product">
    <RouterLink to="/products" class="back">← Products</RouterLink>
    <div class="page-head">
      <div>
        <h1>{{ product.name }}</h1>
        <p class="muted mono">{{ product.sku }}<span v-if="product.categoryName"> · {{ product.categoryName }}</span></p>
      </div>
      <div v-if="auth.isAdmin" class="actions">
        <button class="btn btn-ghost" @click="editing = true">Edit</button>
        <button class="btn btn-danger" @click="remove">Delete</button>
      </div>
    </div>

    <div class="detail-grid">
      <section class="card">
        <h2>Details</h2>
        <dl class="facts">
          <dt>In stock</dt>
          <dd>
            <strong>{{ product.quantity }}</strong>
            <span v-if="product.lowStock" class="badge badge-amber">At or below reorder level</span>
          </dd>
          <dt>Reorder level</dt><dd>{{ product.reorderLevel }}</dd>
          <dt>Unit price</dt><dd>{{ formatMoney(product.unitPrice) }}</dd>
          <dt>Stock value</dt><dd>{{ formatMoney(product.unitPrice * product.quantity) }}</dd>
          <dt>Description</dt><dd>{{ product.description || '—' }}</dd>
        </dl>
      </section>

      <section class="card">
        <h2>Record a movement</h2>
        <form class="form" @submit.prevent="recordMovement">
          <div class="segmented" role="radiogroup" aria-label="Movement type">
            <button type="button" :class="{ active: movementType === 'IN' }" @click="movementType = 'IN'">Stock in</button>
            <button type="button" :class="{ active: movementType === 'OUT' }" @click="movementType = 'OUT'">Stock out</button>
          </div>
          <label>
            Quantity
            <input v-model.number="quantity" type="number" min="1" step="1" required />
          </label>
          <label>
            Note
            <input v-model="note" maxlength="255" placeholder="e.g. Supplier delivery #4521" />
          </label>
          <p v-if="movementError" class="error" role="alert">{{ movementError }}</p>
          <button class="btn btn-primary" :disabled="saving">Record</button>
        </form>
      </section>
    </div>

    <section class="card">
      <h2>Stock history</h2>
      <p v-if="!history?.content.length" class="muted">No movements recorded yet.</p>
      <table v-else class="table">
        <thead>
          <tr><th>When</th><th>Type</th><th class="num">Qty</th><th class="num">After</th><th>Note</th><th>By</th></tr>
        </thead>
        <tbody>
          <tr v-for="m in history.content" :key="m.id">
            <td>{{ formatDateTime(m.createdAt) }}</td>
            <td><span class="badge" :class="m.type === 'IN' ? 'badge-green' : 'badge-amber'">{{ m.type }}</span></td>
            <td class="num">{{ m.quantity }}</td>
            <td class="num">{{ m.resultingQuantity }}</td>
            <td>{{ m.note ?? '' }}</td>
            <td class="muted">{{ m.performedBy }}</td>
          </tr>
        </tbody>
      </table>
    </section>

    <Modal v-if="editing" title="Edit product" @close="editing = false">
      <ProductForm ref="form" :product="product" :categories="categories" @save="save" @cancel="editing = false" />
    </Modal>
  </template>
</template>
