<template>
  <view class="container">
    <!-- 操作按钮区（打印时会隐藏） -->
    <view class="toolbar no-print">
      <button class="btn-back" @click="goBack">返回</button>
      <button class="btn-print-main" @click="handlePrint">🖨 打印</button>
    </view>

    <!-- 打印内容区 -->
    <view v-if="detail" class="print-area" id="printArea">
      <view class="form-title">加班审批表</view>

      <!-- 基本信息 -->
            <table class="form-table">
        <!-- 第1行：姓名、部门、职位、申请日期 -->
        <tr>
          <td class="label-cell">姓名</td>
          <td class="value-cell">{{ detail.applicantName }}</td>
          <td class="label-cell">所属部门</td>
          <td class="value-cell">{{ detail.department }}</td>
          <td class="label-cell">职位</td>
          <td class="value-cell">{{ detail.position }}</td>
          <td class="label-cell">申请日期</td>
          <td class="value-cell">{{ formatDate(detail.applyDate) }}</td>
        </tr>
        <!-- 第2行：加班时间（类型选择） -->
        <tr>
          <td class="label-cell">加班时间</td>
          <td class="value-cell type-cell" colspan="7">
            <text class="check-box">{{ detail.overtimeType === 'WORKDAY' ? '☑' : '☐' }}</text>
            <text class="type-text">工作日加班</text>
            <text class="check-box">{{ detail.overtimeType === 'WEEKEND' ? '☑' : '☐' }}</text>
            <text class="type-text">周末</text>
            <text class="check-box">{{ detail.overtimeType === 'HOLIDAY' ? '☑' : '☐' }}</text>
            <text class="type-text">法定节假日</text>
          </td>
        </tr>
        <!-- 第3行：预备加班时间 -->
        <tr>
          <td class="label-cell" colspan="2">预备加班时间</td>
          <td class="value-cell">{{ detail.startTime }}</td>
          <td class="label-cell">至</td>
          <td class="value-cell">{{ detail.endTime }}</td>
          <td class="label-cell">共计加班</td>
          <td class="value-cell" colspan="2">{{ detail.hours }} 小时</td>
        </tr>
        <!-- 第4-6行：加班事由（占3行高） -->
        <tr>
          <td class="label-cell" rowspan="3">加班事由</td>
          <td class="value-cell reason-cell" rowspan="3" colspan="7">{{ detail.reason }}</td>
        </tr>
        <tr></tr>
        <tr></tr>
        <!-- 第7行：实际加班时间 -->
        <tr>
          <td class="label-cell" colspan="2">实际加班时间</td>
          <td class="value-cell">{{ detail.startTime }}</td>
          <td class="label-cell">至</td>
          <td class="value-cell">{{ detail.endTime }}</td>
          <td class="label-cell">共计加班</td>
          <td class="value-cell" colspan="2">{{ detail.actualHours }} 小时</td>
        </tr>
        <!-- 第8行：直接上级意见 | 部门负责人意见 -->
        <tr>
          <td class="label-cell">直接上级意见</td>
          <td class="value-cell sign-cell" colspan="3"></td>
          <td class="label-cell">部门负责人意见</td>
          <td class="value-cell sign-cell" colspan="3">
            <!-- #ifdef H5 -->
            <img v-if="detail.signature" :src="detail.signature" class="sign-img" />
            <!-- #endif -->
            <!-- #ifndef H5 -->
            <image v-if="detail.signature" :src="detail.signature" class="sign-img" mode="widthFix" />
            <!-- #endif -->
          </td>
        </tr>
        <!-- 第9行：分管领导意见 | 主要领导意见 -->
        <tr>
          <td class="label-cell">分管领导意见</td>
          <td class="value-cell sign-cell" colspan="3"></td>
          <td class="label-cell">主要领导意见</td>
          <td class="value-cell sign-cell" colspan="3"></td>
        </tr>
      </table>

      <!-- 备注 -->
      <view class="remark-area">
        <view class="remark-title">备注：</view>
        <view class="remark-text">1. 部门/物流中心负责人（含）以上人员加班经分管领导审核和总经理批准，部门/物流中心负责人级别以下人员加班经部门/物流中心负责人批准；</view>
        <view class="remark-text">2. 加班应至少提前一天填写《加班审批表》并经批准。</view>
      </view>

      <!-- 审批人签名区（在表格底部额外展示一个较大的签名+审批人信息） -->
      <view class="approver-info">
        <text class="approver-label">审批人：</text>
        <text class="approver-value">{{ detail.approverName }}</text>
        <text class="approver-label" style="margin-left: 40rpx;">审批时间：</text>
        <text class="approver-value">{{ formatDateTime(detail.approveTime) }}</text>
      </view>
    </view>

    <view v-else class="loading">加载中...</view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      detail: null
    }
  },
  onLoad(options) {
    if (options.id) {
      this.loadDetail(options.id)
    }
  },
  methods: {
    formatDate(date) {
      if (!date) return ''
      const d = new Date(date)
      return `${d.getFullYear()}-${(d.getMonth() + 1).toString().padStart(2, '0')}-${d.getDate().toString().padStart(2, '0')}`
    },
    formatDateTime(dateTime) {
      if (!dateTime) return ''
      const d = new Date(dateTime)
      return `${this.formatDate(d)} ${d.getHours().toString().padStart(2, '0')}:${d.getMinutes().toString().padStart(2, '0')}`
    },
    goBack() {
      uni.navigateBack()
    },
    handlePrint() {
      // H5 端直接调用浏览器打印
      // #ifdef H5
      window.print()
      // #endif
      // #ifndef H5
      uni.showToast({
        title: '请在电脑浏览器中打开后打印',
        icon: 'none',
        duration: 2000
      })
      // #endif
    },
    async loadDetail(id) {
      try {
        const res = await new Promise((resolve, reject) => {
          uni.request({
            url: '/api/overtime/' + id,
            method: 'GET',
            success: (r) => {
              if (r.statusCode === 200) resolve(r.data)
              else reject(r)
            },
            fail: reject
          })
        })
        console.log('接口返回的 detail：', res)
        console.log('签名字段 signature：', res.signature)
        this.detail = res
      } catch (e) {
        console.error('加载失败', e)
        uni.showToast({ title: '加载失败', icon: 'none' })
      }
    }
  }
}
</script>

