import request from '@/utils/request'
import type {
  ApiResponse,
  OrderCreateParams,
  OrderQueryParams,
  PageResult,
  TicketOrder
} from '@/types'

export function getOrders(params: OrderQueryParams): Promise<ApiResponse<PageResult<TicketOrder>>> {
  return request.get('/orders', { params }) as any
}

export function getOrderDetail(id: number): Promise<ApiResponse<TicketOrder>> {
  return request.get(`/orders/${id}`) as any
}

export function checkOrder(orderNo: string): Promise<ApiResponse<TicketOrder>> {
  return request.get(`/orders/check/${orderNo}`) as any
}

export function createOrder(data: OrderCreateParams): Promise<ApiResponse<TicketOrder>> {
  return request.post('/orders', data) as any
}

export function payOrder(id: number): Promise<ApiResponse<void>> {
  return request.put(`/orders/${id}/pay`) as any
}

export function cancelOrder(id: number): Promise<ApiResponse<void>> {
  return request.put(`/orders/${id}/cancel`) as any
}

export function refundOrder(id: number): Promise<ApiResponse<void>> {
  return request.put(`/orders/${id}/refund`) as any
}
