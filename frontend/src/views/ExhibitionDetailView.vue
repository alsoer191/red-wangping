<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getExhibition, getMartyrs } from '../api'
import LoadingStars from '../components/common/LoadingStars.vue'
import { useShareCard } from '../composables/useShareCard'
import imgNames from '../assets/exhibitions/names.webp'
import imgStars from '../assets/exhibitions/stars.webp'
import imgKeeper from '../assets/exhibitions/keeper.webp'

const THEME_IMG = { names: imgNames, stars: imgStars, keeper: imgKeeper }
const FALLBACK_NAMES = ['张建军', '李志强', '王明远', '刘国华', '陈德胜', '杨振武', '黄文武', '赵红英', '吴秀兰', '周桂芳', '徐志远', '孙光华', '马永康', '朱建国']

const route = useRoute()
const router = useRouter()
const { generate: generateCard } = useShareCard()
const ex = ref(null)
const loading = ref(true)
const scrollNames = ref([])

const cover = computed(() => THEME_IMG[ex.value?.theme] || imgNames)

// 名字越多滚动时间越长，整列名字约 6~14 秒走完一遍（速度较快）
const nameScrollDuration = computed(() => {
  const n = scrollNames.value.length || 14
  return Math.min(16, Math.max(7, Math.round(n * 0.22)))
})

function parseSections(s) { try { return typeof s === 'string' ? JSON.parse(s || '[]') : (s || []) } catch { return [] } }
function parseRelated(s) { try { return typeof s === 'string' ? JSON.parse(s || '[]') : (s || []) } catch { return [] } }

function onGenerateCard() {
  if (!ex.value) return
  generateCard({
    template: 'quote',
    title: ex.value.title,
    quote: ex.value.subtitle,
    source: '红韵王坪 · 线上主题展',
  })
}

onMounted(async () => {
  try {
    const res = await getExhibition(route.params.id)
    ex.value = res.data
  } catch (e) { ex.value = null } finally { loading.value = false }

  // 名字展需要真实登记的烈士姓名
  try {
    const r = await getMartyrs({ size: 200 })
    const list = (r.data?.data || []).map((m) => m.name).filter(Boolean)
    scrollNames.value = list.length ? list : FALLBACK_NAMES
  } catch (e) {
    scrollNames.value = FALLBACK_NAMES
  }
})
</script>

<template>
  <div class="ex-detail" :style="{ background: (ex?.theme === 'stars' ? 'var(--ink)' : ex?.theme === 'names' ? 'var(--chestnut)' : 'var(--pine)') }">
    <LoadingStars v-if="loading" />
    <template v-else-if="ex">
      <div class="ex-hero">
        <div class="container">
          <p class="eyebrow">线上主题展</p>
          <h1 class="title">{{ ex.title }}</h1>
          <p class="sub">{{ ex.subtitle }}</p>
        </div>
        <div class="ex-cover-wrap container">
          <img :src="cover" :alt="`${ex.title} 主题展配图`" />
        </div>
      </div>
      <div class="ex-body container">
        <!-- 每个展只展示一张图片：顶部头图已用 cover，
             因此正文里同名的 image 区块不再重复渲染同一张图 -->
        <section
          v-for="(sec, i) in ex.sections"
          :key="i"
          class="ex-section"
        >
          <div v-if="sec.type === 'text'" class="sec-card">
            <p class="sec-content">{{ sec.content }}</p>
          </div>
          <div v-else-if="sec.type === 'image'" class="sec-card sec-img">
            <img :src="cover" :alt="`${ex.title} 展陈图片`" loading="lazy" />
          </div>
          <div v-else-if="sec.type === 'stars'" class="sec-card stars-sec">
            <div class="stars">
              <span
                v-for="s in 60"
                :key="s"
                class="star"
                :style="{ left: (s * 17) % 100 + '%', top: (s * 13) % 100 + '%', animationDelay: (s % 15) * 0.5 + 's' }"
              ></span>
            </div>
            <p class="stars-text">我们以一颗星，记住他们来过。</p>
          </div>
          <div v-else-if="sec.type === 'audio'" class="sec-card sec-img">
            <img :src="cover" :alt="`${ex.title} 声音档案配图`" loading="lazy" />
            <p class="sec-cap">声音展 · 守墓人口述史</p>
          </div>

          <!-- 名字展：黑底白字，烈士姓名来回快速滚动 -->
          <div v-else-if="sec.type === 'names'" class="sec-card names-sec">
            <p class="names-cap">{{ sec.content }}</p>
            <div class="names-viewport">
              <div class="names-track" :style="{ '--name-dur': nameScrollDuration + 's' }">
                <div v-for="copy in 2" :key="copy" class="names-col" :aria-hidden="copy === 1 ? undefined : 'true'">
                  <span v-for="(n, i) in scrollNames" :key="copy + '-' + i" class="name-item">{{ n }}</span>
                </div>
              </div>
            </div>
            <p class="names-tip">正在登记的烈士姓名 · 循环滚动 · 鼠标移入暂停</p>
          </div>
        </section>

        <div class="ex-actions">
          <button class="btn-red" @click="router.push('/stories')">相关故事</button>
          <button class="btn-ghost light" @click="router.push('/routes')">相关路径</button>
          <button class="btn-ghost light" @click="onGenerateCard">生成故事卡</button>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.ex-detail { min-height: 100vh; padding-top: 76px; color: var(--lime-white); }
