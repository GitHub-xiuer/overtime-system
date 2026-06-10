<template>
  <view class="container">
    <view class="card">
      <view class="title">待审批</view>

      <view class="toolbar">
        <view v-if="!batchMode" class="toolbar-left">
          <button class="batch-btn" @click="enterBatchMode">批量审批</button>
        </view>
        <view v-else class="toolbar-left">
          <button class="cancel-btn" @click="exitBatchMode">取消</button>
          <text class="select-all" @click="toggleSelectAll">{{ allSelected ? '取消全选' : '全选' }}</text>
        </view>
        <view v-if="batchMode" class="toolbar-right">
          <text class="select-count">{{ selectedIds.length }}/{{ pendingList.length }}</text>
        </view>
      </view>

      <view v-if="pendingList.length === 0" class="empty-state"><text>暂无待审批申请</text></view>

      <view v-else class="list">
        <view v-for="item in pendingList" :key="item._type + '-' + item.id" class="list-item" :class="{ selected: batchMode && selectedIds.includes(item._type + '-' + item.id) }">
          <view class="item-main" @click="onItemClick(item)">
            <view v-if="batchMode" class="checkbox-area" @click.stop="toggleSelect(item._type + '-' + item.id)">
              <view class="checkbox" :class="{ checked: selectedIds.includes(item._type + '-' + item.id) }">
                <text v-if="selectedIds.includes(item._type + '-' + item.id)" class="check-mark">✓</text>
              </view>
            </view>
            <view class="item-content">
              <view class="item-header">
                <text class="type-badge" :class="item._type === 'overtime' ? 'type-overtime' : 'type-leave'">
                  {{ item._type === 'overtime' ? getOvertimeTypeLabel(item.overtimeType) : '调休' }}
                </text>
                <text class="status pending">待审批</text>
              </view>
              <view class="item-body">
                <view class="info-row"><text class="label">申请人</text><text class="value">{{ item.applicantName }}</text></view>
                <view class="info-row"><text class="label">申请日期</text><text class="value">{{ formatDate(item.applyDate) }}</text></view>
                <view class="info-row"><text class="label">{{ item._type === 'overtime' ? '加班时长' : '调休时长' }}</text><text class="value highlight">{{ item.actualHours || item.hours || 0 }} 小时</text></view>
                <view class="info-row"><text class="label">提交时间</text><text class="value">{{ formatDateTime(item.createTime) }}</text></view>
              </view>
            </view>
            <view v-if="!batchMode" class="item-arrow">›</view>
          </view>
        </view>
      </view>
    </view>

    <view v-if="batchMode && selectedIds.length > 0" class="bottom-bar">
      <text class="selected-count">已选 {{ selectedIds.length }} 条</text>
      <button class="sign-approve-btn" @click="openSignModal">签名并审批</button>
    </view>

    <view v-if="showSignModal" class="modal-mask" @click="onMaskClick">
      <view class="modal-content" @click.stop="">
        <view class="modal-header">
          <text class="modal-title">批量审批 — 签名确认</text>
          <text class="modal-close" @click="onCloseClick">×</text>
        </view>
        <view class="canvas-wrapper">
          <div id="signCanvasWrapper" style="width:100%;height:200px;background:#fff;border:1px solid #eee;border-radius:8px;overflow:hidden;"></div>
        </view>
        <view class="canvas-tip">签名将应用于已选的 {{ selectedIds.length }} 条记录</view>
        <view class="form-item">
          <text class="label">审批意见（可选）</text>
          <textarea class="textarea" v-model="batchRemark" placeholder="请输入统一审批意见" rows="2" />
        </view>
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
    return { pendingList: [], batchMode: false, selectedIds: [], showSignModal: false, batchRemark: '', signatureImage: '', nativeCanvas: null, nativeCtx: null, isDrawing: false, hasDrawn: false, lastX: 0, lastY: 0 }
  },
  computed: { allSelected() { return this.pendingList.length > 0 && this.selectedIds.length === this.pendingList.length } },
  mounted() { this.loadData() },
  methods: {
    getOvertimeTypeLabel(type) { const m = { WORKDAY: '工作日加班', WEEKEND: '周末加班', HOLIDAY: '法定节假日' }; return m[type] || '加班' },
    formatDate(date) { if (!date) return ''; const d = new Date(date); return `${d.getFullYear()}-${(d.getMonth()+1).toString().padStart(2,'0')}-${d.getDate().toString().padStart(2,'0')}` },
    formatDateTime(dt) { if (!dt) return ''; const d = new Date(dt); return `${this.formatDate(d)} ${d.getHours().toString().padStart(2,'0')}:${d.getMinutes().toString().padStart(2,'0')}` },

    onItemClick(item) {
      if (this.batchMode) { this.toggleSelect(item._type + '-' + item.id); return }
      if (item._type === 'overtime') uni.navigateTo({ url: `/pages/overtime/approve?id=${item.id}` })
      else uni.navigateTo({ url: `/pages/leave/leave-approve?id=${item.id}` })
    },

    enterBatchMode() { this.batchMode = true; this.selectedIds = [] },
    exitBatchMode() { this.batchMode = false; this.selectedIds = [] },
    toggleSelectAll() { if (this.allSelected) this.selectedIds = []; else this.selectedIds = this.pendingList.map(i => i._type + '-' + i.id) },
    toggleSelect(key) { const idx = this.selectedIds.indexOf(key); if (idx > -1) this.selectedIds.splice(idx, 1); else this.selectedIds.push(key) },

    openSignModal() { this.showSignModal = true; this.hasDrawn = false; const self = this; setTimeout(() => self.initSignCanvas(), 400) },
    onMaskClick() { this.showSignModal = false },
    onCloseClick() { this.showSignModal = false },

    initSignCanvas() {
      const wrapper = document.getElementById('signCanvasWrapper'); if (!wrapper) return
      wrapper.innerHTML = ''; const rect = wrapper.getBoundingClientRect()
      const canvas = document.createElement('canvas'); canvas.width = rect.width || 340; canvas.height = rect.height || 200
      canvas.style.cssText = 'width:100%;height:200px;background:#ffffff;display:block;touch-action:none;cursor:crosshair;box-sizing:border-box;'
      wrapper.appendChild(canvas); this.nativeCanvas = canvas; this.nativeCtx = canvas.getContext('2d')
      this.nativeCtx.strokeStyle = '#333'; this.nativeCtx.lineWidth = 3; this.nativeCtx.lineCap = 'round'; this.nativeCtx.lineJoin = 'round'
      const self = this
      canvas.addEventListener('pointerdown', (e) => { e.preventDefault(); self.isDrawing = true; self.hasDrawn = true; const p = self.getCanvasPos(e); self.lastX = p.x; self.lastY = p.y })
      canvas.addEventListener('pointermove', (e) => { if (!self.isDrawing || !self.nativeCtx) return; e.preventDefault(); const p = self.getCanvasPos(e); self.nativeCtx.beginPath(); self.nativeCtx.moveTo(self.lastX, self.lastY); self.nativeCtx.lineTo(p.x, p.y); self.nativeCtx.stroke(); self.lastX = p.x; self.lastY = p.y })
      canvas.addEventListener('pointerup', () => { self.isDrawing = false })
      canvas.addEventListener('pointerleave', () => { self.isDrawing = false })
    },
    getCanvasPos(e) { const r = this.nativeCanvas.getBoundingClientRect(); return { x: e.clientX - r.left, y: e.clientY - r.top } },
    onClearClick() { if (!this.nativeCanvas || !this.nativeCtx) return; this.nativeCtx.fillStyle = '#fff'; this.nativeCtx.fillRect(0, 0, this.nativeCanvas.width, this.nativeCanvas.height); this.hasDrawn = false },

    onConfirmClick() {
      if (!this.hasDrawn || !this.nativeCanvas) { uni.showToast({ title: '请先签名', icon: 'none' }); return }
      this.signatureImage = this.nativeCanvas.toDataURL('image/png')
      this.showSignModal = false
      this.submitBatchApprove()
    },

    submitBatchApprove() {
      uni.showLoading({ title: '批量审批中...', mask: true })
      const self = this; const userInfo = uni.getStorageSync('userInfo') || {}
      const approverEmployeeNo = userInfo.employeeNo || 'EMP002'

      // 按类型拆分选中条目
      const overtimeIds = []; const leaveIds = []
      this.selectedIds.forEach(key => {
        const [type, idStr] = key.split('-')
        const id = parseInt(idStr)
        if (type === 'overtime') overtimeIds.push(id)
        else leaveIds.push(id)
      })

      const promises = []
      if (overtimeIds.length > 0) {
        promises.push(new Promise((resolve, reject) => {
          uni.request({
            url: '/api/overtime/batch-approve', method: 'POST',
            data: { ids: overtimeIds, approverEmployeeNo, signatureData: self.signatureImage, remark: self.batchRemark },
            success: r => r.statusCode === 200 ? resolve() : reject(r),
            fail: reject
          })
        }))
      }
      if (leaveIds.length > 0) {
        promises.push(new Promise((resolve, reject) => {
          uni.request({
            url: '/api/leave/batch-approve', method: 'POST',
            data: { ids: leaveIds, approverEmployeeNo, signatureData: self.signatureImage, remark: self.batchRemark },
            success: r => r.statusCode === 200 ? resolve() : reject(r),
            fail: reject
          })
        }))
      }

      Promise.all(promises).then(() => {
        uni.hideLoading()
        uni.showToast({ title: '批量审批成功', icon: 'success' })
        self.exitBatchMode()
        self.loadData()
      }).catch(() => {
        uni.hideLoading()
        uni.showToast({ title: '审批失败', icon: 'none' })
      })
    },

    loadData() {
      const self = this
      let overtimeDone = false, leaveDone = false
      const merged = []

      function tryFinish() {
        if (overtimeDone && leaveDone) {
          merged.sort((a, b) => new Date(b.createTime || b.applyDate || 0) - new Date(a.createTime || a.applyDate || 0))
          self.pendingList = merged
        }
      }

      uni.request({
        url: '/api/overtime/pending', method: 'GET',
        success(r) { if (r.statusCode === 200) (r.data || []).forEach(i => merged.push({ ...i, _type: 'overtime' })); overtimeDone = true; tryFinish() },
        fail() { overtimeDone = true; tryFinish() }
      })
      uni.request({
        url: '/api/leave/pending', method: 'GET',
        success(r) { if (r.statusCode === 200) (r.data || []).forEach(i => merged.push({ ...i, _type: 'leave' })); leaveDone = true; tryFinish() },
        fail() { leaveDone = true; tryFinish() }
      })
    }
  }
}
</script>

