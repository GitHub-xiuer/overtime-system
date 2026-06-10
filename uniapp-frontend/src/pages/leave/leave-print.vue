<template>
  <view class="container">
    <view class="toolbar no-print">
      <button class="btn-back" @click="goBack">返回</button>
      <button class="btn-print-main" @click="handlePrint">打印</button>
    </view>

    <view v-if="detail" class="print-area" id="printArea">
      <view class="form-title">调休审批表</view>

      <table class="form-table">
        <tr>
          <td class="label-cell">姓名</td>
          <td class="value-cell">{{ detail.applicantName }}</td>
          <td class="label-cell">所属部门</td>
          <td class="value-cell">{{ detail.department }}</td>
          <td class="label-cell">职位</td>
          <td class="value-cell">{{ detail.position }}</td>
          <td class="label-cell">申请日期</td>
          <td class="value-cell">{{ formatDate(detail.applyDate) }}</td>
        </tr>
        <tr>
          <td class="label-cell">调休日期</td>
          <td class="value-cell" colspan="3">{{ formatDate(detail.leaveDate) }}</td>
          <td class="label-cell">时长</td>
          <td class="value-cell" colspan="3">{{ detail.actualHours || detail.hours || 0 }} 小时</td>
        </tr>
        <tr>
          <td class="label-cell" colspan="2">调休时间</td>
          <td class="value-cell">{{ detail.startTime }}</td>
          <td class="label-cell">至</td>
          <td class="value-cell">{{ detail.endTime }}</td>
          <td class="label-cell">共计调休</td>
          <td class="value-cell" colspan="2">{{ detail.hours }} 小时</td>
        </tr>
        <tr>
          <td class="label-cell" rowspan="3">调休事由</td>
          <td class="value-cell reason-cell" rowspan="3" colspan="7">{{ detail.reason }}</td>
        </tr>
        <tr></tr>
        <tr></tr>
        <tr>
          <td class="label-cell" colspan="2">实际调休时间</td>
          <td class="value-cell">{{ detail.startTime }}</td>
          <td class="label-cell">至</td>
          <td class="value-cell">{{ detail.endTime }}</td>
          <td class="label-cell">共计调休</td>
          <td class="value-cell" colspan="2">{{ detail.actualHours }} 小时</td>
        </tr>
        <tr>
          <td class="label-cell">直接上级意见</td>
          <td class="value-cell sign-cell" colspan="3"></td>
          <td class="label-cell">部门负责人意见</td>
          <td class="value-cell sign-cell" colspan="3">
            <img v-if="detail.signature" :src="detail.signature" class="sign-img" />
          </td>
        </tr>
        <tr>
          <td class="label-cell">分管领导意见</td>
          <td class="value-cell sign-cell" colspan="3"></td>
          <td class="label-cell">主要领导意见</td>
          <td class="value-cell sign-cell" colspan="3"></td>
        </tr>
      </table>

      <view class="remark-area">
        <view class="remark-title">备注：</view>
        <view class="remark-text">1. 部门/物流中心负责人（含）以上人员调休经分管领导审核和总经理批准；</view>
        <view class="remark-text">2. 调休应至少提前一天填写《调休审批表》并经批准。</view>
      </view>

      <view class="approver-info">
        <text class="approver-label">审批人：</text>
        <text class="approver-value">{{ detail.approverName }}</text>
        <text class="approver-label" style="margin-left: 40rpx;">审批时间：</text>
        <text class="approver-value">{{ formatDateTime(detail.approveTime) }}</text>
      </view>
    </view>

    <view v-else class="loading">加载中...</view>
  </view>
</template>

<script>
export default {
  data() { return { detail: null } },
  onLoad(options) { if (options.id) this.loadDetail(options.id) },
  methods: {
    formatDate(date) { if (!date) return ''; const d = new Date(date); return `${d.getFullYear()}-${(d.getMonth()+1).toString().padStart(2,'0')}-${d.getDate().toString().padStart(2,'0')}` },
    formatDateTime(dt) { if (!dt) return ''; const d = new Date(dt); return `${this.formatDate(d)} ${d.getHours().toString().padStart(2,'0')}:${d.getMinutes().toString().padStart(2,'0')}` },
    goBack() { uni.navigateBack() },
    handlePrint() { window.print() },
    loadDetail(id) {
      const self = this
      uni.request({
        url: '/api/leave/' + id, method: 'GET',
        success(r) { if (r.statusCode === 200) self.detail = r.data; else uni.showToast({ title: '加载失败', icon: 'none' }) },
        fail() { uni.showToast({ title: '加载失败', icon: 'none' }) }
      })
    }
  }
}
</script>

<style>
.container { padding: 20rpx; background: #f5f7fa; min-height: 100vh; }
.toolbar { display: flex; justify-content: space-between; align-items: center; padding: 20rpx; background: #fff; border-radius: 16rpx; margin-bottom: 20rpx; }
.btn-back { width: 140rpx; height: 70rpx; background: #f0f0f0; color: #333; font-size: 28rpx; border-radius: 12rpx; }
.btn-back::after { border: none; }
.btn-print-main { flex: 1; margin-left: 20rpx; height: 70rpx; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; font-size: 28rpx; font-weight: bold; border-radius: 12rpx; }
.btn-print-main::after { border: none; }
.print-area { background: #fff; padding: 40rpx; border-radius: 16rpx; }
.form-title { text-align: center; font-size: 44rpx; font-weight: bold; margin-bottom: 30rpx; color: #333; }
.form-table { width: 100%; border-collapse: collapse; font-size: 26rpx; color: #333; }
.form-table td { border: 1rpx solid #333; padding: 14rpx 12rpx; text-align: center; vertical-align: middle; }
.label-cell { background: #f8f9fa; font-weight: 500; white-space: nowrap; }
.value-cell { background: #fff; min-width: 100rpx; }
.reason-cell { text-align: left !important; padding: 24rpx 30rpx !important; line-height: 2; min-height: 280rpx; vertical-align: top !important; }
.sign-cell { min-height: 140rpx; vertical-align: middle !important; }
.sign-img { max-width: 300rpx; max-height: 160rpx; }
.remark-area { margin-top: 30rpx; font-size: 24rpx; color: #333; line-height: 1.6; }
.remark-title { font-weight: 500; margin-bottom: 8rpx; }
.remark-text { margin-bottom: 4rpx; }
.approver-info { margin-top: 40rpx; padding-top: 20rpx; border-top: 2rpx dashed #ccc; font-size: 26rpx; text-align: right; }
.approver-label { color: #666; }
.approver-value { color: #333; font-weight: 500; margin-right: 20rpx; }
.loading { text-align: center; padding: 100rpx; color: #999; }

@media print {
  body { background: #fff !important; }
  .no-print { display: none !important; }
  .container { padding: 0 !important; background: #fff !important; }
  .print-area { padding: 20px !important; border-radius: 0 !important; background: #fff !important; }
  .form-title { font-size: 28px !important; }
  .form-table { font-size: 14px !important; }
  .form-table td { padding: 8px 6px !important; border: 1px solid #333 !important; }
  .sign-img { max-width: 180px !important; max-height: 80px !important; }
  .remark-area { font-size: 12px !important; }
  .approver-info { font-size: 14px !important; }
}
</style>