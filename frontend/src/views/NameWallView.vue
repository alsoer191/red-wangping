<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMartyrs, getUnknownStats, submitMessage } from '../api'
import { auth } from '../stores/auth'
import LoadingStars from '../components/common/LoadingStars.vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const mode = ref('named') // named | unknown
const martyrs = ref([])
const total = ref(0)
const loading = ref(false)
const stars = ref(68)
const litStars = ref(new Set())
const stats = ref({ flowers: 0, starsLit: 0, approvedMessages: [] })
const drawer = ref(null)
const selected = ref(null)
const flowerForm = ref({ type: 'white_chrysanthemum', message: '' })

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
const showFlower = ref(false)

function goMartyr(id) { router.push('/memorial/martyr/' + id) }

// 滚动速度按名单长度自适应（名单越长，滚动越慢，保证可读）
const scrollDuration = computed(() => {
  const n = martyrs.value.length
  if (!n) return 60
  return Math.min(140, Math.max(40, n * 0.9))
})
const msgScrollDuration = computed(() => {
  const n = stats.value.approvedMessages?.length || 1
  // 速度调快：条数越多越快，单趟约 10~24 秒
  return Math.max(10, Math.min(24, Math.round(6 + n * 2.5)))
})

async function loadMartyrs() {
  loading.value = true
  try {
    const res = await getMartyrs({ size: 120, isUnknown: false })
    const d = res.data || {}
    martyrs.value = d.data || []
    total.value = d.total || 0
  } finally { loading.value = false }
}

function switchMode(m) {
  mode.value = m
  if (m === 'named') loadMartyrs()
  else loadUnknown()
}

async function loadUnknown() {
  try {
    const res = await getUnknownStats()
    stats.value = { ...stats.value, ...(res.data || {}) }
    if (stats.value.litToday) {
      const arr = []
      for (let i = 0; i < 10; i++) arr.push(i * 6 + 2)
      litStars.value = new Set(arr)
    }
  } catch (e) {}
}

async function openDrawer(m) {
  selected.value = m
  drawer.value = m
}

// 点亮：需登录，每天 1 次，数量以服务端为准
async function toggleLight(i) {
  if (!auth.loggedIn) {
    ElMessage.warning('请先登录后再点亮红星')
    router.push({ path: '/login', query: { redirect: '/memorial/wall' } })
    return
  }
  if (stats.value.litToday) {
    ElMessage.info('今天已经点亮过了，明天再来')
    return
  }
  if (litStars.value.has(i)) return
  litStars.value.add(i)
  try {
    const res = await submitMessage({ msgType: 'light', content: '点亮红星' })
    const d = res.data || {}
    if (typeof d.starsLit === 'number') stats.value.starsLit = d.starsLit
    stats.value.litToday = true
    for (let k = 1; k <= 6; k++) litStars.value.add((i + k * 4) % stars.value)
    ElMessage.success('已点亮一颗星，感谢你的纪念')
  } catch (e) {
    if (e?.response?.status === 401) {
      litStars.value.delete(i)
      ElMessage.warning('请先登录后再点亮红星')
      router.push({ path: '/login', query: { redirect: '/memorial/wall' } })
    } else if (e?.response?.status === 429) {
      stats.value.litToday = true
      if (typeof e.response.data?.starsLit === 'number') stats.value.starsLit = e.response.data.starsLit
      ElMessage.info(e.response.data?.message || '今天已经点亮过了，明天再来')
    } else {
      litStars.value.delete(i)
      ElMessage.error('点亮失败，请重试')
    }
  }
}

// 献花：需登录，每天 1 次，数量以服务端为准
async function submitFlower() {
  if (!auth.loggedIn) {
    showFlower.value = false
    ElMessage.warning('请先登录后再献花')
    router.push({ path: '/login', query: { redirect: '/memorial/wall' } })
    return
  }
  if (stats.value.floweredToday) {
    ElMessage.info('今天已经献过花了，明天再来')
    return
  }
  try {
    const res = await submitMessage({ msgType: 'flower', content: flowerForm.value.message, flowerType: flowerForm.value.type })
    const d = res.data || {}
    if (typeof d.flowers === 'number') stats.value.flowers = d.flowers
    stats.value.floweredToday = true
    showFlower.value = false
    flowerForm.value.message = ''
    ElMessage.success('已献花，你的心意已送达。')
  } catch (e) {
    if (e?.response?.status === 401) {
      showFlower.value = false
      ElMessage.warning('请先登录后再献花')
      router.push({ path: '/login', query: { redirect: '/memorial/wall' } })
    } else if (e?.response?.status === 429) {
      stats.value.floweredToday = true
      if (typeof e.response.data?.flowers === 'number') stats.value.flowers = e.response.data.flowers
      ElMessage.info(e.response.data?.message || '今天已经献过花了，明天再来')
    } else {
      ElMessage.error('提交失败，请重试')
    }
  }
}

