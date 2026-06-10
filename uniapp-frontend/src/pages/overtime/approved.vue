<template>
  <view class="container">
    <view class="card">
      <view class="title">审批记录</view>

      <view v-if="approvedList.length === 0" class="empty-state"><text>暂无审批记录</text></view>

      <view v-else class="list">
        <view v-for="item in approvedList" :key="item._type + '-' + item.id" class="list-item" @click="viewDetail(item)">
          <view class="item-header">
            <text class="type-badge" :class="item._type === 'overtime' ? 'type-overtime' : 'type-leave'">
              {{ item._type === 'overtime' ? getOvertimeTypeLabel(item.overtimeType) : '调休' }}
            </text>
            <text class="status approved">已审批</text>
          </view>
          <view class="item-body">
            <view class="info-row"><text class="label">申请人：</text><text class="value">{{ item.applicantName }}</text></view>
            <view class="info-row"><text class="label">申请日期：</text><text class="value">{{ formatDate(item.applyDate) }}</text></view>
            <view class="info-row"><text class="label">{{ item._type === 'overtime' ? '加班时长：' : '调休时长：' }}</text><text class="value highlight">{{ item.actualHours || item.hours || 0 }} 小时</text></view>
            <view class="info-row"><text class="label">审批人：</text><text class="value">{{ item.approverName }}</text></view>
            <view class="info-row"><text class="label">审批时间：</text><text class="value">{{ formatDateTime(item.approveTime) }}</text></view>
          </view>
          <view class="item-footer">
            <button class="btn-print" @click.stop="goToPrint(item)">打印</button>
          </view>
          <view class="item-arrow">›</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { request } from '@/utils/request.js'

const approvedList = ref([])

const getOvertimeTypeLabel = (type) => { const m = { WORKDAY: '工作日加班', WEEKEND: '周末加班', HOLIDAY: '法定节假日' }; return m[type] || '加班' }
const formatDate = (date) => { if (!date) return ''; const d = new Date(date); return `${d.getFullYear()}-${(d.getMonth()+1).toString().padStart(2,'0')}-${d.getDate().toString().padStart(2,'0')}` }
const formatDateTime = (dt) => { if (!dt) return ''; const d = new Date(dt); return `${formatDate(d)} ${d.getHours().toString().padStart(2,'0')}:${d.getMinutes().toString().padStart(2,'0')}` }

const viewDetail = (item) => {
  if (item._type === 'overtime') uni.navigateTo({ url: `/pages/overtime/approve?id=${item.id}` })
  else uni.navigateTo({ url: `/pages/leave/leave-approve?id=${item.id}` })
}
const goToPrint = (item) => {
  if (item._type === 'overtime') uni.navigateTo({ url: `/pages/overtime/print?id=${item.id}` })
  else uni.navigateTo({ url: `/pages/leave/leave-print?id=${item.id}` })
}

const loadData = async () => {
  try {
    const [overtimeRes, leaveRes] = await Promise.all([
      request({ url: '/overtime/approved', method: 'GET' }).catch(() => []),
      request({ url: '/leave/approved', method: 'GET' }).catch(() => [])
    ])
    const merged = []
    ;(overtimeRes || []).forEach(i => merged.push({ ...i, _type: 'overtime' }))
    ;(leaveRes || []).forEach(i => merged.push({ ...i, _type: 'leave' }))
    merged.sort((a, b) => new Date(b.approveTime || 0) - new Date(a.approveTime || 0))
    approvedList.value = merged
  } catch (e) { uni.showToast({ title: '加载失败', icon: 'none' }) }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.container { padding: 20rpx; }
.card { background: #fff; border-radius: 20rpx; padding: 30rpx; }
.title { font-size: 36rpx; font-weight: bold; color: #333; text-align: center; margin-bottom: 30rpx; }
.empty-state { text-align: center; padding: 80rpx 0; color: #999; font-size: 28rpx; }
.list-item { background: #f8f9fa; border-radius: 16rpx; padding: 24rpx; margin-bottom: 20rpx; position: relative; }
.item-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx; }
.type-badge { padding: 8rpx 20rpx; border-radius: 20rpx; font-size: 24rpx; color: #fff; }
.type-badge.type-overtime { background: #1890ff; }
.type-badge.type-leave { background: #52c41a; }
.status { font-size: 24rpx; padding: 8rpx 16rpx; border-radius: 20rpx; }
.status.approved { background: #f6ffed; color: #52c41a; }
.item-body { display: flex; flex-direction: column; gap: 12rpx; }
.info-row { display: flex; align-items: center; font-size: 26rpx; }
.info-row .label { color: #666; width: 140rpx; }
.info-row .value { color: #333; }
.info-row .value.highlight { color: #667eea; font-weight: bold; font-size: 32rpx; }
.item-footer { margin-top: 16rpx; display: flex; justify-content: flex-end; }
.btn-print { width: 140rpx; height: 60rpx; line-height: 60rpx; font-size: 24rpx; background: #667eea; color: #fff; border-radius: 30rpx; }
.btn-print::after { border: none; }
.item-arrow { position: absolute; right: 24rpx; top: 50%; transform: translateY(-50%); font-size: 40rpx; color: #ccc; }
</style>