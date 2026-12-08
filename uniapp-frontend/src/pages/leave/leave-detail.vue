<template>
  <view class="container">
    <view class="card">
      <view class="title">调休申请详情</view>

      <view v-if="detail">
        <view class="status-badge" :class="'status-' + (detail.status || '').toLowerCase()">
          {{ getStatusLabel(detail.status) }}
        </view>

        <view class="info-section">
          <view class="info-row"><text class="label">姓名</text><text class="value">{{ detail.name || detail.applicantName }}</text></view>
          <view class="info-row"><text class="label">所在部门</text><text class="value">{{ detail.department }}</text></view>
          <view class="info-row"><text class="label">联系方式</text><text class="value">{{ detail.contact }}</text></view>
          <view class="info-row"><text class="label">请假类型</text><view class="type-tag">{{ getLeaveTypeLabel(detail.leaveType) }}</view></view>
          <view class="info-row" v-if="detail.location"><text class="label">调休地点</text><text class="value">{{ detail.location }}</text></view>
          <view class="info-row"><text class="label">申请日期</text><text class="value">{{ formatDate(detail.applyDate) }}</text></view>
          <view class="info-row"><text class="label">请假日期</text><text class="value">{{ formatDate(detail.leaveDate) }} 至 {{ formatDate(detail.leaveDateEnd) }}</text></view>
          <view class="info-row"><text class="label">具体时间</text><text class="value">{{ detail.startTime || '-' }} 至 {{ detail.endTime || '-' }}</text></view>
          <view class="info-row"><text class="label">请假时长</text><text class="value highlight">{{ calculatedDuration }}</text></view>
          <view class="info-row"><text class="label">事由</text><text class="value reason">{{ detail.reason }}</text></view>
          <view class="info-row"><text class="label">工作代理人</text><text class="value">{{ detail.workAgent }}</text></view>
          <view class="info-row"><text class="label">联系电话</text><text class="value">{{ detail.phone }}</text></view>
          <view class="info-row" v-if="detail.remark"><text class="label">备注</text><text class="value">{{ detail.remark }}</text></view>
          <view class="info-row"><text class="label">提交时间</text><text class="value">{{ formatDateTime(detail.createTime) }}</text></view>
        </view>

        <view class="approval-section" v-if="detail.status === 'APPROVED'">
          <view class="section-divider"></view>
          <view class="approved-badge">已审批</view>
          <view class="info-row" v-if="detail.approverName"><text class="label">审批人</text><text class="value">{{ detail.approverName }}</text></view>
          <view class="info-row" v-if="detail.approveTime || detail.approvedAt"><text class="label">审批时间</text><text class="value">{{ formatDateTime(detail.approveTime || detail.approvedAt) }}</text></view>
          <view class="info-row" v-if="detail.remark"><text class="label">审批意见</text><text class="value">{{ detail.remark }}</text></view>
          <view class="signature-display" v-if="detail.signature || detail.signatureData">
            <text class="signature-label">审批签名</text>
            <image :src="detail.signature || detail.signatureData" class="signature-img" mode="widthFix" />
          </view>
        </view>

        <view class="approval-section" v-if="detail.status === 'REJECTED'">
          <view class="section-divider"></view>
          <view class="rejected-badge">已拒绝</view>
          <view class="info-row" v-if="detail.approverName"><text class="label">审批人</text><text class="value">{{ detail.approverName }}</text></view>
          <view class="info-row" v-if="detail.approveTime || detail.approvedAt"><text class="label">审批时间</text><text class="value">{{ formatDateTime(detail.approveTime || detail.approvedAt) }}</text></view>
          <view class="info-row" v-if="detail.remark"><text class="label">拒绝原因</text><text class="value reject-reason">{{ detail.remark }}</text></view>
        </view>

        <view class="approval-section" v-if="detail.status === 'PENDING'">
          <view class="section-divider"></view>
          <view class="pending-tip">等待审批中</view>
        </view>
      </view>

      <view class="button-group">
        <button v-if="detail && detail.status === 'APPROVED'" class="print-btn" @tap="goToPrint">打印</button>
        <button class="back-btn" @tap="goBack">返回</button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { request } from '@/utils/request.js'