onMounted(() => { loadMartyrs() })
</script>

<template>
  <div class="wall-page container">
    <div class="page-head">
      <h1 class="page-title">英烈墙</h1>
    </div>

    <!-- 模式切换 -->
    <div class="mode-tabs">
      <button class="mode-tab" :class="{ active: mode === 'named' }" @click="switchMode('named')">
        有名烈士
      </button>
      <button class="mode-tab" :class="{ active: mode === 'unknown' }" @click="switchMode('unknown')">
        无名烈士 17,225
      </button>
    </div>

    <LoadingStars v-if="loading" />

    <template v-if="mode === 'named' && !loading">
      <div class="wall-hint-row">
        <span class="wall-hint">7,823 个名字，被刻在石头上。</span>
        <span class="wall-hint-sub">名单自动循环滚动 · 鼠标移入暂停 · 点击姓名查看详情</span>
      </div>

      <div v-if="martyrs.length === 0" class="wall-empty">
        <p class="empty-line">名录数据正在整理中。</p>
      </div>

      <!-- 名字滚动墙：内容复制 3 份实现无缝循环 -->
      <div v-else class="wall-viewport" :style="{ '--wall-dur': scrollDuration + 's' }">
        <div class="wall-track">
          <div v-for="copy in 3" :key="copy" class="name-grid" :aria-hidden="copy === 1 ? undefined : 'true'">
            <div
              v-for="(m, i) in martyrs"
              :key="copy + '-' + (m.id != null ? m.id : i)"
              class="name-cell"
              @click="goMartyr(m.id)"
            >
              <span class="nm">{{ m.name }}</span>
              <span v-if="m.nativePlace" class="np">{{ m.nativePlace }}</span>
            </div>
          </div>
        </div>
      </div>
      <div class="wall-footer">📌 已收录 {{ total.toLocaleString('en-US') }} 位有名烈士 · 数据来源：英烈纪念墙</div>
    </template>

    <!-- 无名模式 -->
    <template v-if="mode === 'unknown'">
      <div class="unknown-hero">
        <p class="unknown-title">17,225 个名字，留在了时间里。</p>
        <p class="unknown-desc">他们没有留下姓名。我们以一颗星，记住他们来过。</p>
        <div class="unknown-stars">
          <button
            v-for="i in stars"
            :key="i"
            class="ustar"
            :class="{ lit: litStars.has(i) }"
            :style="{ left: (i * 137) % 100 + '%', top: (i * 53) % 70 + '%', animationDelay: (i % 12) * 0.5 + 's' }"
            @click="toggleLight(i)"
          >
            <span v-if="litStars.has(i)">★</span>
            <span v-else class="ustar-dot">•</span>
          </button>
        </div>
        <div class="unknown-actions">
          <button
            class="btn-red"
            :disabled="stats.litToday"
            :style="stats.litToday ? 'opacity:.55;cursor:not-allowed' : ''"
            @click="toggleLight(999)"
          >{{ stats.litToday ? '今天已点亮' : '点亮一颗星' }}</button>
          <button
            class="btn-ghost"
            :disabled="stats.floweredToday"
            :style="stats.floweredToday ? 'opacity:.55;cursor:not-allowed' : ''"
            @click="stats.floweredToday ? ElMessage.info('今天已经献过花了，明天再来') : (showFlower = true)"
          >{{ stats.floweredToday ? '今天已献花' : '献一朵花' }}</button>
        </div>
        <div class="unknown-stats">今日已点亮 {{ Number(stats.starsLit || 0).toLocaleString('en-US') }} 颗星 · 献花 {{ Number(stats.flowers || 0).toLocaleString('en-US') }} 朵</div>
        <div class="unknown-rule">每个账号每天可点亮 1 次、献花 1 次</div>
      </div>

      <!-- 留言：自动循环滚动 -->
      <div class="messages-section">
        <h3>纪念留言</h3>
        <p class="msg-hint-line">留言提交后须经管理员审核，通过后才会展示 · 自动循环滚动 · 鼠标移入暂停</p>
        <div
          v-if="stats.approvedMessages && stats.approvedMessages.length"
          class="msg-viewport"
          :style="{ '--msg-dur': msgScrollDuration + 's' }"
        >
          <div class="msg-track">
            <div v-for="copy in 4" :key="copy" class="msg-list" :aria-hidden="copy === 1 ? undefined : 'true'">
              <div v-for="(msg, i) in stats.approvedMessages" :key="copy + '-' + (msg.id != null ? msg.id : i)" class="msg-item">
                <p>{{ msg.content }}</p>
                <span>{{ (msg.createdAt || '').slice(0, 10) }}</span>
              </div>
            </div>
          </div>
        </div>
        <p v-else class="msg-empty">留言正在审核，通过后会出现在这里。</p>
      </div>
    </template>

    <!-- 烈士详情抽屉 -->
    <el-drawer v-model="drawer" size="420px" :title="selected ? selected.name : ''">
      <template v-if="selected">
        <div class="drawer-body">
          <div class="dw-item"><label>姓名</label><span>{{ selected.name }}</span></div>
          <div class="dw-item"><label>生卒</label><span>{{ selected.birthYear || '?' }} — {{ selected.deathYear || '?' }}</span></div>
          <div class="dw-item"><label>籍贯</label><span>{{ selected.nativePlace || '史料待补' }}</span></div>
          <div class="dw-item"><label>部队</label><span>{{ selected.unit || '史料待补' }}</span></div>
          <div class="dw-item"><label>墓区</label><span>{{ selected.cemeteryArea || '史料待补' }}</span></div>
          <div class="dw-item"><label>史料来源</label><span>{{ selected.authorization === 'authorized' ? '已授权' : selected.authorization }}</span></div>
          <div class="dw-actions">
            <el-button type="danger" @click="showFlower = true">献花</el-button>
            <el-button @click="goMartyr(selected.id)">查看详情</el-button>
          </div>
        </div>
      </template>
    </el-drawer>

    <!-- 献花弹窗 -->
    <el-dialog v-model="showFlower" title="献一朵花" width="440px">
      <div class="flower-options">
        <el-radio-group v-model="flowerForm.type">
          <el-radio value="white_chrysanthemum">白菊</el-radio>
          <el-radio value="pine">松枝</el-radio>
          <el-radio value="camellia">山茶</el-radio>
        </el-radio-group>
      </div>

      <!-- 内置献花寄语，点一下即可使用 -->
      <div class="phrase-block">
        <div class="phrase-title">选一句寄语（可修改）</div>
        <div class="phrase-list">
          <button
            v-for="(p, i) in flowerPhrases"
            :key="i"
            class="phrase-btn"
            :class="{ active: flowerForm.message === p }"
            @click="flowerForm.message = p"
          >{{ p }}</button>
        </div>
      </div>

      <el-input v-model="flowerForm.message" type="textarea" :rows="3" placeholder="写下你的留言（通过审核后展示）" style="margin: 16px 0" maxlength="120" show-word-limit />
      <template #footer>
        <el-button @click="showFlower = false">取消</el-button>
        <el-button type="danger" @click="submitFlower">献花</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.wall-page { padding-top: 120px; padding-bottom: var(--space-6); min-height: 60vh; }
