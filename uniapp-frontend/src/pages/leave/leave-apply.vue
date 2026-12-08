<template>
  <view class="apply-container">
    <view class="card form-card">
      <view class="form-title">调休申请表</view>

      <view class="form-item">
        <text class="label">姓名</text>
        <input class="input" :value="formData.name" disabled placeholder="自动填充" />
      </view>

      <view class="form-item">
        <text class="label">所在部门</text>
        <input class="input" :value="formData.department" disabled placeholder="自动填充" />
      </view>

      <view class="form-item">
        <text class="label">联系方式</text>
        <input class="input" v-model="formData.contact" placeholder="请输入联系方式" :disabled="!canEdit" />
      </view>

      <view class="form-item">
        <text class="label">请假类型</text>
        <view class="picker" @click="canEdit && (showLeaveTypePicker = true)">{{ getLeaveTypeLabel(formData.leaveType) }}</view>
      </view>

      <view class="form-item">
        <text class="label">调休地点</text>
        <input class="input" :value="formData.location" disabled placeholder="广州" />
      </view>

      <view class="form-item">
        <text class="label">申请日期</text>
        <view class="picker" @click="openDatePicker">{{ formatDate(formData.applyDate) || '请选择日期' }}</view>
      </view>

      <view class="form-item">
        <text class="label">请假时间</text>
        <view class="date-range">
          <view class="date-picker" @click="openLeaveDatePicker">{{ formatDate(formData.leaveDate) || '开始日期' }}</view>
          <text class="date-separator">至</text>
          <view class="date-picker" @click="openLeaveDateEndPicker">{{ formatDate(formData.leaveDateEnd) || '结束日期' }}</view>
        </view>
      </view>

      <view class="form-item">
        <text class="label">具体时间</text>
        <view class="time-range">
          <view class="time-picker" @click="canEdit && (showStartTimePicker = true)">{{ formData.startTime || '开始时间' }}</view>
          <text class="time-separator">至</text>
          <view class="time-picker" @click="canEdit && (showEndTimePicker = true)">{{ formData.endTime || '结束时间' }}</view>
        </view>
      </view>

      <view class="form-item result-item">
        <text class="label">请假时长</text>
        <view class="result-value">
          <text class="hours">{{ calculatedDuration }}</text>
        </view>
      </view>

      <view class="form-item">
        <text class="label">事由</text>
        <textarea class="textarea" v-model="formData.reason" placeholder="请输入请假事由" rows="3" :disabled="!canEdit" />
      </view>

      <view class="form-item">
        <text class="label">工作代理人</text>
        <input class="input" v-model="formData.workAgent" placeholder="请输入工作代理人姓名" :disabled="!canEdit" />
      </view>

      <view class="form-item">
        <text class="label">联系电话</text>
        <input class="input" v-model="formData.phone" placeholder="请输入联系电话" :disabled="!canEdit" />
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

    <view v-if="showLeaveDateEndPicker" class="picker-overlay" @click="showLeaveDateEndPicker = false">
      <view class="picker-content" @click.stop>
        <view class="picker-header">
          <text class="cancel-btn" @click="showLeaveDateEndPicker = false">取消</text>
          <text class="confirm-btn" @click="confirmLeaveDateEnd">确定</text>
        </view>
        <picker-view class="picker-view" :value="leaveDateEndValue" @change="onLeaveDateEndChange">
          <picker-view-column><view v-for="y in years" :key="y" class="picker-item">{{ y }}年</view></picker-view-column>
          <picker-view-column><view v-for="m in months" :key="m" class="picker-item">{{ m }}月</view></picker-view-column>
          <picker-view-column><view v-for="d in days" :key="d" class="picker-item">{{ d }}日</view></picker-view-column>
        </picker-view>
      </view>
    </view>

    <!-- 时间选择器 -->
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

    <!-- 请假类型选择器 -->
    <view v-if="showLeaveTypePicker" class="picker-overlay" @click="showLeaveTypePicker = false">
      <view class="picker-content" @click.stop>
        <view class="picker-header">
          <text class="cancel-btn" @click="showLeaveTypePicker = false">取消</text>
          <text class="confirm-btn" @click="confirmLeaveType">确定</text>
        </view>
        <picker-view class="picker-view" :value="leaveTypeValue" @change="onLeaveTypeChange">
          <picker-view-column>
            <view v-for="(label, key) in leaveTypeOptions" :key="key" class="picker-item">{{ label }}</view>
          </picker-view-column>
        </picker-view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user.js'
