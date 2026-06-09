import request from '@/utils/request'
import type { OrderStatus } from '@/constants/orderStatus'

export interface TicketOrderItem {
  id: number
  orderId: number
  ticketTypeId: number
  ticketName: string
  price: number
  quantity: number
  subtotal: number
}

export interface TicketOrder {
  id: number
  orderNo: string
  userId: number
  scenicSpotId: number
  totalAmount: number
  actualAmount: number
  status: OrderStatus
  visitorName: string
  visitorPhone: string
  visitorIdCard: string
  visitDate: string
  remark: string
  paidAt: string | null
  cancelledAt: string | null
  refundedAt: string | null
  createdAt: string
  updatedAt: string
  items: TicketOrderItem[]
  scenicSpotName: string
  operatorName: string
}

export interface OrderCreateItem {
  ticketTypeId: number
  quantity: number
}

export interface OrderCreateParams {
  scenicSpotId: number
  items: OrderCreateItem[]
  visitorName: string
  visitorPhone: string
  visitorIdCard?: string
  visitDate: string
  remark?: string
}

export interface OrderQueryParams {
  page?: number
  size?: number
  status?: OrderStatus | ''
  orderNo?: string
  visitorName?: string
  scenicSpotId?: number
  startDate?: string
  endDate?: string
}

export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export function getOrders(params: OrderQueryParams) {
  return request.get<ApiResponse<PageResult<TicketOrder>>>('/orders', { params })
}

export function getOrderDetail(id: number) {
  return request.get<ApiResponse<TicketOrder>>(`/orders/${id}`)
}

export function checkOrder(orderNo: string) {
  return request.get<ApiResponse<TicketOrder>>(`/orders/check/${orderNo}`)
}

export function createOrder(data: OrderCreateParams) {
  return request.post<ApiResponse<TicketOrder>>('/orders', data)
}

export function payOrder(id: number) {
  return request.put<ApiResponse<void>>(`/orders/${id}/pay`)
}

export function cancelOrder(id: number) {
  return request.put<ApiResponse<void>>(`/orders/${id}/cancel`)
}

export function refundOrder(id: number) {
  return request.put<ApiResponse<void>>(`/orders/${id}/refund`)
}
