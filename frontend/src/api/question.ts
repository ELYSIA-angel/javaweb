import { del, get, post, put, upload } from './http'
import type { PageResult, Question, QuestionImportResult } from '@/types/models'

export interface QuestionPayload {
  type: string
  title: string
  difficulty?: string
  knowledgePoint?: string
  defaultScore?: number
  options?: { key: string; text: string }[]
  standardAnswer?: string
  programmingLanguage?: string
}

export interface QuestionQuery {
  type?: string
  difficulty?: string
  keyword?: string
  page?: number
  size?: number
}

export function listQuestions(params: QuestionQuery): Promise<PageResult<Question>> {
  return get<PageResult<Question>>('/questions', params as Record<string, unknown>)
}

export function createQuestion(payload: QuestionPayload): Promise<Question> {
  return post<Question>('/questions', payload)
}

export function updateQuestion(id: number, payload: QuestionPayload): Promise<Question> {
  return put<Question>(`/questions/${id}`, payload)
}

export function deleteQuestion(id: number): Promise<void> {
  return del<void>(`/questions/${id}`)
}

export function importQuestions(file: File): Promise<QuestionImportResult> {
  return upload<QuestionImportResult>('/questions/import', file)
}

export function questionExportUrl(params: { type?: string; difficulty?: string; keyword?: string }): string {
  const search = new URLSearchParams()
  if (params.type) search.set('type', params.type)
  if (params.difficulty) search.set('difficulty', params.difficulty)
  if (params.keyword) search.set('keyword', params.keyword)
  const qs = search.toString()
  return `/api/questions/export${qs ? `?${qs}` : ''}`
}

export function questionImportTemplateUrl(): string {
  return '/api/questions/import/template'
}
