import request from '@/utils/request'
import type { ApiResponse, PageResult } from '@/types/common'
import type {
  CheckInRecord,
  CheckInDTO,
  CheckInQueryParams,
  CheckInStatistics
} from '@/types/checkin'

export function checkIn(data: CheckInDTO): Promise<ApiResponse<CheckInRecord>> {
  return request.post('/check-in', data)
}

export function checkOut(id: number): Promise<ApiResponse<void>> {
  return request.put(`/check-in/${id}/check-out`)
}

export function getCheckInRecords(params: CheckInQueryParams): Promise<ApiResponse<PageResult<CheckInRecord>>> {
  return request.get('/check-in/records', { params })
}

export function getTodayCheckInStats(): Promise<ApiResponse<CheckInStatistics>> {
  return request.get('/check-in/today')
}
