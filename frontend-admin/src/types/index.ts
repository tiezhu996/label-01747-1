export const ORDER_STATUS = {
  PENDING: 'PENDING',
  PAID: 'PAID',
  CANCELLED: 'CANCELLED',
  REFUNDED: 'REFUNDED',
  USED: 'USED'
} as const

export type OrderStatusCode = typeof ORDER_STATUS[keyof typeof ORDER_STATUS]

export const ORDER_STATUS_LABEL: Record<string, string> = {
  [ORDER_STATUS.PENDING]: '待支付',
  [ORDER_STATUS.PAID]: '已支付',
  [ORDER_STATUS.CANCELLED]: '已取消',
  [ORDER_STATUS.REFUNDED]: '已退款',
  [ORDER_STATUS.USED]: '已使用'
}

export const ORDER_STATUS_TAG_MAP: Record<string, 'warning' | 'success' | 'info' | 'danger' | 'primary'> = {
  [ORDER_STATUS.PENDING]: 'warning',
  [ORDER_STATUS.PAID]: 'success',
  [ORDER_STATUS.CANCELLED]: 'info',
  [ORDER_STATUS.REFUNDED]: 'danger',
  [ORDER_STATUS.USED]: 'primary'
}

export const CHECKIN_STATUS = {
  CHECKED_IN: 'CHECKED_IN',
  CHECKED_OUT: 'CHECKED_OUT'
} as const

export type CheckInStatusCode = typeof CHECKIN_STATUS[keyof typeof CHECKIN_STATUS]

export const CHECKIN_STATUS_LABEL: Record<string, string> = {
  [CHECKIN_STATUS.CHECKED_IN]: '在园',
  [CHECKIN_STATUS.CHECKED_OUT]: '已出园'
}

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
  status: OrderStatusCode
  visitorName: string
  visitorPhone: string
  visitorIdCard?: string
  visitDate: string
  remark?: string
  paidAt?: string
  cancelledAt?: string
  refundedAt?: string
  createdAt: string
  updatedAt: string
  items?: TicketOrderItem[]
  scenicSpotName?: string
  operatorName?: string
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
  page: number
  size: number
  status?: OrderStatusCode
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

export interface CheckInRecord {
  id: number
  orderId: number
  orderNo: string
  scenicSpotId: number
  visitorName: string
  checkInTime: string
  checkOutTime?: string
  status: CheckInStatusCode
  operatorId: number
  gateNo?: string
  createdAt: string
  scenicSpotName?: string
  operatorName?: string
}

export interface CheckInParams {
  orderNo: string
  gateNo?: string
}

export interface CheckInQueryParams {
  page: number
  size: number
  scenicSpotId?: number
  status?: CheckInStatusCode
  date?: string
}

export interface TodayCheckInStats {
  totalCheckIn: number
  inPark: number
  checkedOut: number
}

export interface ScenicSpot {
  id: number
  name: string
  status: number
  maxCapacity: number
  currentVisitors: number
}

export interface TicketType {
  id: number
  scenicSpotId: number
  name: string
  price: number
  sellPrice: number
  stock: number
  status: number
  dailyLimit?: number
  soldToday?: number
}