import { formatDate, formatDateTime } from '@/utils/date.js'
import { calcLeaveHours, formatDuration } from '@/utils/work-hours.js'
import { getLeaveTypeLabel, getStatusLabel } from '@/constants/application.js'

const detail = ref(null)

const calculatedDuration = computed(() => {
  const data = detail.value
  if (!data) return '-'
  if (data.hours > 0) return formatDuration(data.hours)
  return formatDuration(
    calcLeaveHours({
      leaveDate: data.leaveDate,
      leaveDateEnd: data.leaveDateEnd,
      startTime: data.startTime,
      endTime: data.endTime
    })
  )
})

const goToPrint = () => {
  if (!detail.value) return
  uni.navigateTo({ url: `/pages/leave/leave-print?id=${detail.value.id}` })
}

const goBack = () => {
  uni.navigateBack()
}

onLoad(async (options) => {
  if (!options || !options.id) return
  try {
    detail.value = await request({ url: `/leave/${options.id}`, method: 'GET' })
  } catch (e) {
    uni.showToast({ title: e.message || '加载失败', icon: 'none' })
  }
})
</script>

<style scoped>
.container { padding: 20rpx; min-height: 100vh; background: #f5f7fa; }
.card { background: #fff; border-radius: 20rpx; padding: 30rpx; }
.title { font-size: 36rpx; font-weight: bold; color: #333; text-align: center; margin-bottom: 20rpx; }
.status-badge { text-align: center; padding: 12rpx 0; margin-bottom: 20rpx; border-radius: 12rpx; font-size: 28rpx; font-weight: bold; }
.status-badge.status-pending { background: #fff7e6; color: #fa8c16; }
.status-badge.status-approved { background: #f6ffed; color: #52c41a; }
.status-badge.status-rejected { background: #fff1f0; color: #f5222d; }
.status-badge.status-draft { background: #f5f5f5; color: #999; }
.info-section { display: flex; flex-direction: column; }
.info-row { display: flex; align-items: flex-start; padding: 16rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.info-row .label { color: #666; width: 160rpx; font-size: 26rpx; flex-shrink: 0; }
.info-row .value { color: #333; font-size: 26rpx; flex: 1; }
.info-row .value.highlight { color: #667eea; font-weight: bold; font-size: 32rpx; }
.info-row .value.reason { line-height: 1.6; }
.info-row .value.reject-reason { color: #f5222d; }
.type-tag { background: #52c41a; padding: 6rpx 20rpx; border-radius: 16rpx; font-size: 22rpx; color: #fff; display: inline-block; }
.section-divider { height: 1rpx; background: #f0f0f0; margin: 30rpx 0 20rpx 0; }
.approved-badge { display: inline-block; background: #f6ffed; color: #52c41a; padding: 12rpx 32rpx; border-radius: 8rpx; font-size: 28rpx; font-weight: bold; margin-bottom: 20rpx; }
.rejected-badge { display: inline-block; background: #fff1f0; color: #f5222d; padding: 12rpx 32rpx; border-radius: 8rpx; font-size: 28rpx; font-weight: bold; margin-bottom: 20rpx; }
.pending-tip { text-align: center; font-size: 28rpx; color: #fa8c16; padding: 20rpx 0; }
.signature-display { margin-top: 20rpx; }
.signature-label { font-size: 26rpx; color: #666; margin-bottom: 12rpx; display: block; }
.signature-img { width: 100%; max-height: 200rpx; }
.button-group { display: flex; gap: 20rpx; margin-top: 40rpx; }
.print-btn, .back-btn { flex: 1; height: 88rpx; border: none; border-radius: 12rpx; font-size: 32rpx; font-weight: bold; }
.print-btn { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; }
.back-btn { background: #f5f5f5; color: #333; }
.print-btn::after, .back-btn::after { border: none; }
</style>