<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getStory, getStoryRelated } from '../api'
import LoadingStars from '../components/common/LoadingStars.vue'
import SourceList from '../components/common/SourceList.vue'
import SpiritTag from '../components/common/SpiritTag.vue'
import { useShareCard, copyLink } from '../composables/useShareCard'

const route = useRoute()
const router = useRouter()
const { generate: generateCard } = useShareCard()
const story = ref(null)
const related = ref({ stories: [], routes: [] })
const loading = ref(true)

const typeLabels = { martyr: '英烈', battle: '战斗', civilian: '军民', keeper: '守墓', village: '村庄' }

function onGenerateCard() {
  if (!story.value) return
  const src = parseSources(story.value.sources)
  generateCard({
    template: 'quote',
    title: story.value.title,
    quote: story.value.summary,
    source: src[0]?.title || '红韵王坪',
    storyId: story.value.id,
  })
}

onMounted(async () => {
  try {
    const [d, r] = await Promise.all([
      getStory(route.params.id),
      getStoryRelated(route.params.id),
    ])
    story.value = d.data
    related.value = r.data || { stories: [], routes: [] }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
})

function parseSources(src) {
  try { return typeof src === 'string' ? JSON.parse(src || '[]') : (src || []) } catch { return [] }
}
</script>

<template>
  <div class="story-detail container">
    <LoadingStars v-if="loading" />
    <template v-else-if="story">
      <div class="back-row">
        <button class="back-btn" @click="router.push('/stories')">← 返回故事库</button>
        <div class="tags">
          <span class="type-tag">{{ typeLabels[story.type] || story.type }}</span>
          <span>阅读 {{ story.readMinutes || 3 }} 分钟</span>
        </div>
      </div>

      <h1 class="title">{{ story.title }}</h1>
      <p class="summary">{{ story.summary }}</p>

      <div class="content-grid">
        <div class="main">
          <div class="rich-text">{{ story.content }}</div>
          <div v-if="story.audioUrl" class="audio-box">
            <button class="btn-red">▶ 播放讲解音频</button>
            <p class="transcript"></p>
          </div>
        </div>
        <div class="side">
          <div class="source-panel">
            <h4>史料来源</h4>
            <SourceList :sources="parseSources(story.sources)" />
            <div class="auth-row">
              <span class="auth">授权状态：{{ story.authorization === 'authorized' ? '已授权' : story.authorization }}</span>
              <span class="updated">更新：{{ (story.updatedAt || '').slice(0, 10) }}</span>
            </div>
          </div>
        </div>
      </div>

      <div v-if="related.routes.length" class="related-routes">
        <h3>关联路径</h3>
        <div class="rm-row">
          <div
            v-for="r in related.routes"
            :key="r.id"
            class="rm-route"
            @click="router.push('/routes/' + r.id)"
          >
            {{ r.title }} <span class="rm-go">[查看路径]</span>
          </div>
        </div>
      </div>

      <div class="actions">
        <button class="btn-red" @click="onGenerateCard">生成故事卡</button>
        <button class="btn-ghost" @click="copyLink">分享</button>
      </div>

      <div v-if="related.stories.length" class="related-stories">
        <h3>相关故事</h3>
        <div class="rs-grid">
          <div v-for="s in related.stories" :key="s.id" class="rs-card" @click="router.push('/stories/' + s.id)">
            <div class="rs-tag">{{ typeLabels[s.type] || s.type }}</div>
            <h4>{{ s.title }}</h4>
            <p>{{ s.summary }}</p>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.story-detail { padding-top: 120px; padding-bottom: var(--space-6); min-height: 60vh; }
.back-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: var(--space-3); }
.back-btn { background: none; border: none; color: var(--red); cursor: pointer; font-size: 15px; }
.tags { display: flex; gap: var(--space-2); color: var(--rock); font-size: 14px; align-items: center; }
.type-tag { color: var(--red); border: 1px solid var(--red); padding: 1px 8px; border-radius: var(--radius-btn); }

.title { font-size: 36px; margin-bottom: var(--space-2); }
.summary { color: var(--rock); font-size: 17px; margin-bottom: var(--space-5); line-height: 2; }

.content-grid { display: grid; grid-template-columns: 1fr 320px; gap: var(--space-5); }
.rich-text { font-size: 16px; line-height: 2; }
.audio-box { margin-top: var(--space-5); padding: var(--space-4); background: var(--paper); border-radius: var(--radius); }
.transcript { color: var(--rock); font-size: 13px; margin-top: var(--space-2); }

.side { position: sticky; top: 100px; align-self: start; }
.source-panel { background: var(--paper); padding: var(--space-4); border-radius: var(--radius); }
.source-panel h4 { margin-bottom: var(--space-2); font-size: 16px; }
.auth-row { margin-top: var(--space-3); font-size: 13px; color: var(--rock); display: flex; flex-direction: column; gap: 4px; }

.related-routes { margin-top: var(--space-5); }
.related-routes h3 { margin-bottom: var(--space-3); }
.rm-row { display: flex; flex-direction: column; gap: var(--space-2); }
.rm-route { background: var(--paper); padding: var(--space-3); border-radius: var(--radius); cursor: pointer; }
.rm-go { color: var(--red); margin-left: var(--space-2); }

.actions { margin-top: var(--space-5); display: flex; gap: var(--space-3); }
.related-stories { margin-top: var(--space-6); }
.related-stories h3 { margin-bottom: var(--space-3); }
.rs-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: var(--space-3); }
.rs-card { background: var(--paper); padding: var(--space-3); border-radius: var(--radius); cursor: pointer; }
.rs-tag { color: var(--red); font-size: 12px; }
.rs-card h4 { font-size: 17px; margin: 6px 0; }
.rs-card p { color: var(--rock); font-size: 13px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }

@media (max-width: 768px) {
  .content-grid { grid-template-columns: 1fr; }
  .side { position: static; }
  .rs-grid { grid-template-columns: 1fr; }
}
</style>