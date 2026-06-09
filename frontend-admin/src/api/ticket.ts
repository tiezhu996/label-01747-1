import request from '@/utils/request'
import type { ApiResponse, TicketType } from '@/types'

export function getTicketTypes(params: { page: number; size: number; scenicSpotId?: number }) {
  return request.get('/ticket-types', { params })
}

export function getActiveTicketTypes(scenicSpotId: number): Promise<ApiResponse<TicketType[]>> {
  return request.get('/ticket-types/active', { params: { scenicSpotId } }) as any
}

export function getTicketType(id: number) {
  return request.get(`/ticket-types/${id}`)
}

export function createTicketType(data: Partial<TicketType>) {
  return request.post('/ticket-types', data)
}

export function updateTicketType(id: number, data: Partial<TicketType>) {
  return request.put(`/ticket-types/${id}`, data)
}

export function deleteTicketType(id: number) {
  return request.delete(`/ticket-types/${id}`)
}

export function toggleTicketTypeStatus(id: number) {
  return request.put(`/ticket-types/${id}/status`)
}

export function adjustTicketStock(id: number, stock: number) {
  return request.put(`/ticket-types/${id}/stock`, { stock })
}
