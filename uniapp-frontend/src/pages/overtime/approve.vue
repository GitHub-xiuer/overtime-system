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
            <button class="submit-btn" @click="handleApprove">完成审批</button>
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
          <div id="signCanvasWrapper" style="width:100%;height:200px;background:#fff;border:1px solid #eee;border-radius:8px;overflow:hidden;"></div>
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
      if (currentPage && currentPage.options) {
        const id = currentPage.options.id
        if (id) {
          self.loadDetail(id)
        }
      }
    }, 100)
  },
  methods: {
    getTypeLabel(type) {
      const typeMap = {
        WORKDAY: '工作日加班',
        WEEKEND: '周末加班',
        HOLIDAY: '法定节假日'
      }
      return typeMap[type] || type
    },
    formatDate(date) {
      if (!date) return ''
      const d = new Date(date)
      const y = d.getFullYear()
      const m = (d.getMonth() + 1).toString().padStart(2, '0')
      const dd = d.getDate().toString().padStart(2, '0')
      return y + '-' + m + '-' + dd
    },
    formatDateTime(dateTime) {
      if (!dateTime) return ''
      const d = new Date(dateTime)
      const h = d.getHours().toString().padStart(2, '0')
      const mi = d.getMinutes().toString().padStart(2, '0')
      return this.formatDate(d) + ' ' + h + ':' + mi
    },

    // ========== 签名功能 ==========
    // 打开签名
    openSignModal() {
      this.showSignModal = true
      this.hasDrawn = false
      const self = this
      setTimeout(function() {
        self.initSignCanvas()
      }, 400)
    },

    // 关闭
    onMaskClick() {
      this.showSignModal = false
    },
    onCloseClick() {
      this.showSignModal = false
    },

    // 核心：初始化原生 canvas
    initSignCanvas() {
      // 用原生 DOM API 获取容器
      const wrapper = document.getElementById('signCanvasWrapper')
      if (!wrapper) {
        console.log('没找到 signCanvasWrapper')
        return
      }
      // 清空
      wrapper.innerHTML = ''

      // 获取容器实际尺寸
      const rect = wrapper.getBoundingClientRect()
      const width = rect.width || 340
      const height = rect.height || 200

      // 直接创建真实的 HTML canvas
      const canvas = document.createElement('canvas')
      canvas.width = width
      canvas.height = height
      canvas.style.width = width + 'px'
      canvas.style.height = height + 'px'
      canvas.style.background = '#ffffff'
      canvas.style.display = 'block'
      canvas.style.touchAction = 'none'
      canvas.style.cursor = 'crosshair'
      canvas.style.boxSizing = 'border-box'

      wrapper.appendChild(canvas)

      this.nativeCanvas = canvas
      this.nativeCtx = canvas.getContext('2d')

      // 设置画笔
      this.nativeCtx.strokeStyle = '#333333'
      this.nativeCtx.lineWidth = 3
      this.nativeCtx.lineCap = 'round'
      this.nativeCtx.lineJoin = 'round'

      // 绑定原生 pointer 事件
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
        const ctx = self.nativeCtx
        ctx.beginPath()
        ctx.moveTo(self.lastX, self.lastY)
        ctx.lineTo(pos.x, pos.y)
        ctx.stroke()
        self.lastX = pos.x
        self.lastY = pos.y
      })
      canvas.addEventListener('pointerup', function(e) {
        self.isDrawing = false
      })
      canvas.addEventListener('pointerleave', function(e) {
        self.isDrawing = false
      })
    },

    getCanvasPos(e) {
      const rect = this.nativeCanvas.getBoundingClientRect()
      return {
        x: e.clientX - rect.left,
        y: e.clientY - rect.top
      }
    },

    // 清除
    onClearClick() {
      if (!this.nativeCanvas || !this.nativeCtx) return
      const c = this.nativeCanvas
      const ctx = this.nativeCtx
      ctx.fillStyle = '#ffffff'
      ctx.fillRect(0, 0, c.width, c.height)
      this.hasDrawn = false
    },

    // 确定签名
    onConfirmClick() {
      if (!this.hasDrawn || !this.nativeCanvas) {
        uni.showToast({ title: '请先签名', icon: 'none' })
        return
      }
      const dataUrl = this.nativeCanvas.toDataURL('image/png')
      this.signatureImage = dataUrl
      this.showSignModal = false
    },

    // ========== 提交审批 ==========
    handleApprove() {
      if (!this.signatureImage) {
        uni.showToast({ title: '请先签名', icon: 'none' })
        return
      }
      uni.showLoading({ title: '提交中...' })
      const self = this
      const userInfo = uni.getStorageSync('userInfo') || {}
      const approverEmployeeNo = userInfo.employeeNo || 'EMP002'

      // 用 uni.request 直接调用，URL 走相对路径通过 Vite 代理转发
      uni.request({
        url: '/api/overtime/' + this.detail.id + '/approve',
        method: 'POST',
        data: {
          approverEmployeeNo: approverEmployeeNo,
          signatureData: this.signatureImage,
          remark: this.approveRemark
        },
        success: function(res) {
          uni.hideLoading()
          if (res.statusCode === 200 || res.statusCode === 201) {
            uni.showToast({ title: '审批成功', icon: 'success' })
            setTimeout(function() {
              uni.navigateBack()
            }, 1500)
          } else {
            uni.showToast({ title: '审批失败', icon: 'none' })
          }
        },
        fail: function(err) {
          uni.hideLoading()
          console.error('审批失败', err)
          uni.showToast({ title: '审批失败', icon: 'none' })
        }
      })
    },

    // ========== 加载详情 ==========
    loadDetail(id) {
      const self = this
      uni.request({
        url: '/api/overtime/' + id,
        method: 'GET',
        success: function(res) {
          if (res.statusCode === 200) {
            self.detail = res.data
          } else {
            uni.showToast({ title: '加载失败', icon: 'none' })
          }
        },
        fail: function() {
          uni.showToast({ title: '加载失败', icon: 'none' })
        }
      })
    }
  }
}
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