.page-title { font-size: 40px; margin-bottom: var(--space-4); }
.mode-tabs { display: flex; gap: var(--space-2); margin-bottom: var(--space-4); }
.mode-tab {
  background: none; border: none; border-bottom: 2px solid transparent; padding: 10px 20px;
  font-size: 17px; color: var(--rock); cursor: pointer;
}
.mode-tab.active { color: var(--red); font-weight: 600; border-bottom-color: var(--red); }

/* 提示行 */
.wall-hint-row {
  display: flex; justify-content: space-between; align-items: baseline;
  gap: var(--space-3); margin-bottom: var(--space-3); flex-wrap: wrap;
}
.wall-hint { color: var(--rock); font-size: 14px; }
.wall-hint-sub { color: var(--rock); font-size: 12px; opacity: 0.85; }

/* —— 名字滚动墙 —— */
.wall-viewport {
  position: relative;
  height: 58vh;
  min-height: 360px;
  overflow: hidden;
  border-radius: var(--radius);
  background: var(--lime-white);
  border: 1px solid var(--line);
  /* 上下渐隐遮罩 */
  -webkit-mask-image: linear-gradient(180deg, transparent 0%, #000 7%, #000 93%, transparent 100%);
  mask-image: linear-gradient(180deg, transparent 0%, #000 7%, #000 93%, transparent 100%);
}
.wall-track {
  animation: wallScrollDown3 var(--wall-dur, 60s) linear infinite;
  will-change: transform;
}
.wall-viewport:hover .wall-track { animation-play-state: paused; }

/* 3 份副本 → 位移 1/3，保证无缝且不留空档 */
@keyframes wallScrollDown3 {
  from { transform: translateY(-33.3333%); }
  to { transform: translateY(0); }
}

.name-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(150px, 1fr)); gap: var(--space-2); padding: 0 0 var(--space-2); }
.name-cell {
  border: 1px solid var(--line); padding: 12px; text-align: center; cursor: pointer;
  transition: border-color 400ms ease, background 400ms ease; border-radius: var(--radius);
  background: var(--lime-white);
}
.name-cell:hover { border-color: var(--red); background: var(--paper); }
.nm { display: block; font-size: 16px; font-weight: 600; }
.np { display: block; font-size: 12px; color: var(--rock); margin-top: 2px; }
.wall-footer { margin-top: var(--space-4); color: var(--rock); font-size: 13px; text-align: center; }
.wall-empty { padding: var(--space-5) 0; }
.empty-line { color: var(--rock); text-align: center; }

