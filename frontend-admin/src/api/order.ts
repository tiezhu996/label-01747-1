import request from '@/utils/request'
import type { ApiResponse, PageResult } from '@/types/common'
import type {
  TicketOrder,
  OrderCreateDTO,
  OrderQueryParams
} from '@/types/order'

export function getOrders(params: OrderQueryParams): Promise<ApiResponse<PageResult<TicketOrder>>> {
  return request.get('/orders', { params })
}

export function getOrderDetail(id: number): Promise<ApiResponse<TicketOrder>> {
  return request.get(`/orders/${id}`)
}

export function checkOrder(orderNo: string): Promise<ApiResponse<TicketOrder>> {
  return request.get(`/orders/check/${orderNo}`)
}

export function createOrder(data: OrderCreateDTO): Promise<ApiResponse<TicketOrder>> {
  return request.post('/orders', data)
}

export function payOrder(id: number): Promise<ApiResponse<void>> {
  return request.put(`/orders/${id}/pay`)
}

export function cancelOrder(id: number): Promise<ApiResponse<void>> {
  return request.put(`/orders/${id}/cancel`)
}

export function refundOrder(id: number): Promise<ApiResponse<void>> {
  return request.put(`/orders/${id}/refund`)
}
