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
        <view class="picker" @click="openDatePicker">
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
        <view class="time-picker" @click="openStartTimePicker">
          {{ formData.startTime ? formatDateTime(formData.startTime) : '开始时间' }}
        </view>
        <view class="time-picker" @click="openEndTimePicker">
          {{ formData.endTime ? formatDateTime(formData.endTime) : '结束时间' }}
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

    <!-- 日期选择器（日历风格） -->
    <view v-if="showDatePicker" class="picker-overlay" @click="showDatePicker = false">
      <view class="calendar-modal" @click.stop>
        <view class="calendar-header">
          <text class="calendar-switch" @click="prevMonth">‹</text>
          <text class="calendar-title">{{ calendarYear }}年{{ calendarMonth }}月</text>
          <text class="calendar-switch" @click="nextMonth">›</text>
        </view>
        <view class="calendar-week">
          <text class="week-item">日</text>
          <text class="week-item">一</text>
          <text class="week-item">二</text>
          <text class="week-item">三</text>
          <text class="week-item">四</text>
          <text class="week-item">五</text>
          <text class="week-item">六</text>
        </view>
        <view class="calendar-grid">
          <text
            v-for="(day, i) in calendarDays"
            :key="i"
            class="day-cell"
            :class="{
              'day-empty': !day.value,
              'day-today': day.isToday,
              'day-selected': day.isSelected
            }"
            @click="selectDate(day)"
          >{{ day.value }}</text>
        </view>
        <view class="calendar-footer">
          <button class="calendar-cancel" @click="showDatePicker = false">取消</button>
          <button class="calendar-confirm" @click="selectToday">今天</button>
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

    <!-- 开始时间选择器（日历+时间） -->
    <view v-if="showStartTimePicker" class="picker-overlay" @click="showStartTimePicker = false">
      <view class="calendar-modal" @click.stop>
        <view class="calendar-header">
          <text class="calendar-switch" @click="prevMonthTime('start')">‹</text>
          <text class="calendar-title">{{ timeCalendar.year }}年{{ timeCalendar.month }}月</text>
          <text class="calendar-switch" @click="nextMonthTime('start')">›</text>
        </view>
        <view class="calendar-week">
          <text class="week-item">日</text>
          <text class="week-item">一</text>
          <text class="week-item">二</text>
          <text class="week-item">三</text>
          <text class="week-item">四</text>
          <text class="week-item">五</text>
          <text class="week-item">六</text>
        </view>
        <view class="calendar-grid">
          <text
            v-for="(day, i) in timeCalendar.days"
            :key="i"
            class="day-cell"
            :class="{
              'day-empty': !day.value,
              'day-today': day.isToday,
              'day-selected': day.isSelected
            }"
            @click="selectDateTime(day, 'start')"
          >{{ day.value }}</text>
        </view>
        <view class="time-row">
          <text class="time-label">时：</text>
          <text
            v-for="hourItem in HOUR_OPTIONS"
            :key="hourItem"
            class="time-item"
            :class="{ 'time-item-active': timeCalendar.hour === hourItem }"
            @click="timeCalendar.hour = hourItem"
          >{{ hourItem }}</text>
        </view>
        <view class="time-row">
          <text class="time-label">分：</text>
          <text
            v-for="minuteItem in MINUTE_OPTIONS"
            :key="minuteItem"
            class="time-item"
            :class="{ 'time-item-active': timeCalendar.minute === minuteItem }"
            @click="timeCalendar.minute = minuteItem"
          >{{ minuteItem }}</text>
        </view>
        <view class="calendar-footer">
          <button class="calendar-cancel" @click="showStartTimePicker = false">取消</button>
          <button class="calendar-confirm" @click="confirmDateTime('start')">确定</button>
        </view>
      </view>
    </view>

    <!-- 结束时间选择器（日历+时间） -->
    <view v-if="showEndTimePicker" class="picker-overlay" @click="showEndTimePicker = false">
      <view class="calendar-modal" @click.stop>
        <view class="calendar-header">
          <text class="calendar-switch" @click="prevMonthTime('end')">‹</text>
          <text class="calendar-title">{{ timeCalendarEnd.year }}年{{ timeCalendarEnd.month }}月</text>
          <text class="calendar-switch" @click="nextMonthTime('end')">›</text>
        </view>
        <view class="calendar-week">
          <text class="week-item">日</text>
          <text class="week-item">一</text>
          <text class="week-item">二</text>
          <text class="week-item">三</text>
          <text class="week-item">四</text>
          <text class="week-item">五</text>
          <text class="week-item">六</text>
        </view>
        <view class="calendar-grid">
          <text
            v-for="(day, i) in timeCalendarEnd.days"
            :key="i"
            class="day-cell"
            :class="{
              'day-empty': !day.value,
              'day-today': day.isToday,
              'day-selected': day.isSelected
            }"
            @click="selectDateTime(day, 'end')"
          >{{ day.value }}</text>
        </view>
        <view class="time-row">
          <text class="time-label">时：</text>
          <text
            v-for="hourItem in HOUR_OPTIONS"
            :key="hourItem"
            class="time-item"
            :class="{ 'time-item-active': timeCalendarEnd.hour === hourItem }"
            @click="timeCalendarEnd.hour = hourItem"
          >{{ hourItem }}</text>
        </view>
        <view class="time-row">
          <text class="time-label">分：</text>
          <text
            v-for="minuteItem in MINUTE_OPTIONS"
            :key="minuteItem"
            class="time-item"
            :class="{ 'time-item-active': timeCalendarEnd.minute === minuteItem }"
            @click="timeCalendarEnd.minute = minuteItem"
          >{{ minuteItem }}</text>
        </view>
        <view class="calendar-footer">
          <button class="calendar-cancel" @click="showEndTimePicker = false">取消</button>
          <button class="calendar-confirm" @click="confirmDateTime('end')">确定</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user.js'
