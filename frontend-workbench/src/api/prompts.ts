import { http, type ApiResult } from './http'

export interface PromptTemplate {
  id: number
  name: string
  category: string
  content: string
  maxTokens: number
  updatedAt?: string
}

export interface PromptPayload {
  name: string
  category: string
  content: string
  maxTokens: number | null
}

export async function listPrompts(category?: string): Promise<PromptTemplate[]> {
  const params = category && category.trim() ? { category: category.trim() } : undefined
  const res = await http.get<ApiResult<PromptTemplate[]>>('/api/prompts', { params })
  return res.data.data
}

export async function getPromptById(id: number): Promise<PromptTemplate> {
  const res = await http.get<ApiResult<PromptTemplate>>(`/api/prompts/${id}`)
  return res.data.data
}

export async function createPrompt(payload: PromptPayload): Promise<PromptTemplate> {
  const res = await http.post<ApiResult<PromptTemplate>>('/api/prompts', payload)
  return res.data.data
}

export async function updatePrompt(id: number, payload: PromptPayload): Promise<PromptTemplate> {
  const res = await http.put<ApiResult<PromptTemplate>>(`/api/prompts/${id}`, payload)
  return res.data.data
}

export async function deletePrompt(id: number): Promise<void> {
  await http.delete<ApiResult<null>>(`/api/prompts/${id}`)
}
