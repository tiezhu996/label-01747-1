import type { OrderStatus } from './common'

// 订单明细项
export interface TicketOrderItem {
  id: number
  orderId: number
  ticketTypeId: number
  ticketName: string
  price: number
  quantity: number
  subtotal: number
}

// 订单实体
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
  visitorIdCard?: string
  visitDate: string
  remark?: string
  paidAt?: string
  cancelledAt?: string
  refundedAt?: string
  createdAt?: string
  updatedAt?: string
  items?: TicketOrderItem[]
  scenicSpotName?: string
  operatorName?: string
}

// 创建订单项
export interface OrderItemCreateDTO {
  ticketTypeId: number
  quantity: number
}

// 创建订单请求
export interface OrderCreateDTO {
  scenicSpotId: number
  visitorName: string
  visitorPhone: string
  visitorIdCard?: string
  visitDate: string
  remark?: string
  items: OrderItemCreateDTO[]
}

// 订单查询参数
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
