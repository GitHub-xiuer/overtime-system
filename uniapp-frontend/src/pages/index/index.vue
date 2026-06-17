<template>
  <view class="container">
    <view class="card user-card" v-if="userStore.userInfo">
      <view class="user-info">
        <view class="avatar">{{ userStore.userInfo.name?.charAt(0) || '?' }}</view>
        <view class="user-detail">
          <text class="user-name">{{ userStore.userInfo.name }}</text>
          <text class="user-dept">{{ userStore.userInfo.department }}</text>
          <text class="user-role">{{ getRoleLabel(userStore.userInfo.role) }}</text>
        </view>
      </view>
      <button class="logout-btn" @click="handleLogout">退出登录</button>
    </view>

    <view class="card action-card" v-if="userStore.userInfo">
      <view class="section-title">业务申请</view>
      <view class="action-grid four-column">
        <view class="action-item" @click="goToOvertime">
          <view class="action-icon overtime">⏰</view>
          <text class="action-text">加班申请表</text>
        </view>
        <view class="action-item" @click="goToLeave">
          <view class="action-icon leave">🏖️</view>
          <text class="action-text">调休申请表</text>
        </view>
        <view class="action-item" @click="goToMyOvertime">
          <view class="action-icon my-overtime">📋</view>
          <text class="action-text">我的加班单</text>
        </view>
        <view class="action-item" @click="goToMyLeave">
          <view class="action-icon my-leave">🗂️</view>
          <text class="action-text">我的调休单</text>
        </view>
      </view>
    </view>

    <view class="card action-card" v-if="userStore.userInfo && userStore.userInfo.role === 'ADMIN'">
      <view class="section-title">账号管理</view>
      <view class="action-grid one-column">
        <view class="action-item" @click="goToAdminUsers">
          <view class="action-icon user-management">👥</view>
          <text class="action-text">用户管理</text>
        </view>
      </view>
    </view>

    <view class="card action-card" v-if="userStore.userInfo && (userStore.userInfo.role === 'LEADER' || userStore.userInfo.role === 'HR')">
      <view class="section-title">审批管理</view>
      <view class="action-grid two-column">
        <view class="action-item" @click="goToPendingList">
          <view class="action-icon approval">✅</view>
          <text class="action-text">待审批</text>
        </view>
        <view class="action-item" @click="goToApprovedList">
          <view class="action-icon list">📋</view>
          <text class="action-text">审批记录</text>
        </view>
      </view>
    </view>

    <view class="card recent-card" v-if="userStore.userInfo">
      <view class="section-title">最近申请</view>
      <view v-if="recentApplications.length === 0" class="empty-state">
        <text>暂无申请记录</text>
      </view>
      <view v-else class="recent-list">
        <view
          v-for="item in recentApplications"
          :key="item.type + '-' + item.id"
          class="recent-item"
          @click="viewApplication(item)"
        >
          <view class="recent-header">
            <text class="recent-type" :class="item.type === 'overtime' ? 'type-overtime' : 'type-leave'">
              {{ item.type === 'overtime' ? '加班' : '调休' }}
            </text>
            <text class="recent-status status-pending">待审批</text>
          </view>
          <view class="recent-body">
            <view class="recent-info">
              <text class="label">申请日期：</text>
              <text class="value">{{ formatDate(item.applyDate) }}</text>
            </view>
            <view class="recent-info">
              <text class="label">时长：</text>
              <text class="value highlight">{{ item.actualHours || item.hours || 0 }} 小时</text>
            </view>
            <view class="recent-info">
              <text class="label">提交时间：</text>
              <text class="value">{{ formatDateTime(item.createTime) }}</text>
            </view>
          </view>
          <view class="recent-arrow">›</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user.js'
import { request } from '@/utils/request.js'

const userStore = useUserStore()
const recentApplications = ref([])

const getRoleLabel = (role) => {
  const roleMap = {
    EMPLOYEE: '普通员工',
    LEADER: '审核人员',
    HR: 'HR',
    ADMIN: '管理员',
  }
  return roleMap[role] || role
}

const goToLogin = () => {
  uni.redirectTo({
    url: '/pages/login/login',
  })
}

const goToOvertime = () => {
  uni.navigateTo({
    url: '/pages/overtime/apply',
  })
}

const goToMyOvertime = () => {
  uni.navigateTo({
    url: '/pages/overtime/my-overtime',
  })
}

const goToLeave = () => {
  uni.navigateTo({ url: '/pages/leave/leave-apply' })
}

const goToMyLeave = () => {
  uni.navigateTo({ url: '/pages/leave/my-leave' })
}

const goToPendingList = () => {
  uni.navigateTo({
    url: '/pages/overtime/pending',
  })
}

const goToApprovedList = () => {
  uni.navigateTo({
    url: '/pages/overtime/approved',
  })
}

const goToAdminUsers = () => {
  uni.navigateTo({
    url: '/pages/admin/users',
  })
}

