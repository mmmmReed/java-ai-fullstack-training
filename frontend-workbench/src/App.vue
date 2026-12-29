<script setup lang="ts">
import { onMounted, ref } from 'vue'
import {
  createPrompt,
  deletePrompt,
  getPromptById,
  listPrompts,
  updatePrompt,
  type PromptPayload,
  type PromptTemplate,
} from './api/prompts'
import HttpInspector from './components/HttpInspector.vue'
import PromptModal from './components/PromptModal.vue'
import ToastContainer from './components/ToastContainer.vue'
import { pushToast } from './stores/toast'

const prompts = ref<PromptTemplate[]>([])
const loading = ref(false)
const backendOnline = ref<boolean | null>(null)

const activeCategory = ref('')
const customCategory = ref('')
const lookupId = ref('1')
const detailPreview = ref<PromptTemplate | null>(null)

const modalOpen = ref(false)
const modalMode = ref<'create' | 'edit'>('create')
const editingItem = ref<PromptTemplate | null>(null)
const submitting = ref(false)

const presetCategories = [
  { label: '全部', value: '' },
  { label: 'coding', value: 'coding' },
  { label: 'writing', value: 'writing' },
]

async function fetchPrompts(category = activeCategory.value) {
  loading.value = true
  try {
    prompts.value = await listPrompts(category)
    backendOnline.value = true
  } catch {
    backendOnline.value = false
  } finally {
    loading.value = false
  }
}

function selectCategory(cat: string) {
  activeCategory.value = cat
  customCategory.value = cat
  fetchPrompts(cat)
}

function searchCustomCategory() {
  activeCategory.value = customCategory.value.trim()
  fetchPrompts(activeCategory.value)
}

function openCreateModal() {
  modalMode.value = 'create'
  editingItem.value = null
  modalOpen.value = true
}

function openEditModal(item: PromptTemplate) {
  modalMode.value = 'edit'
  editingItem.value = item
  modalOpen.value = true
}

async function handleModalSubmit(payload: PromptPayload) {
  submitting.value = true
  try {
    if (modalMode.value === 'create') {
      const created = await createPrompt(payload)
      pushToast('success', '创建成功', `已分配新 ID = ${created.id}（${created.name}）`)
    } else if (editingItem.value) {
      const updated = await updatePrompt(editingItem.value.id, payload)
      pushToast('success', '修改成功', `已更新 #${updated.id}（${updated.name}）`)
    }
    modalOpen.value = false
    await fetchPrompts()
  } catch {
    // 业务报错（如 400 @Valid / 404）已由 Axios 拦截器统一弹 Toast 并记录到右侧监视器
  } finally {
    submitting.value = false
  }
}

async function handleDelete(item: PromptTemplate) {
  if (!window.confirm(`确认删除模板 #${item.id}「${item.name}」吗？`)) return
  try {
    await deletePrompt(item.id)
    pushToast('success', '删除成功', `已删除模板 #${item.id}`)
    if (detailPreview.value?.id === item.id) {
      detailPreview.value = null
    }
    await fetchPrompts()
  } catch {
    // 已由拦截器处理
  }
}

async function handleInspectById(id: number) {
  try {
    detailPreview.value = await getPromptById(id)
    pushToast('info', `查询详情成功 (#${id})`, detailPreview.value.name)
  } catch {
    detailPreview.value = null
  }
}

async function triggerNotFoundDemo() {
  detailPreview.value = null
  try {
    await getPromptById(999)
  } catch {
    // 预期触发 BusinessException(404) -> GlobalExceptionHandler
  }
}

async function triggerValidationDemo() {
  try {
    await createPrompt({
      name: ' ',
      category: '',
      content: '   ',
      maxTokens: 50,
    })
  } catch {
    // 预期触发 @Valid -> MethodArgumentNotValidException -> GlobalExceptionHandler
  }
}

function formatTime(iso?: string) {
  if (!iso) return '—'
  return iso.replace('T', ' ').slice(0, 19)
}

onMounted(() => {
  fetchPrompts()
})
</script>