@media (prefers-reduced-motion: reduce) {
  .wall-track, .msg-track { animation: none !important; }
  .wall-viewport, .msg-viewport { height: auto; max-height: none; }
}

.unknown-hero {
  background: var(--ink); color: var(--lime-white); border-radius: var(--radius);
  padding: var(--space-6); position: relative; overflow: hidden; text-align: center;

}
.unknown-title { font-size: 32px; font-family: var(--font-serif); margin-bottom: var(--space-2); }
.unknown-desc { color: var(--gold); font-size: 16px; margin-bottom: var(--space-4); }
.unknown-stars { position: relative; height: 220px; max-width: 700px; margin: 0 auto; }
.ustar {
  position: absolute; width: 26px; height: 26px; transform: translate(-50%, -50%);
  background: none; border: none; color: rgba(176, 138, 79, 0.35); font-size: 14px; cursor: pointer;
  animation: starBreathe 3.6s ease-in-out infinite;
}
.ustar.lit { color: var(--gold); }
.ustar span { font-size: 18px; color: var(--gold); animation: starLit 1.2s ease-in-out infinite; }
.ustar-dot { font-size: 12px !important; color: rgba(176, 138, 79, 0.5) !important; animation: none !important; }
.ustar.lit span { text-shadow: 0 0 12px rgba(176, 138, 79, 0.95); }
.unknown-rule { margin-top: 8px; color: rgba(243,239,230,0.42); font-size: 12px; }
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
@keyframes starBreathe { 0%, 100% { opacity: 0.3; } 50% { opacity: 0.9; } }
@keyframes starLit { 0%, 100% { transform: scale(1); } 50% { transform: scale(1.4); } }
.unknown-actions { display: flex; gap: var(--space-3); justify-content: center; margin-top: var(--space-3); }
.unknown-stats { margin-top: var(--space-4); color: rgba(243,239,230,0.7); font-size: 14px; }

.messages-section { margin-top: var(--space-6); }
.messages-section h3 { margin-bottom: 8px; }
.msg-hint-line { color: var(--rock); font-size: 12px; margin-bottom: var(--space-3); opacity: 0.85; }

/* —— 留言滚动 —— */
.msg-viewport {
  position: relative;
  height: 300px;
  overflow: hidden;
  border-radius: var(--radius);
  -webkit-mask-image: linear-gradient(180deg, transparent 0%, #000 8%, #000 92%, transparent 100%);
  mask-image: linear-gradient(180deg, transparent 0%, #000 8%, #000 92%, transparent 100%);
}
.msg-track {
  animation: msgScrollDown4 var(--msg-dur, 45s) linear infinite;
  will-change: transform;
}
.msg-viewport:hover .msg-track { animation-play-state: paused; }

/* 4 份副本 → 位移 1/4 */
@keyframes msgScrollDown4 {
  from { transform: translateY(-25%); }
  to { transform: translateY(0); }
}
.msg-list { display: grid; gap: var(--space-2); padding-bottom: var(--space-2); }
.msg-item { background: var(--paper); padding: var(--space-3); border-radius: var(--radius); }
.msg-item p { font-size: 15px; }
.msg-item span { color: var(--rock); font-size: 12px; }
.msg-empty { color: var(--rock); font-size: 14px; }

.drawer-body .dw-item { margin-bottom: var(--space-3); display: flex; gap: var(--space-2); }
.drawer-body .dw-item label { width: 70px; color: var(--rock); flex-shrink: 0; }
.drawer-body .dw-actions { margin-top: var(--space-4); display: flex; gap: var(--space-2); }
</style>