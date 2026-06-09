import type { CheckInStatus } from './common'

// 检票记录实体
export interface CheckInRecord {
  id: number
  orderId: number
  orderNo: string
  scenicSpotId: number
  visitorName: string
  checkInTime: string
  checkOutTime?: string
  status: CheckInStatus
  operatorId: number
  gateNo?: string
  createdAt?: string
  scenicSpotName?: string
  operatorName?: string
}

// 检票请求
export interface CheckInDTO {
  orderNo: string
  gateNo?: string
}

// 检票记录查询参数
export interface CheckInQueryParams {
  page?: number
  size?: number
  scenicSpotId?: number
  status?: CheckInStatus | ''
  date?: string
}

// 今日检票统计
export interface CheckInStatistics {
  totalCheckIn: number
  inPark: number
  checkedOut: number
}
