<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ApiError } from '../api/client'
import type { Category, Product, ProductInput } from '../api/types'

const props = defineProps<{ product?: Product; categories: Category[] }>()
const emit = defineEmits<{ save: [input: ProductInput]; cancel: [] }>()

const form = reactive<ProductInput>({
  sku: props.product?.sku ?? '',
  name: props.product?.name ?? '',
  description: props.product?.description ?? '',
  categoryId: props.product?.categoryId ?? null,
  unitPrice: props.product?.unitPrice ?? 0,
  initialQuantity: 0,
  reorderLevel: props.product?.reorderLevel ?? 5,
})

const errors = ref<Record<string, string>>({})
const message = ref('')

/** The parent calls this when the server rejects the save, to show the errors next to each field. */
function showError(error: unknown) {
  if (error instanceof ApiError) {
    errors.value = error.fieldErrors
    message.value = Object.keys(error.fieldErrors).length ? '' : error.message
  } else {
    message.value = 'Something went wrong. Try again.'
  }
}

defineExpose({ showError })

function submit() {
  errors.value = {}
  message.value = ''
  emit('save', { ...form, description: form.description?.trim() || null })
}
</script>

<template>
  <form class="form" @submit.prevent="submit">
    <div class="grid-2">
      <label>
        SKU
        <input v-model="form.sku" required maxlength="40" placeholder="EL-1001" />
        <small v-if="errors.sku" class="error">SKU {{ errors.sku }}</small>
      </label>
      <label>
        Category
        <select v-model="form.categoryId">
          <option :value="null">No category</option>
          <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
        </select>
      </label>
    </div>
    <label>
      Name
      <input v-model="form.name" required maxlength="160" />
      <small v-if="errors.name" class="error">Name {{ errors.name }}</small>
    </label>
    <label>
      Description
      <textarea v-model="form.description" rows="2" maxlength="1000" />
    </label>
    <div class="grid-3">
      <label>
        Unit price
        <input v-model.number="form.unitPrice" type="number" min="0" step="0.01" required />
        <small v-if="errors.unitPrice" class="error">Price {{ errors.unitPrice }}</small>
      </label>
      <label v-if="!product">
        Opening stock
        <input v-model.number="form.initialQuantity" type="number" min="0" step="1" />
      </label>
      <label>
        Reorder level
        <input v-model.number="form.reorderLevel" type="number" min="0" step="1" />
      </label>
    </div>
    <p v-if="message" class="error">{{ message }}</p>
    <div class="actions">
      <button type="button" class="btn btn-ghost" @click="emit('cancel')">Cancel</button>
      <button type="submit" class="btn btn-primary">{{ product ? 'Save changes' : 'Create product' }}</button>
    </div>
  </form>
</template>
