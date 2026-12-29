<script setup lang="ts">
import { reactive, watch } from 'vue'
import type { PromptPayload, PromptTemplate } from '../api/prompts'

const props = defineProps<{
  open: boolean
  mode: 'create' | 'edit'
  initial?: PromptTemplate | null
  submitting: boolean
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: PromptPayload]
}>()

const form = reactive({
  name: '',
  category: 'coding',
  content: '',
  maxTokens: '2048',
})

watch(
  () => [props.open, props.initial, props.mode],
  () => {
    if (!props.open) return
    if (props.mode === 'edit' && props.initial) {
      form.name = props.initial.name
      form.category = props.initial.category
      form.content = props.initial.content
      form.maxTokens = String(props.initial.maxTokens)
    } else {
      form.name = ''
      form.category = 'coding'
      form.content = ''
      form.maxTokens = '2048'
    }
  },
  { immediate: true }
)

function handleSubmit() {
  const parsedTokens = form.maxTokens.trim() === '' ? null : Number(form.maxTokens)
  emit('submit', {
    name: form.name,
    category: form.category,
    content: form.content,
    maxTokens: Number.isNaN(parsedTokens as number) ? null : parsedTokens,
  })
}
</script>

<template>
  <div v-if="open" class="modal-mask" @click.self="emit('close')">
    <div class="modal-panel">
      <div class="modal-header">
        <div>
          <h3>{{ mode === 'create' ? '新建 Prompt 模板' : `编辑模板 #${initial?.id}` }}</h3>
          <p class="modal-sub">
            {{ mode === 'create' ? 'POST /api/prompts' : `PUT /api/prompts/${initial?.id}` }}
            · 前端故意不拦截非法输入，方便你直接实测后端 <code>@Valid</code> 校验！
          </p>
        </div>
        <button class="btn btn-sm" @click="emit('close')">关闭</button>
      </div>

      <form class="modal-body" @submit.prevent="handleSubmit">
        <div class="field">
          <label>模板名称 (name) <span class="rule">后端校验：@NotBlank + @Size(2~30)</span></label>
          <input v-model="form.name" class="input" placeholder="例如：SQL 慢查询优化顾问（试试留空或只打 1 个字）" />
        </div>

        <div class="field-row">
          <div class="field">
            <label>分类 (category) <span class="rule">@NotBlank</span></label>
            <input v-model="form.category" class="input" placeholder="coding / writing / analysis" />
          </div>
          <div class="field">
            <label>最大 Token (maxTokens) <span class="rule">@NotNull + 100~32000</span></label>
            <input v-model="form.maxTokens" class="input" placeholder="例如 4096（试试填 50 触发 @Min）" />
          </div>
        </div>

        <div class="field">
          <label>提示词内容 (content) <span class="rule">@NotBlank</span></label>
          <textarea
            v-model="form.content"
            class="textarea"
            rows="4"
            placeholder="输入 System Prompt 内容，支持中文和 Emoji 🚀"
          />
        </div>

        <div class="modal-footer">
          <button type="button" class="btn" @click="emit('close')">取消</button>
          <button type="submit" class="btn btn-primary" :disabled="submitting">
            {{ submitting ? '提交中...' : mode === 'create' ? '发送 POST 创建' : '发送 PUT 保存' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<style scoped>
.modal-mask {
  position: fixed;
  inset: 0;
  z-index: 100;
  background: rgba(15, 23, 42, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.modal-panel {
  width: 100%;
  max-width: 560px;
  background: #fff;
  border-radius: 14px;
  border: 1px solid var(--border);
  box-shadow: 0 24px 48px rgba(15, 23, 42, 0.2);
  overflow: hidden;
}

.modal-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border);
}

.modal-header h3 {
  margin: 0;
  font-size: 16px;
}

.modal-sub {
  margin: 4px 0 0;
  font-size: 12px;
  color: var(--text-muted);
}

.modal-body {
  padding: 18px 20px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.field-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.field label {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 6px;
  font-size: 13px;
  font-weight: 500;
}

.rule {
  font-size: 11px;
  font-weight: 400;
  color: var(--text-muted);
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  padding-top: 6px;
}
</style>
