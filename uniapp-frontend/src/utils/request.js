const BASE_URL = '/api'

const requestInterceptor = (options) => {
  const token = uni.getStorageSync('token')
  const userInfo = uni.getStorageSync('userInfo')
  
  options.header = {
    ...options.header,
    'Content-Type': 'application/json',
  }
  
  if (token) {
    options.header.Authorization = `Bearer ${token}`
  }
  
  if (userInfo && userInfo.employeeNo) {
    options.header['X-Employee-No'] = userInfo.employeeNo
  }
  
  return options
}

const responseInterceptor = (response) => {
  const { statusCode, data } = response
  
  if (statusCode >= 500) {
    uni.showToast({ title: '服务器错误，请稍后重试', icon: 'none' })
    return Promise.reject(new Error('Server Error'))
  }
  
  if (statusCode === 401) {
    uni.removeStorageSync('token')
    uni.removeStorageSync('userInfo')
    uni.reLaunch({ url: '/pages/login/login' })
    return Promise.reject(new Error('Unauthorized'))
  }
  
  if (statusCode === 403) {
    uni.showToast({ title: '没有权限', icon: 'none' })
    return Promise.reject(new Error('Forbidden'))
  }
  
  if (statusCode >= 400) {
    uni.showToast({ title: data.message || '请求错误', icon: 'none' })
    return Promise.reject(new Error(data.message || 'Request Error'))
  }
  
  return data
}

export const request = (options) => {
  return new Promise((resolve, reject) => {
    const config = requestInterceptor({
      url: `${BASE_URL}${options.url}`,
      method: options.method || 'GET',
      data: options.data,
      header: options.header || {},
      timeout: options.timeout || 30000,
    })
    
    uni.request({
      ...config,
      success: (res) => {
        try {
          const data = responseInterceptor(res)
          resolve(data)
        } catch (error) {
          reject(error)
        }
      },
      fail: (err) => {
        uni.showToast({ title: '网络错误，请检查网络连接', icon: 'none' })
        reject(err)
      },
    })
  })
}

export const get = (url, params = {}) => request({ url, method: 'GET', data: params })
export const post = (url, data = {}) => request({ url, method: 'POST', data })
export const put = (url, data = {}) => request({ url, method: 'PUT', data })
export const del = (url, data = {}) => request({ url, method: 'DELETE', data })
