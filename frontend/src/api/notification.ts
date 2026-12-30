import { get, post } from './http'
import type { NotificationItem } from '@/types/models'

export function listNotifications(): Promise<NotificationItem[]> {
  return get<NotificationItem[]>('/notifications')
}

export function getUnreadCount(): Promise<number> {
  return get<number>('/notifications/unread-count')
}

export function markNotificationRead(id: number): Promise<void> {
  return post<void>(`/notifications/${id}/read`)
}

export function markAllNotificationsRead(): Promise<void> {
  return post<void>('/notifications/read-all')
}