import { request } from '@/utils/request.js'
import { formatDate, formatDateTime, parseDate, toDateParam } from '@/utils/date.js'
import { calcOvertimeHours } from '@/utils/work-hours.js'

const userStore = useUserStore()

// 时分选项由模板 v-for 渲染，替代原先手写的 24 + 60 个节点
const HOUR_OPTIONS = Array.from({ length: 24 }, (_, index) => String(index).padStart(2, '0'))
const MINUTE_OPTIONS = Array.from({ length: 60 }, (_, index) => String(index).padStart(2, '0'))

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

// 是否可编辑
const canEdit = computed(() => {
  if (isViewOnly.value) return false
  if (!isEdit.value) return true
  return formData.value.status === 'DRAFT'
})

const showDatePicker = ref(false)
const showTypePicker = ref(false)
const showStartTimePicker = ref(false)
const showEndTimePicker = ref(false)

// === 日期选择器（日历风格） ===
const calendarYear = ref(new Date().getFullYear())
const calendarMonth = ref(new Date().getMonth() + 1)
const calendarDays = ref([])

function buildCalendar() {
  const year = calendarYear.value
  const month = calendarMonth.value
  const firstDay = new Date(year, month - 1, 1)
  const startWeekDay = firstDay.getDay()
  const daysInMonth = new Date(year, month, 0).getDate()
  const today = new Date()
  const sel = formData.value.applyDate ? new Date(formData.value.applyDate) : null

  const cells = []
  for (let i = 0; i < startWeekDay; i++) cells.push({ value: '' })
  for (let d = 1; d <= daysInMonth; d++) {
    cells.push({
      value: d,
      year,
      month,
      isToday: today.getFullYear() === year && today.getMonth() === month - 1 && today.getDate() === d,
      isSelected: sel && sel.getFullYear() === year && sel.getMonth() === month - 1 && sel.getDate() === d
    })
  }
  while (cells.length % 7 !== 0) cells.push({ value: '' })
  calendarDays.value = cells
}

function openDatePicker() {
  if (!canEdit.value) return
  const d = formData.value.applyDate ? new Date(formData.value.applyDate) : new Date()
  calendarYear.value = d.getFullYear()
  calendarMonth.value = d.getMonth() + 1
  buildCalendar()
  showDatePicker.value = true
}

function prevMonth() {
  let m = calendarMonth.value - 1
  let y = calendarYear.value
  if (m < 1) { m = 12; y -= 1 }
  calendarMonth.value = m
  calendarYear.value = y
  buildCalendar()
}

function nextMonth() {
  let m = calendarMonth.value + 1
  let y = calendarYear.value
  if (m > 12) { m = 1; y += 1 }
  calendarMonth.value = m
  calendarYear.value = y
  buildCalendar()
}

function selectDate(day) {
  if (!day.value) return
  formData.value.applyDate = new Date(day.year, day.month - 1, day.value)
  showDatePicker.value = false
}

function selectToday() {
  const t = new Date()
  formData.value.applyDate = t
  showDatePicker.value = false
}

