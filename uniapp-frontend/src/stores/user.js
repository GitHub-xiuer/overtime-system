/**
 * 用户状态管理 (Pinia Store)
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { post } from '@/utils/request.js'

export const useUserStore = defineStore('user', () => {
  // State
  const token = ref(uni.getStorageSync('token') || '')
  const userInfo = ref(uni.getStorageSync('userInfo') || null)
  const isLoggedIn = computed(() => !!token.value)

  // Actions
  const login = async (code) => {
    try {
      const res = await post('/auth/wx-login', { code })
      
      token.value = res.token
      userInfo.value = res.user
      
      uni.setStorageSync('token', res.token)
      uni.setStorageSync('userInfo', res.user)
      
      return res
    } catch (error) {
      console.error('登录失败:', error)
      throw error
    }
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    uni.removeStorageSync('token')
    uni.removeStorageSync('userInfo')
    uni.reLaunch({ url: '/pages/login/login' })
  }

  const updateUserInfo = (info) => {
    userInfo.value = { ...userInfo.value, ...info }
    uni.setStorageSync('userInfo', userInfo.value)
  }

  // 角色判断
  const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')
  const isLeader = computed(() => ['LEADER', 'HR', 'ADMIN'].includes(userInfo.value?.role))
  const isHR = computed(() => ['HR', 'ADMIN'].includes(userInfo.value?.role))

  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    isLeader,
    isHR,
    login,
    logout,
    updateUserInfo,
  }
})
