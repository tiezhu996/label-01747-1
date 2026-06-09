export enum CheckInStatus {
  CHECKED_IN = 'CHECKED_IN',
  CHECKED_OUT = 'CHECKED_OUT'
}

export const CHECKIN_STATUS_LABEL: Record<CheckInStatus, string> = {
  [CheckInStatus.CHECKED_IN]: '在园',
  [CheckInStatus.CHECKED_OUT]: '已出园'
}

export const CHECKIN_STATUS_TAG_TYPE: Record<CheckInStatus, string> = {
  [CheckInStatus.CHECKED_IN]: 'success',
  [CheckInStatus.CHECKED_OUT]: 'info'
}

export function getCheckInStatusLabel(status: string): string {
  return CHECKIN_STATUS_LABEL[status as CheckInStatus] ?? status
}

export function getCheckInStatusTagType(status: string): string {
  return CHECKIN_STATUS_TAG_TYPE[status as CheckInStatus] ?? 'info'
}