// === 开始/结束时间 —— 日历+时间选择 ===
const timeCalendar = reactive({
  year: new Date().getFullYear(),
  month: new Date().getMonth() + 1,
  days: [],
  hour: '09',
  minute: '00',
  selectedDate: null
})

const timeCalendarEnd = reactive({
  year: new Date().getFullYear(),
  month: new Date().getMonth() + 1,
  days: [],
  hour: '18',
  minute: '00',
  selectedDate: null
})

function buildTimeCalendar(which) {
  const target = which === 'start' ? timeCalendar : timeCalendarEnd
  const year = target.year
  const month = target.month
  const firstDay = new Date(year, month - 1, 1)
  const startWeekDay = firstDay.getDay()
  const daysInMonth = new Date(year, month, 0).getDate()
  const today = new Date()
  const sel = target.selectedDate ? new Date(target.selectedDate) : null

  const cells = []
  for (let i = 0; i < startWeekDay; i++) cells.push({ value: '' })
  for (let d = 1; d <= daysInMonth; d++) {
    cells.push({
      value: d,
      year,
      month,
      isToday: today.getFullYear() === year && today.getMonth() === month - 1 && today.getDate() === d,
      isSelected: sel && sel.getFullYear() === year && sel.getMonth() === month - 1 && sel.getDate() === d
    })
  }
  while (cells.length % 7 !== 0) cells.push({ value: '' })
  target.days = cells
}

function openStartTimePicker() {
  if (!canEdit.value) return
  const d = formData.value.startTime ? new Date(formData.value.startTime) : new Date()
  timeCalendar.year = d.getFullYear()
  timeCalendar.month = d.getMonth() + 1
  timeCalendar.hour = d.getHours().toString().padStart(2, '0')
  timeCalendar.minute = d.getMinutes().toString().padStart(2, '0')
  timeCalendar.selectedDate = `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`
  buildTimeCalendar('start')
  showStartTimePicker.value = true
}

function openEndTimePicker() {
  if (!canEdit.value) return
  const d = formData.value.endTime ? new Date(formData.value.endTime) : new Date()
  timeCalendarEnd.year = d.getFullYear()
  timeCalendarEnd.month = d.getMonth() + 1
  timeCalendarEnd.hour = d.getHours().toString().padStart(2, '0')
  timeCalendarEnd.minute = d.getMinutes().toString().padStart(2, '0')
  timeCalendarEnd.selectedDate = `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`
  buildTimeCalendar('end')
  showEndTimePicker.value = true
}

function prevMonthTime(which) {
  const target = which === 'start' ? timeCalendar : timeCalendarEnd
  let m = target.month - 1
  let y = target.year
  if (m < 1) { m = 12; y -= 1 }
  target.month = m
  target.year = y
  buildTimeCalendar(which)
}

function nextMonthTime(which) {
  const target = which === 'start' ? timeCalendar : timeCalendarEnd
  let m = target.month + 1
  let y = target.year
  if (m > 12) { m = 1; y += 1 }
  target.month = m
  target.year = y
  buildTimeCalendar(which)
}

function selectDateTime(day, which) {
  if (!day.value) return
  const target = which === 'start' ? timeCalendar : timeCalendarEnd
  target.selectedDate = `${day.year}-${String(day.month).padStart(2,'0')}-${String(day.value).padStart(2,'0')}`
  buildTimeCalendar(which)
}

function confirmDateTime(which) {
  const target = which === 'start' ? timeCalendar : timeCalendarEnd
  if (!target.selectedDate) {
    uni.showToast({ title: '请选择日期', icon: 'none' })
    return
  }
  const dt = `${target.selectedDate}T${target.hour}:${target.minute}:00`
  if (which === 'start') {
    formData.value.startTime = dt
    showStartTimePicker.value = false
  } else {
    formData.value.endTime = dt
    showEndTimePicker.value = false
  }
}

const overtimeTypes = [
  { label: '工作日加班', value: 'WORKDAY' },
  { label: '周末加班', value: 'WEEKEND' },
  { label: '法定节假日', value: 'HOLIDAY' }
]

const formData = ref({
  applicantName: '',
  position: '',
  applyDate: new Date(),
  overtimeType: 'WORKDAY',
  startTime: '',
  endTime: '',
  reason: '',
  status: 'DRAFT'
})

// 仅用于表单实时预览，落库以服务端计算结果为准
const calculateHours = computed(() =>
  calcOvertimeHours({ startTime: formData.value.startTime, endTime: formData.value.endTime })
)