.ex-hero { padding: var(--space-7) 0 var(--space-5); }
.eyebrow { color: var(--gold); font-size: 13px; letter-spacing: 0.3em; }
.title { color: var(--lime-white); font-size: clamp(36px, 5vw, 56px); margin: var(--space-2) 0; }
.sub { color: rgba(243,239,230,0.8); font-size: 18px; }
.ex-cover-wrap { margin-top: var(--space-5); }
.ex-cover-wrap img {
  width: 100%; max-height: 460px; object-fit: cover; display: block;
  border-radius: var(--radius); border: 1px solid rgba(243,239,230,0.15);
}
.ex-body { padding-bottom: var(--space-8); }
.ex-section { margin-bottom: var(--space-5); }
.sec-card { background: rgba(243,239,230,0.06); border: 1px solid rgba(243,239,230,0.15); border-radius: var(--radius); padding: var(--space-6); min-height: 200px; }
.sec-img { padding: 0; overflow: hidden; position: relative; }
.sec-img img { width: 100%; max-height: 520px; object-fit: cover; display: block; }
.sec-cap {
  position: absolute; left: 0; right: 0; bottom: 0;
  padding: 14px var(--space-5); font-size: 15px; color: var(--lime-white);
  background: linear-gradient(0deg, rgba(3, 10, 20, 0.85), transparent);
  letter-spacing: 0.08em;
}
.sec-content { font-size: 18px; line-height: 2; color: var(--lime-white); }
.stars-sec { position: relative; overflow: hidden; min-height: 260px; display: flex; align-items: center; justify-content: center; }
.star { position: absolute; width: 4px; height: 4px; background: var(--gold); border-radius: 50%; animation: secBreath 3s ease-in-out infinite; opacity: 0.3; }
@keyframes secBreath { 0%,100% { opacity: 0.2; } 50% { opacity: 0.9; } }
.stars-text { position: relative; font-size: 22px; color: var(--gold); }

/* 名字展：黑底白字，来回快速滚动 */
.names-sec { background: #060606; border-color: rgba(255, 255, 255, 0.12); padding: var(--space-5); }
.names-cap { font-size: 15px; color: rgba(255, 255, 255, 0.72); margin-bottom: var(--space-3); }
.names-viewport { height: 340px; overflow: hidden; position: relative; }
.names-viewport::before,
.names-viewport::after {
  content: ""; position: absolute; left: 0; right: 0; height: 56px; z-index: 2; pointer-events: none;
}
.names-viewport::before { top: 0; background: linear-gradient(180deg, #060606, transparent); }
.names-viewport::after { bottom: 0; background: linear-gradient(0deg, #060606, transparent); }
.names-track {
  display: flex; flex-direction: column;
  animation: namesScrollBack var(--name-dur, 10s) ease-in-out infinite alternate;
}
.names-viewport:hover .names-track { animation-play-state: paused; }
.names-col { display: flex; flex-direction: column; }
.name-item {
  display: block; color: #ffffff; font-family: var(--font-serif);
  font-size: 20px; letter-spacing: 0.28em; line-height: 2.1; text-align: center;
}
@keyframes namesScrollBack {
  from { transform: translateY(0); }
  to { transform: translateY(-50%); }
}
.names-tip { margin-top: var(--space-3); font-size: 12px; color: rgba(255, 255, 255, 0.42); text-align: center; }
.ex-actions { display: flex; gap: var(--space-2); margin-top: var(--space-6); }
.light { border-color: var(--lime-white); color: var(--lime-white); }
.light:hover { background: var(--lime-white); color: var(--chestnut); }
</style>