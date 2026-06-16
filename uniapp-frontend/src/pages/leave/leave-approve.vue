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

        <!-- ========== 待审批：显示签名审批区域 ========== -->
        <view class="approve-section">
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
            <button class="submit-btn" @tap="handleApprove">完成审批</button>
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
          <div id="signCanvasWrapper" style="width:100%;height:200px;background:#fff;border:1px solid #eee;border-radius:8px;overflow:hidden;"></div>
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

<script>
export default {
  data() {
    return {
      detail: null,
      approveRemark: '',
      signatureImage: '',
      showSignModal: false,
      nativeCanvas: null,
      nativeCtx: null,
      isDrawing: false,
      hasDrawn: false,
      lastX: 0,
      lastY: 0
    }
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
  computed: {
    calculatedDuration() {
      if (!this.detail || !this.detail.leaveDate || !this.detail.startTime || !this.detail.endTime) return '-'
      const startDate = new Date(this.detail.leaveDate)
      const endDate = this.detail.leaveDateEnd ? new Date(this.detail.leaveDateEnd) : new Date(this.detail.leaveDate)
      const [sh, sm] = this.detail.startTime.split(':').map(Number)
      const [eh, em] = this.detail.endTime.split(':').map(Number)
      const daysDiff = Math.ceil((endDate.getTime() - startDate.getTime()) / (1000 * 60 * 60 * 24)) + 1
      if (daysDiff > 1) {
        const fullDays = daysDiff - 1
        const hours = Math.ceil((eh * 60 + em - sh * 60 - sm) / 30) * 0.5
        if (hours <= 0) return fullDays + '日'
        return fullDays + '日 ' + Math.max(hours, 0).toFixed(1) + '小时'
      }
      const hours = Math.ceil((eh * 60 + em - sh * 60 - sm) / 30) * 0.5
      if (hours >= 8) return '1日'
      if (hours <= 0) return '-'
      return hours.toFixed(1) + '小时'
    }
  },
  methods: {
    getLeaveTypeLabel(type) {
      const map = { ANNUAL: '年休假', SICK: '事假', MARRIAGE: '婚假', MATERNITY: '产假', PATERNITY: '陪产假', CARING: '护理假', FUNERAL: '丧假', OVERTIME_COMPENSATE: '调休' }
      return map[type] || '调休'
    },
    formatDate(date) {
      if (!date) return ''
      const d = new Date(date)
      return d.getFullYear() + '-' + (d.getMonth() + 1).toString().padStart(2, '0') + '-' + d.getDate().toString().padStart(2, '0')
    },

    // === 签名相关 ===
    openSignModal() {
      console.log('打开签名弹窗')
      this.showSignModal = true
      this.hasDrawn = false
      const self = this
      setTimeout(function() { self.initSignCanvas() }, 400)
    },
    closeSignModal() {
      this.showSignModal = false
    },
    initSignCanvas() {
      const wrapper = document.getElementById('signCanvasWrapper')
      if (!wrapper) { console.log('找不到画布容器'); return }
      wrapper.innerHTML = ''
      const rect = wrapper.getBoundingClientRect()
      const w = rect.width || 340
      const h = rect.height || 200
      const canvas = document.createElement('canvas')
      canvas.width = w
      canvas.height = h
      canvas.style.width = w + 'px'
      canvas.style.height = h + 'px'
      canvas.style.background = '#fff'
      canvas.style.display = 'block'
      canvas.style.touchAction = 'none'
      canvas.style.cursor = 'crosshair'
      wrapper.appendChild(canvas)
      this.nativeCanvas = canvas
      this.nativeCtx = canvas.getContext('2d')
      this.nativeCtx.strokeStyle = '#333'
      this.nativeCtx.lineWidth = 3
      this.nativeCtx.lineCap = 'round'
      this.nativeCtx.lineJoin = 'round'
      const self = this
      canvas.addEventListener('pointerdown', function(e) {
        e.preventDefault()
        self.isDrawing = true
        self.hasDrawn = true
        const pos = self.getCanvasPos(e)
        self.lastX = pos.x
        self.lastY = pos.y
      })
      canvas.addEventListener('pointermove', function(e) {
        if (!self.isDrawing || !self.nativeCtx) return
        e.preventDefault()
        const pos = self.getCanvasPos(e)
        self.nativeCtx.beginPath()
        self.nativeCtx.moveTo(self.lastX, self.lastY)
        self.nativeCtx.lineTo(pos.x, pos.y)
        self.nativeCtx.stroke()
        self.lastX = pos.x
        self.lastY = pos.y
      })
      canvas.addEventListener('pointerup', function() { self.isDrawing = false })
      canvas.addEventListener('pointerleave', function() { self.isDrawing = false })
    },
    getCanvasPos(e) {
      const rect = this.nativeCanvas.getBoundingClientRect()
      return { x: e.clientX - rect.left, y: e.clientY - rect.top }
    },
    clearSignature() {
      if (!this.nativeCanvas || !this.nativeCtx) return
      this.nativeCtx.fillStyle = '#fff'
      this.nativeCtx.fillRect(0, 0, this.nativeCanvas.width, this.nativeCanvas.height)
      this.hasDrawn = false
    },
    confirmSignature() {
      if (!this.hasDrawn || !this.nativeCanvas) {
        uni.showToast({ title: '请先签名', icon: 'none' })
        return
      }
      this.signatureImage = this.nativeCanvas.toDataURL('image/png')
      this.showSignModal = false
      console.log('签名完成，长度:', this.signatureImage.length)
    },

    // === 提交审批 ===
    handleApprove() {
      console.log('=== 点击完成审批 ===')
      console.log('签名图片:', this.signatureImage ? '有' : '无')
      if (!this.signatureImage) {
        uni.showToast({ title: '请先签名', icon: 'none' })
        return
      }
      uni.showLoading({ title: '提交中...' })
      const self = this
      const userInfo = uni.getStorageSync('userInfo') || {}

      uni.request({
        url: '/api/leave/' + this.detail.id + '/approve',
        method: 'POST',
        data: {
          approverEmployeeNo: userInfo.employeeNo || 'EMP002',
          signatureData: this.signatureImage,
          remark: this.approveRemark
        },
        success: function(res) {
          uni.hideLoading()
          if (res.statusCode === 200 || res.statusCode === 201) {
            uni.showToast({ title: '审批成功', icon: 'success' })
            setTimeout(function() { uni.navigateBack() }, 1500)
          } else {
            uni.showToast({ title: '审批失败', icon: 'none' })
          }
        },
        fail: function(err) {
          uni.hideLoading()
          console.error('审批请求失败:', err)
          uni.showToast({ title: '审批失败', icon: 'none' })
        }
      })
    },

    // === 加载详情 ===
    loadDetail(id) {
      const self = this
      console.log('加载调休详情 id=', id)
      uni.request({
        url: '/api/leave/' + id,
        method: 'GET',
        success: function(res) {
          console.log('加载结果 statusCode=', res.statusCode, 'data=', res.data)
          if (res.statusCode === 200) {
            self.detail = res.data
            console.log('detail.status=', res.data.status)
          } else {
            uni.showToast({ title: '加载失败', icon: 'none' })
          }
        },
        fail: function(e) {
          console.error('加载失败:', e)
          uni.showToast({ title: '加载失败', icon: 'none' })
        }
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
.button-group { margin-top: 30rpx; }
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