import { request } from '@/utils/request.js'
import { formatDate, toDateParam } from '@/utils/date.js'
import { calcLeaveHours, formatDuration } from '@/utils/work-hours.js'
import { DEFAULT_LOCATION, LEAVE_TYPE_LABELS, getLeaveTypeLabel } from '@/constants/application.js'

const userStore = useUserStore()

const now = new Date()
const YEARS = Array.from({ length: 7 }, (_, index) => now.getFullYear() - 3 + index)
const MONTHS = Array.from({ length: 12 }, (_, index) => index + 1)
const DAYS = Array.from({ length: 31 }, (_, index) => index + 1)
const HOURS = Array.from({ length: 24 }, (_, index) => String(index).padStart(2, '0'))
const HALF_HOURS = ['00', '30']

// 与模板中的变量名保持一致
const years = YEARS
const months = MONTHS
const days = DAYS
const hoursArr = HOURS
const halfHours = HALF_HOURS

const leaveTypeOptions = LEAVE_TYPE_LABELS
const leaveTypeKeys = Object.keys(LEAVE_TYPE_LABELS)

const editId = ref(null)
const showDatePicker = ref(false)
const showLeaveDatePicker = ref(false)
const showLeaveDateEndPicker = ref(false)
const showStartTimePicker = ref(false)
const showEndTimePicker = ref(false)
const showLeaveTypePicker = ref(false)

const formData = ref({
  name: '',
  department: '',
  contact: '',
  leaveType: 'OVERTIME_COMPENSATE',
  location: DEFAULT_LOCATION,
  applyDate: new Date(),
  leaveDate: new Date(),
  leaveDateEnd: new Date(),
  startTime: '08:30',
  endTime: '17:00',
  reason: '',
  workAgent: '',
  phone: '',
  status: 'DRAFT'
})

/** 把日期转成 picker-view 需要的 [年, 月, 日] 索引 */
const toPickerValue = (date) => {
  const value = date instanceof Date && !Number.isNaN(date.getTime()) ? date : new Date()
  return [
    Math.max(YEARS.indexOf(value.getFullYear()), 0),
    MONTHS.indexOf(value.getMonth() + 1),
    DAYS.indexOf(value.getDate())
  ]
}

const dateValue = ref(toPickerValue(formData.value.applyDate))
const leaveDateValue = ref(toPickerValue(formData.value.leaveDate))
const leaveDateEndValue = ref(toPickerValue(formData.value.leaveDateEnd))
const startTimeValue = ref([HOURS.indexOf('08'), HALF_HOURS.indexOf('30')])
const endTimeValue = ref([HOURS.indexOf('17'), HALF_HOURS.indexOf('00')])
const leaveTypeValue = ref([Math.max(leaveTypeKeys.indexOf(formData.value.leaveType), 0)])

const canEdit = computed(() => !editId.value || formData.value.status === 'DRAFT')

// 仅用于表单实时预览，落库以服务端计算结果为准
const calculatedHours = computed(() =>
  calcLeaveHours({
    leaveDate: formData.value.leaveDate,
    leaveDateEnd: formData.value.leaveDateEnd,
    startTime: formData.value.startTime,
    endTime: formData.value.endTime
  })
)

const calculatedDuration = computed(() => formatDuration(calculatedHours.value))