const getTypeLabel = (type) => {
  const t = overtimeTypes.find(item => item.value === type)
  return t ? t.label : ''
}

const confirmType = () => {
  showTypePicker.value = false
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
    formData.value.applyDate = parseDate(res.applyDate) || new Date()
    formData.value.overtimeType = res.overtimeType || 'WORKDAY'
    formData.value.startTime = res.startTime || ''
    formData.value.endTime = res.endTime || ''
    formData.value.reason = res.reason || ''
    formData.value.status = res.status || 'DRAFT'
  } catch (e) {
    uni.showToast({ title: e.message || '加载失败', icon: 'none' })
  }
}

const buildPayload = () => ({
  applicantName: formData.value.applicantName,
  position: formData.value.position,
  applyDate: toDateParam(formData.value.applyDate),
  overtimeType: formData.value.overtimeType,
  startTime: formData.value.startTime,
  endTime: formData.value.endTime,
  reason: formData.value.reason,
  status: formData.value.status
})

// 工时由服务端统一重算，不再上传 hours / actualHours
const submitForm = (status) => {
  formData.value.status = status
  return request({
    url: isEdit.value ? `/overtime/${editId.value}` : '/overtime',
    method: isEdit.value ? 'PUT' : 'POST',
    data: buildPayload()
  })
}

const handleSaveDraft = async () => {
  if (!formData.value.reason) {
    uni.showToast({ title: '请输入加班原因', icon: 'none' })
    return
  }

  try {
    await submitForm('DRAFT')
    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
  } catch (e) {
    uni.showToast({ title: e.message || '保存失败', icon: 'none' })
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

  try {
    await submitForm('PENDING')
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

  if (options && options.view && options.view === 'true') {
    isViewOnly.value = true
  }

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

/* 日历弹窗 */
.picker-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.55);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}

.calendar-modal {
  width: 640rpx;
  background: #fff;
  border-radius: 20rpx;
  overflow: hidden;
}

.calendar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 32rpx;
  border-bottom: 1rpx solid #eee;
}

.calendar-switch {
  font-size: 44rpx;
  color: #667eea;
  padding: 0 20rpx;
}

.calendar-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}

.calendar-week {
  display: flex;
  padding: 16rpx 0;
  background: #f8f9fa;
}

.week-item {
  flex: 1;
  text-align: center;
  font-size: 24rpx;
  color: #999;
}

.calendar-grid {
  display: flex;
  flex-wrap: wrap;
  padding: 10rpx;
}

.day-cell {
  width: calc(100% / 7);
  height: 76rpx;
  line-height: 76rpx;
  text-align: center;
  font-size: 26rpx;
  color: #333;
  border-radius: 50%;
}

.day-empty {
  color: transparent;
}

.day-today {
  color: #667eea;
  font-weight: bold;
  border: 1rpx solid #667eea;
  box-sizing: border-box;
}

.day-selected {
  background: #667eea;
  color: #fff;
  font-weight: bold;
}

.day-today.day-selected {
  background: #667eea;
  color: #fff;
}

.calendar-footer {
  display: flex;
  gap: 20rpx;
  padding: 24rpx 32rpx 32rpx;
  border-top: 1rpx solid #eee;
}

.calendar-cancel,
.calendar-confirm {
  flex: 1;
  height: 72rpx;
  line-height: 72rpx;
  border-radius: 36rpx;
  font-size: 28rpx;
  border: none;
}

.time-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  padding: 12rpx 20rpx;
  gap: 10rpx;
}

.time-label {
  font-size: 26rpx;
  color: #666;
  margin-right: 10rpx;
}

.time-item {
  padding: 10rpx 20rpx;
  font-size: 26rpx;
  color: #333;
  background: #f5f5f5;
  border-radius: 8rpx;
}

.time-item-active {
  background: #667eea;
  color: #fff;
}

.calendar-cancel {
  background: #f5f5f5;
  color: #333;
}

.calendar-confirm {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.time-range {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.time-picker {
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
  margin-bottom: 15rpx;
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

.picker {
  height: 88rpx;
  padding: 0 24rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  font-size: 28rpx;
  display: flex;
  align-items: center;
  color: #333;
  box-sizing: border-box;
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

.picker-content {
  width: 640rpx;
  background: #fff;
  border-radius: 20rpx;
  overflow: hidden;
}

.picker-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 32rpx;
  border-bottom: 1rpx solid #eee;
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
