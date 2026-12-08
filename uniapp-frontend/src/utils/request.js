/**
 * 统一请求封装。
 *
 * 后端返回体为 { code, message, data }，code === 0 表示成功。
 * 拦截器在这里完成解包，业务代码拿到的仍然是 data 本身，与改造前用法一致。
 * 身份令牌只通过 Authorization 头传递，不再携带 X-Employee-No 之类的自报身份信息。
 */

const BASE_URL = '/api'

const TOKEN_KEY = 'token'
const USER_KEY = 'userInfo'

const buildConfig = (options) => {
  const token = uni.getStorageSync(TOKEN_KEY)
  const header = {
    'Content-Type': 'application/json',
    ...options.header,
  }
  if (token) {
    header.Authorization = `Bearer ${token}`
  }
  return {
    url: `${BASE_URL}${options.url}`,
    method: options.method || 'GET',
    data: options.data,
    header,
    timeout: options.timeout || 30000,
  }
}

const clearSession = () => {
  uni.removeStorageSync(TOKEN_KEY)
  uni.removeStorageSync(USER_KEY)
}

/** 业务错误统一用 Error 承载 message 与 code，页面直接提示 e.message 即可 */
const failure = (message, code) => {
  const error = new Error(message)
  error.code = code
  return error
}

const handleResponse = (response) => {
  const { statusCode, data } = response
  const body = data && typeof data === 'object' ? data : {}
  const serverMessage = body.message

  if (statusCode === 401) {
    clearSession()
    uni.showToast({ title: '登录已过期，请重新登录', icon: 'none' })
    uni.reLaunch({ url: '/pages/login/login' })
    throw failure('登录已过期', 401)
  }

  if (statusCode >= 500) {
    throw failure(serverMessage || '服务器错误，请稍后重试', statusCode)
  }

  if (statusCode >= 400) {
    throw failure(serverMessage || '请求失败', statusCode)
  }

  // 兼容未包装的返回体
  if (body.code === undefined) {
    return data
  }

  if (body.code !== 0) {
    throw failure(body.message || '操作失败', body.code)
  }

  return body.data
}

export const request = (options) =>
  new Promise((resolve, reject) => {
    uni.request({
      ...buildConfig(options),
      success: (res) => {
        try {
          resolve(handleResponse(res))
        } catch (error) {
          reject(error)
        }
      },
      fail: () => {
        uni.showToast({ title: '网络错误，请检查网络连接', icon: 'none' })
        reject(failure('网络错误，请检查网络连接', 0))
      },
    })
  })

export const get = (url, params = {}) => request({ url, method: 'GET', data: params })
export const post = (url, data = {}) => request({ url, method: 'POST', data })
export const put = (url, data = {}) => request({ url, method: 'PUT', data })
export const del = (url, data = {}) => request({ url, method: 'DELETE', data })
