import { get, post } from './http'
import type { Appeal } from '@/types/models'

export interface AppealAdjustment {
  questionId: number
  score: number
  feedback?: string
}

export function listAppeals(): Promise<Appeal[]> {
  return get<Appeal[]>('/appeals')
}

export function createAppeal(submissionId: number, reason: string): Promise<Appeal> {
  return post<Appeal>(`/submissions/${submissionId}/appeals`, { reason })
}

export function handleAppeal(
  appealId: number,
  payload: { accept: boolean; comment?: string; adjustments?: AppealAdjustment[] }
): Promise<Appeal> {
  return post<Appeal>(`/appeals/${appealId}/handle`, payload)
}