const handleLogout = () => {
  uni.showModal({
    title: '提示',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        userStore.token = ''
        userStore.userInfo = null
        uni.removeStorageSync('token')
        uni.removeStorageSync('userInfo')
        uni.showToast({
          title: '已退出',
          icon: 'success',
        })
        setTimeout(() => {
          goToLogin()
        }, 1000)
      }
    },
  })
}

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${(d.getMonth() + 1).toString().padStart(2, '0')}-${d.getDate().toString().padStart(2, '0')}`
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  const d = new Date(dateTime)
  return `${formatDate(d)} ${d.getHours().toString().padStart(2, '0')}:${d.getMinutes().toString().padStart(2, '0')}`
}

const viewApplication = (item) => {
  if (item.type === 'overtime') {
    uni.navigateTo({ url: `/pages/overtime/detail?id=${item.id}` })
  } else {
    uni.navigateTo({ url: `/pages/leave/leave-detail?id=${item.id}` })
  }
}

const loadRecentApplications = async () => {
  try {
    const [overtimeList, leaveList] = await Promise.all([
      request({ url: '/overtime/my', method: 'GET' }).catch(() => []),
      request({ url: '/leave/my', method: 'GET' }).catch(() => [])
    ])

    const merged = []
    ;(overtimeList || []).forEach((it) => {
      if (it.status === 'PENDING') merged.push({ ...it, type: 'overtime' })
    })
    ;(leaveList || []).forEach((it) => {
      if (it.status === 'PENDING') merged.push({ ...it, type: 'leave' })
    })
    merged.sort((a, b) => {
      const ta = new Date(a.createTime || a.applyDate || 0).getTime()
      const tb = new Date(b.createTime || b.applyDate || 0).getTime()
      return tb - ta
    })
    recentApplications.value = merged
  } catch (e) {
    console.error('加载最近申请失败', e)
  }
}

onMounted(() => {
  const token = uni.getStorageSync('token')
  const userInfo = uni.getStorageSync('userInfo')

  if (token && userInfo) {
    userStore.token = token
    userStore.userInfo = userInfo
    loadRecentApplications()
  } else {
    goToLogin()
  }
})
</script>

<style scoped>
.container {
  padding: 20rpx;
}

.card {
  background: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
}

.user-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
}

.avatar {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 48rpx;
  font-weight: bold;
  margin-right: 24rpx;
}

.user-detail {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 36rpx;
  font-weight: bold;
  margin-bottom: 8rpx;
}

.user-dept {
  font-size: 26rpx;
  opacity: 0.9;
  margin-bottom: 6rpx;
}

.user-role {
  font-size: 24rpx;
  background: rgba(255, 255, 255, 0.3);
  padding: 4rpx 16rpx;
  border-radius: 20rpx;
  width: fit-content;
}

.logout-btn {
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
  border: 2rpx solid rgba(255, 255, 255, 0.4);
  border-radius: 40rpx;
  padding: 16rpx 32rpx;
  font-size: 26rpx;
}

.logout-btn::after { border: none; }

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 24rpx;
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20rpx;
}

.action-grid.two-column {
  grid-template-columns: repeat(2, 1fr);
}

.action-grid.one-column {
  grid-template-columns: repeat(1, 1fr);
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30rpx 0;
  background: #f8f9fa;
  border-radius: 16rpx;
}

.action-icon {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 48rpx;
  margin-bottom: 16rpx;
}

.action-icon.overtime { background: #e6f7ff; }
.action-icon.leave { background: #f6ffed; }
.action-icon.my-overtime { background: #fff7e6; }
.action-icon.my-leave { background: #f9f0ff; }
.action-icon.list { background: #f9f0ff; }
.action-icon.approval { background: #fff7e6; }
.action-icon.user-management { background: #e6f7ff; }

.action-text {
  font-size: 24rpx;
  color: #333;
  font-weight: 500;
  text-align: center;
}

.empty-state {
  text-align: center;
  padding: 60rpx 0;
  color: #999;
  font-size: 28rpx;
}

.recent-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.recent-item {
  background: #f8f9fa;
  border-radius: 16rpx;
  padding: 24rpx;
  position: relative;
}

.recent-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.recent-type {
  font-size: 24rpx;
  padding: 6rpx 20rpx;
  border-radius: 20rpx;
  color: #fff;
}

.type-overtime { background: #1890ff; }
.type-leave { background: #52c41a; }

.recent-status {
  font-size: 24rpx;
  padding: 6rpx 16rpx;
  border-radius: 20rpx;
}

.status-pending { background: #fff7e6; color: #fa8c16; }

.recent-body {
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.recent-info {
  display: flex;
  align-items: center;
  font-size: 26rpx;
}

.recent-info .label {
  color: #666;
  width: 140rpx;
}

.recent-info .value {
  color: #333;
}

.recent-info .value.highlight {
  color: #667eea;
  font-weight: bold;
}

.recent-arrow {
  position: absolute;
  right: 24rpx;
  top: 50%;
  transform: translateY(-50%);
  font-size: 40rpx;
  color: #ccc;
}
</style>
