import request from '@/utils/request'
import type { ApiResult, PageData } from './order'

/**
 * 检票状态枚举（与后端 CheckInStatus 保持一致）
 */
export const CheckInStatus = {
  CHECKED_IN: 'CHECKED_IN',
  CHECKED_OUT: 'CHECKED_OUT'
} as const
export type CheckInStatusType = typeof CheckInStatus[keyof typeof CheckInStatus]

export const CheckInStatusLabel: Record<CheckInStatusType, string> = {
  CHECKED_IN: '在园',
  CHECKED_OUT: '已出园'
}

export interface CheckInForm {
  orderNo: string
  gateNo?: string
}

export interface CheckInRecord {
  id: number
  orderId: number
  orderNo: string
  scenicSpotId: number
  scenicSpotName?: string
  visitorName: string
  checkInTime: string
  checkOutTime?: string
  status: CheckInStatusType
  operatorId?: number
  operatorName?: string
  gateNo?: string
}

export interface CheckInListQuery {
  page: number
  size: number
  scenicSpotId?: number
  status?: CheckInStatusType | ''
  date?: string
}

export interface TodayCheckInStats {
  totalCheckIn: number
  inPark: number
  checkedOut: number
}

export function checkIn(data: CheckInForm) {
  return request.post<unknown, ApiResult<CheckInRecord>>('/check-in', data)
}

export function checkOut(id: number) {
  return request.put<unknown, ApiResult<void>>(`/check-in/${id}/check-out`)
}

export function getCheckInRecords(params: CheckInListQuery) {
  return request.get<unknown, ApiResult<PageData<CheckInRecord>>>('/check-in/records', { params })
}

export function getTodayCheckInStats() {
  return request.get<unknown, ApiResult<TodayCheckInStats>>('/check-in/today')
}
