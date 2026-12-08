<template>
  <view class="container">
    <view class="card">
      <view class="title">调休申请详情</view>

      <view v-if="detail">
        <view class="info-section">
          <view class="info-row">
            <text class="label">姓名</text>
            <text class="value">{{ detail.name || detail.applicantName }}</text>
          </view>
          <view class="info-row">
            <text class="label">所在部门</text>
            <text class="value">{{ detail.department }}</text>
          </view>
          <view class="info-row">
            <text class="label">联系方式</text>
            <text class="value">{{ detail.contact }}</text>
          </view>
          <view class="info-row">
            <text class="label">请假类型</text>
            <view class="type-tag leave-type">{{ getLeaveTypeLabel(detail.leaveType) }}</view>
          </view>
          <view class="info-row">
            <text class="label">调休地点</text>
            <text class="value">{{ detail.location }}</text>
          </view>
          <view class="info-row">
            <text class="label">申请日期</text>
            <text class="value">{{ formatDate(detail.applyDate) }}</text>
          </view>
          <view class="info-row">
            <text class="label">请假时间</text>
            <text class="value">{{ formatDate(detail.leaveDate) }} 至 {{ formatDate(detail.leaveDateEnd) }}</text>
          </view>
          <view class="info-row">
            <text class="label">具体时间</text>
            <text class="value">{{ detail.startTime }} 至 {{ detail.endTime }}</text>
          </view>
          <view class="info-row">
            <text class="label">请假时长</text>
            <text class="value highlight">{{ calculatedDuration }}</text>
          </view>
          <view class="info-row">
            <text class="label">事由</text>
            <text class="value reason">{{ detail.reason }}</text>
          </view>
          <view class="info-row">
            <text class="label">工作代理人</text>
            <text class="value">{{ detail.workAgent }}</text>
          </view>
          <view class="info-row">
            <text class="label">联系电话</text>
            <text class="value">{{ detail.phone }}</text>
          </view>
          <view class="info-row" v-if="detail.remark">
            <text class="label">备注</text>
            <text class="value">{{ detail.remark }}</text>
          </view>
        </view>

        <!-- 审批结果（已通过 / 已驳回） -->
        <view
          class="approve-section"
          v-if="detail.status === 'APPROVED' || detail.status === 'REJECTED'"
        >
          <view class="section-subtitle">审批结果</view>
          <view class="info-row">
            <text class="label">审批人</text>
            <text class="value">{{ detail.approverName || '-' }}</text>
          </view>
          <view class="info-row">
            <text class="label">审批时间</text>
            <text class="value">{{ formatDateTime(detail.approveTime) || '-' }}</text>
          </view>
          <view class="info-row" v-if="detail.remark">
            <text class="label">审批意见</text>
            <text class="value">{{ detail.remark }}</text>
          </view>
          <view class="signature-preview" v-if="detail.signature">
            <view class="signature-label">审批签名</view>
            <image :src="detail.signature" class="signature-img" mode="widthFix" />
          </view>
        </view>

        <!-- ========== 待审批：显示签名审批区域 ========== -->
        <view class="approve-section" v-if="detail.status === 'PENDING'">
          <view class="section-subtitle">审批操作</view>

          <view class="signature-preview">
            <view class="signature-label">签名</view>
            <view v-if="signatureImage" class="image-box" @tap="openSignModal">
              <image :src="signatureImage" class="signature-img" mode="widthFix" />
              <text class="re-sign">重新签名</text>
            </view>
            <view v-else class="empty-sign" @tap="openSignModal">
              <text class="sign-placeholder">点击此处签名</text>
            </view>
          </view>

          <view class="form-item">
            <text class="label">审批意见（可选）</text>
            <textarea class="textarea" v-model="approveRemark" placeholder="请输入审批意见" rows="2" />
          </view>

          <view class="button-group">
            <button class="submit-btn" @tap="handleApprove">通过审批</button>
            <button class="reject-btn" @tap="handleReject">驳回申请</button>
          </view>
        </view>
      </view>
    </view>

    <!-- ========== 签名弹窗 ========== -->
    <view v-if="showSignModal" class="modal-mask" @click="closeSignModal">
      <view class="modal-content" @click.stop="">
        <view class="modal-header">
          <text class="modal-title">请在下方区域签名</text>
          <text class="modal-close" @tap="closeSignModal">×</text>
        </view>
        <view class="canvas-wrapper">
          <SignaturePad ref="signPadRef" canvas-id="leaveApproveSignPad" :height="200" tip="" />
        </view>
        <view class="canvas-tip">用手指或鼠标签名</view>
        <view class="modal-actions">
          <button class="action-btn clear" @tap="clearSignature">清除重签</button>
          <button class="action-btn submit" @tap="confirmSignature">确定签名</button>
        </view>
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
import SignaturePad from '@/components/SignaturePad.vue'

const LEAVE_TYPE_LABELS = {
  ANNUAL: '年休假',
  SICK: '事假',
  MARRIAGE: '婚假',
  MATERNITY: '产假',
  PATERNITY: '陪产假',
  CARING: '护理假',
  FUNERAL: '丧假',
  OVERTIME_COMPENSATE: '调休'
}

const detail = ref(null)
const approveRemark = ref('')
const signatureImage = ref('')
const showSignModal = ref(false)
const signPadRef = ref(null)

const getLeaveTypeLabel = (type) => LEAVE_TYPE_LABELS[type] || '调休'

// 优先使用服务端计算的时长，历史数据兜底用本地同规则计算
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

