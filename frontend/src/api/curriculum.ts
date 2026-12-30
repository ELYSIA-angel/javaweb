import { del, get, post, put } from './http'
import type { Course, TeachingClass } from '@/types/models'

export interface CoursePayload {
  code: string
  name: string
  credits?: number
  description?: string
}

export interface TeachingClassPayload {
  name: string
  courseId: number
  semesterId: number
  teacherId: number
}

export function listCourses(): Promise<Course[]> {
  return get<Course[]>('/courses')
}

export function createCourse(payload: CoursePayload): Promise<Course> {
  return post<Course>('/courses', payload)
}

export function updateCourse(id: number, payload: CoursePayload): Promise<Course> {
  return put<Course>(`/courses/${id}`, payload)
}

export function deleteCourse(id: number): Promise<void> {
  return del<void>(`/courses/${id}`)
}

export function listTeachingClasses(): Promise<TeachingClass[]> {
  return get<TeachingClass[]>('/teaching-classes')
}

export function createTeachingClass(payload: TeachingClassPayload): Promise<TeachingClass> {
  return post<TeachingClass>('/teaching-classes', payload)
}

export function updateTeachingClass(id: number, payload: TeachingClassPayload): Promise<TeachingClass> {
  return put<TeachingClass>(`/teaching-classes/${id}`, payload)
}

export function deleteTeachingClass(id: number): Promise<void> {
  return del<void>(`/teaching-classes/${id}`)
}
