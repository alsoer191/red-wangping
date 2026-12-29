<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getRoutes } from '../api'
import LoadingStars from '../components/common/LoadingStars.vue'
import SpiritTag from '../components/common/SpiritTag.vue'

const router = useRouter()
const routes = ref([])
const loading = ref(true)

const themeInfo = {
  martyr: { label: '英烈', tone: 'red' },
  hospital: { label: '总医院', tone: 'pine' },
  slogan: { label: '石刻', tone: 'gold' },
  keeper: { label: '守墓', tone: 'pine' },
  comprehensive: { label: '综合', tone: 'red' },
}
const audienceLabels = {
  primary: '小学', junior: '初中', senior: '高中', college: '大学', party: '党员', family: '家庭', medical: '医学类',
}

function parseJson(s) { try { return typeof s === 'string' ? JSON.parse(s || '[]') : (s || []) } catch { return [] } }
function fmtDuration(min) {
  if (min >= 480) return '1 天'
  if (min >= 240) return '半天'
  return ((min || 0) / 60) + ' 小时'
}
function fmtDist(km) {
  const n = Number(km || 0)
  return n % 1 === 0 ? n + 'km' : n.toFixed(1) + 'km'
}

onMounted(async () => {
  try {
    const res = await getRoutes()
    routes.value = res.data || []
  } catch (e) {
    routes.value = []
  } finally { loading.value = false }
})
</script>

<template>
  <div class="routes-page container">
    <div class="page-head">
      <h1 class="page-title">研学 · 走一遍他们走过的路</h1>
      <p class="page-sub">为不同人群规划一条有学习目标、有史料支撑、有精神主线的行走路径。</p>
      <div class="head-actions">
        <button class="btn-red" @click="router.push('/routes/planner')">智能规划</button>
        <button class="btn-ghost" @click="scrollToList">按主题浏览</button>
      </div>
    </div>

    <LoadingStars v-if="loading" />

    <div v-else class="route-list" id="routeList">
      <div v-for="r in routes" :key="r.id" class="route-item" @click="router.push('/routes/' + r.id)">
        <div class="ri-main">
          <div class="ri-top">
            <span class="ri-theme" :class="themeInfo[r.theme]?.tone">{{ themeInfo[r.theme]?.label }}线</span>
            <span class="ri-dur">{{ fmtDuration(r.durationMin) }} · {{ r.stopCount }} 站</span>
          </div>
          <h2 class="ri-title">{{ r.title }}</h2>
          <p class="ri-summary">{{ r.summary }}</p>
          <div class="ri-tags">
            <span class="ri-pills">
              <template v-for="a in parseJson(r.audiences).slice(0, 4)" :key="a">
                <span class="pill">{{ audienceLabels[a] || a }}</span>
              </template>
              <span class="pill pine">步行 {{ fmtDist(r.walkDistanceKm) }}</span>
              <span v-if="r.isAccessible" class="pill gold">无障碍支持</span>
            </span>
            <span v-for="kw in parseJson(r.spiritKeywords).slice(0, 2)" :key="kw" class="spirit">
              <SpiritTag :text="kw" tone="red" />
            </span>
          </div>
        </div>
        <div class="ri-go">查看 →</div>
      </div>
    </div>

    <div class="note">每条路径都明确精神主线，不做景点串联。</div>
  </div>
</template>

<style scoped>
.routes-page { padding-top: 120px; padding-bottom: var(--space-6); min-height: 60vh; }
.page-title { font-size: 40px; }
.page-sub { color: var(--rock); margin: 8px 0 var(--space-4); max-width: 640px; }
.head-actions { display: flex; gap: var(--space-2); }
.route-list { display: grid; gap: var(--space-3); margin-top: var(--space-4); }
.route-item {
  background: var(--paper); border-radius: var(--radius); padding: var(--space-4);
  display: flex; justify-content: space-between; align-items: center; gap: var(--space-4);
  border-left: 3px solid var(--red); cursor: pointer; transition: transform 700ms ease, box-shadow 700ms ease;
}
.route-item:hover { transform: translateX(6px); box-shadow: 0 8px 24px rgba(43,26,23,0.1); }
.ri-top { display: flex; gap: var(--space-3); align-items: center; margin-bottom: 8px; }
.ri-theme { font-size: 13px; letter-spacing: 0.15em; }
.ri-theme.red { color: var(--red); }
.ri-theme.pine { color: var(--pine); }
.ri-theme.gold { color: var(--gold); }
.ri-dur { color: var(--rock); font-size: 13px; }
.ri-title { font-size: 24px; margin-bottom: 8px; }
.ri-summary { color: var(--rock); font-size: 14px; margin-bottom: var(--space-3); }
.ri-tags { display: flex; gap: var(--space-2); align-items: center; flex-wrap: wrap; }
.ri-pills { display: flex; gap: 8px; flex-wrap: wrap; }
.pill { font-size: 12px; padding: 2px 8px; border-radius: var(--radius-btn); background: var(--lime-white); color: var(--rock); }
.pill.pine { color: var(--pine); }
.pill.gold { color: var(--gold); }
.ri-go { color: var(--red); font-size: 14px; white-space: nowrap; }
.note { margin-top: var(--space-4); color: var(--rock); font-size: 13px; text-align: center; }
@media (max-width: 768px) { .route-item { flex-direction: column; align-items: flex-start; } }
</style>

<script>
export default {
  methods: {
    scrollToList() {
      const el = document.getElementById('routeList')
      if (el) el.scrollIntoView({ behavior: 'smooth' })
    },
  },
}
</script>