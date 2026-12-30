import { del, get, upload } from './http'
import type { FileAssetItem } from '@/types/models'

export function listFiles(): Promise<FileAssetItem[]> {
  return get<FileAssetItem[]>('/files')
}

export function uploadFile(file: File): Promise<FileAssetItem> {
  return upload<FileAssetItem>('/files', file)
}

export function deleteFile(id: number): Promise<void> {
  return del<void>(`/files/${id}`)
}

export function fileDownloadUrl(id: number): string {
  return `/api/files/${id}/download`
}
