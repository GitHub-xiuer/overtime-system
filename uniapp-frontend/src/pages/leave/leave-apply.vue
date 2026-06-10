<template>
  <view class="apply-container">
    <view class="card form-card">
      <view class="form-title">{{ isEdit ? '编辑调休申请' : '调休申请表' }}</view>

      <view class="form-item">
        <text class="label">账号名称</text>
        <input class="input" :value="formData.applicantName" disabled placeholder="自动填充" />
      </view>

      <view class="form-item">
        <text class="label">职位</text>
        <input class="input" :value="formData.position" disabled placeholder="自动填充" />
      </view>

      <view class="form-item">
        <text class="label">申请日期</text>
        <view class="picker" @click="canEdit && (showDatePicker = true)">{{ formatDate(formData.applyDate) || '请选择日期' }}</view>
      </view>

      <view class="form-item">
        <text class="label">调休日期</text>
        <view class="picker" @click="canEdit && (showLeaveDatePicker = true)">{{ formatDate(formData.leaveDate) || '请选择调休日期' }}</view>
      </view>

      <view class="form-item">
        <text class="label">调休时间</text>
        <view class="time-range">
          <view class="time-picker" @click="canEdit && (showStartTimePicker = true)">{{ formData.startTime || '开始时间' }}</view>
          <text class="time-separator">至</text>
          <view class="time-picker" @click="canEdit && (showEndTimePicker = true)">{{ formData.endTime || '结束时间' }}</view>
        </view>
      </view>

      <view class="form-item result-item">
        <text class="label">调休时长</text>
        <view class="result-value">
          <text class="hours">{{ calculateHours.toFixed(1) }}</text>
          <text class="unit">小时</text>
        </view>
      </view>

      <view class="form-item">
        <text class="label">调休原因</text>
        <textarea class="textarea" v-model="formData.reason" placeholder="请输入调休原因" rows="3" :disabled="!canEdit" />
      </view>

      <view class="button-group" v-if="canEdit">
        <button class="save-draft-btn" @click="handleSaveDraft">保存草稿</button>
        <button class="submit-btn" @click="handleSubmit">提交审批</button>
      </view>
      <view class="button-group" v-else>
        <button class="submit-btn" @click="goBack">返回</button>
      </view>
    </view>

    <view v-if="showDatePicker" class="picker-overlay" @click="showDatePicker = false">
      <view class="picker-content" @click.stop>
        <view class="picker-header">
          <text class="cancel-btn" @click="showDatePicker = false">取消</text>
          <text class="confirm-btn" @click="confirmDate">确定</text>
        </view>
        <picker-view class="picker-view" :value="dateValue" @change="onDateChange">
          <picker-view-column><view v-for="y in years" :key="y" class="picker-item">{{ y }}年</view></picker-view-column>
          <picker-view-column><view v-for="m in months" :key="m" class="picker-item">{{ m }}月</view></picker-view-column>
          <picker-view-column><view v-for="d in days" :key="d" class="picker-item">{{ d }}日</view></picker-view-column>
        </picker-view>
      </view>
    </view>

    <view v-if="showLeaveDatePicker" class="picker-overlay" @click="showLeaveDatePicker = false">
      <view class="picker-content" @click.stop>
        <view class="picker-header">
          <text class="cancel-btn" @click="showLeaveDatePicker = false">取消</text>
          <text class="confirm-btn" @click="confirmLeaveDate">确定</text>
        </view>
        <picker-view class="picker-view" :value="leaveDateValue" @change="onLeaveDateChange">
          <picker-view-column><view v-for="y in years" :key="y" class="picker-item">{{ y }}年</view></picker-view-column>
          <picker-view-column><view v-for="m in months" :key="m" class="picker-item">{{ m }}月</view></picker-view-column>
          <picker-view-column><view v-for="d in days" :key="d" class="picker-item">{{ d }}日</view></picker-view-column>
        </picker-view>
      </view>
    </view>

    <view v-if="showStartTimePicker" class="picker-overlay" @click="showStartTimePicker = false">
      <view class="picker-content" @click.stop>
        <view class="picker-header">
          <text class="cancel-btn" @click="showStartTimePicker = false">取消</text>
          <text class="confirm-btn" @click="confirmStartTime">确定</text>
        </view>
        <picker-view class="picker-view" :value="startTimeValue" @change="onStartTimeChange">
          <picker-view-column><view v-for="h in hoursArr" :key="h" class="picker-item">{{ h }}时</view></picker-view-column>
          <picker-view-column><view v-for="m in halfHours" :key="m" class="picker-item">{{ m }}分</view></picker-view-column>
        </picker-view>
      </view>
    </view>

    <view v-if="showEndTimePicker" class="picker-overlay" @click="showEndTimePicker = false">
      <view class="picker-content" @click.stop>
        <view class="picker-header">
          <text class="cancel-btn" @click="showEndTimePicker = false">取消</text>
          <text class="confirm-btn" @click="confirmEndTime">确定</text>
        </view>
        <picker-view class="picker-view" :value="endTimeValue" @change="onEndTimeChange">
          <picker-view-column><view v-for="h in hoursArr" :key="h" class="picker-item">{{ h }}时</view></picker-view-column>
          <picker-view-column><view v-for="m in halfHours" :key="m" class="picker-item">{{ m }}分</view></picker-view-column>
        </picker-view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { request } from '@/utils/request.js'

