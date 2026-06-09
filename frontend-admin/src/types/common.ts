// 通用响应类型
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

// 分页响应类型
export interface PageResult<T = any> {
  records: T[]
  total: number
  current: number
  size: number
  pages: number
}

// 订单状态枚举
export enum OrderStatus {
  PENDING = 'PENDING',
  PAID = 'PAID',
  CANCELLED = 'CANCELLED',
  REFUNDED = 'REFUNDED',
  USED = 'USED'
}

// 订单状态显示文本映射
export const OrderStatusLabel: Record<OrderStatus, string> = {
  [OrderStatus.PENDING]: '待支付',
  [OrderStatus.PAID]: '已支付',
  [OrderStatus.CANCELLED]: '已取消',
  [OrderStatus.REFUNDED]: '已退款',
  [OrderStatus.USED]: '已使用'
}

// 订单状态标签类型映射
export const OrderStatusTagType: Record<OrderStatus, string> = {
  [OrderStatus.PENDING]: 'warning',
  [OrderStatus.PAID]: 'success',
  [OrderStatus.CANCELLED]: 'info',
  [OrderStatus.REFUNDED]: 'danger',
  [OrderStatus.USED]: 'primary'
}

// 检票记录状态枚举
export enum CheckInStatus {
  CHECKED_IN = 'CHECKED_IN',
  CHECKED_OUT = 'CHECKED_OUT'
}

// 检票状态显示文本映射
export const CheckInStatusLabel: Record<CheckInStatus, string> = {
  [CheckInStatus.CHECKED_IN]: '在园',
  [CheckInStatus.CHECKED_OUT]: '已出园'
}

// 检票状态标签类型映射
export const CheckInStatusTagType: Record<CheckInStatus, string> = {
  [CheckInStatus.CHECKED_IN]: 'success',
  [CheckInStatus.CHECKED_OUT]: 'info'
}
