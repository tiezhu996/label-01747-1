import request from '@/utils/request'
import type { CheckInStatus } from '@/constants/checkInStatus'

export interface CheckInRecord {
  id: number
  orderId: number
  orderNo: string
  scenicSpotId: number
  visitorName: string
  checkInTime: string
  checkOutTime: string | null
  status: CheckInStatus
  operatorId: number
  gateNo: string
  createdAt: string
  scenicSpotName: string
  operatorName: string
}

export interface CheckInParams {
  orderNo: string
  gateNo?: string
}

export interface CheckInQueryParams {
  page?: number
  size?: number
  scenicSpotId?: number
  status?: CheckInStatus | ''
  date?: string
}

export interface CheckInTodayStats {
  totalCheckIn: number
  inPark: number
  checkedOut: number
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

export function checkIn(data: CheckInParams) {
  return request.post<ApiResponse<CheckInRecord>>('/check-in', data)
}

export function checkOut(id: number) {
  return request.put<ApiResponse<void>>(`/check-in/${id}/check-out`)
}

export function getCheckInRecords(params: CheckInQueryParams) {
  return request.get<ApiResponse<PageResult<CheckInRecord>>>('/check-in/records', { params })
}

export function getTodayCheckInStats() {
  return request.get<ApiResponse<CheckInTodayStats>>('/check-in/today')
}
