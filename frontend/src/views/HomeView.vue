<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import StatBar from '../components/common/StatBar.vue'
import LoadingStars from '../components/common/LoadingStars.vue'
import TerrainScene from '../components/home/TerrainScene.vue'
import { getHomeStats, getStories, getRoutes, getExhibitions } from '../api'
import { auth, signOut } from '../stores/auth'
import tellerAvatar from '../assets/ai-teller.webp'

const router = useRouter()

// —— 首页 Hero 视觉切换：星野 / 3D 地形 ——
const heroMode = ref('stars')
const terrainMounted = ref(false)

function setHeroMode(mode) {
  heroMode.value = mode
  if (mode === 'terrain') {
    // 首次进入地形时挂载 WebGL 场景，之后保留实例
    terrainMounted.value = true
  }
}

// —— 登录态（localStorage 持久化，刷新无需重登；reactive 保证登录后即时更新）——
const loggedIn = computed(() => auth.loggedIn)
const isAdminUser = computed(() => auth.isAdmin)
const userNick = computed(() => auth.nick || '研学者')
const maskedPhone = computed(() => {
  const p = auth.phone
  if (!p || p.length < 7) return p
  return p.substring(0, 3) + '****' + p.slice(-4)
})
const roleLabel = computed(() =>
  auth.role === 'super' ? '超级管理员' : auth.role === 'admin' ? '管理员' : '研学者'
)

function doLogout() {
  signOut()
}
const stats = ref({ martyrTotal: 25048, unknownTotal: 17225, namedTotal: 7823, steps: 341, flowers: 0, starsLit: 0 })
const stories = ref([])
const routes = ref([])
const exhibitions = ref([])
const loading = ref(true)

