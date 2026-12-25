<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ApiError, api } from '../api/client'
import type { Category } from '../api/types'

const categories = ref<Category[]>([])
const name = ref('')
const error = ref('')

async function load() {
  categories.value = await api.categories()
}

async function add() {
  error.value = ''
  try {
    await api.createCategory(name.value)
    name.value = ''
    await load()
  } catch (e) {
    error.value = e instanceof ApiError ? e.message : 'Could not add the category.'
  }
}

async function remove(category: Category) {
  error.value = ''
  try {
    await api.deleteCategory(category.id)
    await load()
  } catch (e) {
    error.value = e instanceof ApiError ? e.message : 'Could not delete the category.'
  }
}

onMounted(load)
</script>

<template>
  <h1>Categories</h1>
  <section class="card narrow">
    <form class="inline-form" @submit.prevent="add">
      <input v-model="name" required maxlength="80" placeholder="New category name" aria-label="New category name" />
      <button class="btn btn-primary">Add</button>
    </form>
    <p v-if="error" class="error" role="alert">{{ error }}</p>
    <ul class="list">
      <li v-for="c in categories" :key="c.id">
        {{ c.name }}
        <button class="btn btn-link danger" @click="remove(c)">Delete</button>
      </li>
    </ul>
    <p v-if="!categories.length" class="muted">No categories yet.</p>
  </section>
</template>
