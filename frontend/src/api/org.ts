import { del, get, post, put } from './http'
import type { ClassGroup, Major, Semester, TeacherOption } from '@/types/models'

export interface MajorPayload {
  code: string
  name: string
}

export interface ClassGroupPayload {
  name: string
  grade: number
  majorId: number
}

export function listMajors(): Promise<Major[]> {
  return get<Major[]>('/org/majors')
}

export function createMajor(payload: MajorPayload): Promise<Major> {
  return post<Major>('/org/majors', payload)
}

export function updateMajor(id: number, payload: MajorPayload): Promise<Major> {
  return put<Major>(`/org/majors/${id}`, payload)
}

export function deleteMajor(id: number): Promise<void> {
  return del<void>(`/org/majors/${id}`)
}

export function listClasses(): Promise<ClassGroup[]> {
  return get<ClassGroup[]>('/org/classes')
}

export function createClass(payload: ClassGroupPayload): Promise<ClassGroup> {
  return post<ClassGroup>('/org/classes', payload)
}

export function updateClass(id: number, payload: ClassGroupPayload): Promise<ClassGroup> {
  return put<ClassGroup>(`/org/classes/${id}`, payload)
}

export function deleteClass(id: number): Promise<void> {
  return del<void>(`/org/classes/${id}`)
}

export function listSemesters(): Promise<Semester[]> {
  return get<Semester[]>('/org/semesters')
}

export function listTeachers(): Promise<TeacherOption[]> {
  return get<TeacherOption[]>('/org/teachers')
}
