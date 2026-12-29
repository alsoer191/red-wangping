<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getUnknownStats, submitMessage } from '../api'
import { auth } from '../stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()

const stats = ref({ flowers: 0, starsLit: 0, approvedMessages: [], litToday: false, floweredToday: false })
const stars = ref([])
const lit = ref(new Set())
const showFlower = ref(false)
const flower = ref({ type: 'white_chrysanthemum', message: '' })
const msg = ref('')
const silent = ref(false)

// 内置献花寄语
const flowerPhrases = [
  '白菊一束，敬烈士千古。',
  '青山埋忠骨，我辈不敢忘。',
  '你们的名字无人知晓，你们的功勋永世长存。',
  '山河已无恙，英雄请安息。',
  '以我寸心，祭你一生。',
  '未曾谋面，却深受其恩。',
  '愿这束花，替我陪你一会儿。',
  '你们走过的地方，如今已是春天。',
  '一花一世界，一敬一长存。',
  '盛世如你所愿，我们替你看着。',
  '风过王坪，都是念你的声音。',
  '请放心，后来的人记得你们。',
]

const litToday = computed(() => Boolean(stats.value.litToday))
const floweredToday = computed(() => Boolean(stats.value.floweredToday))

// 留言滚动：速度调快
const msgScrollDuration = computed(() => {
  const n = stats.value.approvedMessages?.length || 1
  return Math.max(10, Math.min(24, Math.round(6 + n * 2.5)))
})

function buildStars() {
  const arr = []
  for (let i = 0; i < 120; i++) {
    arr.push({
      id: i,
      left: (i * 37) % 100,
      top: (i * 61) % 100,
      delay: (i % 20) * 0.35,
      dur: 3 + (i % 5),
    })
  }
  stars.value = arr
}

async function load() {
  try {
    const res = await getUnknownStats()
    stats.value = { ...stats.value, ...(res.data || {}) }
    // 服务端已记录今天点亮过 → 恢复已点亮的视觉状态
    if (stats.value.litToday) {
      const arr = []
      for (let i = 0; i < 12; i++) arr.push(i * 7 + 3)
      lit.value = new Set(arr)
    }
  } catch (e) {}
}

// 点亮：需登录，且每个账号每天 1 次，数量以服务端为准
async function lightOne(id) {
  if (!auth.loggedIn) {
    ElMessage.warning('请先登录后再点亮红星')
    router.push({ path: '/login', query: { redirect: '/memorial/unknown' } })
    return
  }
  if (litToday.value) {
    ElMessage.info('今天已经点亮过了，明天再来')
    return
  }
  if (lit.value.has(id)) return
  lit.value.add(id)
  try {
    const res = await submitMessage({ msgType: 'light', content: '点亮一颗星' })
    const d = res.data || {}
    if (typeof d.starsLit === 'number') stats.value.starsLit = d.starsLit
    stats.value.litToday = true
    for (let k = 1; k <= 8; k++) lit.value.add((id + k * 5) % 120)
    ElMessage.success('已点亮一颗星，感谢你的纪念')
  } catch (e) {
    if (e?.response?.status === 401) {
      lit.value.delete(id)
      ElMessage.warning('请先登录后再点亮红星')
      router.push({ path: '/login', query: { redirect: '/memorial/unknown' } })
    } else if (e?.response?.status === 429) {
      stats.value.litToday = true
      if (typeof e.response.data?.starsLit === 'number') stats.value.starsLit = e.response.data.starsLit
      ElMessage.info(e.response.data?.message || '今天已经点亮过了，明天再来')
    } else {
      lit.value.delete(id)
      ElMessage.error('点亮失败，请重试')
    }
  }
}

// 献花：需登录，且每个账号每天 1 次，数量以服务端为准
async function submitFlower() {
  if (!auth.loggedIn) {
    showFlower.value = false
    ElMessage.warning('请先登录后再献花')
    router.push({ path: '/login', query: { redirect: '/memorial/unknown' } })
    return
  }
  if (floweredToday.value) {
    ElMessage.info('今天已经献过花了，明天再来')
    return
  }
  try {
    const res = await submitMessage({ msgType: 'flower', content: flower.value.message, flowerType: flower.value.type })
    const d = res.data || {}
    if (typeof d.flowers === 'number') stats.value.flowers = d.flowers
    stats.value.floweredToday = true
    showFlower.value = false
    flower.value.message = ''
    ElMessage.success('白菊一束，已送达。')
  } catch (e) {
    if (e?.response?.status === 401) {
      showFlower.value = false
      ElMessage.warning('请先登录后再献花')
      router.push({ path: '/login', query: { redirect: '/memorial/unknown' } })
    } else if (e?.response?.status === 429) {
      stats.value.floweredToday = true
      if (typeof e.response.data?.flowers === 'number') stats.value.flowers = e.response.data.flowers
      ElMessage.info(e.response.data?.message || '今天已经献过花了，明天再来')
    } else {
      ElMessage.error('提交失败，请重试')
    }
  }
}