const pickDate = (value, pickerValue) => {
  const [yearIndex, monthIndex, dayIndex] = pickerValue
  const day = DAYS[dayIndex] || 1
  return new Date(YEARS[yearIndex], MONTHS[monthIndex] - 1, day)
}

const openDatePicker = () => {
  if (!canEdit.value) return
  dateValue.value = toPickerValue(formData.value.applyDate)
  showDatePicker.value = true
}

const openLeaveDatePicker = () => {
  if (!canEdit.value) return
  leaveDateValue.value = toPickerValue(formData.value.leaveDate)
  showLeaveDatePicker.value = true
}

const openLeaveDateEndPicker = () => {
  if (!canEdit.value) return
  leaveDateEndValue.value = toPickerValue(formData.value.leaveDateEnd)
  showLeaveDateEndPicker.value = true
}

const onDateChange = (event) => {
  dateValue.value = event.detail.value
}

const confirmDate = () => {
  formData.value.applyDate = pickDate(formData.value.applyDate, dateValue.value)
  showDatePicker.value = false
}

const onLeaveDateChange = (event) => {
  leaveDateValue.value = event.detail.value
}

const confirmLeaveDate = () => {
  formData.value.leaveDate = pickDate(formData.value.leaveDate, leaveDateValue.value)
  showLeaveDatePicker.value = false
}

const onLeaveDateEndChange = (event) => {
  leaveDateEndValue.value = event.detail.value
}

const confirmLeaveDateEnd = () => {
  formData.value.leaveDateEnd = pickDate(formData.value.leaveDateEnd, leaveDateEndValue.value)
  showLeaveDateEndPicker.value = false
}

const onStartTimeChange = (event) => {
  startTimeValue.value = event.detail.value
}

const confirmStartTime = () => {
  formData.value.startTime = `${HOURS[startTimeValue.value[0]]}:${HALF_HOURS[startTimeValue.value[1]]}`
  showStartTimePicker.value = false
}

const onEndTimeChange = (event) => {
  endTimeValue.value = event.detail.value
}

const confirmEndTime = () => {
  formData.value.endTime = `${HOURS[endTimeValue.value[0]]}:${HALF_HOURS[endTimeValue.value[1]]}`
  showEndTimePicker.value = false
}

const onLeaveTypeChange = (event) => {
  leaveTypeValue.value = event.detail.value
}

const confirmLeaveType = () => {
  formData.value.leaveType = leaveTypeKeys[leaveTypeValue.value[0]]
  showLeaveTypePicker.value = false
}

const applyDetail = (data) => {
  formData.value.name = data.name || data.applicantName || ''
  formData.value.department = data.department || ''
  formData.value.contact = data.contact || ''
  formData.value.leaveType = data.leaveType || 'OVERTIME_COMPENSATE'
  formData.value.location = data.location || DEFAULT_LOCATION
  formData.value.applyDate = data.applyDate ? new Date(String(data.applyDate).replace(/-/g, '/')) : new Date()
  formData.value.leaveDate = data.leaveDate ? new Date(String(data.leaveDate).replace(/-/g, '/')) : new Date()
  formData.value.leaveDateEnd = data.leaveDateEnd
    ? new Date(String(data.leaveDateEnd).replace(/-/g, '/'))
    : formData.value.leaveDate
  formData.value.startTime = data.startTime || '08:30'
  formData.value.endTime = data.endTime || '17:00'
  formData.value.reason = data.reason || ''
  formData.value.workAgent = data.workAgent || ''
  formData.value.phone = data.phone || ''
  formData.value.status = data.status || 'DRAFT'
}

const loadEditData = async () => {
  try {
    const data = await request({ url: `/leave/${editId.value}`, method: 'GET' })
    applyDetail(data)
  } catch (e) {
    uni.showToast({ title: e.message || '加载失败', icon: 'none' })
  }
}

