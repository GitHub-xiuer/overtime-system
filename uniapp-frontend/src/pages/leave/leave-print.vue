<template>
  <view class="print-wrapper">
    <view class="page-content">
      <view class="print-header-left">附件 1：</view>

      <view class="doc-title">请假呈批单</view>

      <view class="apply-date-line">
        <text>填写日期：{{ applyYear }} 年 {{ applyMonth }} 月 {{ applyDay }} 日</text>
      </view>

      <!-- 6列表格：border=1 + cellspacing=0 确保线框显示 -->
      <table class="main-table" border="1" cellspacing="0" cellpadding="0" style="border:1px solid #000;border-collapse:collapse;">
        <!-- 行1：姓名 | 值 | 所在部门 | 值 | 联系方式 | 值 -->
        <tr>
          <td class="label" style="border:1px solid #000;text-align:center;padding:8px 10px;vertical-align:middle;">姓名</td>
          <td class="val" style="border:1px solid #000;padding:8px 10px;vertical-align:middle;">{{ detail.applicantName || detail.name }}</td>
          <td class="label" style="border:1px solid #000;text-align:center;padding:8px 10px;vertical-align:middle;">所在部门</td>
          <td class="val" style="border:1px solid #000;padding:8px 10px;vertical-align:middle;">{{ detail.department }}</td>
          <td class="label" style="border:1px solid #000;text-align:center;padding:8px 10px;vertical-align:middle;">联系方式</td>
          <td class="val" style="border:1px solid #000;padding:8px 10px;vertical-align:middle;">{{ detail.contact }}</td>
        </tr>

        <!-- 行2-4：请假类型（左rowspan=3，右3行） -->
        <tr>
          <td class="label type-label" rowspan="3" style="border:1px solid #000;text-align:center;padding:8px 10px;vertical-align:middle;">请假类型</td>
          <td colspan="5" style="border:1px solid #000;padding:5px 10px;vertical-align:middle;line-height:1.8;">
            <span style="display:inline-block;padding:2px 12px 2px 0;font-size:11pt;white-space:nowrap;">☐年休假（____年假共____天，现申请休____天，剩余____天）</span>
            <span style="display:inline-block;padding:2px 12px 2px 0;font-size:11pt;white-space:nowrap;">☐事假</span>
            <span style="display:inline-block;padding:2px 12px 2px 0;font-size:11pt;white-space:nowrap;">☐婚假</span>
            <span style="display:inline-block;padding:2px 12px 2px 0;font-size:11pt;white-space:nowrap;">☐产假</span>
          </td>
        </tr>
        <tr>
          <td colspan="5" style="border:1px solid #000;padding:5px 10px;vertical-align:middle;line-height:1.8;">
            <span style="display:inline-block;padding:2px 12px 2px 0;font-size:11pt;white-space:nowrap;">☐带薪病假</span>
            <span style="display:inline-block;padding:2px 12px 2px 0;font-size:11pt;white-space:nowrap;">☐普通病假</span>
            <span style="display:inline-block;padding:2px 12px 2px 0;font-size:11pt;white-space:nowrap;">☐陪产假</span>
            <span style="display:inline-block;padding:2px 12px 2px 0;font-size:11pt;white-space:nowrap;">☐产检假</span>
            <span style="display:inline-block;padding:2px 12px 2px 0;font-size:11pt;white-space:nowrap;">☐育儿假</span>
            <span style="display:inline-block;padding:2px 12px 2px 0;font-size:11pt;white-space:nowrap;">☐护理假</span>
            <span style="display:inline-block;padding:2px 12px 2px 0;font-size:11pt;white-space:nowrap;">☐丧假</span>
          </td>
        </tr>
        <tr>
          <td colspan="5" style="border:1px solid #000;padding:5px 10px;vertical-align:middle;line-height:1.8;">
            <span style="display:inline-block;padding:2px 12px 2px 0;font-size:11pt;white-space:nowrap;">☑调休（调休地点 {{ detail.location || defaultLocation }} ，还剩余____天调休）</span>
            <span style="display:inline-block;padding:2px 12px 2px 0;font-size:11pt;white-space:nowrap;">☐其他(请注明):</span>
          </td>
        </tr>

        <!-- 行5：请假时间 -->
        <tr>
          <td class="label" style="border:1px solid #000;text-align:center;padding:8px 10px;vertical-align:middle;">请假时间</td>
          <td colspan="5" style="border:1px solid #000;padding:6px 10px;vertical-align:middle;line-height:1.7;font-size:11pt;">
            自 {{ leaveStartYear }} 年 {{ leaveStartMonth }} 月 {{ leaveStartDay }} 日 {{ startTimeAMPM }} {{ startTimeHour }}:{{ startTimeMinute }} 时至 {{ leaveEndYear }} 年 {{ leaveEndMonth }} 月 {{ leaveEndDay }} 日 {{ endTimeAMPM }} {{ endTimeHour }}:{{ endTimeMinute }} 时止，共 {{ durationText }}
          </td>
        </tr>

        <!-- 行6：事由 -->
        <tr>
          <td class="label" style="border:1px solid #000;text-align:center;padding:8px 10px;vertical-align:middle;">事由</td>
          <td colspan="5" style="border:1px solid #000;padding:8px 10px;vertical-align:middle;font-size:11pt;">{{ detail.reason }}</td>
        </tr>

        <!-- 行7：工作代理人 | 值 | 联系电话 | 值  (合并为4大列：2+1+1+2) -->
        <tr>
          <td colspan="2" class="label" style="border:1px solid #000;text-align:center;padding:8px 10px;vertical-align:middle;">工作代理人</td>
          <td colspan="1" style="border:1px solid #000;text-align:center;padding:8px 10px;vertical-align:middle;font-size:11pt;">{{ detail.workAgent }}</td>
          <td colspan="1" class="label" style="border:1px solid #000;text-align:center;padding:8px 10px;vertical-align:middle;">联系电话</td>
          <td colspan="2" style="border:1px solid #000;text-align:center;padding:8px 10px;vertical-align:middle;font-size:11pt;">{{ detail.phone }}</td>
        </tr>

        
               <!-- 行8：部门负责人意见 | 签名 | 人力资源部意见 | 空 -->
        <tr>
          <td colspan="2" class="label multi-line" style="border:1px solid #000;text-align:center;padding:8px 10px;vertical-align:middle;line-height:1.5;">部门负责人<br/>意见</td>
          <td colspan="1" class="blank-cell" style="border:1px solid #000;padding:8px 10px;vertical-align:middle;min-height:42px;">
            <img v-if="detail && detail.signature" :src="detail.signature" style="max-width:160px;max-height:70px;display:block;" />
          </td>
          <td colspan="1" class="label multi-line" style="border:1px solid #000;text-align:center;padding:8px 10px;vertical-align:middle;line-height:1.5;">人力资源部<br/>意见</td>
          <td colspan="2" class="blank-cell" style="border:1px solid #000;padding:8px 10px;vertical-align:middle;min-height:42px;"></td>
        </tr>

        <!-- 行9：部门分管领导意见 | 空 | 人力资源部分管领导意见 | 空 -->
        <tr>
          <td colspan="2" class="label multi-line" style="border:1px solid #000;text-align:center;padding:8px 10px;vertical-align:middle;line-height:1.5;">部门分管<br/>领导意见</td>
          <td colspan="1" class="blank-cell" style="border:1px solid #000;padding:8px 10px;vertical-align:middle;min-height:42px;"></td>
          <td colspan="1" class="label multi-line" style="border:1px solid #000;text-align:center;padding:8px 10px;vertical-align:middle;line-height:1.5;">人力资源部<br/>分管领导意见</td>
          <td colspan="2" class="blank-cell" style="border:1px solid #000;padding:8px 10px;vertical-align:middle;min-height:42px;"></td>
        </tr>

        <!-- 行10：总经理意见 -->
        <tr>
          <td colspan="2" class="label multi-line" style="border:1px solid #000;text-align:center;padding:8px 10px;vertical-align:middle;line-height:1.5;">总经理<br/>意见</td>
          <td colspan="4" class="blank-cell" style="border:1px solid #000;padding:8px 10px;vertical-align:middle;min-height:45px;"></td>
        </tr>

        <!-- 行11：填表说明 -->
        <tr>
          <td colspan="6" style="border:1px solid #000;padding:8px 14px;vertical-align:middle;text-align:left;font-size:10pt;line-height:1.8;">
            <text style="display:block;font-weight:bold;margin-bottom:2px;">填表说明：</text>
            <text style="display:block;line-height:1.8;">1. 请假审批参照广交物流《员工休假和考勤管理办法》执行；</text>
            <text style="display:block;line-height:1.8;">2. 调休只能在工作属地内使用，并由部门负责人审批同意后方可调休；</text>
            <text style="display:block;line-height:1.8;">3. 除调休外（调休由部门考勤联络员负责存档），本请假呈批单完成审批后需递交于人力资源部备案。</text>
          </td>
        </tr>
      </table>

      <!-- 底部签名 -->
      <view class="signature-line">
        <text class="sign-text">请假人签名确认：</text>
        <view class="sign-line"></view>
      </view>
    </view>

    <!-- 打印按钮（预览显示，打印隐藏） -->
    <view class="print-button-bar no-print">
      <button class="print-btn" @tap="handlePrint">打印</button>
      <button class="back-btn" @tap="goBack">返回</button>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { request } from '@/utils/request.js'
