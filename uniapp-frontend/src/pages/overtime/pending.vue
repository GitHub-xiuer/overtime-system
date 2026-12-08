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
          <SignaturePad ref="signPadRef" canvas-id="pendingSignPad" :height="200" tip="" />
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

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { request } from '@/utils/request.js'
import { formatDate, formatDateTime } from '@/utils/date.js'
import SignaturePad from '@/components/SignaturePad.vue'

const OVERTIME_TYPE_LABELS = {
  WORKDAY: '工作日加班',
  WEEKEND: '周末加班',
  HOLIDAY: '法定节假日'
}

const pendingList = ref([])
const batchMode = ref(false)
const selectedIds = ref([])
const showSignModal = ref(false)
const batchRemark = ref('')
const signPadRef = ref(null)

const allSelected = computed(
  () => pendingList.value.length > 0 && selectedIds.value.length === pendingList.value.length
)

const getOvertimeTypeLabel = (type) => OVERTIME_TYPE_LABELS[type] || '加班'

const itemKey = (item) => `${item._type}-${item.id}`

const loadData = async () => {
  // 单个接口失败不影响另一类单据展示
  const [overtimeList, leaveList] = await Promise.all([
    request({ url: '/overtime/pending', method: 'GET' }).catch(() => []),
    request({ url: '/leave/pending', method: 'GET' }).catch(() => [])
  ])

  const merged = [
    ...(overtimeList || []).map((item) => ({ ...item, _type: 'overtime' })),
    ...(leaveList || []).map((item) => ({ ...item, _type: 'leave' }))
  ]
  merged.sort(
    (a, b) => new Date(b.createTime || b.applyDate || 0) - new Date(a.createTime || a.applyDate || 0)
  )
  pendingList.value = merged
}

const onItemClick = (item) => {
  if (batchMode.value) {
    toggleSelect(itemKey(item))
    return
  }
  if (item._type === 'overtime') {
    uni.navigateTo({ url: `/pages/overtime/approve?id=${item.id}` })
  } else {
    uni.navigateTo({ url: `/pages/leave/leave-approve?id=${item.id}` })
  }
}

const enterBatchMode = () => {
  batchMode.value = true
  selectedIds.value = []
}

const exitBatchMode = () => {
  batchMode.value = false
  selectedIds.value = []
}

const toggleSelectAll = () => {
  selectedIds.value = allSelected.value ? [] : pendingList.value.map(itemKey)
}

const toggleSelect = (key) => {
  const index = selectedIds.value.indexOf(key)
  if (index > -1) {
    selectedIds.value.splice(index, 1)
  } else {
    selectedIds.value.push(key)
  }
}

const openSignModal = () => {
  showSignModal.value = true
}

const closeSignModal = () => {
  showSignModal.value = false
}

const onClearClick = () => {
  signPadRef.value?.clear()
}

const submitBatchApprove = async () => {
  const signatureData = await signPadRef.value.toDataUrl()

  const overtimeIds = []
  const leaveIds = []
  selectedIds.value.forEach((key) => {
    const [type, idText] = key.split('-')
    const id = Number(idText)
    if (type === 'overtime') {
      overtimeIds.push(id)
    } else {
      leaveIds.push(id)
    }
  })

  const payload = (ids) => ({
    ids,
    status: 'APPROVED',
    signatureData,
    remark: batchRemark.value
  })

  uni.showLoading({ title: '批量审批中...', mask: true })
  try {
    const jobs = []
    if (overtimeIds.length > 0) {
      jobs.push(request({ url: '/overtime/batch-approve', method: 'POST', data: payload(overtimeIds) }))
    }
    if (leaveIds.length > 0) {
      jobs.push(request({ url: '/leave/batch-approve', method: 'POST', data: payload(leaveIds) }))
    }
    await Promise.all(jobs)

    uni.hideLoading()
    uni.showToast({ title: '批量审批成功', icon: 'success' })
    closeSignModal()
    exitBatchMode()
    loadData()
  } catch (e) {
    uni.hideLoading()
    uni.showToast({ title: e.message || '审批失败', icon: 'none' })
  }
}

const onConfirmClick = () => {
  if (!signPadRef.value?.hasDrawn()) {
    uni.showToast({ title: '请先签名', icon: 'none' })
    return
  }
  submitBatchApprove()
}

onShow(() => {
  loadData()
})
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