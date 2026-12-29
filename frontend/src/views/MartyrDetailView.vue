<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getMartyr } from '../api'
import LoadingStars from '../components/common/LoadingStars.vue'
import SourceList from '../components/common/SourceList.vue'
import { useShareCard } from '../composables/useShareCard'

const route = useRoute()
const router = useRouter()
const { generate: generateCard } = useShareCard()
const martyr = ref(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await getMartyr(route.params.id)
    martyr.value = res.data
  } catch (e) {
    martyr.value = null
  } finally { loading.value = false }
})

function onGenerateCard() {
  if (!martyr.value) return
  const src = parseSources(martyr.value.sources)
  generateCard({
    template: 'name',
    title: martyr.value.name,
    quote: martyr.value.bio || '这位烈士的史料仍在整理中。',
    source: src[0]?.title || '英烈纪念墙',
    martyrId: martyr.value.id,
  })
}

function parseSources(src) {
  try { return typeof src === 'string' ? JSON.parse(src || '[]') : (src || []) } catch { return [] }
}
</script>

<template>
  <div class="martyr-detail container">
    <LoadingStars v-if="loading" />
    <template v-else-if="martyr">
      <div class="back-row">
        <button class="back-btn" @click="router.push('/memorial/wall')">← 返回英烈墙</button>
      </div>
      <div class="content-grid">
        <div class="left">
          <div class="avatar ph">
            {{ martyr.name }}
          </div>
          <h1 class="name">{{ martyr.name }}</h1>
          <div class="info">
            <div class="kv"><label>生卒</label><span>{{ martyr.birthYear || '史料待补' }} — {{ martyr.deathYear || '史料待补' }}</span></div>
            <div class="kv"><label>籍贯</label><span>{{ martyr.nativePlace || '史料待补' }}</span></div>
            <div class="kv"><label>部队</label><span>{{ martyr.unit || '史料待补' }}</span></div>
            <div class="kv"><label>墓区</label><span>{{ martyr.cemeteryArea || '史料待补' }}</span></div>
            <div class="kv"><label>碑文</label><span style="white-space: pre-wrap;">{{ martyr.epitaph || '史料待补' }}</span></div>
          </div>
          <div class="actions">
            <button class="btn-red">献花</button>
            <button class="btn-ghost" @click="onGenerateCard">生成故事卡</button>
          </div>
        </div>
        <div class="right">
          <div class="bio-block">
            <h3>生平</h3>
            <p class="bio">{{ martyr.bio || '这位烈士的史料仍在整理中。' }}</p>
          </div>
          <div class="bio-block">
            <h3>史料来源</h3>
            <SourceList :sources="parseSources(martyr.sources)" />
          </div>
        </div>
      </div>
      <div class="related">
        <h3>关联路径</h3>
        <p class="rel">英烈线 · 信仰与牺牲（待关联）</p>
      </div>
    </template>
    <template v-else>
      <p class="not-found">没有找到这位烈士的史料。</p>
    </template>
  </div>
</template>

<style scoped>
.martyr-detail { padding-top: 120px; padding-bottom: var(--space-6); min-height: 60vh; }
.back-row { margin-bottom: var(--space-4); }
.back-btn { background: none; border: none; color: var(--red); cursor: pointer; font-size: 15px; }
.content-grid { display: grid; grid-template-columns: 320px 1fr; gap: var(--space-6); }
.avatar {
  width: 240px; height: 320px; font-size: 32px;
  background: linear-gradient(135deg, var(--chestnut), var(--ink));
  border-radius: var(--radius);
}
.name { font-size: 36px; margin-top: var(--space-3); }
.info { margin-top: var(--space-4); }
.kv { display: flex; gap: var(--space-2); margin-bottom: var(--space-2); font-size: 15px; }
.kv label { color: var(--rock); width: 60px; flex-shrink: 0; }
.actions { margin-top: var(--space-4); display: flex; gap: var(--space-2); }
.bio-block { margin-bottom: var(--space-5); }
.bio-block h3 { margin-bottom: var(--space-2); }
.bio { line-height: 2; color: var(--text-main); }
.related { margin-top: var(--space-4); }
.related h3 { margin-bottom: var(--space-2); }
.rel { color: var(--rock); }
.not-found { text-align: center; color: var(--rock); }
@media (max-width: 768px) { .content-grid { grid-template-columns: 1fr; } }
</style>