import { parseDate } from '@/utils/date.js'
import { calcLeaveHours, formatDuration } from '@/utils/work-hours.js'
import { DEFAULT_LOCATION } from '@/constants/application.js'

const detail = ref(null)
const defaultLocation = DEFAULT_LOCATION

const applyDateObj = computed(() => parseDate(detail.value && detail.value.applyDate))
const applyYear = computed(() => (applyDateObj.value ? applyDateObj.value.getFullYear() : ''))
const applyMonth = computed(() => (applyDateObj.value ? applyDateObj.value.getMonth() + 1 : ''))
const applyDay = computed(() => (applyDateObj.value ? applyDateObj.value.getDate() : ''))

const leaveStartObj = computed(() => parseDate(detail.value && detail.value.leaveDate))
const leaveStartYear = computed(() => (leaveStartObj.value ? leaveStartObj.value.getFullYear() : ''))
const leaveStartMonth = computed(() => (leaveStartObj.value ? leaveStartObj.value.getMonth() + 1 : ''))
const leaveStartDay = computed(() => (leaveStartObj.value ? leaveStartObj.value.getDate() : ''))

const leaveEndObj = computed(() =>
  parseDate(detail.value && (detail.value.leaveDateEnd || detail.value.leaveDate))
)
const leaveEndYear = computed(() => (leaveEndObj.value ? leaveEndObj.value.getFullYear() : ''))
const leaveEndMonth = computed(() => (leaveEndObj.value ? leaveEndObj.value.getMonth() + 1 : ''))
const leaveEndDay = computed(() => (leaveEndObj.value ? leaveEndObj.value.getDate() : ''))

