import request from '@/utils/request'
import type {
  ApiResponse,
  CheckInParams,
  CheckInQueryParams,
  CheckInRecord,
  PageResult,
  TodayCheckInStats
} from '@/types'

export function checkIn(data: CheckInParams): Promise<ApiResponse<CheckInRecord>> {
  return request.post('/check-in', data) as any
}

export function checkOut(id: number): Promise<ApiResponse<void>> {
  return request.put(`/check-in/${id}/check-out`) as any
}

export function getCheckInRecords(params: CheckInQueryParams): Promise<ApiResponse<PageResult<CheckInRecord>>> {
  return request.get('/check-in/records', { params }) as any
}

export function getTodayCheckInStats(): Promise<ApiResponse<TodayCheckInStats>> {
  return request.get('/check-in/today') as any
}
