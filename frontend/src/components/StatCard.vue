<script setup lang="ts">
defineProps<{ label: string; value: string; tone?: 'warn' }>()
</script>

<template>
  <div class="card stat" :class="{ 'stat-warn': tone === 'warn' }">
    <div class="stat-label">{{ label }}</div>
    <div class="stat-value">{{ value }}</div>
  </div>
</template>
