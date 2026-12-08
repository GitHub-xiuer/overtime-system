<template>
  <view class="container">
    <view class="card">
      <view class="title">加班申请详情</view>

      <view v-if="detail">
        <view class="info-section">
          <view class="info-row">
            <text class="label">申请人</text>
            <text class="value">{{ detail.applicantName }}</text>
          </view>
          <view class="info-row">
            <text class="label">职位</text>
            <text class="value">{{ detail.position }}</text>
          </view>
          <view class="info-row">
            <text class="label">申请日期</text>
            <text class="value">{{ formatDate(detail.applyDate) }}</text>
          </view>
          <view class="info-row">
            <text class="label">加班类型</text>
            <view class="type-tag">{{ getTypeLabel(detail.overtimeType) }}</view>
          </view>
          <view class="info-row">
            <text class="label">加班时长</text>
            <text class="value highlight">{{ detail.actualHours }} 小时</text>
          </view>
          <view class="info-row">
            <text class="label">加班原因</text>
            <text class="value reason">{{ detail.reason }}</text>
          </view>
          <view class="info-row" v-if="detail.remark">
            <text class="label">备注</text>
            <text class="value">{{ detail.remark }}</text>
          </view>
        </view>

        <view class="approve-section" v-if="detail.status === 'PENDING'">
          <view class="section-subtitle">审批操作</view>

          <view class="signature-preview">
            <view class="signature-label">签名</view>
            <view v-if="signatureImage" class="image-box" @click="openSignModal">
              <image :src="signatureImage" class="signature-img" mode="widthFix" />
              <text class="re-sign">重新签名</text>
            </view>
            <view v-else class="empty-sign" @click="openSignModal">
              <text class="sign-placeholder">👆 点击此处签名</text>
            </view>
          </view>

          <view class="form-item">
            <text class="label">审批意见（可选）</text>
            <textarea
              class="textarea"
              v-model="approveRemark"
              placeholder="请输入审批意见"
              rows="2"
            />
          </view>

          <view class="button-group">
            <button class="submit-btn" @click="handleApprove">通过审批</button>
            <button class="reject-btn" @click="handleReject">驳回申请</button>
          </view>
        </view>

        <view class="approved-section" v-else-if="detail.status === 'APPROVED'">
          <view class="approved-badge">✓ 已审批</view>
          <view class="info-row" v-if="detail.approverName">
            <text class="label">审批人</text>
            <text class="value">{{ detail.approverName }}</text>
          </view>
          <view class="info-row" v-if="detail.approveTime">
            <text class="label">审批时间</text>
            <text class="value">{{ formatDateTime(detail.approveTime) }}</text>
          </view>

          <view class="signature-display" v-if="detail.signature || detail.signatureData">
            <view class="signature-label">签名</view>
            <image
              :src="detail.signature || detail.signatureData"
              class="signature-img"
              mode="widthFix"
            />
          </view>
        </view>
      </view>
    </view>

    <!-- 签名弹窗：用 v-if 控制，打开后才渲染 DOM -->
    <view v-if="showSignModal" class="modal-mask" @click="onMaskClick">
      <view class="modal-content" @click.stop="">
        <view class="modal-header">
          <text class="modal-title">请在下方区域签名</text>
          <text class="modal-close" @click="onCloseClick">×</text>
        </view>

        <!-- 只放一个纯容器，不绑定任何事件 -->
        <view class="canvas-wrapper">
          <SignaturePad ref="signPadRef" canvas-id="overtimeApproveSignPad" :height="200" tip="" />
        </view>

        <view class="canvas-tip">👆 用手指或鼠标签名</view>

        <view class="modal-actions">
          <button class="action-btn clear" @click="onClearClick">清除重签</button>
          <button class="action-btn submit" @click="onConfirmClick">确定签名</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { request } from '@/utils/request.js'
import { formatDate, formatDateTime } from '@/utils/date.js'
import SignaturePad from '@/components/SignaturePad.vue'

const OVERTIME_TYPE_LABELS = {
  WORKDAY: '工作日加班',
  WEEKEND: '周末加班',
  HOLIDAY: '法定节假日'
}

const detail = ref(null)
const approveRemark = ref('')
const signatureImage = ref('')
const showSignModal = ref(false)
const signPadRef = ref(null)

const getTypeLabel = (type) => OVERTIME_TYPE_LABELS[type] || type

const loadDetail = async (id) => {
  try {
    detail.value = await request({ url: `/overtime/${id}`, method: 'GET' })
  } catch (e) {
    uni.showToast({ title: e.message || '加载失败', icon: 'none' })
  }
}

