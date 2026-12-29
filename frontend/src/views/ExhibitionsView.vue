<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getExhibitions } from '../api'
import LoadingStars from '../components/common/LoadingStars.vue'
import imgNames from '../assets/exhibitions/names.webp'
import imgStars from '../assets/exhibitions/stars.webp'
import imgKeeper from '../assets/exhibitions/keeper.webp'

const router = useRouter()
const exhibitions = ref([])
const loading = ref(true)
const themeMeta = {
  names: { label: '名字展', desc: '英烈墙与名字', tone: 'red', img: imgNames },
  stars: { label: '星展', desc: '无名烈士', tone: 'gold', img: imgStars },
  keeper: { label: '声音展', desc: '守墓与传承', tone: 'pine', img: imgKeeper },
}

function coverOf(e) {
  return themeMeta[e.theme]?.img || imgNames
}

onMounted(async () => {
  try {
    const res = await getExhibitions()
    exhibitions.value = res.data || []
  } catch (e) {} finally { loading.value = false }
})
</script>

<template>
  <div class="exhibitions-page container">
    <div class="page-head">
      <h1 class="page-title">线上主题展</h1>
      <p class="page-sub">把故事讲给更多人听。三个展览，以克制的设计，讲述红色记忆。</p>
    </div>
    <LoadingStars v-if="loading" />
    <div v-else class="ex-grid">
      <div
        v-for="e in exhibitions"
        :key="e.id"
        class="ex-card"
        :class="'tone-' + (themeMeta[e.theme]?.tone || 'red')"
        @click="router.push('/exhibitions/' + e.id)"
      >
        <img class="ex-cover" :src="coverOf(e)" :alt="`${e.title} 主题展配图`" loading="lazy" />
        <div class="ex-text">
          <div class="ex-label">{{ themeMeta[e.theme]?.label || e.theme }}</div>
          <h2 class="ex-title">{{ e.title }}</h2>
          <p class="ex-sub">{{ e.subtitle || themeMeta[e.theme]?.desc }}</p>
          <div class="ex-go">进入展览 →</div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.exhibitions-page { padding-top: 120px; padding-bottom: var(--space-6); min-height: 60vh; }
.page-title { font-size: 40px; }
.page-sub { color: var(--rock); margin: 8px 0 var(--space-5); max-width: 640px; }
.ex-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: var(--space-4); }
.ex-card {
  border-radius: var(--radius); cursor: pointer; overflow: hidden;
  transition: transform 700ms ease; display: flex; flex-direction: column;
  color: var(--lime-white); background: var(--chestnut);
}
.ex-card:hover { transform: translateY(-6px); }
.ex-cover { width: 100%; height: 220px; object-fit: cover; display: block; }
.ex-text { padding: var(--space-4) var(--space-4) var(--space-5); flex: 1; }
.ex-card.tone-red .ex-text { background: linear-gradient(135deg, var(--red), var(--chestnut)); }
.ex-card.tone-gold .ex-text { background: linear-gradient(135deg, var(--chestnut), #4a3a2f); }
.ex-card.tone-pine .ex-text { background: linear-gradient(135deg, var(--pine), #263d31); }
.ex-label { font-size: 13px; letter-spacing: 0.2em; color: var(--gold); margin-bottom: var(--space-2); }
.ex-title { color: var(--lime-white); font-size: 26px; margin-bottom: 8px; }
.ex-sub { color: rgba(243,239,230,0.8); font-size: 14px; }
.ex-go { margin-top: var(--space-3); font-size: 14px; color: var(--gold); }
@media (max-width: 768px) { .ex-grid { grid-template-columns: 1fr; } }
</style>