/** 工时不传给后端，由服务端统一重算 */
const buildPayload = (status) => ({
  applicantName: formData.value.name,
  contact: formData.value.contact,
  leaveType: formData.value.leaveType,
  location: formData.value.location,
  applyDate: toDateParam(formData.value.applyDate),
  leaveDate: toDateParam(formData.value.leaveDate),
  leaveDateEnd: toDateParam(formData.value.leaveDateEnd),
  startTime: formData.value.startTime,
  endTime: formData.value.endTime,
  reason: formData.value.reason,
  workAgent: formData.value.workAgent,
  phone: formData.value.phone,
  status
})

const submitForm = (status) =>
  request({
    url: editId.value ? `/leave/${editId.value}` : '/leave',
    method: editId.value ? 'PUT' : 'POST',
    data: buildPayload(status)
  })

const handleSaveDraft = async () => {
  if (!formData.value.reason) {
    uni.showToast({ title: '请输入请假事由', icon: 'none' })
    return
  }
  try {
    await submitForm('DRAFT')
    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 1500)
  } catch (e) {
    uni.showToast({ title: e.message || '保存失败', icon: 'none' })
  }
}

const handleSubmit = async () => {
  if (!formData.value.leaveDate) {
    uni.showToast({ title: '请选择请假日期', icon: 'none' })
    return
  }
  if (!formData.value.startTime || !formData.value.endTime) {
    uni.showToast({ title: '请选择请假时间', icon: 'none' })
    return
  }
  if (calculatedHours.value <= 0) {
    uni.showToast({ title: '结束时间必须晚于开始时间', icon: 'none' })
    return
  }
  if (!formData.value.reason) {
    uni.showToast({ title: '请输入请假事由', icon: 'none' })
    return
  }
  try {
    await submitForm('PENDING')
    uni.showToast({ title: '提交成功', icon: 'success' })
    setTimeout(() => uni.reLaunch({ url: '/pages/index/index' }), 1500)
  } catch (e) {
    uni.showToast({ title: e.message || '提交失败', icon: 'none' })
  }
}

const goBack = () => {
  uni.navigateBack()
}

onLoad((options) => {
  const userInfo = userStore.userInfo || uni.getStorageSync('userInfo')
  if (userInfo) {
    formData.value.name = userInfo.name || ''
    formData.value.department = userInfo.department || ''
  }
  if (options && options.id) {
    editId.value = options.id
    loadEditData()
  }
})
</script>

<style scoped>
.apply-container { min-height: 100vh; background: #f5f7fa; padding: 20rpx; }
.card { background: #fff; border-radius: 20rpx; padding: 30rpx; }
.form-title { font-size: 36rpx; font-weight: bold; color: #333; text-align: center; margin-bottom: 40rpx; padding-bottom: 20rpx; border-bottom: 2rpx solid #f0f0f0; }
.form-item { margin-bottom: 30rpx; }
.form-item .label { display: block; font-size: 28rpx; color: #333; margin-bottom: 16rpx; font-weight: 500; }
.input, .picker, .date-picker, .time-picker { width: 100%; height: 88rpx; padding: 0 24rpx; border: 2rpx solid #e0e0e0; border-radius: 12rpx; font-size: 28rpx; display: flex; align-items: center; color: #333; box-sizing: border-box; }
.input:disabled { background: #f5f5f5; color: #999; }
.date-range, .time-range { display: flex; align-items: center; gap: 20rpx; }
.date-picker, .time-picker { flex: 1; }
.date-separator, .time-separator { font-size: 28rpx; color: #666; }
.result-item { background: #f8f9fa; padding: 24rpx; border-radius: 12rpx; }
.result-value .hours { font-size: 40rpx; font-weight: bold; color: #667eea; }
.textarea { width: 100%; padding: 24rpx; border: 2rpx solid #e0e0e0; border-radius: 12rpx; font-size: 28rpx; }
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