<style>
/* 普通样式 */
.container {
  padding: 20rpx;
  background: #f5f7fa;
  min-height: 100vh;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx;
  background: #fff;
  border-radius: 16rpx;
  margin-bottom: 20rpx;
}

.btn-back {
  width: 140rpx;
  height: 70rpx;
  background: #f0f0f0;
  color: #333;
  font-size: 28rpx;
  border-radius: 12rpx;
}

.btn-back::after { border: none; }

.btn-print-main {
  flex: 1;
  margin-left: 20rpx;
  height: 70rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 28rpx;
  font-weight: bold;
  border-radius: 12rpx;
}

.btn-print-main::after { border: none; }

.print-area {
  background: #fff;
  padding: 40rpx;
  border-radius: 16rpx;
}

.form-title {
  text-align: center;
  font-size: 44rpx;
  font-weight: bold;
  margin-bottom: 30rpx;
  color: #333;
}

.form-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 26rpx;
  color: #333;
}

.form-table td {
  border: 1rpx solid #333;
  padding: 14rpx 12rpx;
  text-align: center;
  vertical-align: middle;
}

.label-cell {
  background: #f8f9fa;
  font-weight: 500;
  white-space: nowrap;
}

.value-cell {
  background: #fff;
  min-width: 100rpx;
}

.type-cell {
  text-align: left !important;
  padding-left: 20rpx !important;
}

.check-box {
  display: inline-block;
  margin-right: 8rpx;
  font-size: 28rpx;
}

.type-text {
  display: inline-block;
  margin-right: 30rpx;
}

.reason-cell {
  text-align: left !important;
  padding: 24rpx 30rpx !important;
  line-height: 2;
  min-height: 280rpx;
  vertical-align: top !important;
}

.sign-cell {
  min-height: 140rpx;
  vertical-align: middle !important;
}

.sign-label-cell {
  font-size: 22rpx;
  color: #666;
}

.sign-img {
  max-width: 300rpx;
  max-height: 160rpx;
}

.remark-area {
  margin-top: 30rpx;
  font-size: 24rpx;
  color: #333;
  line-height: 1.6;
}

.remark-title {
  font-weight: 500;
  margin-bottom: 8rpx;
}

.remark-text {
  margin-bottom: 4rpx;
}

.approver-info {
  margin-top: 40rpx;
  padding-top: 20rpx;
  border-top: 2rpx dashed #ccc;
  font-size: 26rpx;
  text-align: right;
}

.approver-label {
  color: #666;
}

.approver-value {
  color: #333;
  font-weight: 500;
  margin-right: 20rpx;
}

.loading {
  text-align: center;
  padding: 100rpx;
  color: #999;
}

/* ========== 打印专用样式 ========== */
@media print {
  body {
    background: #fff !important;
  }

  .no-print {
    display: none !important;
  }

  .container {
    padding: 0 !important;
    background: #fff !important;
  }

  .print-area {
    padding: 20px !important;
    border-radius: 0 !important;
    background: #fff !important;
  }

  .form-title {
    font-size: 28px !important;
  }

  .form-table {
    font-size: 14px !important;
  }

  .form-table td {
    padding: 8px 6px !important;
    border: 1px solid #333 !important;
  }

  .sign-img {
    max-width: 180px !important;
    max-height: 80px !important;
  }

  .remark-area {
    font-size: 12px !important;
  }

  .approver-info {
    font-size: 14px !important;
  }
}
</style>