// 留言：提交后待管理员审核，通过后才公开
async function submitMsg() {
  if (!msg.value.trim()) return
  try {
    await submitMessage({ msgType: 'message', content: msg.value })
    msg.value = ''
    ElMessage.success('留言已提交，待管理员审核通过后展示')
  } catch (e) { ElMessage.error('提交失败') }
}

onMounted(() => { buildStars(); load() })
</script>

<template>
  <div class="unknown-page">
    <div class="star-stage">
      <div class="stars-layer">
        <button
          v-for="s in stars"
          :key="s.id"
          class="star"
          :class="{ lit: lit.has(s.id) }"
          :style="{ left: s.left + '%', top: s.top + '%', animationDelay: s.delay + 's', animationDuration: s.dur + 's' }"
          @click="lightOne(s.id)"
          :aria-label="lit.has(s.id) ? '已点亮' : '点亮这颗星'"
        >{{ lit.has(s.id) ? '★' : '•' }}</button>
      </div>
      <div class="stage-content">
        <div class="big-num">17,225</div>
        <p class="stage-title">他们没有留下姓名</p>
        <p class="stage-quote">「我们以一颗星，记住他们来过。」</p>
        <div class="stage-actions">
          <button
            class="btn-red"
            :disabled="litToday"
            :style="litToday ? 'opacity:.55;cursor:not-allowed' : ''"
            @click="lightOne(99999)"
          >{{ litToday ? '今天已点亮' : '点亮一颗星' }}</button>
          <button
            class="btn-ghost light"
            :disabled="floweredToday"
            :style="floweredToday ? 'opacity:.55;cursor:not-allowed' : ''"
            @click="floweredToday ? ElMessage.info('今天已经献过花了，明天再来') : (showFlower = true)"
          >{{ floweredToday ? '今天已献花' : '献一朵花' }}</button>
          <button class="btn-ghost light" @click="silent = !silent">{{ silent ? '退出静默' : '静默模式' }}</button>
        </div>
        <p class="stage-stats">今日已点亮 {{ Number(stats.starsLit || 0).toLocaleString('en-US') }} 颗星 · 献花 {{ Number(stats.flowers || 0).toLocaleString('en-US') }} 朵</p>
        <p class="stage-rule">每个账号每天可点亮 1 次、献花 1 次</p>
      </div>
    </div>

    <div class="msg-area container">
      <h3>纪念留言</h3>
      <p class="msg-hint">留言提交后须经管理员审核，通过后才会展示。请以庄重的方式表达。</p>
      <div class="msg-input">
        <el-input v-model="msg" placeholder="写下你想说的话…" maxlength="120" show-word-limit @keyup.enter="submitMsg" />
        <button class="btn-red" @click="submitMsg">提交</button>
      </div>
      <div
        v-if="stats.approvedMessages && stats.approvedMessages.length"
        class="msg-viewport"
        :style="{ '--msg-dur': msgScrollDuration + 's' }"
      >
        <div class="msg-track">
          <div v-for="copy in 4" :key="copy" class="msg-list" :aria-hidden="copy === 1 ? undefined : 'true'">
            <div v-for="(m, i) in stats.approvedMessages" :key="copy + '-' + (m.id != null ? m.id : i)" class="msg-item">
              <p>{{ m.content }}</p>
              <span>{{ (m.createdAt || '').slice(0, 10) }}</span>
            </div>
          </div>
        </div>
      </div>
      <p v-else class="msg-empty">留言正在审核，通过后会出现在这里。</p>
      <p v-if="stats.approvedMessages && stats.approvedMessages.length" class="msg-scroll-tip">留言自动循环滚动 · 鼠标移入暂停</p>
    </div>

    <el-dialog v-model="showFlower" title="献一朵花" width="440px">
      <el-radio-group v-model="flower.type">
        <el-radio value="white_chrysanthemum">白菊</el-radio>
        <el-radio value="pine">松枝</el-radio>
        <el-radio value="camellia">山茶</el-radio>
      </el-radio-group>
      <p class="flower-hint">不用香烛、不做祈福，只以一朵花表达纪念。</p>

      <!-- 内置献花寄语，点一下即可使用 -->
      <div class="phrase-block">
        <div class="phrase-title">选一句寄语（可修改）</div>
        <div class="phrase-list">
          <button
            v-for="(p, i) in flowerPhrases"
            :key="i"
            class="phrase-btn"
            :class="{ active: flower.message === p }"
            @click="flower.message = p"
          >{{ p }}</button>
        </div>
      </div>

      <el-input v-model="flower.message" type="textarea" :rows="3" placeholder="写下你的留言（通过审核后展示）" style="margin-top: 12px" maxlength="120" show-word-limit />
      <template #footer>
        <el-button @click="showFlower = false">取消</el-button>
        <el-button type="danger" @click="submitFlower">献花</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.unknown-page { background: var(--ink); min-height: 100vh; color: var(--lime-white); padding-top: 76px; }