const now = new Date()
const years = []; for (let i = now.getFullYear() - 1; i <= now.getFullYear() + 1; i++) years.push(i)
const months = []; for (let i = 1; i <= 12; i++) months.push(i)
const days = []; for (let i = 1; i <= 31; i++) days.push(i)
const hoursArr = []; for (let i = 0; i <= 23; i++) hoursArr.push(i.toString().padStart(2, '0'))
const halfHours = ['00', '30']

const editId = ref(null)
const _viewOnly = ref(false)
const showDatePicker = ref(false); const showLeaveDatePicker = ref(false)
const showStartTimePicker = ref(false); const showEndTimePicker = ref(false)
const dateValue = ref([years.indexOf(now.getFullYear()), months.indexOf(now.getMonth() + 1), days.indexOf(now.getDate())])
const leaveDateValue = ref([years.indexOf(now.getFullYear()), months.indexOf(now.getMonth() + 1), days.indexOf(now.getDate())])
const startTimeValue = ref([hoursArr.indexOf('09'), 0]); const endTimeValue = ref([hoursArr.indexOf('18'), 0])

const formData = reactive({ applicantName: '', position: '', applyDate: null, leaveDate: null, startTime: '', endTime: '', reason: '', status: 'DRAFT' })

const isEdit = computed(() => editId.value != null)
const canEdit = computed(() => { if (_viewOnly.value) return false; if (!isEdit.value) return true; return formData.status === 'DRAFT' })

const calculateHours = computed(() => {
  if (!formData.startTime || !formData.endTime) return 0
  const [sh, sm] = formData.startTime.split(':').map(Number); const [eh, em] = formData.endTime.split(':').map(Number)
  const start = sh * 60 + sm; const end = eh * 60 + em
  if (end <= start) return 0
  return Math.ceil((end - start) / 30) * 0.5
})

function formatDate(date) { if (!date) return ''; const d = new Date(date); return `${d.getFullYear()}-${(d.getMonth() + 1).toString().padStart(2, '0')}-${d.getDate().toString().padStart(2, '0')}` }

function onDateChange(e) { dateValue.value = e.detail.value }
function confirmDate() { formData.applyDate = new Date(years[dateValue.value[0]], months[dateValue.value[1]] - 1, days[dateValue.value[2]]); showDatePicker.value = false }
function onLeaveDateChange(e) { leaveDateValue.value = e.detail.value }
function confirmLeaveDate() { formData.leaveDate = new Date(years[leaveDateValue.value[0]], months[leaveDateValue.value[1]] - 1, days[leaveDateValue.value[2]]); showLeaveDatePicker.value = false }
function onStartTimeChange(e) { startTimeValue.value = e.detail.value }
function confirmStartTime() { formData.startTime = `${hoursArr[startTimeValue.value[0]]}:${halfHours[startTimeValue.value[1]]}`; showStartTimePicker.value = false }
function onEndTimeChange(e) { endTimeValue.value = e.detail.value }
function confirmEndTime() { formData.endTime = `${hoursArr[endTimeValue.value[0]]}:${halfHours[endTimeValue.value[1]]}`; showEndTimePicker.value = false }

async function loadEditData() {
  try {
    const res = await request({ url: `/leave/${editId.value}`, method: 'GET' })
    formData.applicantName = res.applicantName || ''; formData.position = res.position || ''
    formData.applyDate = res.applyDate ? new Date(res.applyDate) : null; formData.leaveDate = res.leaveDate ? new Date(res.leaveDate) : null
    formData.startTime = res.startTime || ''; formData.endTime = res.endTime || ''
    formData.reason = res.reason || ''; formData.status = res.status || 'DRAFT'
  } catch (e) {}
}

async function handleSaveDraft() {
  if (!formData.reason) { uni.showToast({ title: '请输入调休原因', icon: 'none' }); return }
  formData.status = 'DRAFT'
  try {
    if (isEdit.value) await request({ url: `/leave/${editId.value}`, method: 'PUT', data: { ...formData, hours: calculateHours.value, actualHours: calculateHours.value } })
    else await request({ url: '/leave', method: 'POST', data: { ...formData, hours: calculateHours.value, actualHours: calculateHours.value } })
    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => { uni.navigateBack() }, 1500)
  } catch (e) { uni.showToast({ title: '保存失败', icon: 'none' }) }
}

