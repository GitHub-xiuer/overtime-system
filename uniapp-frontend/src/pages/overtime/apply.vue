<template>
  <view class="apply-container">
    <view class="card form-card">
      <view class="form-title">{{ isEdit ? '编辑加班申请' : '加班申请表' }}</view>

      <view class="form-item">
        <text class="label">账号名称</text>
        <input
          class="input"
          v-model="formData.applicantName"
          disabled
          placeholder="自动填充"
        />
      </view>

      <view class="form-item">
        <text class="label">职位</text>
        <input
          class="input"
          v-model="formData.position"
          disabled
          placeholder="自动填充"
        />
      </view>

      <view class="form-item">
        <text class="label">申请日期</text>
        <view class="picker" @click="canEdit && (showDatePicker = true)">
          {{ formatDate(formData.applyDate) || '请选择日期' }}
        </view>
      </view>

      <view class="form-item">
        <text class="label">加班类型</text>
        <view class="picker" @click="canEdit && (showTypePicker = true)">
          {{ getTypeLabel(formData.overtimeType) || '请选择加班类型' }}
        </view>
      </view>

      <view class="form-item">
        <text class="label">预备加班时间</text>
        <view class="time-range">
          <view class="time-picker" @click="canEdit && (showStartTimePicker = true)">
            {{ formData.startTime || '开始时间' }}
          </view>
          <text class="time-separator">至</text>
          <view class="time-picker" @click="canEdit && (showEndTimePicker = true)">
            {{ formData.endTime || '结束时间' }}
          </view>
        </view>
      </view>

      <view class="form-item result-item">
        <text class="label">预备加班时长</text>
        <view class="result-value">
          <text class="hours">{{ calculateHours.toFixed(1) }}</text>
          <text class="unit">小时</text>
        </view>
      </view>

      <view class="form-item">
        <text class="label">实际加班时长</text>
        <view class="result-value">
          <text class="hours">{{ calculateHours.toFixed(1) }}</text>
          <text class="unit">小时</text>
        </view>
      </view>

      <view class="form-item">
        <text class="label">加班原因</text>
        <textarea
          class="textarea"
          v-model="formData.reason"
          placeholder="请输入加班原因"
          rows="3"
          :disabled="!canEdit"
        />
      </view>

      <view class="button-group" v-if="canEdit">
        <button class="save-draft-btn" @click="handleSaveDraft">保存草稿</button>
        <button class="submit-btn" @click="handleSubmit">提交审批</button>
      </view>
      <view class="button-group" v-else>
        <button class="submit-btn" @click="goBack">返回</button>
      </view>
    </view>

    <!-- 日期选择器 -->
    <view v-if="showDatePicker" class="picker-overlay" @click="showDatePicker = false">
      <view class="picker-content" @click.stop>
        <view class="picker-header">
          <text class="cancel-btn" @click="showDatePicker = false">取消</text>
          <text class="confirm-btn" @click="confirmDate">确定</text>
        </view>
        <view class="picker-body">
          <picker-view class="picker-view" :value="dateValue" @change="onDateChange">
            <picker-view-column class="picker-column">
              <view v-for="y in years" :key="y" class="picker-item">{{ y }}年</view>
            </picker-view-column>
            <picker-view-column class="picker-column">
              <view v-for="m in months" :key="m" class="picker-item">{{ m }}月</view>
            </picker-view-column>
            <picker-view-column class="picker-column">
              <view v-for="d in days" :key="d" class="picker-item">{{ d }}日</view>
            </picker-view-column>
          </picker-view>
        </view>
      </view>
    </view>

    <!-- 加班类型选择器 -->
    <view v-if="showTypePicker" class="picker-overlay" @click="showTypePicker = false">
      <view class="picker-content" @click.stop>
        <view class="picker-header">
          <text class="cancel-btn" @click="showTypePicker = false">取消</text>
          <text class="confirm-btn" @click="confirmType">确定</text>
        </view>
        <view class="type-list">
          <view
            v-for="type in overtimeTypes"
            :key="type.value"
            class="type-item"
            :class="{ active: formData.overtimeType === type.value }"
            @click="formData.overtimeType = type.value"
          >
            {{ type.label }}
          </view>
        </view>
      </view>
    </view>

    <!-- 开始时间选择器 -->
    <view v-if="showStartTimePicker" class="picker-overlay" @click="showStartTimePicker = false">
      <view class="picker-content" @click.stop>
        <view class="picker-header">
          <text class="cancel-btn" @click="showStartTimePicker = false">取消</text>
          <text class="confirm-btn" @click="confirmStartTime">确定</text>
        </view>
        <view class="picker-body">
          <picker-view class="picker-view" :value="startTimeValue" @change="onStartTimeChange">
            <picker-view-column class="picker-column">
              <view v-for="h in hours" :key="h" class="picker-item">{{ h }}时</view>
            </picker-view-column>
            <picker-view-column class="picker-column">
              <view v-for="m in minutes" :key="m" class="picker-item">{{ m }}分</view>
            </picker-view-column>
          </picker-view>
        </view>
      </view>
    </view>

    <!-- 结束时间选择器 -->
    <view v-if="showEndTimePicker" class="picker-overlay" @click="showEndTimePicker = false">
      <view class="picker-content" @click.stop>
        <view class="picker-header">
          <text class="cancel-btn" @click="showEndTimePicker = false">取消</text>
          <text class="confirm-btn" @click="confirmEndTime">确定</text>
        </view>
        <view class="picker-body">
          <picker-view class="picker-view" :value="endTimeValue" @change="onEndTimeChange">
            <picker-view-column class="picker-column">
              <view v-for="h in hours" :key="h" class="picker-item">{{ h }}时</view>
            </picker-view-column>
            <picker-view-column class="picker-column">
              <view v-for="m in minutes" :key="m" class="picker-item">{{ m }}分</view>
            </picker-view-column>
          </picker-view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user.js'