const parseParts = (text, fallbackHour) => {
  if (!text) return { h: fallbackHour, m: 0 }
  const parts = String(text).split(':')
  return { h: parseInt(parts[0], 10) || 0, m: parseInt(parts[1], 10) || 0 }
}

const startTimeParts = computed(() => parseParts(detail.value && detail.value.startTime, 8))
const endTimeParts = computed(() => parseParts(detail.value && detail.value.endTime, 17))

const toTwelveHour = (hour) => (hour > 12 ? hour - 12 : hour === 0 ? 12 : hour)
const padMinute = (minute) => (minute < 10 ? `0${minute}` : `${minute}`)

const startTimeAMPM = computed(() => (startTimeParts.value.h < 12 ? '上午' : '下午'))
const startTimeHour = computed(() => toTwelveHour(startTimeParts.value.h))
const startTimeMinute = computed(() => padMinute(startTimeParts.value.m))

const endTimeAMPM = computed(() => (endTimeParts.value.h < 12 ? '上午' : '下午'))
const endTimeHour = computed(() => toTwelveHour(endTimeParts.value.h))
const endTimeMinute = computed(() => padMinute(endTimeParts.value.m))

const durationText = computed(() => {
  const data = detail.value
  if (!data) return ''
  const hours =
    data.hours > 0
      ? data.hours
      : calcLeaveHours({
          leaveDate: data.leaveDate,
          leaveDateEnd: data.leaveDateEnd,
          startTime: data.startTime,
          endTime: data.endTime
        })
  return hours > 0 ? formatDuration(hours) : ''
})

