/**
 * 工时计算（仅用于表单实时预览与列表展示）。
 *
 * 规则与后端 com.overtime.system.util.WorkHoursCalculator 保持一致：
 * 不足 30 分钟向上取整到 0.5 小时；调休跨天时中间整天按 8 小时折算。
 * 落库以服务端计算结果为准，前端结果仅作参考。
 */

export const STANDARD_HOURS_PER_DAY = 8

const STEP_MINUTES = 30
const STEP_HOURS = 0.5

const pad = (value) => String(value).padStart(2, '0')

const toMinutes = (time) => {
  if (!time) return null
  const [hour, minute] = String(time).split(':').map(Number)
  if (Number.isNaN(hour) || Number.isNaN(minute)) return null
  return hour * 60 + minute
}

const roundUpToStep = (minutes) => Math.ceil(minutes / STEP_MINUTES) * STEP_HOURS

const dayDiff = (start, end) => {
  const startDate = start instanceof Date ? start : new Date(start)
  const endDate = end instanceof Date ? end : new Date(end)
  if (Number.isNaN(startDate.getTime()) || Number.isNaN(endDate.getTime())) return 1

  const oneDay = 24 * 60 * 60 * 1000
  const startUtc = Date.UTC(startDate.getFullYear(), startDate.getMonth(), startDate.getDate())
  const endUtc = Date.UTC(endDate.getFullYear(), endDate.getMonth(), endDate.getDate())
  return Math.round((endUtc - startUtc) / oneDay) + 1
}

/** 调休时长（小时） */
export const calcLeaveHours = ({ leaveDate, leaveDateEnd, startTime, endTime }) => {
  const start = toMinutes(startTime)
  const end = toMinutes(endTime)
  if (!leaveDate || start === null || end === null) return 0

  const days = dayDiff(leaveDate, leaveDateEnd || leaveDate)
  if (days <= 0) return 0

  const firstDay = Math.max(roundUpToStep(end - start), 0)
  if (days > 1) {
    return (days - 1) * STANDARD_HOURS_PER_DAY + firstDay
  }
  return firstDay
}

/** 加班时长（小时），支持跨天 */
export const calcOvertimeHours = ({ startTime, endTime }) => {
  if (!startTime || !endTime) return 0

  const start = new Date(String(startTime).replace(/-/g, '/'))
  const end = new Date(String(endTime).replace(/-/g, '/'))
  if (Number.isNaN(start.getTime()) || Number.isNaN(end.getTime())) return 0

  const minutes = (end.getTime() - start.getTime()) / 60000
  if (minutes <= 0) return 0
  return roundUpToStep(minutes)
}

/** 把小时数显示为「1日 2.5小时」这种更易读的形式 */
export const formatDuration = (hours) => {
  const value = Number(hours)
  if (!value || value <= 0) return '-'
  if (value < STANDARD_HOURS_PER_DAY) return `${value.toFixed(1)}小时`

  const days = Math.floor(value / STANDARD_HOURS_PER_DAY)
  const rest = value - days * STANDARD_HOURS_PER_DAY
  if (rest <= 0) return `${days}日`
  return `${days}日 ${rest.toFixed(1)}小时`
}

/** yyyy-MM-ddTHH:mm:ss，用于拼接加班起止时间 */
export const joinDateTime = (date, time) => {
  const dateValue = date instanceof Date ? date : new Date(String(date).replace(/-/g, '/'))
  if (!dateValue || Number.isNaN(dateValue.getTime()) || !time) return ''
  const day = `${dateValue.getFullYear()}-${pad(dateValue.getMonth() + 1)}-${pad(dateValue.getDate())}`
  return `${day}T${time}:00`
}
