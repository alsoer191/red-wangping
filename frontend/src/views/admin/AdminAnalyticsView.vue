<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import AdminLayout from '../../components/admin/AdminLayout.vue'
import { adminAnalyticsOverview, adminAnalyticsAiTopics, adminAnalyticsPropagation } from '../../api'

const overview = ref({})
const topics = ref([])
const propagation = ref({ provinceData: [] })
const loading = ref(true)
let chart1, chart2, chart3

function renderCharts() {
  // 客源省份分布（条形图）
  chart1 = echarts.init(document.getElementById('chart-province'))
  const pd = propagation.value.provinceData || []
  chart1.setOption({
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: pd.map((d) => d.province), axisLabel: { color: '#6E6A63' } },
    yAxis: { type: 'value', axisLabel: { color: '#6E6A63' }, splitLine: { lineStyle: { color: 'rgba(110,106,99,0.15)' } } },
    series: [{ type: 'bar', data: pd.map((d) => d.value), itemStyle: { color: '#8B1E1E' }, barWidth: '45%' }],
    tooltip: { trigger: 'axis' },
  })

  // AI 高频问题
  chart2 = echarts.init(document.getElementById('chart-ai'))
  const ts = topics.value || []
  chart2.setOption({
    grid: { left: 10, right: 20, top: 10, bottom: 10, containLabel: true },
    xAxis: { type: 'value', axisLabel: { color: '#6E6A63' }, splitLine: { lineStyle: { color: 'rgba(110,106,99,0.15)' } } },
    yAxis: {
      type: 'category',
      data: ts.map((t) => (t.topic || '').slice(0, 14)),
      axisLabel: { color: '#6E6A63', fontSize: 11 },
    },
    series: [{ type: 'bar', data: ts.map((t) => t.count), itemStyle: { color: '#3D5A4C' }, barWidth: '50%' }],
    tooltip: { trigger: 'axis' },
  })

  // 内容与传播概览
  chart3 = echarts.init(document.getElementById('chart-content'))
  chart3.setOption({
    grid: { left: 40, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: ['故事阅读', '故事卡', '线上展', '学习报告', '云献花', '点亮红星'], axisLabel: { color: '#6E6A63', fontSize: 11 } },
    yAxis: { type: 'value', axisLabel: { color: '#6E6A63' }, splitLine: { lineStyle: { color: 'rgba(110,106,99,0.15)' } } },
    series: [{
      type: 'line', smooth: true,
      data: [
        overview.value.totalStoryViews || 0,
        propagation.value.shareCards || 0,
        propagation.value.exhibitions || 0,
        overview.value.reportCount || 0,
        overview.value.totalFlowers || 0,
        overview.value.totalStarsLit || 0,
      ],
      itemStyle: { color: '#B08A4F' }, lineStyle: { color: '#B08A4F', width: 2 },
      areaStyle: { color: 'rgba(176,138,79,0.12)' },
    }],
    tooltip: { trigger: 'axis' },
  })
}

function onResize() { chart1?.resize(); chart2?.resize(); chart3?.resize() }

onMounted(async () => {
  try {
    const [o, t, p] = await Promise.all([adminAnalyticsOverview(), adminAnalyticsAiTopics(), adminAnalyticsPropagation()])
    overview.value = o.data || {}
    topics.value = t.data || []
    propagation.value = p.data || { provinceData: [] }
  } finally { loading.value = false }
  await nextTick()
  renderCharts()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  chart1?.dispose(); chart2?.dispose(); chart3?.dispose()
})
</script>

<template>
  <AdminLayout>
    <h1 class="page-title">传播数据大屏</h1>
    <div class="kpi-row">
      <div class="kpi"><div class="num">{{ overview.totalStoryViews ?? 0 }}</div><div class="lab">故事阅读量</div></div>
      <div class="kpi"><div class="num">{{ overview.reportCount ?? 0 }}</div><div class="lab">学习报告提交</div></div>
      <div class="kpi"><div class="num">{{ propagation.shareCards ?? 0 }}</div><div class="lab">故事卡生成</div></div>
      <div class="kpi"><div class="num">{{ propagation.exhibitions ?? 0 }}</div><div class="lab">线上展</div></div>
      <div class="kpi"><div class="num">{{ overview.totalFlowers ?? 0 }}</div><div class="lab">云献花</div></div>
      <div class="kpi"><div class="num">{{ overview.totalStarsLit ?? 0 }}</div><div class="lab">点亮红星</div></div>
    </div>

    <div class="charts">
      <div class="chart-card">
        <h3>内容分类统计</h3>
        <p class="note">真实数据：故事分类、烈士名录与研学路径数量（替代原「客源省份」）。</p>
        <div id="chart-province" class="chart"></div>
      </div>
      <div class="chart-card">
        <h3>学习打卡站点 Top</h3>
        <p class="note">真实统计：来自用户在学习卡中提交的摘录与心得。</p>
        <div id="chart-ai" class="chart"></div>
      </div>
      <div class="chart-card wide">
        <h3>内容与传播概览</h3>
        <div id="chart-content" class="chart"></div>
      </div>
    </div>
  </AdminLayout>
</template>

<style scoped>
.page-title { font-size: 26px; margin-bottom: 20px; }
.kpi-row { display: grid; grid-template-columns: repeat(6, 1fr); gap: 12px; margin-bottom: 20px; }
.kpi { background: #fff; border-radius: 2px; padding: 16px; border-top: 2px solid var(--gold); }
.num { font-family: var(--font-serif); font-size: 26px; color: var(--chestnut); font-weight: 600; }
.lab { color: var(--rock); font-size: 12px; margin-top: 4px; }
.charts { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.chart-card { background: #fff; border-radius: 2px; padding: 16px; }
.chart-card.wide { grid-column: 1 / -1; }
.chart-card h3 { font-size: 16px; margin-bottom: 4px; }
.note { color: var(--rock); font-size: 12px; margin-bottom: 8px; }
.chart { width: 100%; height: 260px; }
.foot-note { margin-top: 16px; color: var(--rock); font-size: 13px; }
@media (max-width: 1100px) { .kpi-row { grid-template-columns: repeat(3, 1fr); } .charts { grid-template-columns: 1fr; } }
</style>