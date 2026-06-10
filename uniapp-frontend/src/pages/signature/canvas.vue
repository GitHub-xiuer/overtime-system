<template>
  <view class="signature-container">
    <view class="signature-header">
      <text class="title">手写签名</text>
      <text class="subtitle">请在下方区域手写您的签名</text>
    </view>

    <view class="canvas-wrapper">
      <canvas 
        canvas-id="signatureCanvas"
        id="signatureCanvas"
        class="signature-canvas"
        @touchstart="handleTouchStart"
        @touchmove="handleTouchMove"
        @touchend="handleTouchEnd"
      />
      
      <view class="canvas-actions">
        <button class="action-btn clear" @click="clearCanvas">清空</button>
        <button class="action-btn undo" @click="undo">撤销</button>
      </view>
    </view>

    <view class="signature-footer">
      <button 
        class="submit-btn" 
        @click="submitSignature"
        :disabled="!hasDrawn"
      >
        确认签名
      </button>
      <button class="cancel-btn" @click="cancel">取消</button>
    </view>
  </view>
</template>

<script setup>
import { ref, onReady } from 'vue'

const canvasContext = ref(null)
const hasDrawn = ref(false)
const drawing = ref(false)
const lastPoint = ref(null)
const history = ref([])

onReady(() => {
  initCanvas()
})

const initCanvas = () => {
  const ctx = uni.createCanvasContext('signatureCanvas')
  canvasContext.value = ctx
  
  // 设置画布背景为白色
  ctx.setFillStyle('#ffffff')
  ctx.fillRect(0, 0, 750, 400)
  ctx.draw()
}

const getTouchPoint = (e) => {
  const touch = e.touches[0] || e.changedTouches[0]
  return {
    x: touch.x,
    y: touch.y,
  }
}

const handleTouchStart = (e) => {
  drawing.value = true
  const point = getTouchPoint(e)
  lastPoint.value = point
  
  // 保存当前状态到历史
  saveHistory()
}

const handleTouchMove = (e) => {
  if (!drawing.value) return
  
  const point = getTouchPoint(e)
  const ctx = canvasContext.value
  
  ctx.beginPath()
  ctx.moveTo(lastPoint.value.x, lastPoint.value.y)
  ctx.lineTo(point.x, point.y)
  ctx.setStrokeStyle('#000000')
  ctx.setLineWidth(3)
  ctx.setLineCap('round')
  ctx.setLineJoin('round')
  ctx.stroke()
  ctx.draw(true)
  
  lastPoint.value = point
  hasDrawn.value = true
}

const handleTouchEnd = () => {
  drawing.value = false
  lastPoint.value = null
}

const saveHistory = () => {
  // 保存当前画布状态（简化实现）
  if (history.value.length > 10) {
    history.value.shift()
  }
  history.value.push(hasDrawn.value)
}

const clearCanvas = () => {
  const ctx = canvasContext.value
  ctx.setFillStyle('#ffffff')
  ctx.fillRect(0, 0, 750, 400)
  ctx.draw()
  hasDrawn.value = false
  history.value = []
}

const undo = () => {
  // 简化实现：直接清空（实际应实现历史记录回退）
  if (history.value.length > 0) {
    history.value.pop()
    if (history.value.length === 0) {
      clearCanvas()
    }
  }
}

const submitSignature = () => {
  if (!hasDrawn.value) {
    uni.showToast({ title: '请先手写签名', icon: 'none' })
    return
  }
  
  uni.canvasToTempFilePath({
    canvasId: 'signatureCanvas',
    success: (res) => {
      // 将签名图片转为 Base64
      uni.getFileSystemManager().readFile({
        filePath: res.tempFilePath,
        encoding: 'base64',
        success: (fileRes) => {
          const base64Image = `data:image/png;base64,${fileRes.data}`
          
          // 返回签名结果
          const eventChannel = getOpenerEventChannel()
          if (eventChannel && eventChannel.emit) {
            eventChannel.emit('signatureComplete', { imageBase64: base64Image })
          }
          
          uni.navigateBack()
        },
        fail: (err) => {
          console.error('读取签名图片失败:', err)
          uni.showToast({ title: '签名保存失败', icon: 'none' })
        },
      })
    },
    fail: (err) => {
      console.error('生成签名图片失败:', err)
      uni.showToast({ title: '签名保存失败', icon: 'none' })
    },
  })
}

const cancel = () => {
  uni.navigateBack()
}
</script>

<style scoped>
.signature-container {
  min-height: 100vh;
  background: #f5f5f5;
  display: flex;
  flex-direction: column;
}

.signature-header {
  padding: 40rpx;
  text-align: center;
}

.title {
  display: block;
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 12rpx;
}

.subtitle {
  display: block;
  font-size: 26rpx;
  color: #999;
}

.canvas-wrapper {
  flex: 1;
  margin: 0 30rpx;
  background: #fff;
  border-radius: 16rpx;
  overflow: hidden;
}

.signature-canvas {
  width: 100%;
  height: 400rpx;
  background: #fff;
}

.canvas-actions {
  display: flex;
  justify-content: center;
  gap: 30rpx;
  padding: 20rpx;
  border-top: 1rpx solid #f0f0f0;
}

.action-btn {
  padding: 16rpx 40rpx;
  border-radius: 8rpx;
  font-size: 28rpx;
  border: 2rpx solid #e5e5e5;
  background: #fff;
  color: #666;
}

.action-btn.clear {
  border-color: #ff4d4f;
  color: #ff4d4f;
}

.signature-footer {
  padding: 40rpx;
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.submit-btn {
  background: #007aff;
  color: #fff;
  border-radius: 50rpx;
  padding: 24rpx 0;
  font-size: 32rpx;
  text-align: center;
  border: none;
}

.submit-btn[disabled] {
  background: #ccc;
  color: #fff;
}

.submit-btn::after {
  border: none;
}

.cancel-btn {
  background: #fff;
  color: #666;
  border-radius: 50rpx;
  padding: 24rpx 0;
  font-size: 32rpx;
  text-align: center;
  border: 2rpx solid #e5e5e5;
}

.cancel-btn::after {
  border: none;
}
</style>
