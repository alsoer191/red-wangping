<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { planRoute } from '../api'
import { exportPdf } from '../composables/useShareCard'
import LoadingStars from '../components/common/LoadingStars.vue'
import EmptyState from '../components/common/EmptyState.vue'
import SpiritTag from '../components/common/SpiritTag.vue'

const router = useRouter()
const form = ref({
  duration: 'half_day',
  audience: 'junior',
  theme: 'martyr',
  energy: 'standard',
  accessible: false,
  groupSize: '10-50',
})
const result = ref(null)
const loading = ref(false)

const durations = [
  { label: '2 小时', value: '2h' },
  { label: '半天', value: 'half_day' },
  { label: '1 天', value: '1day' },
]
const audiences = [
  { label: '小学', value: 'primary' },
  { label: '初中', value: 'junior' },
  { label: '高中', value: 'senior' },
  { label: '大学', value: 'college' },
  { label: '党员', value: 'party' },
  { label: '家庭', value: 'family' },
]
const themes = [
  { label: '英烈', value: 'martyr' },
  { label: '总医院', value: 'hospital' },
  { label: '石刻', value: 'slogan' },
  { label: '守墓', value: 'keeper' },
  { label: '综合', value: 'comprehensive' },
]
const energies = [
  { label: '轻松', value: 'easy' },
  { label: '标准', value: 'standard' },
  { label: '较长步行', value: 'long' },
]
const groupSizes = [
  { label: '10 人以下', value: 'below-10' },
  { label: '10–50 人', value: '10-50' },
  { label: '50 人以上', value: 'above-50' },
]

async function onPlan() {
  loading.value = true
  try {
    const res = await planRoute(form.value)
    result.value = res.data
  } catch (e) {
    result.value = null
  } finally { loading.value = false }
}

/** 跳转到推荐路径详情（含学习卡与预约入口） */
function goRoute() {
  const id = result.value?.recommended?.routeId
  if (id != null) router.push('/routes/' + id)
}
</script>

<template>
  <div class="planner-page container">
    <div class="page-head">
      <h1 class="page-title">规划一条属于你的研学路径</h1>
      <p class="page-sub">按时长、人群、主题与体力，生成一条有学习目标的行走路径。</p>
    </div>

    <div class="planner-wrap">
      <div class="form-side">
        <div class="form-block">
          <h4>时长</h4>
          <div class="option-row">
            <button v-for="d in durations" :key="d.value" class="opt" :class="{ on: form.duration === d.value }" @click="form.duration = d.value">{{ d.label }}</button>
          </div>
        </div>
        <div class="form-block">
          <h4>人群</h4>
          <div class="option-row">
            <button v-for="a in audiences" :key="a.value" class="opt" :class="{ on: form.audience === a.value }" @click="form.audience = a.value">{{ a.label }}</button>
          </div>
        </div>
        <div class="form-block">
          <h4>主题</h4>
          <div class="option-row">
            <button v-for="t in themes" :key="t.value" class="opt" :class="{ on: form.theme === t.value }" @click="form.theme = t.value">{{ t.label }}</button>
          </div>
        </div>
        <div class="form-block">
          <h4>体力</h4>
          <div class="option-row">
            <button v-for="e in energies" :key="e.value" class="opt" :class="{ on: form.energy === e.value }" @click="form.energy = e.value">{{ e.label }}</button>
          </div>
        </div>
        <div class="form-block">
          <h4>无障碍 <span class="hint">优先选择坡度较缓、台阶较少的路线</span></h4>
          <div class="option-row">
            <button class="opt" :class="{ on: form.accessible === true }" @click="form.accessible = true">需要</button>
            <button class="opt" :class="{ on: form.accessible === false }" @click="form.accessible = false">不需要</button>
          </div>
        </div>
        <div class="form-block">
          <h4>团队人数</h4>
          <div class="option-row">
            <button v-for="g in groupSizes" :key="g.value" class="opt" :class="{ on: form.groupSize === g.value }" @click="form.groupSize = g.value">{{ g.label }}</button>
          </div>
        </div>
        <button class="btn-red plan-btn" @click="onPlan">生成推荐路径</button>
      </div>

      <div class="result-side">
        <LoadingStars v-if="loading" text="正在规划最适合你的路径…" />
        <EmptyState v-else-if="!result" text="选择上方条件，生成你的研学路径。" />
        <div v-else class="result-card">
          <div class="rc-head">
            <h3>推荐路径</h3>
            <span class="rc-route">{{ result.recommended.title }}</span>
          </div>
          <div v-if="result.message" class="rc-message">{{ result.message }}</div>
          <div class="rc-meta">
            <span>{{ Math.round((result.recommended.durationMin || 0) / 60 * 10) / 10 }} 小时</span>
            <span>{{ result.recommended.stops.length }} 站</span>
            <span>步行 {{ result.recommended.walkDistanceKm || 0 }}km</span>
          </div>
          <div class="rc-stops">
            <div v-for="(s, i) in result.recommended.stops" :key="i" class="rc-stop">
              <span class="rc-num">{{ i + 1 }}</span>
              <div class="rc-stop-info">
                <div class="rc-stop-name">{{ s.name }}</div>
                <div class="rc-stop-goal">{{ s.learningGoal }}</div>
                <div class="rc-stop-spirit"><SpiritTag v-if="s.spiritKeyword" :text="s.spiritKeyword" tone="red" /></div>
              </div>
              <span class="rc-stay">{{ s.stayMin }}min</span>
            </div>
          </div>
          <div class="rc-spirits" v-if="result.recommended.spiritKeywords">
            精神主线：
            <SpiritTag v-for="kw in result.recommended.spiritKeywords" :key="kw" :text="kw" tone="pine" />
          </div>
          <div class="rc-actions">
            <button class="btn-red" @click="goRoute">查看学习卡</button>
            <button class="btn-ghost" @click="exportPdf">下载手册</button>
            <button class="btn-ghost" @click="goRoute">预约</button>
          </div>
          <div class="rc-alt" v-if="result.alternative">
            备选路径：<a href="javascript:void(0)" @click="result.recommended = null; onPlan()">{{ result.alternative.title }}</a>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.planner-page { padding-top: 120px; padding-bottom: var(--space-6); min-height: 60vh; }
