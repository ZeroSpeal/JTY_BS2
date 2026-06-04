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
import { ref, onMounted, watch } from 'vue'
import * as echarts from 'echarts/core'
import { LineChart, BarChart } from 'echarts/charts'
import { GridComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

echarts.use([LineChart, BarChart, GridComponent, TooltipComponent, CanvasRenderer])

const props = defineProps({
  userData: { type: Array, default: () => [] },
  chatData: { type: Array, default: () => [] }
})

const userChartRef = ref(null)
const chatChartRef = ref(null)
let userChart = null
let chatChart = null

function cssVar(name) {
  return getComputedStyle(document.documentElement).getPropertyValue(name).trim()
}

function initUserChart() {
  if (!userChartRef.value) return
  userChart = echarts.init(userChartRef.value)
  userChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: props.userData.map(d => d.date), axisLabel: { rotate: 45 } },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{ type: 'line', data: props.userData.map(d => d.count), smooth: true, areaStyle: { opacity: 0.3 }, itemStyle: { color: cssVar('--color-primary') || '#409eff' } }]
  })
}

function initChatChart() {
  if (!chatChartRef.value) return
  chatChart = echarts.init(chatChartRef.value)
  chatChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: props.chatData.map(d => d.date), axisLabel: { rotate: 45 } },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{ type: 'bar', data: props.chatData.map(d => d.count), itemStyle: { color: cssVar('--color-success') || '#67c23a' } }]
  })
}

onMounted(() => {
  initUserChart()
  initChatChart()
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
