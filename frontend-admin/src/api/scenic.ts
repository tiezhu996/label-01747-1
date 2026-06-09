import request from '@/utils/request'
import type { ApiResponse, ScenicSpot } from '@/types'

export function getScenicSpots(params: { page: number; size: number; name?: string }) {
  return request.get('/scenic-spots', { params })
}

export function getActiveSpots(): Promise<ApiResponse<ScenicSpot[]>> {
  return request.get('/scenic-spots/active') as any
}

export function getScenicSpot(id: number) {
  return request.get(`/scenic-spots/${id}`)
}

export function createScenicSpot(data: Partial<ScenicSpot>) {
  return request.post('/scenic-spots', data)
}

export function updateScenicSpot(id: number, data: Partial<ScenicSpot>) {
  return request.put(`/scenic-spots/${id}`, data)
}

export function deleteScenicSpot(id: number) {
  return request.delete(`/scenic-spots/${id}`)
}

export function toggleScenicSpotStatus(id: number) {
  return request.put(`/scenic-spots/${id}/status`)
}
