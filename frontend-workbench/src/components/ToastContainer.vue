<script setup lang="ts">
import { dismissToast, toasts } from '../stores/toast'
</script>

<template>
  <div class="toast-stack">
    <div
      v-for="item in toasts"
      :key="item.id"
      class="toast-card"
      :class="`toast-${item.type}`"
      @click="dismissToast(item.id)"
    >
      <div class="toast-title">{{ item.title }}</div>
      <div v-if="item.detail" class="toast-detail">{{ item.detail }}</div>
    </div>
  </div>
</template>

<style scoped>
.toast-stack {
  position: fixed;
  top: 16px;
  right: 16px;
  z-index: 200;
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-width: 390px;
}

.toast-card {
  padding: 11px 14px;
  border-radius: 10px;
  border: 1px solid var(--border);
  background: #fff;
  box-shadow: 0 10px 25px rgba(15, 23, 42, 0.14);
  cursor: pointer;
}

.toast-success {
  border-left: 4px solid var(--success);
}

.toast-error {
  border-left: 4px solid var(--danger);
}

.toast-info {
  border-left: 4px solid var(--primary);
}

.toast-title {
  font-size: 13px;
  font-weight: 600;
  color: var(--text);
}

.toast-detail {
  margin-top: 3px;
  font-size: 12px;
  color: var(--text-secondary);
  word-break: break-word;
}
</style>
