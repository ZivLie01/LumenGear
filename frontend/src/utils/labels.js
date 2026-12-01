export const roleLabel = {
  BORROWER: '借用人',
  STAFF: '器材管理员',
  ADMIN: '管理员'
}

export const gearStatusLabel = {
  AVAILABLE: '在库',
  RESERVED: '已预约',
  CHECKED_OUT: '借出',
  DAMAGED: '损坏待修',
  RETIRED: '停用'
}

export const requestStatusLabel = {
  PENDING: '待审核',
  APPROVED: '待领用',
  REJECTED: '已驳回',
  CANCELLED: '已取消',
  CHECKED_OUT: '已领用',
  OVERDUE: '已逾期',
  RETURNED: '已归还'
}

export const accessoryTypeLabel = {
  LENS: '镜头',
  BATTERY: '电池',
  MEMORY_CARD: '存储卡',
  OTHER: '其他'
}

export const conditionLabel = {
  GOOD: '完好',
  DAMAGED: '损坏'
}

export const severityLabel = {
  MINOR: '轻微',
  MAJOR: '严重'
}

export const reminderStatusLabel = {
  OPEN: '待确认',
  ACKNOWLEDGED: '已确认'
}

export function gearTagType(status) {
  return {
    AVAILABLE: 'success',
    RESERVED: 'warning',
    CHECKED_OUT: 'primary',
    DAMAGED: 'danger',
    RETIRED: 'info'
  }[status] || 'info'
}

export function requestTagType(status) {
  return {
    PENDING: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger',
    CANCELLED: 'info',
    CHECKED_OUT: 'primary',
    OVERDUE: 'danger',
    RETURNED: 'success'
  }[status] || 'info'
}
