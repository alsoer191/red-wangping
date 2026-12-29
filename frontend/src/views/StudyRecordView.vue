<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyRecords, getRoutes } from '../api'
import LoadingStars from '../components/common/LoadingStars.vue'

const router = useRouter()
const records = ref([])
const reports = ref([])
const routes = ref([])
const loading = ref(true)
const userKey = localStorage.getItem('wp_user_key') || 'guest'

onMounted(async () => {
  try {
    const [rec, rt] = await Promise.all([getMyRecords(), getRoutes()])
    records.value = rec.data?.records || []
    reports.value = rec.data?.reports || []
    routes.value = rt.data || []
  } catch (e) {} finally { loading.value = false }
})

function fmtDate(s) { return (s || '').slice(0, 10) }
</script>

<template>
  <div class="study-record container">
    <div class="page-head">
      <h1 class="page-title">我的学习记录</h1>
      <p class="page-sub">愿你把这段路，记在心里。</p>
    </div>
    <LoadingStars v-if="loading" />

    <template v-else>
      <!-- 路径进度 -->
      <div class="progress-card" v-if="routes.length">
        <h3>当前路径</h3>
        <div class="prog-list">
          <div v-for="r in routes" :key="r.id" class="prog-row" @click="router.push('/routes/' + r.id)">
            <span class="p-title">{{ r.title }}</span>
            <span class="p-dur">{{ Math.round((r.durationMin || 0) / 60 * 10) / 10 }} 小时 · {{ r.stopCount }} 站</span>
            <button class="btn-ghost small">继续学习</button>
          </div>
        </div>
      </div>

      <!-- 站点记录 -->
      <div class="section">
        <h3>我的记录</h3>
        <div v-if="records.length === 0" class="empty-hint">还没有学习记录。选择一条路径「开始学习」吧。</div>
        <div v-else class="rec-list">
          <div v-for="rec in records" :key="rec.id" class="rec-item">
            <div class="rec-type">{{ rec.recordType === 'excerpt' ? '摘录' : rec.recordType === 'note' ? '心得' : rec.recordType }}</div>
            <div class="rec-content">
              <p>{{ rec.content }}</p>
              <span class="rec-stop">{{ rec.stopName || '' }} · {{ fmtDate(rec.createdAt) }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 报告 -->
      <div class="section">
        <div class="report-head">
          <h3>我的学习报告</h3>
          <button class="btn-red" @click="router.push('/routes/planner')">生成学习报告</button>
        </div>
        <div v-if="reports.length === 0" class="empty-hint">还没有生成学习报告。走完一条路径后即可生成。</div>
        <div v-else class="report-list">
          <div v-for="rp in reports" :key="rp.code" class="report-item" @click="router.push('/study/report/' + rp.code)">
            <div>
              <div class="rp-title">{{ rp.routeTitle }}</div>
              <div class="rp-meta">{{ rp.code }} · {{ fmtDate(rp.issuedAt) }}</div>
            </div>
            <span class="rp-go">查看 →</span>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.study-record { padding-top: 120px; padding-bottom: var(--space-6); min-height: 60vh; }
.page-title { font-size: 36px; }
.page-sub { color: var(--rock); margin: 8px 0 var(--space-5); }
.progress-card { background: var(--paper); border-radius: var(--radius); padding: var(--space-4); margin-bottom: var(--space-5); }
.progress-card h3 { margin-bottom: var(--space-3); }
.prog-list { display: grid; gap: var(--space-2); }
.prog-row { display: flex; align-items: center; gap: var(--space-3); border-bottom: 1px solid var(--line); padding-bottom: var(--space-2); cursor: pointer; }
.p-title { font-weight: 600; flex: 1; }
.p-dur { color: var(--rock); font-size: 13px; }
.section { margin-bottom: var(--space-5); }
.section h3 { margin-bottom: var(--space-3); font-size: 22px; }
.empty-hint { color: var(--rock); border: 1px dashed var(--line); padding: var(--space-4); text-align: center; border-radius: var(--radius); }
.small { font-size: 12px; padding: 5px 12px; }
.rec-list { display: grid; gap: var(--space-2); }
.rec-item { display: flex; gap: var(--space-3); background: var(--paper); padding: var(--space-3); border-radius: var(--radius); }
.rec-type { color: var(--red); font-size: 13px; flex-shrink: 0; padding-top: 2px; }
.rec-content p { font-size: 15px; }
.rec-stop { color: var(--rock); font-size: 12px; }
.report-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: var(--space-3); }
.report-head h3 { font-size: 22px; margin: 0; }
.report-list { display: grid; gap: var(--space-2); }
.report-item { display: flex; justify-content: space-between; align-items: center; background: var(--paper); padding: var(--space-3); border-radius: var(--radius); cursor: pointer; }
.rp-title { font-weight: 600; }
.rp-meta { color: var(--rock); font-size: 12px; margin-top: 4px; }
.rp-go { color: var(--red); }
</style>