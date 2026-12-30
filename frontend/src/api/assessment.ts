import { del, get, post, put } from './http'
import type {
  Assessment,
  AssessmentDetail,
  Paper,
  SubmissionDetail,
  SubmissionRow,
  SubmitResult
} from '@/types/models'

export interface AssessmentQuestionItem {
  questionId: number
  score: number
}

export interface AssessmentRandomRule {
  type?: string
  difficulty?: string
  knowledgePoint?: string
  count: number
}

export interface AssessmentPayload {
  title: string
  type: string
  teachingClassId: number
  startTime: string
  endTime: string
  durationMinutes?: number
  totalScore?: number
  description?: string
  assembly: 'MANUAL' | 'RANDOM'
  questions?: AssessmentQuestionItem[]
  randomRule?: AssessmentRandomRule
}

export function listAssessments(): Promise<Assessment[]> {
  return get<Assessment[]>('/assessments')
}

export function getAssessmentDetail(id: number): Promise<AssessmentDetail> {
  return get<AssessmentDetail>(`/assessments/${id}`)
}

export function createAssessment(payload: AssessmentPayload): Promise<AssessmentDetail> {
  return post<AssessmentDetail>('/assessments', payload)
}

export function updateAssessment(id: number, payload: AssessmentPayload): Promise<AssessmentDetail> {
  return put<AssessmentDetail>(`/assessments/${id}`, payload)
}

export function deleteAssessment(id: number): Promise<void> {
  return del<void>(`/assessments/${id}`)
}

export function publishAssessment(id: number): Promise<AssessmentDetail> {
  return post<AssessmentDetail>(`/assessments/${id}/publish`)
}

export function closeAssessment(id: number): Promise<AssessmentDetail> {
  return post<AssessmentDetail>(`/assessments/${id}/close`)
}

export function publishGrades(id: number): Promise<AssessmentDetail> {
  return post<AssessmentDetail>(`/assessments/${id}/publish-grades`)
}

export function archiveAssessment(id: number): Promise<AssessmentDetail> {
  return post<AssessmentDetail>(`/assessments/${id}/archive`)
}

export function listSubmissions(assessmentId: number): Promise<SubmissionRow[]> {
  return get<SubmissionRow[]>(`/assessments/${assessmentId}/submissions`)
}

export function getPaper(assessmentId: number): Promise<Paper> {
  return get<Paper>(`/assessments/${assessmentId}/paper`)
}

export function autosaveAnswer(
  submissionId: number,
  payload: { questionId: number; answer: string; expectedVersion: number }
): Promise<{ version: number; savedAt: string }> {
  return post<{ version: number; savedAt: string }>(`/submissions/${submissionId}/autosave`, payload)
}

export function submitSubmission(submissionId: number, requestId: string): Promise<SubmitResult> {
  return post<SubmitResult>(`/submissions/${submissionId}/submit`, { requestId })
}

export function getSubmissionDetail(submissionId: number): Promise<SubmissionDetail> {
  return get<SubmissionDetail>(`/submissions/${submissionId}`)
}

export function gradeSubmission(
  submissionId: number,
  items: { questionId: number; score: number; feedback?: string }[]
): Promise<SubmissionDetail> {
  return post<SubmissionDetail>(`/submissions/${submissionId}/grade`, { items })
}