import { request } from '@/utils/request.js'

const userStore = useUserStore()

// 编辑模式的 id
const editId = ref(null)
const isEdit = computed(() => {
  return editId.value !== null && 
         editId.value !== undefined && 
         editId.value !== '' && 
         editId.value !== 'undefined'
})

// 是否为查看模式
const isViewOnly = ref(false)

// 是否为草稿状态（只有草稿才能编辑保存或重新提交）
const isDraft = computed(() => {
  return formData.value.status === 'DRAFT'
})

// 是否可编辑（新增/草稿，且不是查看模式）
const canEdit = computed(() => {
  if (isViewOnly.value) return false // 查看模式，不可编辑
  if (!isEdit.value) return true // 新增模式总是可编辑
  return isDraft.value // 编辑模式只有草稿才可编辑
})

const showDatePicker = ref(false)
const showTypePicker = ref(false)
const showStartTimePicker = ref(false)
const showEndTimePicker = ref(false)

// 日期选择器数据
const now = new Date()
const years = []
for (let i = now.getFullYear() - 1; i <= now.getFullYear() + 1; i++) {
  years.push(i)
}
const months = []
for (let i = 1; i <= 12; i++) {
  months.push(i)
}
const days = []
for (let i = 1; i <= 31; i++) {
  days.push(i)
}

// 时间选择器数据
const hours = []
for (let i = 0; i <= 23; i++) {
  hours.push(i.toString().padStart(2, '0'))
}
const minutes = ['00', '30']

// 日期选择器当前值
const dateValue = ref([
  years.indexOf(now.getFullYear()),
  months.indexOf(now.getMonth() + 1),
  days.indexOf(now.getDate())
])

const startTimeValue = ref([hours.indexOf('09'), minutes.indexOf('00')])
const endTimeValue = ref([hours.indexOf('18'), minutes.indexOf('00')])

const overtimeTypes = [
  { label: '工作日加班', value: 'WORKDAY' },
  { label: '周末加班', value: 'WEEKEND' },
  { label: '法定节假日', value: 'HOLIDAY' }
]

const formData = ref({
  applicantName: '',
  position: '',
  applyDate: null,
  overtimeType: 'WORKDAY',
  startTime: '',
  endTime: '',
  reason: '',
  status: 'DRAFT'
})

