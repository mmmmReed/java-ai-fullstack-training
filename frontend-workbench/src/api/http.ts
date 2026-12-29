import axios from 'axios'
import { ref } from 'vue'
import { pushToast } from '../stores/toast'

/** 对应后端 Java 的 Result<T>(int code, String message, T data) */
export interface ApiResult<T> {
  code: number
  message: string
  data: T
}

export interface HttpLogEntry {
  id: number
  time: string
  method: string
  url: string
  httpStatus: number | null
  businessCode: number | null
  durationMs: number
  ok: boolean
  requestBody: unknown
  responseBody: unknown
}

let logSeq = 0
export const httpLogs = ref<HttpLogEntry[]>([])

export function clearHttpLogs() {
  httpLogs.value = []
}

function nowTimeStr() {
  return new Date().toLocaleTimeString('zh-CN', { hour12: false })
}

export const http = axios.create({
  baseURL: '',
  timeout: 8000,
  headers: {
    'Content-Type': 'application/json',
  },
})

declare module 'axios' {
  export interface InternalAxiosRequestConfig {
    _startTime?: number
  }
}

http.interceptors.request.use((config) => {
  config._startTime = performance.now()
  return config
})

http.interceptors.response.use(
  (response) => {
    const start = response.config._startTime ?? performance.now()
    const durationMs = Math.max(1, Math.round(performance.now() - start))
    const raw = response.data as ApiResult<unknown>
    const method = (response.config.method || 'GET').toUpperCase()
    const fullUrl = buildDisplayUrl(response.config.url || '', response.config.params)
    const isResultShape = raw && typeof raw === 'object' && 'code' in raw && 'message' in raw
    const businessCode = isResultShape ? raw.code : response.status
    const ok = isResultShape ? raw.code === 200 : response.status >= 200 && response.status < 300

    httpLogs.value.unshift({
      id: ++logSeq,
      time: nowTimeStr(),
      method,
      url: fullUrl,
      httpStatus: response.status,
      businessCode,
      durationMs,
      ok,
      requestBody: parseSafe(response.config.data),
      responseBody: raw,
    })

    if (httpLogs.value.length > 30) {
      httpLogs.value.pop()
    }

    // 关键：对照 S5 讲义里的 Axios 拦截器逻辑！
    if (isResultShape && raw.code !== 200) {
      pushToast('error', `后端业务拦截 [code=${raw.code}]`, raw.message)
      return Promise.reject(new Error(`[${raw.code}] ${raw.message}`))
    }

    return response
  },
  (error) => {
    const config = error.config || {}
    const start = config._startTime ?? performance.now()
    const durationMs = Math.max(1, Math.round(performance.now() - start))
    const method = (config.method || 'GET').toUpperCase()
    const fullUrl = buildDisplayUrl(config.url || '', config.params)
    const httpStatus = error.response?.status ?? null
    const responseBody = error.response?.data ?? { error: error.message }

    httpLogs.value.unshift({
      id: ++logSeq,
      time: nowTimeStr(),
      method,
      url: fullUrl,
      httpStatus,
      businessCode: null,
      durationMs,
      ok: false,
      requestBody: parseSafe(config.data),
      responseBody,
    })

    if (!error.response || httpStatus === 500 || httpStatus === 502 || httpStatus === 504) {
      pushToast(
        'error',
        '无法连接 Java 后端 (localhost:8080)',
        '请先在 VS Code 或终端启动 Spring Boot 服务（如 s05-prompt-crud）'
      )
    } else {
      pushToast('error', `HTTP 请求异常 (${httpStatus})`, error.message)
    }

    return Promise.reject(error)
  }
)

function buildDisplayUrl(url: string, params?: Record<string, unknown>) {
  if (!params) return url
  const search = new URLSearchParams()
  for (const [k, v] of Object.entries(params)) {
    if (v !== undefined && v !== null && String(v).trim() !== '') {
      search.append(k, String(v))
    }
  }
  const qs = search.toString()
  return qs ? `${url}?${qs}` : url
}

function parseSafe(data: unknown) {
  if (typeof data !== 'string') return data ?? null
  try {
    return JSON.parse(data)
  } catch {
    return data
  }
}
