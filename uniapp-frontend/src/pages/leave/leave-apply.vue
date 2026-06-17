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

<script>
import { request } from '@/utils/request.js'
export default {
  data() {
    const now = new Date()
    const years = []; for (let i = now.getFullYear() - 3; i <= now.getFullYear() + 3; i++) years.push(i)
    const months = []; for (let i = 1; i <= 12; i++) months.push(i)
    const days = []; for (let i = 1; i <= 31; i++) days.push(i)
    const hoursArr = []; for (let i = 0; i <= 23; i++) hoursArr.push(i.toString().padStart(2, '0'))
    const halfHours = ['00', '30']
    const leaveTypeOptions = {
      ANNUAL: '年休假', SICK: '事假', MARRIAGE: '婚假', MATERNITY: '产假',
      PATERNITY: '陪产假', CARING: '护理假', FUNERAL: '丧假', OVERTIME_COMPENSATE: '调休'
    }
    return {
      editId: null,
      years: years,
      months: months,
      days: days,
      hoursArr: hoursArr,
      halfHours: halfHours,
      leaveTypeOptions: leaveTypeOptions,
      dateValue: [years.indexOf(now.getFullYear()), months.indexOf(now.getMonth() + 1), days.indexOf(now.getDate())],
      leaveDateValue: [years.indexOf(now.getFullYear()), months.indexOf(now.getMonth() + 1), days.indexOf(now.getDate())],
      leaveDateEndValue: [years.indexOf(now.getFullYear()), months.indexOf(now.getMonth() + 1), days.indexOf(now.getDate())],
      startTimeValue: [hoursArr.indexOf('08'), 1],
      endTimeValue: [hoursArr.indexOf('17'), 0],
      leaveTypeValue: [Object.keys(leaveTypeOptions).indexOf('OVERTIME_COMPENSATE')],
      showDatePicker: false,
      showLeaveDatePicker: false,
      showLeaveDateEndPicker: false,
      showStartTimePicker: false,
      showEndTimePicker: false,
      showLeaveTypePicker: false,
      formData: {
        name: '', department: '', contact: '', leaveType: 'OVERTIME_COMPENSATE',
        location: '广州', applyDate: new Date(), leaveDate: new Date(),
        leaveDateEnd: new Date(), startTime: '08:30', endTime: '17:00',
        reason: '', workAgent: '', phone: '', status: 'DRAFT'
      }
    }
  },
  computed: {
    canEdit() {
      if (this.editId) return this.formData.status === 'DRAFT'
      return true
    },
    // 核心：计算小时数（纯数字，供后端使用）
    calculatedHours() {
      if (!this.formData.leaveDate || !this.formData.startTime || !this.formData.endTime) return 0
      const startDate = new Date(this.formData.leaveDate)
      const endDate = this.formData.leaveDateEnd ? new Date(this.formData.leaveDateEnd) : new Date(this.formData.leaveDate)
      const [sh, sm] = this.formData.startTime.split(':').map(Number)
      const [eh, em] = this.formData.endTime.split(':').map(Number)
      const daysDiff = Math.ceil((endDate.getTime() - startDate.getTime()) / (1000 * 60 * 60 * 24)) + 1
      if (daysDiff > 1) {
        const fullDays = daysDiff - 1
        const partialHours = Math.ceil((eh * 60 + em - sh * 60 - sm) / 30) * 0.5
        return fullDays * 8 + Math.max(partialHours, 0)
      }
      const hours = Math.ceil((eh * 60 + em - sh * 60 - sm) / 30) * 0.5
      return Math.max(hours, 0)
    },
    // 显示用：按规则格式化
    calculatedDuration() {
      const h = this.calculatedHours
      if (h <= 0) return '请选择时间'
      if (h >= 8) {
        const fullDays = Math.floor(h / 8)
        const restHours = h - fullDays * 8
        if (restHours <= 0) return fullDays + '日'
        return fullDays + '日 ' + restHours.toFixed(1) + '小时'
      }
      return h.toFixed(1) + '小时'
    }
  },
  onLoad(options) {
    const userInfo = uni.getStorageSync('userInfo')
    if (userInfo) {
      this.formData.name = userInfo.name || ''
      this.formData.department = userInfo.department || ''
    }
    if (options && options.id) {
      this.editId = options.id
      this.loadEditData()
    }
  },
  methods: {

    openDatePicker() {
      if (!this.canEdit) return
      const d = this.formData.applyDate ? new Date(this.formData.applyDate) : new Date()
      const yIdx = this.years.indexOf(d.getFullYear())
      this.dateValue = [
        yIdx >= 0 ? yIdx : Math.floor(this.years.length / 2),
        this.months.indexOf(d.getMonth() + 1),
        this.days.indexOf(d.getDate())
      ]
      this.showDatePicker = true
    },
    openLeaveDatePicker() {
      if (!this.canEdit) return
      const d = this.formData.leaveDate ? new Date(this.formData.leaveDate) : new Date()
      const yIdx = this.years.indexOf(d.getFullYear())
      this.leaveDateValue = [
        yIdx >= 0 ? yIdx : Math.floor(this.years.length / 2),
        this.months.indexOf(d.getMonth() + 1),
        this.days.indexOf(d.getDate())
      ]
      this.showLeaveDatePicker = true
    },
    openLeaveDateEndPicker() {
      if (!this.canEdit) return
      const d = this.formData.leaveDateEnd ? new Date(this.formData.leaveDateEnd) : new Date()
      const yIdx = this.years.indexOf(d.getFullYear())
      this.leaveDateEndValue = [
        yIdx >= 0 ? yIdx : Math.floor(this.years.length / 2),
        this.months.indexOf(d.getMonth() + 1),
        this.days.indexOf(d.getDate())
      ]
      this.showLeaveDateEndPicker = true
    },

    formatDate(date) {
      if (!date) return ''
      const d = new Date(date)
      return d.getFullYear() + '-' + (d.getMonth() + 1).toString().padStart(2, '0') + '-' + d.getDate().toString().padStart(2, '0')
    },
    getLeaveTypeLabel(type) { return this.leaveTypeOptions[type] || '调休' },
    onDateChange(e) { this.dateValue = e.detail.value },
    confirmDate() { this.formData.applyDate = new Date(this.years[this.dateValue[0]], this.months[this.dateValue[1]] - 1, this.days[this.dateValue[2]]); this.showDatePicker = false },
    onLeaveDateChange(e) { this.leaveDateValue = e.detail.value },
    confirmLeaveDate() { this.formData.leaveDate = new Date(this.years[this.leaveDateValue[0]], this.months[this.leaveDateValue[1]] - 1, this.days[this.leaveDateValue[2]]); this.showLeaveDatePicker = false },
    onLeaveDateEndChange(e) { this.leaveDateEndValue = e.detail.value },
    confirmLeaveDateEnd() { this.formData.leaveDateEnd = new Date(this.years[this.leaveDateEndValue[0]], this.months[this.leaveDateEndValue[1]] - 1, this.days[this.leaveDateEndValue[2]]); this.showLeaveDateEndPicker = false },
    onStartTimeChange(e) { this.startTimeValue = e.detail.value },
    confirmStartTime() { this.formData.startTime = this.hoursArr[this.startTimeValue[0]] + ':' + this.halfHours[this.startTimeValue[1]]; this.showStartTimePicker = false },
    onEndTimeChange(e) { this.endTimeValue = e.detail.value },
    confirmEndTime() { this.formData.endTime = this.hoursArr[this.endTimeValue[0]] + ':' + this.halfHours[this.endTimeValue[1]]; this.showEndTimePicker = false },
    onLeaveTypeChange(e) { this.leaveTypeValue = e.detail.value },
    confirmLeaveType() { this.formData.leaveType = Object.keys(this.leaveTypeOptions)[this.leaveTypeValue[0]]; this.showLeaveTypePicker = false },

    loadEditData() {
      const self = this
      uni.request({
        url: '/api/leave/' + this.editId,
        method: 'GET',
        success: function(res) {
          if (res.statusCode === 200 && res.data) {
            const d = res.data
            self.formData.name = d.name || d.applicantName || ''
            self.formData.department = d.department || ''
            self.formData.contact = d.contact || ''
            self.formData.leaveType = d.leaveType || 'OVERTIME_COMPENSATE'
            self.formData.location = d.location || '广州'
            self.formData.applyDate = d.applyDate ? new Date(d.applyDate) : new Date()
            self.formData.leaveDate = d.leaveDate ? new Date(d.leaveDate) : new Date()
            self.formData.leaveDateEnd = d.leaveDateEnd ? new Date(d.leaveDateEnd) : new Date(d.leaveDate)
            self.formData.startTime = d.startTime || '08:30'
            self.formData.endTime = d.endTime || '17:00'
            self.formData.reason = d.reason || ''
            self.formData.workAgent = d.workAgent || ''
            self.formData.phone = d.phone || ''
            self.formData.status = d.status || 'DRAFT'
          }
        }
      })
    },

    handleSaveDraft() {
      if (!this.formData.reason) { uni.showToast({ title: '请输入请假事由', icon: 'none' }); return }
      const self = this
      const payload = {
        applicantName: this.formData.name,
        contact: this.formData.contact,
        leaveType: this.formData.leaveType,
        location: this.formData.location,
        applyDate: this.formatDate(this.formData.applyDate),
        leaveDate: this.formatDate(this.formData.leaveDate),
        leaveDateEnd: this.formatDate(this.formData.leaveDateEnd),
        startTime: this.formData.startTime,
        endTime: this.formData.endTime,
        hours: this.calculatedHours,
        actualHours: this.calculatedHours,
        reason: this.formData.reason,
        workAgent: this.formData.workAgent,
        phone: this.formData.phone,
        status: 'DRAFT'
      }
      if (this.editId) {
        request({
          url: '/leave/' + this.editId,
          method: 'PUT',
          data: payload
        }).then(() => {
          uni.showToast({ title: '保存成功', icon: 'success' })
          setTimeout(() => { uni.navigateBack() }, 1500)
        }).catch(() => {
          uni.showToast({ title: '保存失败', icon: 'none' })
        })
      } else {
        request({
          url: '/leave',
          method: 'POST',
          data: payload
        }).then(() => {
          uni.showToast({ title: '保存成功', icon: 'success' })
          setTimeout(() => { uni.navigateBack() }, 1500)
        }).catch(() => {
          uni.showToast({ title: '保存失败', icon: 'none' })
        })
      }
    },

    handleSubmit() {
      if (!this.formData.leaveDate) { uni.showToast({ title: '请选择请假日期', icon: 'none' }); return }
      if (!this.formData.startTime || !this.formData.endTime) { uni.showToast({ title: '请选择请假时间', icon: 'none' }); return }
      if (!this.formData.reason) { uni.showToast({ title: '请输入请假事由', icon: 'none' }); return }
      const self = this
      const payload = {
        applicantName: this.formData.name,
        contact: this.formData.contact,
        leaveType: this.formData.leaveType,
        location: this.formData.location,
        applyDate: this.formatDate(this.formData.applyDate),
        leaveDate: this.formatDate(this.formData.leaveDate),
        leaveDateEnd: this.formatDate(this.formData.leaveDateEnd),
        startTime: this.formData.startTime,
        endTime: this.formData.endTime,
        hours: this.calculatedHours,
        actualHours: this.calculatedHours,
        reason: this.formData.reason,
        workAgent: this.formData.workAgent,
        phone: this.formData.phone,
        status: 'PENDING'
      }
     if (this.editId) {
        request({
          url: '/leave/' + this.editId,
          method: 'PUT',
          data: payload
        }).then(() => {
          uni.showToast({ title: '提交成功', icon: 'success' })
          setTimeout(() => { uni.reLaunch({ url: '/pages/index/index' }) }, 1500)
        }).catch(() => {
          uni.showToast({ title: '提交失败', icon: 'none' })
        })
      } else {
        request({
          url: '/leave',
          method: 'POST',
          data: payload
        }).then(() => {
          uni.showToast({ title: '提交成功', icon: 'success' })
          setTimeout(() => { uni.reLaunch({ url: '/pages/index/index' }) }, 1500)
        }).catch(() => {
          uni.showToast({ title: '提交失败', icon: 'none' })
        })
      }
    },

    goBack() { uni.navigateBack() }
  }
}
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