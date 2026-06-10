<template>
  <view class="container">
    <view class="card">
      <view class="title">我的加班单</view>
      
      <view v-if="overtimeList.length === 0" class="empty-state">
        <text>暂无加班记录</text>
      </view>
      
      <view v-else class="list">
        <view 
          v-for="item in overtimeList" 
          :key="item.id" 
          class="list-item"
          @click="handleItemClick(item)"
        >
          <view class="item-header">
            <text class="type-badge" :class="getTypeClass(item.overtimeType)">
              {{ getTypeLabel(item.overtimeType) }}
            </text>
            <text class="status" :class="getStatusClass(item.status)">
              {{ getStatusLabel(item.status) }}
            </text>
          </view>
          
          <view class="item-body">
            <view class="info-row">
              <text class="label">申请日期：</text>
              <text class="value">{{ formatDate(item.applyDate) }}</text>
            </view>
            <view class="info-row">
              <text class="label">加班时长：</text>
              <text class="value highlight">{{ item.actualHours }} 小时</text>
            </view>
            <view class="info-row">
              <text class="label">创建时间：</text>
              <text class="value">{{ formatDateTime(item.createTime) }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { request } from '@/utils/request.js'

const overtimeList = ref([])

const overtimeTypes = {
  WORKDAY: '工作日加班',
  WEEKEND: '周末加班',
  HOLIDAY: '法定节假日'
}

const statusMap = {
  DRAFT: '草稿',
  PENDING: '待审批',
  APPROVED: '已通过',
  REJECTED: '已拒绝'
}

const getTypeLabel = (type) => {
  return overtimeTypes[type] || type
}

const getTypeClass = (type) => {
  const classMap = {
    WORKDAY: 'workday',
    WEEKEND: 'weekend',
    HOLIDAY: 'holiday'
  }
  return classMap[type] || ''
}

const getStatusLabel = (status) => {
  return statusMap[status] || status
}

const getStatusClass = (status) => {
  const classMap = {
    DRAFT: 'draft',
    PENDING: 'pending',
    APPROVED: 'approved',
    REJECTED: 'rejected'
  }
  return classMap[status] || ''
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

const loadData = async () => {
  try {
    const res = await request({
      url: '/overtime/my',
      method: 'GET'
    })
    overtimeList.value = res || []
  } catch (e) {
    uni.showToast({
      title: '加载失败',
      icon: 'none'
    })
  }
}

const handleItemClick = (item) => {
  if (item.status === 'DRAFT') {
    uni.navigateTo({
      url: `/pages/overtime/apply?id=${item.id}`
    })
  } else {
    uni.navigateTo({
      url: `/pages/overtime/apply?id=${item.id}&view=true`
    })
  }
}

onMounted(() => {
  loadData()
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
}

.title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  text-align: center;
  margin-bottom: 30rpx;
}

.empty-state {
  text-align: center;
  padding: 80rpx 0;
  color: #999;
  font-size: 28rpx;
}

.list-item {
  background: #f8f9fa;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.type-badge {
  padding: 8rpx 20rpx;
  border-radius: 20rpx;
  font-size: 24rpx;
  color: #fff;
}

.type-badge.workday { background: #1890ff; }
.type-badge.weekend { background: #52c41a; }
.type-badge.holiday { background: #faad14; }

.status {
  font-size: 24rpx;
  padding: 8rpx 16rpx;
  border-radius: 20rpx;
}

.status.draft { background: #f5f5f5; color: #999; }
.status.pending { background: #e6f7ff; color: #1890ff; }
.status.approved { background: #f6ffed; color: #52c41a; }
.status.rejected { background: #fff2e8; color: #ff4d4f; }

.item-body {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.info-row {
  display: flex;
  align-items: center;
  font-size: 26rpx;
}

.info-row .label {
  color: #666;
  width: 140rpx;
}

.info-row .value {
  color: #333;
}

.info-row .value.highlight {
  color: #667eea;
  font-weight: bold;
  font-size: 32rpx;
}
</style>
