import { get } from './http'
import type { DashboardSummary } from '@/types/models'

export function fetchSummary(): Promise<DashboardSummary> {
  return get<DashboardSummary>('/dashboard/summary')
}