.page-title { font-size: 36px; }
.page-sub { color: var(--rock); margin: 8px 0 var(--space-5); }
.planner-wrap { display: grid; grid-template-columns: 400px 1fr; gap: var(--space-5); align-items: start; }
.form-side { background: var(--paper); padding: var(--space-4); border-radius: var(--radius); }
.form-block { margin-bottom: var(--space-4); }
.form-block h4 { font-size: 14px; color: var(--rock); margin-bottom: 8px; }
.hint { font-size: 12px; color: var(--rock); opacity: 0.8; font-weight: 400; }
.option-row { display: flex; flex-wrap: wrap; gap: 8px; }
.opt {
  padding: 6px 14px; border: 1px solid var(--line); background: none; border-radius: var(--radius-btn);
  font-size: 13px; cursor: pointer; color: var(--text-main); transition: all 400ms ease;
}
.opt.on { background: var(--red); color: #fff; border-color: var(--red); }
.plan-btn { width: 100%; margin-top: var(--space-2); }
.result-side { min-height: 300px; }
.result-card { background: var(--lime-white); border: 1px solid var(--line); border-radius: var(--radius); padding: var(--space-5); }
.rc-head { display: flex; justify-content: space-between; align-items: center; }
.rc-route { color: var(--red); font-weight: 600; }
.rc-message { margin-top: var(--space-2); color: var(--rock); font-size: 13px; }
.rc-meta { display: flex; gap: var(--space-4); margin: var(--space-3) 0; color: var(--rock); font-size: 13px; }
.rc-stops { border-top: 1px solid var(--line); }
.rc-stop { display: flex; gap: var(--space-3); padding: var(--space-2) 0; border-bottom: 1px solid var(--line); align-items: flex-start; }
.rc-num {
  width: 26px; height: 26px; border-radius: 50%; background: var(--red); color: #fff;
  display: flex; align-items: center; justify-content: center; font-size: 13px; flex-shrink: 0;
}
.rc-stop-info { flex: 1; }
.rc-stop-name { font-weight: 600; font-size: 15px; }
.rc-stop-goal { color: var(--rock); font-size: 12px; margin-top: 2px; }
.rc-stop-spirit { margin-top: 4px; }
.rc-stay { color: var(--rock); font-size: 12px; flex-shrink: 0; }
.rc-spirits { margin-top: var(--space-3); display: flex; gap: 8px; align-items: center; flex-wrap: wrap; font-size: 14px; }
.rc-actions { margin-top: var(--space-4); display: flex; gap: var(--space-2); flex-wrap: wrap; }
.rc-alt { margin-top: var(--space-3); color: var(--rock); font-size: 13px; }
.rc-alt a { color: var(--red); }
@media (max-width: 768px) { .planner-wrap { grid-template-columns: 1fr; } }
</style>