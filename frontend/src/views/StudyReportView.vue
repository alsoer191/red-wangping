<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getReport } from '../api'
import LoadingStars from '../components/common/LoadingStars.vue'
import { copyLink, exportPdf } from '../composables/useShareCard'

const route = useRoute()
const report = ref(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await getReport(route.params.code)
    report.value = res.data
  } catch (e) { report.value = null } finally { loading.value = false }
})

function fmtDate(s) { return (s || '').slice(0, 10) }
function parseNames(s) { try { return typeof s === 'string' ? JSON.parse(s || '[]') : (s || []) } catch { return [] } }
function parseSources(s) { try { return typeof s === 'string' ? JSON.parse(s || '[]') : (s || []) } catch { return [] } }
</script>

<template>
  <div class="report-page container">
    <LoadingStars v-if="loading" />
    <template v-else-if="report">
      <div class="report-sheet">
        <div class="rp-head">
          <h1 class="rp-title">王坪研学学习报告</h1>
          <p class="rp-slogan">愿你把这段路，记在心里。</p>
        </div>

        <div class="rp-info">
          <div class="kv"><label>姓名</label><span>{{ report.displayName || '一位研学参与者' }}</span></div>
          <div class="kv"><label>日期</label><span>{{ fmtDate(report.issuedAt) }}</span></div>
          <div class="kv"><label>路径</label><span>{{ report.routeTitle }}</span></div>
          <div class="kv"><label>到站</label><span>{{ report.stopsVisited }} / {{ report.stopsTotal }}</span></div>
        </div>

        <div class="rp-block">
          <h3>我记下的名字</h3>
          <div v-if="parseNames(report.namesList).length" class="names">
            <div v-for="(n, i) in parseNames(report.namesList)" :key="i" class="name-item">· {{ n.name }} <span class="NP" v-if="n.nativePlace">[{{ n.nativePlace }}]</span></div>
          </div>
          <p v-else class="muted">（本次未记录名字）</p>
        </div>

        <div class="rp-block">
          <h3>我写下的一段话</h3>
          <p class="note">{{ report.note || '（未填写心得）' }}</p>
        </div>

        <div class="rp-block">
          <h3>史料来源</h3>
          <div v-if="parseSources(report.sourceList).length">
            <div v-for="(s, i) in parseSources(report.sourceList)" :key="i" class="src-item">· {{ s.title || s.source }}</div>
          </div>
          <p v-else class="muted">（本次研学的全部史料出处已标注于各学习卡）</p>
        </div>

        <div class="rp-footer">
          <span class="rp-code">编号：{{ report.code }}</span>
          <div class="rp-actions">
            <button class="btn-ghost" @click="exportPdf">导出 PDF</button>
            <button class="btn-red" @click="copyLink">分享</button>
          </div>
        </div>
      </div>
    </template>
    <div v-else class="not-found">
      <p>这一份学习报告暂时没有找到。</p>
    </div>
  </div>
</template>

<style scoped>
.report-page { padding-top: 120px; padding-bottom: var(--space-6); min-height: 60vh; }
.report-sheet {
  max-width: 760px; margin: 0 auto; background: var(--lime-white);
  border: 1px solid var(--line); border-radius: var(--radius); padding: var(--space-6);
}
.rp-head { text-align: center; border-bottom: 2px solid var(--red); padding-bottom: var(--space-4); }
.rp-title { font-size: 30px; color: var(--red); }
.rp-slogan { color: var(--rock); font-size: 14px; margin-top: 8px; }
.rp-info { display: grid; grid-template-columns: 1fr 1fr; gap: var(--space-2); margin: var(--space-5) 0; }
.kv { display: flex; gap: var(--space-2); font-size: 15px; }
.kv label { color: var(--rock); width: 50px; flex-shrink: 0; }
.rp-block { margin-bottom: var(--space-4); padding-top: var(--space-3); border-top: 1px solid var(--line); }
.rp-block h3 { font-size: 18px; margin-bottom: var(--space-2); }
.muted { color: var(--rock); font-size: 14px; }
.names { display: grid; gap: 8px; }
.name-item { font-size: 16px; }
.NP { color: var(--rock); font-size: 13px; }
.note { font-size: 16px; line-height: 2; }
.src-item { font-size: 14px; }
.rp-footer { margin-top: var(--space-5); padding-top: var(--space-3); border-top: 1px solid var(--line); display: flex; justify-content: space-between; align-items: center; }
.rp-code { color: var(--rock); font-size: 14px; }
.rp-actions { display: flex; gap: var(--space-2); }
.not-found { text-align: center; color: var(--rock); padding-top: var(--space-5); }
@media (max-width: 768px) { .rp-info { grid-template-columns: 1fr; } }
</style>