async function handleSubmit() {
  if (!formData.applyDate) { uni.showToast({ title: '请选择申请日期', icon: 'none' }); return }
  if (!formData.leaveDate) { uni.showToast({ title: '请选择调休日期', icon: 'none' }); return }
  if (!formData.startTime || !formData.endTime) { uni.showToast({ title: '请选择调休时间', icon: 'none' }); return }
  if (calculateHours.value <= 0) { uni.showToast({ title: '结束时间必须大于开始时间', icon: 'none' }); return }
  if (!formData.reason) { uni.showToast({ title: '请输入调休原因', icon: 'none' }); return }
  formData.status = 'PENDING'
  try {
    if (isEdit.value) await request({ url: `/leave/${editId.value}`, method: 'PUT', data: { ...formData, hours: calculateHours.value, actualHours: calculateHours.value } })
    else await request({ url: '/leave', method: 'POST', data: { ...formData, hours: calculateHours.value, actualHours: calculateHours.value } })
    uni.showToast({ title: '提交成功', icon: 'success' })
    setTimeout(() => { uni.reLaunch({ url: '/pages/index/index' }) }, 1500)
  } catch (e) { uni.showToast({ title: '提交失败', icon: 'none' }) }
}

function goBack() { uni.navigateBack() }

onLoad((options) => {
  const userInfo = uni.getStorageSync('userInfo')
  if (userInfo) { formData.applicantName = userInfo.name || ''; formData.position = userInfo.position || '' }
  if (options && options.view) _viewOnly.value = true
  if (options && options.id) { editId.value = options.id; loadEditData() }
})
</script>

<style scoped>
.apply-container { min-height: 100vh; background: #f5f7fa; padding: 20rpx; }
.card { background: #fff; border-radius: 20rpx; padding: 30rpx; }
.form-title { font-size: 36rpx; font-weight: bold; color: #333; text-align: center; margin-bottom: 40rpx; padding-bottom: 20rpx; border-bottom: 2rpx solid #f0f0f0; }
.form-item { margin-bottom: 30rpx; }
.form-item .label { display: block; font-size: 28rpx; color: #333; margin-bottom: 16rpx; font-weight: 500; }
.input, .picker { width: 100%; height: 88rpx; padding: 0 24rpx; border: 2rpx solid #e0e0e0; border-radius: 12rpx; font-size: 28rpx; display: flex; align-items: center; color: #333; box-sizing: border-box; }
.input:disabled { background: #f5f5f5; color: #999; }
.time-range { display: flex; align-items: center; gap: 20rpx; }
.time-picker { flex: 1; height: 88rpx; padding: 0 24rpx; border: 2rpx solid #e0e0e0; border-radius: 12rpx; font-size: 28rpx; display: flex; align-items: center; justify-content: center; color: #333; box-sizing: border-box; }
.time-separator { font-size: 28rpx; color: #666; }
.result-item { background: #f8f9fa; padding: 24rpx; border-radius: 12rpx; }
.result-value { display: flex; align-items: baseline; gap: 8rpx; }
.result-value .hours { font-size: 56rpx; font-weight: bold; color: #667eea; }
.result-value .unit { font-size: 28rpx; color: #666; }
.textarea { width: 100%; padding: 24rpx; border: 2rpx solid #e0e0e0; border-radius: 12rpx; font-size: 28rpx; box-sizing: border-box; }
.button-group { display: flex; gap: 20rpx; margin-top: 40rpx; }
.save-draft-btn { flex: 1; height: 88rpx; background: #f5f5f5; color: #333; border: none; border-radius: 12rpx; font-size: 28rpx; }
.submit-btn { flex: 1; height: 88rpx; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; border: none; border-radius: 12rpx; font-size: 28rpx; font-weight: bold; }
.save-draft-btn::after, .submit-btn::after { border: none; }
.picker-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.5); display: flex; align-items: flex-end; z-index: 200; }
.picker-content { background: #fff; border-radius: 24rpx 24rpx 0 0; width: 100%; }
.picker-header { display: flex; justify-content: space-between; padding: 30rpx; border-bottom: 1rpx solid #f0f0f0; }
.cancel-btn { font-size: 28rpx; color: #999; }
.confirm-btn { font-size: 28rpx; color: #667eea; font-weight: bold; }
.picker-view { height: 400rpx; }
.picker-item { height: 80rpx; display: flex; align-items: center; justify-content: center; font-size: 28rpx; }
</style>