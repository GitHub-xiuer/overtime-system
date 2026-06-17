<template>
  <view class="container">
    <view class="card">
      <view class="title">加班申请详情</view>

      <view v-if="detail">
        <view class="status-badge" :class="'status-' + (detail.status || '').toLowerCase()">
          {{ getStatusLabel(detail.status) }}
        </view>

        <view class="info-section">
          <view class="info-row"><text class="label">申请人</text><text class="value">{{ detail.applicantName }}</text></view>
          <view class="info-row"><text class="label">职位</text><text class="value">{{ detail.position }}</text></view>
          <view class="info-row"><text class="label">申请日期</text><text class="value">{{ formatDate(detail.applyDate) }}</text></view>
          <view class="info-row"><text class="label">加班类型</text><view class="type-tag">{{ getTypeLabel(detail.overtimeType) }}</view></view>
          <view class="info-row"><text class="label">加班时间</text><text class="value">{{ detail.startTime }} 至 {{ detail.endTime }}</text></view>
          <view class="info-row"><text class="label">加班时长</text><text class="value highlight">{{ detail.actualHours || 0 }} 小时</text></view>
          <view class="info-row"><text class="label">加班原因</text><text class="value reason">{{ detail.reason }}</text></view>
          <view class="info-row" v-if="detail.remark"><text class="label">备注</text><text class="value">{{ detail.remark }}</text></view>
          <view class="info-row"><text class="label">提交时间</text><text class="value">{{ formatDateTime(detail.createTime) }}</text></view>
        </view>

        <view class="approval-section" v-if="detail.status === 'APPROVED'">
          <view class="section-divider"></view>
          <view class="approved-badge">已审批</view>
          <view class="info-row" v-if="detail.approverName"><text class="label">审批人</text><text class="value">{{ detail.approverName }}</text></view>
          <view class="info-row" v-if="detail.approveTime"><text class="label">审批时间</text><text class="value">{{ formatDateTime(detail.approveTime) }}</text></view>
          <view class="info-row" v-if="detail.approvalRemark"><text class="label">审批意见</text><text class="value">{{ detail.approvalRemark }}</text></view>
          <view class="signature-display" v-if="detail.signature || detail.signatureData">
            <text class="signature-label">审批签名</text>
            <image :src="detail.signature || detail.signatureData" class="signature-img" mode="widthFix" />
          </view>
        </view>

        <view class="approval-section" v-if="detail.status === 'REJECTED'">
          <view class="section-divider"></view>
          <view class="rejected-badge">已拒绝</view>
          <view class="info-row" v-if="detail.approverName"><text class="label">审批人</text><text class="value">{{ detail.approverName }}</text></view>
          <view class="info-row" v-if="detail.approveTime"><text class="label">审批时间</text><text class="value">{{ formatDateTime(detail.approveTime) }}</text></view>
          <view class="info-row" v-if="detail.approvalRemark"><text class="label">拒绝原因</text><text class="value reject-reason">{{ detail.approvalRemark }}</text></view>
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

<script>
export default {
  data() {
    return { detail: null }
  },
  mounted() {
    const self = this
    setTimeout(function() {
      const pages = getCurrentPages()
      const currentPage = pages[pages.length - 1]
      if (currentPage && currentPage.options && currentPage.options.id) {
        self.loadDetail(currentPage.options.id)
      }
    }, 100)
  },
  methods: {
    getTypeLabel(type) {
      const map = { WORKDAY: '工作日加班', WEEKEND: '周末加班', HOLIDAY: '法定节假日' }
      return map[type] || type
    },
    getStatusLabel(status) {
      const map = { DRAFT: '草稿', PENDING: '待审批', APPROVED: '已通过', REJECTED: '已拒绝' }
      return map[status] || status
    },
    formatDate(date) {
      if (!date) return ''
      const d = new Date(date)
      return d.getFullYear() + '-' + (d.getMonth() + 1).toString().padStart(2, '0') + '-' + d.getDate().toString().padStart(2, '0')
    },
    formatDateTime(dt) {
      if (!dt) return ''
      const d = new Date(dt)
      return this.formatDate(d) + ' ' + d.getHours().toString().padStart(2, '0') + ':' + d.getMinutes().toString().padStart(2, '0')
    },
    loadDetail(id) {
      const self = this
      uni.request({
        url: '/api/overtime/' + id,
        method: 'GET',
        success: function(res) {
          if (res.statusCode === 200) { self.detail = res.data }
          else { uni.showToast({ title: '加载失败', icon: 'none' }) }
        },
        fail: function() { uni.showToast({ title: '加载失败', icon: 'none' }) }
      })
    },
    goToPrint() {
      if (!this.detail) return
      uni.navigateTo({ url: '/pages/overtime/print?id=' + this.detail.id })
    },
    goBack() { uni.navigateBack() }
  }
}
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
.type-tag { background: #1890ff; padding: 6rpx 20rpx; border-radius: 16rpx; font-size: 22rpx; color: #fff; display: inline-block; }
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