<style scoped>
.container { padding: 0; min-height: 100vh; background: #f5f7fa; }
.card { background: #fff; margin: 20rpx; border-radius: 20rpx; padding: 30rpx; padding-bottom: 140rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.title { font-size: 36rpx; font-weight: bold; color: #333; text-align: center; margin-bottom: 30rpx; }
.toolbar { display: flex; align-items: center; justify-content: space-between; margin-bottom: 24rpx; padding-bottom: 20rpx; border-bottom: 1rpx solid #f0f0f0; }
.toolbar-left { display: flex; align-items: center; gap: 24rpx; }
.toolbar-right { font-size: 26rpx; color: #999; }
.select-count { font-size: 26rpx; color: #667eea; }
.batch-btn { width: 200rpx; height: 72rpx; line-height: 72rpx; font-size: 28rpx; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; border-radius: 36rpx; }
.batch-btn::after { border: none; }
.cancel-btn { width: 120rpx; height: 72rpx; line-height: 72rpx; font-size: 28rpx; background: #f5f5f5; color: #666; border-radius: 36rpx; }
.cancel-btn::after { border: none; }
.select-all { font-size: 28rpx; color: #667eea; font-weight: 500; }
.empty-state { text-align: center; padding: 120rpx 0; color: #999; font-size: 28rpx; }
.list { display: flex; flex-direction: column; gap: 20rpx; }
.list-item { background: #fff; border-radius: 16rpx; padding: 28rpx; border: 2rpx solid #f0f0f0; transition: all 0.2s; }
.list-item.selected { border-color: #667eea; background: #faf5ff; }
.item-main { display: flex; align-items: flex-start; }
.checkbox-area { margin-right: 20rpx; padding-top: 4rpx; }
.checkbox { width: 44rpx; height: 44rpx; border: 3rpx solid #ddd; border-radius: 10rpx; display: flex; align-items: center; justify-content: center; background: #fff; }
.checkbox.checked { border-color: #667eea; background: #667eea; }
.check-mark { color: #fff; font-size: 28rpx; font-weight: bold; }
.item-content { flex: 1; }
.item-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20rpx; }
.type-badge { padding: 8rpx 24rpx; border-radius: 24rpx; font-size: 24rpx; color: #fff; }
.type-badge.type-overtime { background: #1890ff; }
.type-badge.type-leave { background: #52c41a; }
.status { font-size: 24rpx; padding: 8rpx 20rpx; border-radius: 24rpx; }
.status.pending { background: #fff7e6; color: #fa8c16; }
.item-body { display: grid; grid-template-columns: 1fr 1fr; gap: 16rpx; }
.info-row { display: flex; flex-direction: column; }
.info-row .label { font-size: 24rpx; color: #999; margin-bottom: 6rpx; }
.info-row .value { font-size: 28rpx; color: #333; font-weight: 500; }
.info-row .value.highlight { color: #667eea; font-size: 32rpx; }
.item-arrow { font-size: 36rpx; color: #ccc; padding-left: 16rpx; }
.bottom-bar { position: fixed; bottom: 0; left: 0; right: 0; background: #fff; padding: 24rpx 30rpx; display: flex; align-items: center; justify-content: space-between; box-shadow: 0 -4rpx 20rpx rgba(0,0,0,0.08); z-index: 100; padding-bottom: calc(24rpx + env(safe-area-inset-bottom)); }
.selected-count { font-size: 30rpx; color: #333; font-weight: 600; }
.sign-approve-btn { width: 340rpx; height: 80rpx; line-height: 80rpx; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; font-size: 30rpx; font-weight: bold; border-radius: 40rpx; }
.sign-approve-btn::after { border: none; }
.modal-mask { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.6); z-index: 999; display: flex; align-items: center; justify-content: center; }
.modal-content { width: 86%; max-width: 600px; background: #fff; border-radius: 24rpx; padding: 36rpx; box-shadow: 0 16rpx 48rpx rgba(0,0,0,0.15); }
.modal-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 28rpx; }
.modal-title { font-size: 34rpx; font-weight: bold; color: #333; }
.modal-close { font-size: 52rpx; color: #999; line-height: 1; padding: 10rpx; }
.canvas-wrapper { border: 2rpx solid #eee; border-radius: 16rpx; overflow: hidden; background: #fff; margin-bottom: 16rpx; }
.canvas-tip { text-align: center; color: #999; font-size: 26rpx; margin-bottom: 24rpx; }
.form-item { margin-bottom: 28rpx; }
.form-item .label { display: block; font-size: 28rpx; color: #666; margin-bottom: 12rpx; }
.textarea { width: 100%; padding: 20rpx; border: 2rpx solid #e0e0e0; border-radius: 16rpx; font-size: 28rpx; box-sizing: border-box; }
.modal-actions { display: flex; gap: 24rpx; }
.action-btn { flex: 1; height: 88rpx; font-size: 30rpx; border: none; border-radius: 16rpx; }
.action-btn::after { border: none; }
.action-btn.clear { background: #f5f5f5; color: #666; }
.action-btn.submit { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; }
</style>