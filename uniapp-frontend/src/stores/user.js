/**
 * 用户状态管理（Pinia Store）。
 *
 * 改造点：删除了调用 /auth/wx-login 的 login()，该接口后端并不存在，属于无效代码；
 * 登录态统一通过 setSession 写入，避免各页面各自操作 storage 导致状态不一致。
 */
import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

const TOKEN_KEY = 'token'
const USER_KEY = 'userInfo'

export const useUserStore = defineStore('user', () => {
  const token = ref(uni.getStorageSync(TOKEN_KEY) || '')
  const userInfo = ref(uni.getStorageSync(USER_KEY) || null)

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')
  const isLeader = computed(() => ['LEADER', 'HR', 'ADMIN'].includes(userInfo.value?.role))
  const isHR = computed(() => ['HR', 'ADMIN'].includes(userInfo.value?.role))

  /** 登录成功后统一写入内存与本地存储 */
  const setSession = (session) => {
    const nextToken = session?.token || ''
    const nextUser = session?.user || null
    token.value = nextToken
    userInfo.value = nextUser
    if (nextToken) {
      uni.setStorageSync(TOKEN_KEY, nextToken)
    }
    if (nextUser) {
      uni.setStorageSync(USER_KEY, nextUser)
    }
  }

  /** 页面刷新时从本地存储恢复登录态 */
  const restoreSession = () => {
    token.value = uni.getStorageSync(TOKEN_KEY) || ''
    userInfo.value = uni.getStorageSync(USER_KEY) || null
    return isLoggedIn.value
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    uni.removeStorageSync(TOKEN_KEY)
    uni.removeStorageSync(USER_KEY)
    uni.reLaunch({ url: '/pages/login/login' })
  }

  const updateUserInfo = (info) => {
    userInfo.value = { ...userInfo.value, ...info }
    uni.setStorageSync(USER_KEY, userInfo.value)
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    isLeader,
    isHR,
    setSession,
    restoreSession,
    logout,
    updateUserInfo,
  }
})