<template>
  <div class="app-shell">
    <ToastContainer />

    <header class="topbar">
      <div class="topbar-inner">
        <div class="brand">
          <span class="brand-logo">⚡</span>
          <div>
            <h1>AI 全栈联调工作台</h1>
            <span class="brand-sub">Vue 3 + TypeScript + Vite → Spring Boot 3 (S5 / S7 通用)</span>
          </div>
        </div>

        <div class="topbar-actions">
          <span
            class="status-pill"
            :class="backendOnline === true ? 'online' : backendOnline === false ? 'offline' : 'checking'"
          >
            <span class="dot" />
            {{
              backendOnline === true
                ? 'Spring Boot 8080 已连接'
                : backendOnline === false
                  ? '8080 未启动'
                  : '检测连接中...'
            }}
          </span>
          <button class="btn btn-sm" @click="fetchPrompts()">刷新数据</button>
          <a class="btn btn-sm" href="http://localhost:8080/swagger-ui.html" target="_blank" rel="noreferrer">
            打开 Swagger UI ↗
          </a>
        </div>
      </div>
    </header>

    <main class="layout">
      <section class="workspace">
        <!-- 联调实验室：一键验证 S5 全局异常与接参 -->
        <div class="card lab-card">
          <div class="lab-title">
            <strong>🧪 后端机制实测实验室</strong>
            <span>一键调用你写的 <code>GlobalExceptionHandler</code> 和 <code>@PathVariable</code></span>
          </div>
          <div class="lab-actions">
            <button class="btn btn-warning btn-sm" @click="triggerValidationDemo">
              触发 400 (@Valid 参数校验)
            </button>
            <button class="btn btn-danger btn-sm" @click="triggerNotFoundDemo">
              触发 404 (GET /api/prompts/999)
            </button>
            <div class="id-lookup">
              <input v-model="lookupId" class="input id-input" placeholder="ID" />
              <button class="btn btn-sm" @click="handleInspectById(Number(lookupId))">
                GET /api/prompts/{{ lookupId || 'id' }}
              </button>
            </div>
          </div>

          <div v-if="detailPreview" class="detail-banner">
            <div>
              <strong>GET /api/prompts/{{ detailPreview.id }} 详情返回：</strong>
              <span>{{ detailPreview.name }}</span>
              <span class="tag">{{ detailPreview.category }}</span>
              <span class="tag tag-neutral">{{ detailPreview.maxTokens }} tokens</span>
            </div>
            <button class="btn btn-sm" @click="detailPreview = null">收起</button>
          </div>
        </div>

        <!-- 工具栏：分类筛选 + 新建 -->
        <div class="card toolbar-card">
          <div class="filter-group">
            <button
              v-for="item in presetCategories"
              :key="item.value"
              class="chip"
              :class="{ active: activeCategory === item.value }"
              @click="selectCategory(item.value)"
            >
              {{ item.label }}
            </button>
            <form class="search-form" @submit.prevent="searchCustomCategory">
              <input
                v-model="customCategory"
                class="input search-input"
                placeholder="按任意 category 筛选..."
              />
              <button type="submit" class="btn btn-sm">查询</button>
            </form>
          </div>

          <button class="btn btn-primary" @click="openCreateModal">+ 新建 Prompt 模板</button>
        </div>

        <!-- 列表主体 -->
        <div v-if="loading && prompts.length === 0" class="card empty-card">加载中...</div>

        <div v-else-if="prompts.length === 0" class="card empty-card">
          <p v-if="backendOnline === false">
            尚未连接到本地 Java 后端（<code>http://localhost:8080</code>）。<br />
            请先运行 <code>s05-prompt-crud</code> 的 <code>PromptCrudApplication</code>，再点右上角「刷新数据」。
          </p>
          <p v-else>当前筛选条件下暂无 Prompt 模板（后端正常返回 <code>code=200, data=[]</code>）。</p>
        </div>

        <div v-else class="prompt-grid">
          <article v-for="item in prompts" :key="item.id" class="card prompt-card">
            <div class="prompt-head">
              <div class="prompt-title-row">
                <span class="id-badge mono">#{{ item.id }}</span>
                <h3>{{ item.name }}</h3>
                <span class="tag">{{ item.category }}</span>
              </div>
              <span class="tag tag-neutral mono">{{ item.maxTokens }} tokens</span>
            </div>

            <p class="prompt-content">{{ item.content }}</p>

            <div class="prompt-footer">
              <span class="updated-at">更新于：{{ formatTime(item.updatedAt) }}</span>
              <div class="card-actions">
                <button class="btn btn-sm" @click="handleInspectById(item.id)">详情 (GET)</button>
                <button class="btn btn-sm" @click="openEditModal(item)">编辑 (PUT)</button>
                <button class="btn btn-danger btn-sm" @click="handleDelete(item)">删除 (DELETE)</button>
              </div>
            </div>
          </article>
        </div>
      </section>

      <HttpInspector />
    </main>

    <PromptModal
      :open="modalOpen"
      :mode="modalMode"
      :initial="editingItem"
      :submitting="submitting"
      @close="modalOpen = false"
      @submit="handleModalSubmit"
    />
  </div>
