<template>
  <div class="charts-panel">
    <el-card>
      <template #header><span>📈 每日注册用户统计</span></template>
      <div ref="userChartRef" style="height:300px;"></div>
    </el-card>
    <el-card>
      <template #header><span>💬 每日对话量统计</span></template>
      <div ref="chatChartRef" style="height:300px;"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted, onUnmounted, watch } from 'vue'
import * as echarts from 'echarts/core'
import { LineChart, BarChart } from 'echarts/charts'
import { GridComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { useAppStore } from '@/stores/app'

echarts.use([LineChart, BarChart, GridComponent, TooltipComponent, CanvasRenderer])

const props = defineProps({
  userData: { type: Array, default: () => [] },
  chatData: { type: Array, default: () => [] }
})

const appStore = useAppStore()
const userChartRef = ref(null)
const chatChartRef = ref(null)
let userChart = null
let chatChart = null

function cssVar(name) {
  return getComputedStyle(document.documentElement).getPropertyValue(name).trim()
}

function getChartTextColor() {
  return cssVar('--color-text-secondary') || '#909399'
}

function getChartAxisColor() {
  return cssVar('--color-border') || '#e4e7ed'
}

function initUserChart() {
  if (!userChartRef.value) return
  if (userChart) userChart.dispose()
  userChart = echarts.init(userChartRef.value)
  const textColor = getChartTextColor()
  const axisColor = getChartAxisColor()
  userChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: {
      type: 'category', data: props.userData.map(d => d.date),
      axisLabel: { rotate: 45, color: textColor },
      axisLine: { lineStyle: { color: axisColor } },
      axisTick: { lineStyle: { color: axisColor } }
    },
    yAxis: {
      type: 'value', minInterval: 1,
      axisLabel: { color: textColor },
      splitLine: { lineStyle: { color: axisColor } }
    },
    series: [{
      type: 'line', data: props.userData.map(d => d.count), smooth: true,
      areaStyle: { opacity: 0.3 },
      itemStyle: { color: cssVar('--color-primary') || '#409eff' }
    }]
  })
}

function initChatChart() {
  if (!chatChartRef.value) return
  if (chatChart) chatChart.dispose()
  chatChart = echarts.init(chatChartRef.value)
  const textColor = getChartTextColor()
  const axisColor = getChartAxisColor()
  chatChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: {
      type: 'category', data: props.chatData.map(d => d.date),
      axisLabel: { rotate: 45, color: textColor },
      axisLine: { lineStyle: { color: axisColor } },
      axisTick: { lineStyle: { color: axisColor } }
    },
    yAxis: {
      type: 'value', minInterval: 1,
      axisLabel: { color: textColor },
      splitLine: { lineStyle: { color: axisColor } }
    },
    series: [{
      type: 'bar', data: props.chatData.map(d => d.count),
      itemStyle: { color: cssVar('--color-success') || '#67c23a' }
    }]
  })
}

// Resize handler
function handleResize() {
  userChart?.resize()
  chatChart?.resize()
}

// Watch dark mode and reinit charts with new theme colors
watch(() => appStore.darkMode, () => {
  nextTick(() => {
    initUserChart()
    initChatChart()
  })
})

onMounted(() => {
  initUserChart()
  initChatChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  userChart?.dispose()
  chatChart?.dispose()
})

watch(() => props.userData, () => {
  if (userChart) {
    userChart.setOption({
      xAxis: { data: props.userData.map(d => d.date) },
      series: [{ data: props.userData.map(d => d.count) }]
    })
  }
}, { deep: true })

watch(() => props.chatData, () => {
  if (chatChart) {
    chatChart.setOption({
      xAxis: { data: props.chatData.map(d => d.date) },
      series: [{ data: props.chatData.map(d => d.count) }]
    })
  }
}, { deep: true })
</script>

<style scoped>
.charts-panel { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-top: 20px; }
@media (max-width: 900px) { .charts-panel { grid-template-columns: 1fr; } }
</style>
