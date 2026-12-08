/**
 * 业务字典与常量。
 * 改造前同样的加班类型、请假类型、状态文案在 5 个页面里各写了一份，此处统一维护。
 */

/** 公司默认调休地点，可通过环境变量或后端下发替换 */
export const DEFAULT_LOCATION = '广州'

export const OVERTIME_TYPES = [
  { value: 'WORKDAY', label: '工作日加班' },
  { value: 'WEEKEND', label: '周末加班' },
  { value: 'HOLIDAY', label: '法定节假日' }
]

export const OVERTIME_TYPE_LABELS = OVERTIME_TYPES.reduce((acc, item) => {
  acc[item.value] = item.label
  return acc
}, {})

export const LEAVE_TYPE_LABELS = {
  ANNUAL: '年休假',
  SICK: '事假',
  MARRIAGE: '婚假',
  MATERNITY: '产假',
  PATERNITY: '陪产假',
  CARING: '护理假',
  FUNERAL: '丧假',
  OVERTIME_COMPENSATE: '调休'
}

export const STATUS_LABELS = {
  DRAFT: '草稿',
  PENDING: '待审批',
  APPROVED: '已通过',
  REJECTED: '已驳回'
}

export const ROLE_LABELS = {
  EMPLOYEE: '普通员工',
  LEADER: '审核人员',
  HR: 'HR',
  ADMIN: '管理员'
}

export const getOvertimeTypeLabel = (type) => OVERTIME_TYPE_LABELS[type] || type || '加班'

export const getLeaveTypeLabel = (type) => LEAVE_TYPE_LABELS[type] || '调休'

export const getStatusLabel = (status) => STATUS_LABELS[status] || status || '未知'

export const getRoleLabel = (role) => ROLE_LABELS[role] || role