</template>

<style scoped>
.app-shell {
  min-height: 100vh;
}

.topbar {
  position: sticky;
  top: 0;
  z-index: 50;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(8px);
  border-bottom: 1px solid var(--border);
}

.topbar-inner {
  max-width: 1420px;
  margin: 0 auto;
  padding: 12px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
}

.brand-logo {
  width: 34px;
  height: 34px;
  border-radius: 9px;
  background: var(--primary-soft);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.brand h1 {
  margin: 0;
  font-size: 16px;
}

.brand-sub {
  font-size: 12px;
  color: var(--text-muted);
}

.topbar-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.topbar-actions a {
  text-decoration: none;
}

.status-pill {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 500;
}

.status-pill .dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-pill.online {
  background: var(--success-soft);
  color: var(--success);
}

.status-pill.online .dot {
  background: var(--success);
}

.status-pill.offline {
  background: var(--danger-soft);
  color: var(--danger);
}

.status-pill.offline .dot {
  background: var(--danger);
}

.status-pill.checking {
  background: var(--surface-muted);
  color: var(--text-muted);
}

.status-pill.checking .dot {
  background: var(--text-muted);
}

.layout {
  max-width: 1420px;
  margin: 0 auto;
  padding: 20px;
  display: grid;
  grid-template-columns: minmax(0, 1.35fr) minmax(360px, 0.95fr);
  gap: 18px;
  align-items: start;
}

@media (max-width: 1024px) {
  .layout {
    grid-template-columns: 1fr;
  }
}

.workspace {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.card {
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
}

.lab-card {
  padding: 14px 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.lab-title {
  display: flex;
  align-items: baseline;
  gap: 10px;
  flex-wrap: wrap;
  font-size: 13px;
}

.lab-title span {
  font-size: 12px;
  color: var(--text-muted);
}

.lab-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.id-lookup {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  margin-left: auto;
}

.id-input {
  width: 68px;
  padding: 5px 8px;
  font-size: 12px;
}

.detail-banner {
  padding: 9px 12px;
  background: var(--primary-soft);
  border: 1px solid #bfdbfe;
  border-radius: 8px;
  font-size: 12.5px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
}

.toolbar-card {
  padding: 12px 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}

.chip {
  padding: 5px 12px;
  border-radius: 999px;
  border: 1px solid var(--border-strong);
  background: #fff;
  color: var(--text-secondary);
  font-size: 12.5px;
  font-weight: 500;
}

.chip.active {
  background: var(--primary);
  border-color: var(--primary);
  color: #fff;
}

.search-form {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  margin-left: 4px;
}

.search-input {
  width: 170px;
  padding: 5px 10px;
  font-size: 12.5px;
}

.empty-card {
  padding: 36px 20px;
  text-align: center;
  font-size: 13.5px;
  color: var(--text-muted);
}

.prompt-grid {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.prompt-card {
  padding: 15px 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.prompt-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.prompt-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.prompt-title-row h3 {
  margin: 0;
  font-size: 15px;
}

.id-badge {
  font-size: 12px;
  font-weight: 600;
  color: var(--text-muted);
}

.tag {
  font-size: 11.5px;
  font-weight: 500;
  padding: 2px 8px;
  border-radius: 999px;
  background: var(--primary-soft);
  color: var(--primary);
}

.tag-neutral {
  background: #f1f5f9;
  color: var(--text-secondary);
}

.prompt-content {
  margin: 0;
  font-size: 13.5px;
  color: var(--text-secondary);
  white-space: pre-wrap;
}

.prompt-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
  padding-top: 8px;
  border-top: 1px solid #f1f5f9;
  flex-wrap: wrap;
}

.updated-at {
  font-size: 12px;
  color: var(--text-muted);
}

.card-actions {
  display: flex;
  gap: 6px;
}
</style>
