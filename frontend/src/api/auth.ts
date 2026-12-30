import { get, post } from './http'
import type { UserInfo } from '@/types/models'

export function login(username: string, password: string): Promise<UserInfo> {
  return post<UserInfo>('/auth/login', { username, password })
}

export function logout(): Promise<void> {
  return post<void>('/auth/logout')
}

export function fetchMe(): Promise<UserInfo> {
  return get<UserInfo>('/auth/me')
}
