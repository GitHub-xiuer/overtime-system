<template>
  <view class="login-container">
    <view class="login-header">
      <view class="logo">⏰</view>
      <text class="title">加班调休申请系统</text>
    </view>

    <view class="login-form">
      <view class="form-item">
        <text class="label">工号</text>
        <input
          class="input"
          v-model="formData.employeeNo"
          placeholder="请输入工号"
          :disabled="loading"
        />
      </view>

      <view class="form-item">
        <text class="label">密码</text>
        <input
          class="input"
          v-model="formData.password"
          type="password"
          placeholder="请输入密码"
          :disabled="loading"
        />
      </view>

      <button class="login-btn" :disabled="loading" @click="handleLogin">
        {{ loading ? '登录中...' : '登录' }}
      </button>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from '@/stores/user.js'
import { request } from '@/utils/request.js'

const userStore = useUserStore()
const loading = ref(false)

const formData = ref({
  employeeNo: '',
  password: '',
})

const handleLogin = async () => {
  if (!formData.value.employeeNo || !formData.value.password) {
    uni.showToast({
      title: '请输入工号和密码',
      icon: 'none',
    })
    return
  }

  loading.value = true
  try {
    const res = await request({
      url: '/auth/login',
      method: 'POST',
      data: {
        employeeNo: formData.value.employeeNo,
        password: formData.value.password,
      },
    })

    userStore.token = res.token
    userStore.userInfo = res.user
    uni.setStorageSync('token', res.token)
    uni.setStorageSync('userInfo', res.user)

    uni.showToast({
      title: '登录成功',
      icon: 'success',
    })

    setTimeout(() => {
      uni.redirectTo({
        url: '/pages/index/index',
      })
    }, 1000)
  } catch (e) {
    uni.showToast({
      title: e.message || '登录失败',
      icon: 'none',
    })
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 40rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.login-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40rpx 0;
  color: #fff;
}

.logo {
  width: 140rpx;
  height: 140rpx;
  font-size: 80rpx;
  margin-bottom: 30rpx;
}

.title {
  font-size: 44rpx;
  font-weight: bold;
}

.login-form {
  background: #fff;
  border-radius: 24rpx;
  padding: 50rpx 40rpx;
  width: 100%;
  max-width: 600rpx;
}

.form-item {
  margin-bottom: 30rpx;
}

.label {
  display: block;
  font-size: 28rpx;
  color: #333;
  margin-bottom: 12rpx;
  font-weight: 500;
}

.input {
  width: 100%;
  height: 90rpx;
  padding: 0 24rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  font-size: 28rpx;
  box-sizing: border-box;
}

.input:focus {
  border-color: #667eea;
}

.login-btn {
  width: 100%;
  height: 90rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 12rpx;
  font-size: 32rpx;
  font-weight: bold;
  margin-top: 20rpx;
}

.login-btn:disabled {
  opacity: 0.6;
}

.login-btn::after {
  border: none;
}
</style>