async function load() {
  try {
    const [s, st, r, ex] = await Promise.all([
      getHomeStats(),
      getStories({ sort: 'viewed', size: 3 }),
      getRoutes(),
      getExhibitions(),
    ])
    if (s.data) Object.assign(stats.value, s.data)
    stories.value = st.data?.data || st.data || []
    routes.value = r.data || []
    exhibitions.value = ex.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const statItemsComputed = computed(() => [
  { value: stats.value.martyrTotal, label: '位烈士' },
  { value: stats.value.unknownTotal, label: '位无名' },
  { value: stats.value.namedTotal, label: '个名字' },
  { value: stats.value.steps, label: '级台阶' },
])

const ways = [
  { key: 'read', title: '读故事', desc: '故事库、英烈墙、烈士详情', to: '/stories' },
  { key: 'listen', title: '听故事', desc: '口述史、声音档案、语音讲解', to: '/ai' },
  { key: 'walk', title: '走故事', desc: '主题路径、学习卡、学习报告', to: '/routes' },
  { key: 'tell', title: '讲故事', desc: 'AI 讲述人、故事卡、线上展', to: '/exhibitions' },
]

const typeLabels = { martyr: '英烈', battle: '战斗', civilian: '军民', keeper: '守墓', village: '村庄' }

onMounted(load)

function weeksLabel(r) {
  const m = {
    martyr: '英烈', hospital: '总医院', slogan: '石刻', keeper: '守墓', comprehensive: '综合',
  }
  return m[r.theme] || r.theme
}
</script>

<template>
  <div class="home">
    <!-- Hero -->
    <section class="hero" :class="{ 'hero-terrain': heroMode === 'terrain' }">
      <!-- 背景一：星野 -->
      <div v-show="heroMode === 'stars'" class="hero-bg">
        <span v-for="i in 40" :key="i" class="hero-star" :style="{ left: (i * 2.5) % 100 + '%', top: (i * 7) % 60 + '%', animationDelay: (i % 10) * 0.6 + 's' }"></span>
      </div>

      <!-- 背景二：Three.js 王坪村 3D 地形 -->
      <div v-show="heroMode === 'terrain'" class="hero-terrain-layer">
        <TerrainScene v-if="terrainMounted" />
      </div>

      <!-- 背景切换 -->
      <div class="hero-switch" role="group" aria-label="首页视觉切换">
        <button class="hs-btn" :class="{ on: heroMode === 'stars' }" @click="setHeroMode('stars')">星野</button>
        <button class="hs-btn" :class="{ on: heroMode === 'terrain' }" @click="setHeroMode('terrain')">地形</button>
      </div>

      <div v-show="heroMode === 'stars'" class="container hero-content">
        <div class="eyebrow">川陕革命根据地 · 王坪</div>
        <h1 class="hero-title">红韵王坪</h1>
        <p class="hero-sub">让每一个故事，被听见</p>
        <p class="hero-desc">在四川通江王坪村，{{ stats.martyrTotal.toLocaleString('en-US') }} 位红军烈士长眠于青山之间。其中 {{ stats.unknownTotal.toLocaleString('en-US') }} 位，没有留下姓名。</p>
        <div class="hero-actions">
          <button class="btn-red" @click="router.push('/stories')">读一个故事</button>
          <button class="btn-ghost ghost-light" @click="router.push('/routes/planner')">规划我的路径</button>
        </div>
      </div>
    </section>

    <!-- 个人中心入口：游客可浏览，登录后进入各自中心 -->
    <section class="container personal-bar">
      <div class="pb-left">
        <div class="pb-avatar">{{ loggedIn ? (userNick || '研')[0] : '游' }}</div>
        <div class="pb-text">
          <template v-if="!loggedIn">
            <div class="pb-title">游客浏览中</div>
            <div class="pb-desc">登录后可保存学习记录、心得与研学报告</div>
          </template>
          <template v-else>
            <div class="pb-title">
              {{ userNick }}
              <span v-if="isAdminUser" class="pb-badge">管理员</span>
            </div>
            <div class="pb-desc">{{ maskedPhone }} · {{ roleLabel }}</div>
          </template>
        </div>
      </div>
      <div class="pb-actions">
        <template v-if="!loggedIn">
          <button class="btn-red pb-btn" @click="router.push('/login')">登录 / 注册</button>
          <button class="btn-ghost pb-btn" @click="router.push('/stories')">继续游客浏览</button>
        </template>
        <template v-else>
          <button v-if="isAdminUser" class="btn-red pb-btn" @click="router.push('/admin/dashboard')">进入管理后台</button>
          <button class="btn-red pb-btn" @click="router.push('/me')">个人中心</button>
          <button class="btn-ghost pb-btn" @click="doLogout">退出登录</button>
        </template>
      </div>
    </section>

    <LoadingStars v-if="loading" />

    <template v-else>
      <!-- 数字条 -->
      <section class="container">
        <StatBar :items="statItemsComputed" @select="(idx) => router.push(idx === 2 ? '/memorial/wall' : '/memorial')" />
      </section>

      <!-- 四种抵达 -->
      <section class="container section">
        <div class="section-eyebrow">四种抵达</div>
        <div class="ways">
          <div
            v-for="(w, i) in ways"
            :key="w.key"
            class="way"
            @click="router.push(w.to)"
          >
            <span class="way-index">0{{ i + 1 }}</span>
            <h3 class="way-title">{{ w.title }}</h3>
            <p class="way-desc">{{ w.desc }}</p>
          </div>
        </div>
      </section>

      <!-- 今日纪念 -->
      <section class="container section">
        <div class="today-memorial">
          <div class="tm-left">
            <h2 class="section-title">今日纪念</h2>
            <p>每一位烈士的姓名，都被铭记。</p>
          </div>
          <div class="tm-stats">
            <div class="tm-item">
              <div class="tm-num">{{ stats.flowers.toLocaleString('en-US') }}</div>
              <div class="tm-lab">云献花</div>
              <button class="btn-ghost" @click="router.push('/memorial/unknown')">献一朵花</button>
            </div>
            <div class="tm-item">
              <div class="tm-num">{{ stats.starsLit.toLocaleString('en-US') }}</div>
              <div class="tm-lab">点亮红星</div>
              <button class="btn-ghost" @click="router.push('/memorial/unknown')">点亮一颗星</button>
            </div>
          </div>
        </div>
      </section>

      <!-- 主题路径 -->
      <section class="container section">
        <div class="section-head">
          <div>
            <div class="section-eyebrow">研学路径</div>
            <h2 class="section-title">走一遍他们走过的路</h2>
          </div>
          <button class="btn-ghost" @click="router.push('/routes/planner')">智能规划</button>
        </div>
        <div class="route-cards no-scrollbar">
          <div class="route-card" v-for="r in routes.slice(0, 3)" :key="r.id" @click="router.push('/routes/' + r.id)">
            <div class="rc-theme">{{ weeksLabel(r) }}线</div>
            <h3 class="rc-title">{{ r.title }}</h3>
            <div class="rc-meta">{{ Math.round((r.durationMin || 0) / 60 * 10) / 10 }} 小时 · {{ r.stopCount }} 站</div>
            <p class="rc-summary">{{ r.summary }}</p>
            <span class="rc-link">查看路径</span>
          </div>
          <div class="route-card add-card" @click="router.push('/routes')">
            <div class="rc-theme">更多</div>
            <h3 class="rc-title">探索全部路径</h3>
            <p class="rc-summary">英烈 · 总医院 · 石刻 · 守墓 · 综合，五条主题路径等着你。</p>
            <span class="rc-link">查看全部</span>
          </div>
        </div>
      </section>

      <!-- 故事库推荐 -->
      <section class="container section">
        <div class="section-head">
          <div>
            <div class="section-eyebrow">故事库</div>
            <h2 class="section-title">让每一个故事，被听见</h2>
          </div>
          <button class="btn-ghost" @click="router.push('/stories')">进入故事库</button>
        </div>
        <div class="story-cards">
          <div class="story-card" v-for="s in stories" :key="s.id" @click="router.push('/stories/' + s.id)">
            <div class="sc-type">{{ typeLabels[s.type] || s.type }}</div>
            <h3 class="sc-title">{{ s.title }}</h3>
            <p class="sc-summary">{{ s.summary }}</p>
            <div class="sc-meta">
              <span>阅读 {{ (s.readMinutes || 3) }} 分钟</span>
              <span v-if="s.audioUrl">🎧 有音频</span>
            </div>
          </div>
        </div>
      </section>

      <!-- 讲述人 -->
      <section class="container section teller">
        <div class="teller-left">
          <img :src="tellerAvatar" alt="王坪讲述人虚拟形象（非真实人物）" />
        </div>
        <div class="teller-right">
          <div class="section-eyebrow">AI 史料讲述人</div>
          <h2 class="section-title">听一段没有说完的话</h2>
          <p>我是王坪的讲述人。这里的每一块墓碑背后，都有一段从 1932 年开始的故事。</p>
          <button class="btn-red" @click="router.push('/ai')">进入对话</button>
        </div>
      </section>

      <!-- 线上展 -->
      <section class="container section">
        <div class="section-head">
          <div>
            <div class="section-eyebrow">线上主题展</div>
            <h2 class="section-title">把故事讲给更多人听</h2>
          </div>
          <button class="btn-ghost" @click="router.push('/exhibitions')">全部线上展</button>
        </div>
        <div class="exhibition-cards">
          <div class="ex-card" v-for="e in exhibitions.slice(0, 2)" :key="e.id" @click="router.push('/exhibitions/' + e.id)">
            <div class="ex-theme">{{ e.theme === 'names' ? '名字展' : e.theme === 'stars' ? '星展' : '声音展' }}</div>
            <h3 class="ex-title">{{ e.title }}</h3>
            <p class="ex-sub">{{ e.subtitle }}</p>
          </div>
        </div>
      </section>
    </template>
  </div>
</template>

<style scoped>
.hero {
  position: relative;
  min-height: 92vh;
  display: flex;
  align-items: center;
  background: radial-gradient(circle at 50% 30%, #241a17 0%, var(--chestnut) 55%, var(--ink) 100%);
  color: var(--lime-white);
  padding-top: 80px;
}
.hero-bg { position: absolute; inset: 0; overflow: hidden; }
.hero-star {
  position: absolute;
  width: 3px; height: 3px;
  border-radius: 50%;
  background: var(--gold);
  animation: heroBreathe 3.6s ease-in-out infinite;
  opacity: 0.3;
}
@keyframes heroBreathe {
  0%, 100% { opacity: 0.2; }
  50% { opacity: 0.9; }
}
.hero-content { position: relative; z-index: 2; max-width: 820px; }

/* —— 地形模式 —— */
.hero-terrain {
  background: #050d1a;
}
.hero-terrain-layer {
  position: absolute;
  inset: 0;
  z-index: 0;
}

/* 视觉切换按钮 */
.hero-switch {
  position: absolute;
  top: 92px;
  right: 80px;
  z-index: 5;
  display: flex;
  gap: 0;
  border: 1px solid rgba(111, 232, 255, 0.4);
  border-radius: var(--radius-btn);
  overflow: hidden;
  background: rgba(5, 13, 26, 0.55);
  backdrop-filter: blur(6px);
}
.hs-btn {
  background: none;
  border: none;
  color: rgba(216, 244, 255, 0.72);
  font-size: 12px;
  letter-spacing: 0.1em;
  padding: 7px 16px;
  cursor: pointer;
  transition: background 300ms ease, color 300ms ease;
}
.hs-btn.on {
  background: rgba(47, 182, 255, 0.22);
  color: #d8f4ff;
}
.hs-btn:hover { color: #fff; }
.eyebrow {
  font-size: 14px;
  letter-spacing: 0.4em;
  color: var(--gold);
  margin-bottom: var(--space-3);
}
.hero-title {
  font-family: var(--font-serif);
  font-weight: 700;
  font-size: clamp(48px, 8vw, 96px);
  letter-spacing: 0.12em;
  color: var(--lime-white);
  margin-bottom: var(--space-3);
}
.hero-sub {
  font-size: clamp(22px, 3vw, 32px);
  color: var(--gold);
  letter-spacing: 0.1em;
  margin-bottom: var(--space-4);
}
.hero-desc {
  color: rgba(243,239,230,0.85);
  max-width: 560px;
  line-height: 2;
  margin-bottom: var(--space-5);
}
.hero-actions { display: flex; gap: var(--space-3); }
.ghost-light {
  border-color: var(--lime-white);
  color: var(--lime-white);
}
.ghost-light:hover { background: var(--lime-white); color: var(--chestnut); }

.section { padding: var(--space-6) 0; }
.section-title {
  font-size: clamp(26px, 3vw, 36px);
  margin-bottom: var(--space-2);
}
.section-head {
  display: flex; justify-content: space-between; align-items: flex-end;
  margin-bottom: var(--space-4);
}

/* 四种抵达 */
.ways { display: grid; grid-template-columns: repeat(4, 1fr); gap: var(--space-3); }
.way {
  border-top: 1px solid var(--red);
  padding-top: var(--space-3);
  cursor: pointer;
  transition: transform 700ms ease;
}
.way:hover { transform: translateY(-6px); }
.way-index { color: var(--gold); font-size: 13px; letter-spacing: 0.2em; }
.way-title { font-size: 24px; margin: var(--space-2) 0 8px; }
.way-desc { color: var(--rock); font-size: 14px; }

/* 今日纪念 */
.today-memorial {
  display: flex; justify-content: space-between; align-items: center;
  background: var(--paper);
  padding: var(--space-5);
  border-radius: var(--radius);
}
.tm-stats { display: flex; gap: var(--space-6); }
.tm-item { text-align: center; }
.tm-num { font-family: var(--font-serif); font-size: 40px; color: var(--red); font-weight: 600; }
.tm-lab { color: var(--rock); margin-bottom: 8px; }

/* 路径卡 */
.route-cards { display: flex; gap: var(--space-3); overflow-x: auto; }
.route-card {
  min-width: 300px;
  flex: 1;
  background: var(--paper);
  padding: var(--space-4);
  border-radius: var(--radius);
  border-top: 3px solid var(--pine);
  cursor: pointer;
  transition: transform 700ms ease;
}
.route-card:hover { transform: translateY(-4px); }
.rc-theme { color: var(--pine); font-size: 13px; letter-spacing: 0.15em; }
.rc-title { margin: var(--space-2) 0; font-size: 20px; }
.rc-meta { color: var(--rock); font-size: 13px; margin-bottom: var(--space-2); }
.rc-summary { color: var(--rock); font-size: 14px; margin-bottom: var(--space-3); }
.rc-link { color: var(--red); font-size: 14px; }
.add-card { border-top-color: var(--gold); align-self: stretch; display: flex; flex-direction: column; justify-content: center; }

/* 故事卡 */
.story-cards { display: grid; grid-template-columns: repeat(3, 1fr); gap: var(--space-3); }
.story-card {
  background: var(--paper);
  padding: var(--space-4);
  border-radius: var(--radius);
  cursor: pointer;
  transition: transform 700ms ease;
}
.story-card:hover { transform: translateY(-4px); }
.sc-type { color: var(--red); font-size: 13px; letter-spacing: 0.15em; }
.sc-title { margin: var(--space-2) 0; font-size: 20px; }
.sc-summary {
  color: var(--rock); font-size: 14px;
  display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden;
}
.sc-meta { margin-top: var(--space-3); font-size: 12px; color: var(--rock); display: flex; gap: var(--space-2); }

/* 讲述人：左形象 / 右一句话 + 进入对话 */
.teller {
  display: grid; grid-template-columns: 380px 1fr; gap: var(--space-6); align-items: center;
  background: var(--ink); color: var(--lime-white); border-radius: var(--radius);
  padding: var(--space-6);
}
.teller-left {
  position: relative;
  border-radius: var(--radius);
  overflow: hidden;
  min-height: 260px;
  background:
    radial-gradient(ellipse at 20% 30%, rgba(61, 90, 76, 0.55), transparent 60%),
    linear-gradient(150deg, #16302a 0%, #0f1f1a 55%, #0a1410 100%);
}
/* 地图纹理感的底纹 */
.teller-left::before {
  content: "";
  position: absolute; inset: 0;
  background-image:
    radial-gradient(circle at 72% 24%, rgba(176,138,79,0.35) 0 2px, transparent 3px),
    radial-gradient(circle at 30% 68%, rgba(176,138,79,0.25) 0 2px, transparent 3px),
    radial-gradient(circle at 84% 72%, rgba(95,224,255,0.22) 0 2px, transparent 3px),
    linear-gradient(90deg, rgba(255,255,255,0.04) 1px, transparent 1px),
    linear-gradient(0deg, rgba(255,255,255,0.04) 1px, transparent 1px);
  background-size: 100% 100%, 100% 100%, 100% 100%, 34px 34px, 34px 34px;
  opacity: 0.9;
}
.teller-left img {
  position: relative;
  width: 100%; height: 100%;
  min-height: 260px;
  object-fit: cover;
  object-position: center top;
  display: block;
}
.teller-right .section-eyebrow { color: var(--gold); }
.teller-right .section-title { color: var(--lime-white); }
.teller-right p { color: rgba(243,239,230,0.85); margin-bottom: var(--space-4); }

/* 线上展 */
.exhibition-cards { display: grid; grid-template-columns: repeat(2, 1fr); gap: var(--space-3); }
.ex-card {
  background: var(--chestnut); color: var(--lime-white);
  padding: var(--space-5); border-radius: var(--radius);
  cursor: pointer; transition: transform 700ms ease;
}
.ex-card:hover { transform: translateY(-4px); }
.ex-theme { color: var(--gold); font-size: 13px; letter-spacing: 0.2em; }
.ex-title { color: var(--lime-white); font-size: 28px; margin: var(--space-2) 0; }
.ex-sub { color: rgba(243,239,230,0.75); }

/* 个人中心入口条 */
.personal-bar {
  display: flex; align-items: center; justify-content: space-between; gap: var(--space-3);
  background: var(--paper); border-radius: var(--radius);
  padding: var(--space-3) var(--space-4);
  margin-top: calc(var(--space-5) * -1);
  position: relative; z-index: 3;
  box-shadow: 0 8px 24px rgba(43, 26, 23, 0.08);
  flex-wrap: wrap;
}
.pb-left { display: flex; align-items: center; gap: var(--space-3); }
.pb-avatar {
  width: 44px; height: 44px; border-radius: 50%; flex-shrink: 0;
  background: var(--red); color: #fff;
  display: flex; align-items: center; justify-content: center;
  font-family: var(--font-serif); font-size: 19px;
}
.pb-title { font-size: 16px; font-weight: 600; display: flex; align-items: center; gap: 8px; }
.pb-badge {
  font-size: 11px; padding: 1px 8px; border-radius: 2px;
  background: var(--red); color: #fff; font-weight: 400;
}
.pb-desc { font-size: 13px; color: var(--rock); margin-top: 2px; }
.pb-actions { display: flex; gap: var(--space-2); flex-wrap: wrap; }
.pb-btn { font-size: 14px; padding: 9px 18px; }

@media (max-width: 768px) {
  .ways { grid-template-columns: repeat(2, 1fr); }
  .story-cards, .exhibition-cards { grid-template-columns: 1fr; }
  .teller { grid-template-columns: 1fr; }
  .today-memorial { flex-direction: column; gap: var(--space-4); }
  .tm-stats { gap: var(--space-4); }
  .section-head { flex-direction: column; align-items: flex-start; gap: var(--space-2); }
  .personal-bar { margin-top: var(--space-3); flex-direction: column; align-items: stretch; }
  .pb-actions { justify-content: stretch; }
  .pb-btn { flex: 1; }
  .hero-switch { top: 76px; right: 20px; }
}
</style>