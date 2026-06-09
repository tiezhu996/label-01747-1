import request from '@/utils/request'

/**
 * 订单状态枚举（与后端 OrderStatus 保持一致）
 */
export const OrderStatus = {
  PENDING: 'PENDING',
  PAID: 'PAID',
  CANCELLED: 'CANCELLED',
  REFUNDED: 'REFUNDED',
  USED: 'USED'
} as const
export type OrderStatusType = typeof OrderStatus[keyof typeof OrderStatus]

/** 订单状态中文映射 */
export const OrderStatusLabel: Record<OrderStatusType, string> = {
  PENDING: '待支付',
  PAID: '已支付',
  CANCELLED: '已取消',
  REFUNDED: '已退款',
  USED: '已使用'
}

/** 订单状态对应的 Element Plus tag 类型 */
export const OrderStatusTagType: Record<OrderStatusType, string> = {
  PENDING: 'warning',
  PAID: 'success',
  CANCELLED: 'info',
  REFUNDED: 'danger',
  USED: 'primary'
}

/** 通用响应 */
export interface ApiResult<T> {
  code: number
  message: string
  data: T
}

/** 分页响应 */
export interface PageData<T> {
  records: T[]
  total: number
  current: number
  size: number
}

export interface OrderListQuery {
  page: number
  size: number
  status?: OrderStatusType | ''
  orderNo?: string
  visitorName?: string
  scenicSpotId?: number
  startDate?: string
  endDate?: string
}

export interface OrderItemForm {
  ticketTypeId: number
  quantity: number
}

export interface OrderCreateForm {
  scenicSpotId: number
  visitorName: string
  visitorPhone: string
  visitorIdCard?: string
  visitDate: string
  remark?: string
  items: OrderItemForm[]
}

export interface OrderItem {
  id: number
  orderId: number
  ticketTypeId: number
  ticketName: string
  price: number | string
  quantity: number
  subtotal: number | string
}

export interface Order {
  id: number
  orderNo: string
  userId: number
  scenicSpotId: number
  scenicSpotName?: string
  totalAmount: number | string
  actualAmount: number | string
  status: OrderStatusType
  visitorName: string
  visitorPhone: string
  visitorIdCard?: string
  visitDate: string
  remark?: string
  paidAt?: string
  cancelledAt?: string
  refundedAt?: string
  createdAt?: string
  createTime?: string
  updatedAt?: string
  operatorName?: string
  items?: OrderItem[]
}

export function getOrders(params: OrderListQuery) {
  return request.get<unknown, ApiResult<PageData<Order>>>('/orders', { params })
}

export function getOrderDetail(id: number) {
  return request.get<unknown, ApiResult<Order>>(`/orders/${id}`)
}

export function checkOrder(orderNo: string) {
  return request.get<unknown, ApiResult<Order>>(`/orders/check/${orderNo}`)
}

export function createOrder(data: OrderCreateForm) {
  return request.post<unknown, ApiResult<Order>>('/orders', data)
}

export function payOrder(id: number) {
  return request.put<unknown, ApiResult<void>>(`/orders/${id}/pay`)
}

export function cancelOrder(id: number) {
  return request.put<unknown, ApiResult<void>>(`/orders/${id}/cancel`)
}

export function refundOrder(id: number) {
  return request.put<unknown, ApiResult<void>>(`/orders/${id}/refund`)
}