const calculateHours = computed(() => {
  if (!formData.value.startTime || !formData.value.endTime) {
    return 0
  }
  const [startHour, startMin] = formData.value.startTime.split(':').map(Number)
  const [endHour, endMin] = formData.value.endTime.split(':').map(Number)
  
  const startMinutes = startHour * 60 + startMin
  const endMinutes = endHour * 60 + endMin
  
  if (endMinutes <= startMinutes) {
    return 0
  }
  
  // 计算小时，以0.5为单位
  const totalMinutes = endMinutes - startMinutes
  const hours = Math.ceil(totalMinutes / 30) * 0.5
  return hours
})

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${(d.getMonth() + 1).toString().padStart(2, '0')}-${d.getDate().toString().padStart(2, '0')}`
}

const getTypeLabel = (type) => {
  const t = overtimeTypes.find(item => item.value === type)
  return t ? t.label : ''
}

const onDateChange = (e) => {
  dateValue.value = e.detail.value
}

const confirmDate = () => {
  const year = years[dateValue.value[0]]
  const month = months[dateValue.value[1]]
  const day = days[dateValue.value[2]]
  formData.value.applyDate = new Date(year, month - 1, day)
  showDatePicker.value = false
}

const confirmType = () => {
  showTypePicker.value = false
}

const onStartTimeChange = (e) => {
  startTimeValue.value = e.detail.value
}

const confirmStartTime = () => {
  const hour = hours[startTimeValue.value[0]]
  const minute = minutes[startTimeValue.value[1]]
  formData.value.startTime = `${hour}:${minute}`
  showStartTimePicker.value = false
}

const onEndTimeChange = (e) => {
  endTimeValue.value = e.detail.value
}

const confirmEndTime = () => {
  const hour = hours[endTimeValue.value[0]]
  const minute = minutes[endTimeValue.value[1]]
  formData.value.endTime = `${hour}:${minute}`
  showEndTimePicker.value = false
}

// 加载编辑数据
const loadEditData = async () => {
  try {
    const res = await request({
      url: `/overtime/${editId.value}`,
      method: 'GET'
    })
    
    formData.value.applicantName = res.applicantName || ''
    formData.value.position = res.position || ''
    formData.value.applyDate = res.applyDate ? new Date(res.applyDate) : null
    formData.value.overtimeType = res.overtimeType || 'WORKDAY'
    formData.value.startTime = res.startTime || ''
    formData.value.endTime = res.endTime || ''
    formData.value.reason = res.reason || ''
    formData.value.status = res.status || 'DRAFT'
    
    // 设置日期选择器
    if (res.applyDate) {
      const d = new Date(res.applyDate)
      dateValue.value = [
        years.indexOf(d.getFullYear()),
        months.indexOf(d.getMonth() + 1),
        days.indexOf(d.getDate())
      ]
    }
    
    // 设置时间选择器
    if (res.startTime) {
      const [h, m] = res.startTime.split(':')
      startTimeValue.value = [hours.indexOf(h), minutes.indexOf(m + '')]
    }
    if (res.endTime) {
      const [h, m] = res.endTime.split(':')
      endTimeValue.value = [hours.indexOf(h), minutes.indexOf(m + '')]
    }
  } catch (e) {
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
}

const handleSaveDraft = async () => {
  if (!formData.value.reason) {
    uni.showToast({ title: '请输入加班原因', icon: 'none' })
    return
  }
  
  formData.value.status = 'DRAFT'
  try {
    if (isEdit.value) {
      await request({
        url: `/overtime/${editId.value}`,
        method: 'PUT',
        data: {
          ...formData.value,
          hours: calculateHours.value,
          actualHours: calculateHours.value
        }
      })
    } else {
      await request({
        url: '/overtime',
        method: 'POST',
        data: {
          ...formData.value,
          hours: calculateHours.value,
          actualHours: calculateHours.value
        }
      })
    }
    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
  } catch (e) {
    uni.showToast({ title: '保存失败', icon: 'none' })
  }
}

const handleSubmit = async () => {
  if (!formData.value.applyDate) {
    uni.showToast({ title: '请选择申请日期', icon: 'none' })
    return
  }
  if (!formData.value.startTime || !formData.value.endTime) {
    uni.showToast({ title: '请选择加班时间', icon: 'none' })
    return
  }
  if (calculateHours.value <= 0) {
    uni.showToast({ title: '结束时间必须大于开始时间', icon: 'none' })
    return
  }
  if (!formData.value.reason) {
    uni.showToast({ title: '请输入加班原因', icon: 'none' })
    return
  }
  
  formData.value.status = 'PENDING'
  try {
    if (isEdit.value) {
      await request({
        url: `/overtime/${editId.value}`,
        method: 'PUT',
        data: {
          ...formData.value,
          hours: calculateHours.value,
          actualHours: calculateHours.value
        }
      })
    } else {
      await request({
        url: '/overtime',
        method: 'POST',
        data: {
          ...formData.value,
          hours: calculateHours.value,
          actualHours: calculateHours.value
        }
      })
    }
    uni.showToast({ title: '提交成功', icon: 'success' })
    setTimeout(() => {
      uni.reLaunch({
        url: '/pages/index/index'
      })
    }, 1500)
  } catch (e) {
    uni.showToast({ title: '提交失败', icon: 'none' })
  }
}

const goBack = () => {
  uni.navigateBack()
}

onLoad((options) => {
  const userInfo = uni.getStorageSync('userInfo')
  if (userInfo) {
    formData.value.applicantName = userInfo.name || ''
    formData.value.position = userInfo.position || ''
  }
  
  // 检查是否为查看模式
  if (options && options.view && options.view === 'true') {
    isViewOnly.value = true
  }
  
  // 从 URL 参数中获取 id
  if (options && options.id) {
    editId.value = options.id
    loadEditData()
  }
})
</script>

<style scoped>
.apply-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 20rpx;
}

.card {
  background: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
}

.form-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  text-align: center;
  margin-bottom: 40rpx;
  padding-bottom: 20rpx;
  border-bottom: 2rpx solid #f0f0f0;
}

.form-item {
  margin-bottom: 30rpx;
}

.form-item .label {
  display: block;
  font-size: 28rpx;
  color: #333;
  margin-bottom: 16rpx;
  font-weight: 500;
}

.input {
  width: 100%;
  height: 88rpx;
  padding: 0 24rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  font-size: 28rpx;
  box-sizing: border-box;
}

.input:disabled {
  background: #f5f5f5;
  color: #999;
}

.picker {
  width: 100%;
  height: 88rpx;
  padding: 0 24rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  font-size: 28rpx;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  color: #333;
}

.time-range {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.time-picker {
  flex: 1;
  height: 88rpx;
  padding: 0 24rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  font-size: 28rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #333;
  box-sizing: border-box;
}

.time-separator {
  font-size: 28rpx;
  color: #666;
}

.result-item {
  background: #f8f9fa;
  padding: 24rpx;
  border-radius: 12rpx;
}

.result-value {
  display: flex;
  align-items: baseline;
  gap: 8rpx;
}

.result-value .hours {
  font-size: 56rpx;
  font-weight: bold;
  color: #667eea;
}

.result-value .unit {
  font-size: 28rpx;
  color: #666;
}

.textarea {
  width: 100%;
  padding: 24rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  font-size: 28rpx;
  box-sizing: border-box;
}

.button-group {
  display: flex;
  gap: 20rpx;
  margin-top: 40rpx;
}

.save-draft-btn {
  flex: 1;
  height: 88rpx;
  background: #f5f5f5;
  color: #333;
  border: none;
  border-radius: 12rpx;
  font-size: 28rpx;
}

.submit-btn {
  flex: 1;
  height: 88rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 12rpx;
  font-size: 28rpx;
  font-weight: bold;
}

.save-draft-btn::after,
.submit-btn::after {
  border: none;
}

.picker-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  z-index: 200;
}

.picker-content {
  background: #fff;
  border-radius: 24rpx 24rpx 0 0;
  width: 100%;
  overflow: hidden;
}

.picker-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.cancel-btn,
.confirm-btn {
  font-size: 28rpx;
}

.cancel-btn {
  color: #999;
}

.confirm-btn {
  color: #667eea;
  font-weight: bold;
}

.picker-body {
  height: 400rpx;
}

.picker-view {
  height: 100%;
}

.picker-column {
  display: flex;
  justify-content: center;
}

.picker-item {
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
}

.type-list {
  max-height: 400rpx;
  overflow-y: auto;
}

.type-item {
  padding: 30rpx;
  text-align: center;
  font-size: 28rpx;
  color: #333;
  border-bottom: 1rpx solid #f0f0f0;
}

.type-item.active {
  background: #f5f7fa;
  color: #667eea;
  font-weight: bold;
}
</style>