.star-stage { position: relative; min-height: 78vh; display: flex; align-items: center; justify-content: center; overflow: hidden; }
.stars-layer { position: absolute; inset: 0; }
.star {
  position: absolute; width: 30px; height: 30px; transform: translate(-50%, -50%);
  background: none; border: none; color: rgba(176, 138, 79, 0.55); font-size: 14px; cursor: pointer;
  animation: twinkle 4s ease-in-out infinite; opacity: 0.5;
  line-height: 1;
}
.star.lit { opacity: 1; font-size: 18px; color: var(--gold); text-shadow: 0 0 12px rgba(176, 138, 79, 0.9); }
@keyframes twinkle { 0%,100% { opacity: 0.15; } 50% { opacity: 0.7; } }
.stage-content { position: relative; text-align: center; z-index: 2; padding: var(--space-5); }
.big-num { font-family: var(--font-serif); font-size: clamp(56px, 10vw, 96px); color: var(--gold); letter-spacing: 0.04em; }
.stage-title { font-size: 22px; margin-top: var(--space-2); color: var(--lime-white); }
.stage-quote { color: var(--gold); margin: var(--space-3) 0 var(--space-4); font-size: 16px; }
.stage-actions { display: flex; gap: var(--space-2); justify-content: center; flex-wrap: wrap; }
.light { border-color: var(--lime-white); color: var(--lime-white); }
.light:hover { background: var(--lime-white); color: var(--chestnut); }
.stage-stats { margin-top: var(--space-4); color: rgba(243,239,230,0.65); font-size: 14px; }
.stage-rule { margin-top: 8px; color: rgba(243,239,230,0.42); font-size: 12px; }
.msg-area { padding-top: var(--space-6); padding-bottom: var(--space-8); }
.msg-area h3 { color: var(--lime-white); margin-bottom: 8px; }
.msg-hint { color: rgba(243,239,230,0.6); font-size: 13px; margin-bottom: var(--space-3); }
.msg-input { display: flex; gap: var(--space-2); max-width: 620px; margin-bottom: var(--space-4); }

/* —— 留言自动循环滚动 —— */
.msg-viewport {
  position: relative;
  height: 300px;
  max-width: 720px;
  overflow: hidden;
  -webkit-mask-image: linear-gradient(180deg, transparent 0%, #000 8%, #000 92%, transparent 100%);
  mask-image: linear-gradient(180deg, transparent 0%, #000 8%, #000 92%, transparent 100%);
}
.msg-track {
  animation: msgScrollDown4 var(--msg-dur, 45s) linear infinite;
  will-change: transform;
}
.msg-viewport:hover .msg-track { animation-play-state: paused; }

/* 4 份副本 → 位移 1/4，无缝循环 */
@keyframes msgScrollDown4 {
  from { transform: translateY(-25%); }
  to { transform: translateY(0); }
}

.msg-list { display: grid; gap: var(--space-2); max-width: 720px; padding-bottom: var(--space-2); }
.msg-item { background: rgba(243,239,230,0.06); border-left: 2px solid var(--gold); padding: var(--space-3); border-radius: var(--radius); }
.msg-item p { font-size: 15px; color: var(--lime-white); }
.msg-item span { font-size: 12px; color: rgba(243,239,230,0.5); }
.msg-empty { color: rgba(243,239,230,0.5); font-size: 14px; }
.msg-scroll-tip { margin-top: 10px; color: rgba(243,239,230,0.4); font-size: 12px; }
.flower-hint { color: var(--rock); font-size: 12px; margin-top: 8px; }
.phrase-block { margin-top: 14px; }
.phrase-title { font-size: 13px; color: var(--rock); margin-bottom: 8px; }
.phrase-list { display: flex; flex-wrap: wrap; gap: 8px; max-height: 150px; overflow-y: auto; }
.phrase-btn {
  font-size: 12px; padding: 5px 10px; border-radius: var(--radius-btn);
  border: 1px solid var(--line); background: var(--lime-white); color: var(--text-main);
  cursor: pointer; text-align: left;
}
.phrase-btn:hover { border-color: var(--gold); color: var(--gold); }
.phrase-btn.active { border-color: var(--red); color: var(--red); background: rgba(139, 30, 30, 0.05); }

@media (prefers-reduced-motion: reduce) {
  .msg-track { animation: none !important; }
  .msg-viewport { height: auto; max-height: none; }
}
</style>