<template>
  <view class="signature-pad">
    <!-- H5：原生 canvas，支持鼠标与触屏 -->
    <!-- #ifndef MP -->
    <view :id="hostId" class="signature-host" :style="{ height: height + 'px' }"></view>
    <!-- #endif -->

    <!-- 小程序：uni canvas，通过 canvas-id 绘制 -->
    <!-- #ifdef MP -->
    <canvas
      class="signature-host"
      :style="{ height: height + 'px' }"
      :canvas-id="canvasId"
      :id="canvasId"
      disable-scroll
      @touchstart="onMpStart"
      @touchmove="onMpMove"
      @touchend="onMpEnd"
    />
    <!-- #endif -->

    <text class="signature-tip">{{ tip }}</text>
  </view>
</template>

<script setup>
/**
 * 手写签名板。
 *
 * 改造前三处页面各自复制了一份「document.createElement('canvas') + pointer 事件」的实现，
 * 该写法在小程序端不可用。这里抽成组件：H5 保留原实现（鼠标与触屏都可用），
 * 小程序端用 uni canvas 另行实现，对外暴露统一的 clear() / toDataUrl()。
 */
import { getCurrentInstance, onMounted, ref } from 'vue'

const props = defineProps({
  canvasId: { type: String, default: 'signatureCanvas' },
  tip: { type: String, default: '请在上方区域签名' },
  height: { type: Number, default: 200 },
})

const emit = defineEmits(['change'])

const instance = getCurrentInstance()
const hostId = `${props.canvasId}Host`
const drawn = ref(false)

const hasDrawn = () => drawn.value

const markDrawn = () => {
  if (!drawn.value) {
    drawn.value = true
    emit('change', true)
  }
}

// #ifndef MP
let hostEl = null
let nativeCanvas = null
let nativeCtx = null
let isDrawing = false
let lastX = 0
let lastY = 0
let retryTimer = null

const init = (retry = 0) => {
  hostEl = document.getElementById(hostId)
  if (!hostEl) return

  const rect = hostEl.getBoundingClientRect()
  if (!rect.width && retry < 5) {
    // 弹窗动画未结束时宽度可能还是 0，稍后重试
    retryTimer = setTimeout(() => init(retry + 1), 100)
    return
  }

  hostEl.innerHTML = ''
  const canvas = document.createElement('canvas')
  canvas.width = rect.width || 340
  canvas.height = props.height
  canvas.style.cssText = `width:100%;height:${props.height}px;background:#ffffff;display:block;touch-action:none;cursor:crosshair;box-sizing:border-box;`
  hostEl.appendChild(canvas)

  nativeCanvas = canvas
  nativeCtx = canvas.getContext('2d')
  nativeCtx.strokeStyle = '#333333'
  nativeCtx.lineWidth = 3
  nativeCtx.lineCap = 'round'
  nativeCtx.lineJoin = 'round'

  const position = (event) => {
    const box = nativeCanvas.getBoundingClientRect()
    return { x: event.clientX - box.left, y: event.clientY - box.top }
  }

  canvas.addEventListener('pointerdown', (event) => {
    event.preventDefault()
    isDrawing = true
    markDrawn()
    const point = position(event)
    lastX = point.x
    lastY = point.y
  })

  canvas.addEventListener('pointermove', (event) => {
    if (!isDrawing || !nativeCtx) return
    event.preventDefault()
    const point = position(event)
    nativeCtx.beginPath()
    nativeCtx.moveTo(lastX, lastY)
    nativeCtx.lineTo(point.x, point.y)
    nativeCtx.stroke()
    lastX = point.x
    lastY = point.y
  })

  const stop = () => { isDrawing = false }
  canvas.addEventListener('pointerup', stop)
  canvas.addEventListener('pointerleave', stop)
}

const clear = () => {
  if (!nativeCtx || !nativeCanvas) return
  nativeCtx.fillStyle = '#ffffff'
  nativeCtx.fillRect(0, 0, nativeCanvas.width, nativeCanvas.height)
  drawn.value = false
  emit('change', false)
}

const toDataUrl = () => Promise.resolve(nativeCanvas ? nativeCanvas.toDataURL('image/png') : '')
// #endif

// #ifdef MP
let mpCtx = null
let mpDrawing = false
let mpLast = { x: 0, y: 0 }

const init = () => {
  mpCtx = uni.createCanvasContext(props.canvasId, instance)
}

const readPoint = (event) => {
  const touch = (event.touches && event.touches[0]) || (event.changedTouches && event.changedTouches[0])
  if (!touch) return null
  return { x: touch.x, y: touch.y }
}

const onMpStart = (event) => {
  const point = readPoint(event)
  if (!point) return
  mpDrawing = true
  markDrawn()
  mpLast = point
}

const onMpMove = (event) => {
  if (!mpDrawing || !mpCtx) return
  const point = readPoint(event)
  if (!point) return
  mpCtx.setStrokeStyle('#333333')
  mpCtx.setLineWidth(3)
  mpCtx.setLineCap('round')
  mpCtx.setLineJoin('round')
  mpCtx.beginPath()
  mpCtx.moveTo(mpLast.x, mpLast.y)
  mpCtx.lineTo(point.x, point.y)
  mpCtx.stroke()
  mpCtx.draw(true)
  mpLast = point
}

const onMpEnd = () => { mpDrawing = false }

const clear = () => {
  if (!mpCtx) return
  mpCtx.clearRect(0, 0, 9999, 9999)
  mpCtx.draw()
  drawn.value = false
  emit('change', false)
}

const toDataUrl = () =>
  new Promise((resolve, reject) => {
    uni.canvasToTempFilePath({
      canvasId: props.canvasId,
      success: (res) => {
        // 小程序端临时文件需转 base64，直接存路径会因临时文件过期而失效
        uni.getFileSystemManager().readFile({
          filePath: res.tempFilePath,
          encoding: 'base64',
          success: (file) => resolve(`data:image/png;base64,${file.data}`),
          fail: reject,
        })
      },
      fail: reject,
    }, instance)
  })
// #endif

onMounted(() => {
  // 等一帧，确保容器已完成布局
  setTimeout(init, 0)
})

defineExpose({ clear, toDataUrl, hasDrawn })
</script>

<style scoped>
.signature-pad {
  width: 100%;
}

.signature-host {
  width: 100%;
  background: #ffffff;
  border: 2rpx solid #eeeeee;
  border-radius: 16rpx;
  overflow: hidden;
  display: block;
  box-sizing: border-box;
}

.signature-tip {
  display: block;
  text-align: center;
  color: #999999;
  font-size: 26rpx;
  margin-top: 12rpx;
}
</style>
