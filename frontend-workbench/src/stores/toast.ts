import { ref } from 'vue'

export type ToastType = 'success' | 'error' | 'info'

export interface ToastItem {
  id: number
  type: ToastType
  title: string
  detail?: string
}

let seq = 0
export const toasts = ref<ToastItem[]>([])

export function pushToast(type: ToastType, title: string, detail?: string, durationMs = 4000) {
  const id = ++seq
  toasts.value.unshift({ id, type, title, detail })
  window.setTimeout(() => {
    toasts.value = toasts.value.filter((t) => t.id !== id)
  }, durationMs)
}

export function dismissToast(id: number) {
  toasts.value = toasts.value.filter((t) => t.id !== id)
}