const openSignModal = () => {
  showSignModal.value = true
}

const onMaskClick = () => {
  showSignModal.value = false
}

const onCloseClick = () => {
  showSignModal.value = false
}

const onClearClick = () => {
  signPadRef.value?.clear()
}

const onConfirmClick = async () => {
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
      url: `/overtime/${detail.value.id}/approve`,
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
.container {
  padding: 20rpx;
  min-height: 100vh;
  background: #f5f7fa;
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

.section-subtitle {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
  margin-top: 30rpx;
  margin-bottom: 20rpx;
  padding-top: 30rpx;
  border-top: 1rpx solid #f0f0f0;
}

.info-section {
  display: flex;
  flex-direction: column;
}

.info-row {
  display: flex;
  align-items: flex-start;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}

.info-row .label {
  color: #666;
  width: 160rpx;
  font-size: 26rpx;
  flex-shrink: 0;
}

.info-row .value {
  color: #333;
  font-size: 26rpx;
  flex: 1;
}

.info-row .value.highlight {
  color: #667eea;
  font-weight: bold;
  font-size: 32rpx;
}

.info-row .value.reason {
  line-height: 1.6;
}

.type-tag {
  background: #1890ff;
  padding: 6rpx 20rpx;
  border-radius: 16rpx;
  font-size: 22rpx;
  color: #fff;
  display: inline-block;
}

.signature-preview {
  margin-top: 20rpx;
}

.signature-label {
  font-size: 26rpx;
  color: #666;
  margin-bottom: 12rpx;
  display: block;
}

.empty-sign {
  width: 100%;
  height: 200rpx;
  border: 2rpx dashed #ccc;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fafafa;
}

.sign-placeholder {
  color: #999;
  font-size: 28rpx;
}

.image-box {
  position: relative;
  border: 2rpx solid #eee;
  border-radius: 12rpx;
  padding: 16rpx;
  background: #fff;
}

.re-sign {
  position: absolute;
  top: 16rpx;
  right: 16rpx;
  color: #667eea;
  font-size: 24rpx;
}

.signature-img {
  width: 100%;
  max-height: 200rpx;
}

.signature-display {
  margin-top: 20rpx;
}

.form-item {
  margin-top: 24rpx;
}

.form-item .label {
  display: block;
  font-size: 26rpx;
  color: #666;
  margin-bottom: 12rpx;
}

.textarea {
  width: 100%;
  padding: 20rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  font-size: 28rpx;
  box-sizing: border-box;
  background: #fff;
}

.button-group {
  margin-top: 30rpx;
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.reject-btn {
  width: 100%;
  height: 88rpx;
  background: #fff1f0;
  color: #f5222d;
  border: none;
  border-radius: 12rpx;
  font-size: 32rpx;
  font-weight: bold;
}

.reject-btn::after {
  border: none;
}

.submit-btn {
  width: 100%;
  height: 88rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 12rpx;
  font-size: 32rpx;
  font-weight: bold;
}

.submit-btn::after {
  border: none;
}

.approved-section {
  margin-top: 30rpx;
  padding-top: 30rpx;
  border-top: 1rpx solid #f0f0f0;
}

.approved-badge {
  display: inline-block;
  background: #f6ffed;
  color: #52c41a;
  padding: 12rpx 32rpx;
  border-radius: 8rpx;
  font-size: 28rpx;
  font-weight: bold;
  margin-bottom: 20rpx;
}

.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  z-index: 999;
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal-content {
  width: 86%;
  max-width: 500px;
  background: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  box-shadow: 0 10rpx 40rpx rgba(0, 0, 0, 0.2);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.modal-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.modal-close {
  font-size: 48rpx;
  color: #999;
  line-height: 1;
  padding: 10rpx;
}

.canvas-wrapper {
  border: 2rpx solid #eee;
  border-radius: 12rpx;
  overflow: hidden;
  background: #fff;
}

.canvas-tip {
  text-align: center;
  color: #999;
  font-size: 24rpx;
  margin-top: 16rpx;
  margin-bottom: 20rpx;
}

.modal-actions {
  display: flex;
  gap: 20rpx;
}

.action-btn {
  flex: 1;
  height: 80rpx;
  font-size: 28rpx;
  border: none;
  border-radius: 12rpx;
}

.action-btn::after {
  border: none;
}

.action-btn.clear {
  background: #f5f5f5;
  color: #666;
}

.action-btn.submit {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}
</style>
