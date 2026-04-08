<template>
  <div class="chart-container-obsidian">
    <div ref="chartRef" class="echarts-view"></div>
  </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'

const props = defineProps({
  option: {
    type: Object,
    required: true
  },
  interactive: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['chart-click'])

const chartRef = ref()
let chart
let echartsModule
let renderToken = 0

const loadECharts = (() => {
  let promise
  return async () => {
    if (!promise) {
      promise = Promise.all([
        import('echarts/core'),
        import('echarts/charts'),
        import('echarts/components'),
        import('echarts/renderers')
      ]).then(([core, charts, components, renderers]) => {
        const { LineChart, BarChart, PieChart } = charts
        const { GridComponent, LegendComponent, TooltipComponent } = components
        const { CanvasRenderer } = renderers
        core.use([LineChart, BarChart, PieChart, GridComponent, LegendComponent, TooltipComponent, CanvasRenderer])
        return core
      })
    }
    return promise
  }
})()

async function renderChart() {
  if (!chartRef.value) return
  const token = ++renderToken
  echartsModule = echartsModule || await loadECharts()
  if (token !== renderToken || !chartRef.value) return
  
  if (!chart) {
    // 强制使用深色模式或透明背景
    chart = echartsModule.init(chartRef.value, null, { renderer: 'canvas' })
    chart.on('click', handleChartClick)
  }
  chart.setOption({
    ...props.option,
    backgroundColor: 'transparent' // 强制透明
  }, true)
  chartRef.value.style.cursor = props.interactive ? 'pointer' : 'default'
}

function handleResize() { chart?.resize() }
function handleChartClick(params) { if (props.interactive) emit('chart-click', params) }

watch(() => props.option, async () => {
  await nextTick()
  renderChart()
}, { deep: true })

onMounted(() => {
  renderChart()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chart?.off('click', handleChartClick)
  chart?.dispose()
  chart = null
})
</script>

<style scoped>
.chart-container-obsidian {
  width: 100%;
  height: 100%;
  min-height: 150px;
}
.echarts-view {
  width: 100%;
  height: 100%;
}
</style>