const loadDetail = async (id) => {
  try {
    detail.value = await request({ url: `/leave/${id}`, method: 'GET' })
  } catch (e) {
    uni.showToast({ title: e.message || '加载失败', icon: 'none' })
  }
}

const openSignModal = () => {
  showSignModal.value = true
}

const closeSignModal = () => {
  showSignModal.value = false
}

const clearSignature = () => {
  signPadRef.value?.clear()
}

const confirmSignature = async () => {
  if (!signPadRef.value?.hasDrawn()) {
    uni.showToast({ title: '请先签名', icon: 'none' })
    return
  }
  signatureImage.value = await signPadRef.value.toDataUrl()
  showSignModal.value = false
}

/** 审批人身份由后端从登录态获取，前端不再上传员工号 */
const submitDecision = async (status) => {
  if (!signatureImage.value) {
    uni.showToast({ title: '请先签名', icon: 'none' })
    return
  }

  uni.showLoading({ title: '提交中...' })
  try {
    await request({
      url: `/leave/${detail.value.id}/approve`,
      method: 'POST',
      data: {
        status,
        remark: approveRemark.value,
        signatureData: signatureImage.value
      }
    })
    uni.hideLoading()
    uni.showToast({ title: status === 'APPROVED' ? '审批已通过' : '已驳回', icon: 'success' })
    setTimeout(() => {
      uni.navigateBack()
    }, 1200)
  } catch (e) {
    uni.hideLoading()
    uni.showToast({ title: e.message || '审批失败', icon: 'none' })
  }
}

const handleApprove = () => {
  submitDecision('APPROVED')
}

const handleReject = () => {
  uni.showModal({
    title: '确认驳回',
    content: '驳回后申请人需重新提交，确定驳回吗？',
    success: (res) => {
      if (res.confirm) {
        submitDecision('REJECTED')
      }
    }
  })
}

onLoad((options) => {
  if (options && options.id) {
    loadDetail(options.id)
  }
})
</script>

<style scoped>
.container { padding: 20rpx; min-height: 100vh; background: #f5f7fa; }
.card { background: #fff; border-radius: 20rpx; padding: 30rpx; }
.title { font-size: 36rpx; font-weight: bold; color: #333; text-align: center; margin-bottom: 30rpx; }
.section-subtitle { font-size: 30rpx; font-weight: bold; color: #333; margin-top: 30rpx; margin-bottom: 20rpx; padding-top: 30rpx; border-top: 1rpx solid #f0f0f0; }
.info-section { display: flex; flex-direction: column; }
.info-row { display: flex; align-items: flex-start; padding: 16rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.info-row .label { color: #666; width: 160rpx; font-size: 26rpx; flex-shrink: 0; }
.info-row .value { color: #333; font-size: 26rpx; flex: 1; }
.info-row .value.highlight { color: #667eea; font-weight: bold; font-size: 32rpx; }
.info-row .value.reason { line-height: 1.6; }
.type-tag { padding: 6rpx 20rpx; border-radius: 16rpx; font-size: 22rpx; color: #fff; display: inline-block; }
.type-tag.leave-type { background: #52c41a; }
.signature-preview { margin-top: 20rpx; }
.signature-label { font-size: 26rpx; color: #666; margin-bottom: 12rpx; display: block; }
.empty-sign { width: 100%; height: 200rpx; border: 2rpx dashed #ccc; border-radius: 12rpx; display: flex; align-items: center; justify-content: center; background: #fafafa; }
.sign-placeholder { color: #999; font-size: 28rpx; }
.image-box { position: relative; border: 2rpx solid #eee; border-radius: 12rpx; padding: 16rpx; background: #fff; }
.re-sign { position: absolute; top: 16rpx; right: 16rpx; color: #667eea; font-size: 24rpx; }
.signature-img { width: 100%; max-height: 200rpx; }
.form-item { margin-top: 24rpx; }
.form-item .label { display: block; font-size: 26rpx; color: #666; margin-bottom: 12rpx; }
.textarea { width: 100%; padding: 20rpx; border: 2rpx solid #e0e0e0; border-radius: 12rpx; font-size: 28rpx; box-sizing: border-box; background: #fff; }
.button-group { margin-top: 30rpx; display: flex; flex-direction: column; gap: 20rpx; }
.reject-btn { width: 100%; height: 88rpx; background: #fff1f0; color: #f5222d; border: none; border-radius: 12rpx; font-size: 32rpx; font-weight: bold; }
.reject-btn::after { border: none; }
.submit-btn { width: 100%; height: 88rpx; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; border: none; border-radius: 12rpx; font-size: 32rpx; font-weight: bold; }
.submit-btn::after { border: none; }
.modal-mask { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.6); z-index: 999; display: flex; align-items: center; justify-content: center; }
.modal-content { width: 86%; max-width: 500px; background: #fff; border-radius: 20rpx; padding: 30rpx; }
.modal-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20rpx; }
.modal-title { font-size: 32rpx; font-weight: bold; color: #333; }
.modal-close { font-size: 48rpx; color: #999; line-height: 1; padding: 10rpx; }
.canvas-wrapper { border: 2rpx solid #eee; border-radius: 12rpx; overflow: hidden; background: #fff; }
.canvas-tip { text-align: center; color: #999; font-size: 24rpx; margin-top: 16rpx; margin-bottom: 20rpx; }
.modal-actions { display: flex; gap: 20rpx; }
.action-btn { flex: 1; height: 80rpx; font-size: 28rpx; border: none; border-radius: 12rpx; }
.action-btn::after { border: none; }
.action-btn.clear { background: #f5f5f5; color: #666; }
.action-btn.submit { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; }
</style>