const handlePrint = () => {
  setTimeout(() => {
    if (typeof window !== 'undefined') {
      window.print()
    }
  }, 300)
}

const goBack = () => {
  uni.navigateBack()
}

onLoad(async (options) => {
  if (!options || !options.id) return
  try {
    detail.value = await request({ url: `/leave/${options.id}`, method: 'GET' })
  } catch (e) {
    uni.showToast({ title: e.message || '加载失败', icon: 'none' })
  }
})
</script>

<style>
/* 注意：这里不用 scoped，确保 table/td 的边框样式能生效 */

.print-wrapper {
  min-height: 100vh;
  background: #ffffff;
  padding: 0;
}

.page-content {
  padding: 20mm 18mm 10mm 18mm;
  font-family: "宋体", SimSun, serif;
  color: #000;
  font-size: 12pt;
  line-height: 1.7;
}

.print-header-left {
  font-size: 13pt;
  margin-bottom: 8mm;
}

.doc-title {
  text-align: center;
  font-size: 22pt;
  font-weight: bold;
  margin-bottom: 3mm;
  letter-spacing: 4pt;
}

.apply-date-line {
  text-align: right;
  font-size: 11pt;
  margin-bottom: 4mm;
}

/* ============ 表格主样式 ============ */
.main-table {
  width: 100%;
  border-collapse: collapse;
  border: 1px solid #000 !important;
}

.main-table td {
  border: 1px solid #000 !important;
  font-family: "宋体", SimSun, serif;
  color: #000;
}

/* 签名行 */
.signature-line {
  margin-top: 18mm;
  display: flex;
  align-items: center;
  padding-left: 5mm;
}

.sign-text {
  font-size: 12pt;
  margin-right: 10px;
  flex-shrink: 0;
}

.sign-line {
  flex: 1;
  max-width: 140mm;
  border-bottom: 1px solid #000;
}

/* 打印按钮 */
.print-button-bar {
  display: flex;
  gap: 20rpx;
  margin: 0;
  padding: 40rpx 40rpx 60rpx 40rpx;
  background: #fff;
  border-top: 1px solid #eee;
}

.print-btn,
.back-btn {
  flex: 1;
  height: 88rpx;
  border: none;
  border-radius: 12rpx;
  font-size: 28rpx;
  font-weight: bold;
}

.print-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.back-btn {
  background: #f5f5f5;
  color: #333;
}

.print-btn::after,
.back-btn::after { border: none; }

/* ============ 打印专用样式 ============ */
@media print {
  @page {
    margin: 0;
    size: auto;
  }

  html, body {
    margin: 0;
    padding: 0;
  }

  .no-print { display: none !important; }

  .print-wrapper {
    background: #fff;
  }

  .page-content {
    padding: 15mm 18mm 10mm 18mm;
    font-size: 11pt;
  }

  .doc-title { font-size: 20pt; }

  .main-table td { font-size: 10pt; }
}
</style>
