/**
 * 日期处理。改造前每个页面各写一遍 formatDate/formatDateTime，且对
 * "2026-12-08" 这类纯日期字符串依赖 new Date() 的 UTC 解析，跨时区会差一天。
 * 这里统一按本地时间解析，全项目共用。
 */

const DATE_ONLY = /^(\d{4})-(\d{1,2})-(\d{1,2})$/

const pad = (value) => String(value).padStart(2, '0')

/** 解析为本地 Date，纯日期字符串按本地零点处理 */
export const parseDate = (value) => {
  if (!value) return null
  if (value instanceof Date) return value

  const text = String(value).trim()
  const matched = DATE_ONLY.exec(text)
  if (matched) {
    return new Date(Number(matched[1]), Number(matched[2]) - 1, Number(matched[3]))
  }

  const date = new Date(text.replace(/-/g, '/'))
  return Number.isNaN(date.getTime()) ? null : date
}

/** yyyy-MM-dd */
export const formatDate = (value) => {
  const date = parseDate(value)
  if (!date) return ''
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

/** yyyy-MM-dd HH:mm */
export const formatDateTime = (value) => {
  const date = parseDate(value)
  if (!date) return ''
  return `${formatDate(date)} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

/** HH:mm */
export const formatTime = (value) => {
  const date = parseDate(value)
  if (!date) return ''
  return `${pad(date.getHours())}:${pad(date.getMinutes())}`
}

/** 提交给后端的日期参数统一为 yyyy-MM-dd */
export const toDateParam = (value) => formatDate(value)

/** 提交给后端的日期时间参数统一为 yyyy-MM-ddTHH:mm:ss */
export const toDateTimeParam = (value) => {
  const date = parseDate(value)
  if (!date) return ''
  return `${formatDate(date)}T${pad(date.getHours())}:${pad(date.getMinutes())}:00`
}

/** 取某天的 0 点，用于按天比较 */
export const startOfDay = (value) => {
  const date = parseDate(value)
  if (!date) return null
  return new Date(date.getFullYear(), date.getMonth(), date.getDate())
}
