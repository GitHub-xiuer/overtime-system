<template>
  <view class="container">
    <view class="card">
      <view class="title">调休申请详情</view>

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
            <text class="label">调休日期</text>
            <text class="value">{{ formatDate(detail.leaveDate) }}</text>
          </view>
          <view class="info-row">
            <text class="label">调休时长</text>
            <text class="value highlight">{{ detail.actualHours || detail.hours || 0 }} 小时</text>
          </view>
          <view class="info-row">
            <text class="label">调休原因</text>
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
              <text class="sign-placeholder">点击此处签名</text>
            </view>
          </view>
          <view class="form-item">
            <text class="label">审批意见（可选）</text>
            <textarea class="textarea" v-model="approveRemark" placeholder="请输入审批意见" rows="2" />
          </view>
          <view class="button-group">
            <button class="submit-btn" @click="handleApprove">完成审批</button>
          </view>
        </view>

        <view class="approved-section" v-else-if="detail.status === 'APPROVED'">
          <view class="approved-badge">已审批</view>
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
            <image :src="detail.signature || detail.signatureData" class="signature-img" mode="widthFix" />
          </view>
        </view>
      </view>
    </view>

    <view v-if="showSignModal" class="modal-mask" @click="onMaskClick">
      <view class="modal-content" @click.stop="">
        <view class="modal-header">
          <text class="modal-title">请在下方区域签名</text>
          <text class="modal-close" @click="onCloseClick">×</text>
        </view>
        <view class="canvas-wrapper">
          <div id="signCanvasWrapper" style="width:100%;height:200px;background:#fff;border:1px solid #eee;border-radius:8px;overflow:hidden;"></div>
        </view>
        <view class="canvas-tip">用手指或鼠标签名</view>
        <view class="modal-actions">
          <button class="action-btn clear" @click="onClearClick">清除重签</button>
          <button class="action-btn submit" @click="onConfirmClick">确定签名</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      detail: null, approveRemark: '', signatureImage: '', showSignModal: false,
      nativeCanvas: null, nativeCtx: null, isDrawing: false, hasDrawn: false, lastX: 0, lastY: 0
    }
  },
  mounted() {
    const self = this
    setTimeout(() => {
      const pages = getCurrentPages(); const cp = pages[pages.length - 1]
      if (cp && cp.options && cp.options.id) self.loadDetail(cp.options.id)
    }, 100)
  },
  methods: {
    formatDate(date) { if (!date) return ''; const d = new Date(date); return `${d.getFullYear()}-${(d.getMonth()+1).toString().padStart(2,'0')}-${d.getDate().toString().padStart(2,'0')}` },
    formatDateTime(dt) { if (!dt) return ''; const d = new Date(dt); return `${this.formatDate(d)} ${d.getHours().toString().padStart(2,'0')}:${d.getMinutes().toString().padStart(2,'0')}` },

    openSignModal() { this.showSignModal = true; this.hasDrawn = false; const self = this; setTimeout(() => self.initSignCanvas(), 400) },
    onMaskClick() { this.showSignModal = false },
    onCloseClick() { this.showSignModal = false },

    initSignCanvas() {
      const wrapper = document.getElementById('signCanvasWrapper'); if (!wrapper) return
      wrapper.innerHTML = ''
      const rect = wrapper.getBoundingClientRect()
      const canvas = document.createElement('canvas')
      canvas.width = rect.width || 340; canvas.height = rect.height || 200
      canvas.style.cssText = 'width:100%;height:200px;background:#ffffff;display:block;touch-action:none;cursor:crosshair;box-sizing:border-box;'
      wrapper.appendChild(canvas)
      this.nativeCanvas = canvas; this.nativeCtx = canvas.getContext('2d')
      this.nativeCtx.strokeStyle = '#333'; this.nativeCtx.lineWidth = 3; this.nativeCtx.lineCap = 'round'; this.nativeCtx.lineJoin = 'round'
      const self = this
      canvas.addEventListener('pointerdown', (e) => { e.preventDefault(); self.isDrawing = true; self.hasDrawn = true; const p = self.getCanvasPos(e); self.lastX = p.x; self.lastY = p.y })
      canvas.addEventListener('pointermove', (e) => { if (!self.isDrawing || !self.nativeCtx) return; e.preventDefault(); const p = self.getCanvasPos(e); self.nativeCtx.beginPath(); self.nativeCtx.moveTo(self.lastX, self.lastY); self.nativeCtx.lineTo(p.x, p.y); self.nativeCtx.stroke(); self.lastX = p.x; self.lastY = p.y })
      canvas.addEventListener('pointerup', () => { self.isDrawing = false })
      canvas.addEventListener('pointerleave', () => { self.isDrawing = false })
    },

    getCanvasPos(e) { const r = this.nativeCanvas.getBoundingClientRect(); return { x: e.clientX - r.left, y: e.clientY - r.top } },
    onClearClick() { if (!this.nativeCanvas || !this.nativeCtx) return; this.nativeCtx.fillStyle = '#fff'; this.nativeCtx.fillRect(0, 0, this.nativeCanvas.width, this.nativeCanvas.height); this.hasDrawn = false },
    onConfirmClick() { if (!this.hasDrawn || !this.nativeCanvas) { uni.showToast({ title: '请先签名', icon: 'none' }); return }; this.signatureImage = this.nativeCanvas.toDataURL('image/png'); this.showSignModal = false },

    handleApprove() {
      if (!this.signatureImage) { uni.showToast({ title: '请先签名', icon: 'none' }); return }
      uni.showLoading({ title: '提交中...' })
      const self = this; const userInfo = uni.getStorageSync('userInfo') || {}
      uni.request({
        url: '/api/leave/' + this.detail.id + '/approve', method: 'POST',
        data: { approverEmployeeNo: userInfo.employeeNo || 'EMP002', signatureData: this.signatureImage, remark: this.approveRemark },
        success(r) {
          uni.hideLoading()
          if (r.statusCode === 200) { uni.showToast({ title: '审批成功', icon: 'success' }); setTimeout(() => uni.navigateBack(), 1500) }
          else uni.showToast({ title: '审批失败', icon: 'none' })
        },
        fail() { uni.hideLoading(); uni.showToast({ title: '审批失败', icon: 'none' }) }
      })
    },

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

<style scoped>
.container { padding: 20rpx; min-height: 100vh; background: #f5f7fa; }
.card { background: #fff; border-radius: 20rpx; padding: 30rpx; }
.title { font-size: 36rpx; font-weight: bold; color: #333; text-align: center; margin-bottom: 30rpx; }
.section-subtitle { font-size: 30rpx; font-weight: bold; color: #333; margin-top: 30rpx; margin-bottom: 20rpx; padding-top: 30rpx; border-top: 1rpx solid #f0f0f0; }
.info-row { display: flex; align-items: flex-start; padding: 16rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.info-row .label { color: #666; width: 160rpx; font-size: 26rpx; flex-shrink: 0; }
.info-row .value { color: #333; font-size: 26rpx; flex: 1; }
.info-row .value.highlight { color: #667eea; font-weight: bold; font-size: 32rpx; }
.info-row .value.reason { line-height: 1.6; }
.signature-preview { margin-top: 20rpx; }
.signature-label { font-size: 26rpx; color: #666; margin-bottom: 12rpx; display: block; }
.empty-sign { width: 100%; height: 200rpx; border: 2rpx dashed #ccc; border-radius: 12rpx; display: flex; align-items: center; justify-content: center; background: #fafafa; }
.sign-placeholder { color: #999; font-size: 28rpx; }
.image-box { position: relative; border: 2rpx solid #eee; border-radius: 12rpx; padding: 16rpx; background: #fff; }
.re-sign { position: absolute; top: 16rpx; right: 16rpx; color: #667eea; font-size: 24rpx; }
.signature-img { width: 100%; max-height: 200rpx; }
.signature-display { margin-top: 20rpx; }
.form-item { margin-top: 24rpx; }
.form-item .label { display: block; font-size: 26rpx; color: #666; margin-bottom: 12rpx; }
.textarea { width: 100%; padding: 20rpx; border: 2rpx solid #e0e0e0; border-radius: 12rpx; font-size: 28rpx; box-sizing: border-box; background: #fff; }
.button-group { margin-top: 30rpx; }
.submit-btn { width: 100%; height: 88rpx; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; border: none; border-radius: 12rpx; font-size: 32rpx; font-weight: bold; }
.submit-btn::after { border: none; }
.approved-section { margin-top: 30rpx; padding-top: 30rpx; border-top: 1rpx solid #f0f0f0; }
.approved-badge { display: inline-block; background: #f6ffed; color: #52c41a; padding: 12rpx 32rpx; border-radius: 8rpx; font-size: 28rpx; font-weight: bold; margin-bottom: 20rpx; }
.modal-mask { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.6); z-index: 999; display: flex; align-items: center; justify-content: center; }
.modal-content { width: 86%; max-width: 500px; background: #fff; border-radius: 20rpx; padding: 30rpx; box-shadow: 0 10rpx 40rpx rgba(0,0,0,0.2); }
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