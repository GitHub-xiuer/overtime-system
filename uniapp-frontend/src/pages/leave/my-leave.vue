<template>
  <view class="container">
    <view class="card">
      <view class="title">我的调休单</view>
      <view v-if="leaveList.length === 0" class="empty-state"><text>暂无调休记录</text></view>
      <view v-else class="list">
        <view v-for="item in leaveList" :key="item.id" class="list-item" @click="onItemClick(item)">
          <view class="item-header">
            <text class="item-type">调休</text>
            <text class="item-status" :class="'status-' + (item.status || '').toLowerCase()">{{ getStatusLabel(item.status) }}</text>
          </view>
          <view class="item-body">
            <view class="info-row"><text class="label">申请日期：</text><text class="value">{{ formatDate(item.applyDate) }}</text></view>
            <view class="info-row"><text class="label">调休日期：</text><text class="value">{{ formatDate(item.leaveDate) }}</text></view>
            <view class="info-row"><text class="label">调休时长：</text><text class="value highlight">{{ item.actualHours || item.hours || 0 }} 小时</text></view>
            <view class="info-row" v-if="item.startTime || item.endTime"><text class="label">时间：</text><text class="value">{{ item.startTime || '-' }} - {{ item.endTime || '-' }}</text></view>
            <view class="info-row" v-if="item.reason"><text class="label">原因：</text><text class="value">{{ item.reason }}</text></view>
            <view class="info-row"><text class="label">提交时间：</text><text class="value">{{ formatDateTime(item.createTime) }}</text></view>
          </view>
          <view class="item-arrow">›</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { request } from '@/utils/request.js'

const leaveList = ref([])

function formatDate(date) { if (!date) return ''; const d = new Date(date); return `${d.getFullYear()}-${(d.getMonth() + 1).toString().padStart(2, '0')}-${d.getDate().toString().padStart(2, '0')}` }
function formatDateTime(dt) { if (!dt) return ''; const d = new Date(dt); return `${formatDate(d)} ${d.getHours().toString().padStart(2, '0')}:${d.getMinutes().toString().padStart(2, '0')}` }
function getStatusLabel(s) { const m = { DRAFT: '草稿', PENDING: '待审批', APPROVED: '已通过', REJECTED: '已拒绝' }; return m[s] || s || '未知' }
function onItemClick(item) { if (item.status === 'DRAFT') uni.navigateTo({ url: `/pages/leave/leave-apply?id=${item.id}` }); else uni.navigateTo({ url: `/pages/leave/leave-detail?id=${item.id}` }) }

async function loadData() {
  try {
    uni.showLoading({ title: '加载中...' })
    const data = await request({ url: '/leave/my', method: 'GET' })
    uni.hideLoading()
    leaveList.value = (data || []).sort((a, b) => new Date(b.createTime || b.applyDate || 0) - new Date(a.createTime || a.applyDate || 0))
  } catch (e) {
    uni.hideLoading()
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
}

onMounted(() => { loadData() })
onShow(() => { loadData() })
</script>

<style scoped>
.container { padding: 20rpx; min-height: 100vh; background: #f5f7fa; }
.card { background: #fff; border-radius: 20rpx; padding: 30rpx; }
.title { font-size: 36rpx; font-weight: bold; color: #333; text-align: center; margin-bottom: 30rpx; }
.empty-state { text-align: center; padding: 120rpx 0; color: #999; font-size: 28rpx; }
.list { display: flex; flex-direction: column; gap: 20rpx; }
.list-item { background: #f8f9fa; border-radius: 16rpx; padding: 24rpx; position: relative; }
.item-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx; }
.item-type { font-size: 24rpx; padding: 6rpx 20rpx; border-radius: 20rpx; color: #fff; background: #52c41a; }
.item-status { font-size: 24rpx; padding: 6rpx 16rpx; border-radius: 20rpx; }
.item-status.status-draft { background: #e6f7ff; color: #1890ff; }
.item-status.status-pending { background: #fff7e6; color: #fa8c16; }
.item-status.status-approved { background: #f6ffed; color: #52c41a; }
.item-status.status-rejected { background: #fff1f0; color: #f5222d; }
.item-body { display: flex; flex-direction: column; gap: 10rpx; }
.info-row { display: flex; align-items: flex-start; font-size: 26rpx; }
.info-row .label { color: #666; width: 160rpx; flex-shrink: 0; }
.info-row .value { color: #333; flex: 1; }
.info-row .value.highlight { color: #667eea; font-weight: bold; }
.item-arrow { position: absolute; right: 24rpx; top: 50%; transform: translateY(-50%); font-size: 40rpx; color: #ccc; }
</style>