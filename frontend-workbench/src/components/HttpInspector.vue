<script setup lang="ts">
import { ref } from 'vue'
import { clearHttpLogs, httpLogs } from '../api/http'

const expandedIds = ref<Set<number>>(new Set())

function toggleExpand(id: number) {
  const next = new Set(expandedIds.value)
  if (next.has(id)) {
    next.delete(id)
  } else {
    next.add(id)
  }
  expandedIds.value = next
}

function isExpanded(id: number, index: number) {
  return index === 0 || expandedIds.value.has(id)
}

function prettyJson(data: unknown) {
  try {
    return JSON.stringify(data, null, 2)
  } catch {
    return String(data)
  }
}
</script>

<template>
  <aside class="inspector">
    <div class="inspector-header">
      <div>
        <h2>实时 HTTP 监视器</h2>
        <p>直观看每次请求与后端 <code>Result&lt;T&gt;</code> 原始 JSON</p>
      </div>
      <button class="btn btn-sm" :disabled="httpLogs.length === 0" @click="clearHttpLogs">清空</button>
    </div>

    <div v-if="httpLogs.length === 0" class="inspector-empty">
      点左侧任意按钮发起请求，这里会实时记录 Method、URL、耗时和后端返回的完整 JSON。
    </div>

    <div v-else class="log-list">
      <div v-for="(entry, idx) in httpLogs" :key="entry.id" class="log-card">
        <div class="log-head" @click="toggleExpand(entry.id)">
          <div class="log-head-left">
            <span class="method-badge" :class="`method-${entry.method.toLowerCase()}`">{{ entry.method }}</span>
            <span class="log-url mono">{{ entry.url }}</span>
          </div>
          <div class="log-head-right">
            <span class="code-badge" :class="entry.ok ? 'code-ok' : 'code-err'">
              code={{ entry.businessCode ?? 'ERR' }}
            </span>
            <span class="log-meta">{{ entry.durationMs }}ms · {{ entry.time }}</span>
          </div>
        </div>

        <div v-if="isExpanded(entry.id, idx)" class="log-body">
          <div v-if="entry.requestBody !== null" class="json-block">
            <div class="json-label">Request Body</div>
            <pre class="mono">{{ prettyJson(entry.requestBody) }}</pre>
          </div>
          <div class="json-block">
            <div class="json-label">Response JSON (HTTP {{ entry.httpStatus ?? 'N/A' }})</div>
            <pre class="mono">{{ prettyJson(entry.responseBody) }}</pre>
          </div>
        </div>
      </div>
    </div>
  </aside>
</template>

<style scoped>
.inspector {
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  display: flex;
  flex-direction: column;
  max-height: calc(100vh - 108px);
  position: sticky;
  top: 84px;
}

.inspector-header {
  padding: 14px 16px;
  border-bottom: 1px solid var(--border);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.inspector-header h2 {
  margin: 0;
  font-size: 14px;
}

.inspector-header p {
  margin: 2px 0 0;
  font-size: 12px;
  color: var(--text-muted);
}

.inspector-empty {
  padding: 28px 16px;
  text-align: center;
  font-size: 13px;
  color: var(--text-muted);
}

.log-list {
  overflow-y: auto;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.log-card {
  border: 1px solid var(--border);
  border-radius: 8px;
  overflow: hidden;
  background: var(--surface-muted);
}

.log-head {
  padding: 9px 11px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  background: #fff;
}

.log-head-left {
  display: flex;
  align-items: center;
  gap: 7px;
  min-width: 0;
}

.log-url {
  font-size: 12px;
  color: var(--text);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.log-head-right {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-shrink: 0;
}

.log-meta {
  font-size: 11px;
  color: var(--text-muted);
}

.method-badge {
  font-size: 11px;
  font-weight: 700;
  padding: 2px 6px;
  border-radius: 5px;
  flex-shrink: 0;
}

.method-get {
  background: #dbeafe;
  color: #1d4ed8;
}

.method-post {
  background: #dcfce7;
  color: #15803d;
}

.method-put {
  background: #fef3c7;
  color: #b45309;
}

.method-delete {
  background: #fee2e2;
  color: #b91c1c;
}

.code-badge {
  font-size: 11px;
  font-weight: 600;
  padding: 2px 6px;
  border-radius: 5px;
}

.code-ok {
  background: var(--success-soft);
  color: var(--success);
}

.code-err {
  background: var(--danger-soft);
  color: var(--danger);
}

.log-body {
  padding: 10px 11px;
  border-top: 1px solid var(--border);
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.json-label {
  font-size: 11px;
  font-weight: 600;
  color: var(--text-muted);
  margin-bottom: 4px;
}

.json-block pre {
  margin: 0;
  padding: 8px 10px;
  background: #0f172a;
  color: #e2e8f0;
  border-radius: 6px;
  font-size: 11.5px;
  overflow-x: auto;
  max-height: 220px;
}
</style>
