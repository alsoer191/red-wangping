<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { getStories } from '../api'
import EmptyState from '../components/common/EmptyState.vue'
import LoadingStars from '../components/common/LoadingStars.vue'

const router = useRouter()
const types = [
  { key: 'all', label: '全部' },
  { key: 'martyr', label: '英烈' },
  { key: 'battle', label: '战斗' },
  { key: 'civilian', label: '军民' },
  { key: 'keeper', label: '守墓' },
  { key: 'village', label: '村庄' },
]
const activeType = ref('all')
const keyword = ref('')
const sort = ref('latest')
const stories = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(9)
const loading = ref(false)

const typeLabels = { martyr: '英烈', battle: '战斗', civilian: '军民', keeper: '守墓', village: '村庄' }

async function load() {
  loading.value = true
  try {
    const res = await getStories({
      type: activeType.value,
      q: keyword.value || undefined,
      sort: sort.value,
      page: page.value,
      size: size.value,
    })
    const d = res.data || {}
    stories.value = d.data || []
    total.value = d.total || 0
  } catch (e) {
    stories.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function setType(t) {
  activeType.value = t
  page.value = 1
  load()
}
function onSearch() {
  page.value = 1
  load()
}
function changeSort(s) {
  sort.value = s
  page.value = 1
  load()
}
onMounted(load)
</script>

<template>
  <div class="stories-page container">
    <div class="page-head">
      <h1 class="page-title">故事库</h1>
      <p class="page-sub">平台的内容主体，所有红色故事的总入口。</p>
    </div>

    <!-- 类型 Tab -->
    <div class="type-tabs" role="tablist">
      <button
        v-for="t in types"
        :key="t.key"
        class="type-tab"
        :class="{ active: activeType === t.key }"
        @click="setType(t.key)"
      >{{ t.label }}</button>
    </div>

    <!-- 搜索与排序 -->
    <div class="toolbar">
      <div class="search-box">
        <el-input
          v-model="keyword"
          placeholder="搜索 标题 / 人名 / 地点"
          clearable
          @keyup.enter="onSearch"
          @clear="onSearch"
          style="width: 360px"
        >
          <template #append>
            <el-button @click="onSearch">搜索</el-button>
          </template>
        </el-input>
      </div>
      <div class="sort-box">
        <el-select :model-value="sort" @update:model-value="changeSort" style="width: 150px">
          <el-option label="最新" value="latest" />
          <el-option label="阅读最多" value="viewed" />
        </el-select>
      </div>
    </div>

    <LoadingStars v-if="loading" />

    <template v-else>
      <div v-if="stories.length === 0" class="stories-empty">
        <EmptyState :text="'这一类故事还在整理中。你可以先读一读英烈故事。'" />
      </div>
      <div v-else class="story-grid">
        <div
          v-for="s in stories"
          :key="s.id"
          class="story-card"
          @click="router.push('/stories/' + s.id)"
        >
          <div class="sc-type">{{ typeLabels[s.type] || s.type }}</div>
          <h3 class="sc-title">{{ s.title }}</h3>
          <p class="sc-summary">{{ s.summary }}</p>
          <div class="sc-meta">
            <span>阅读 {{ s.readMinutes || 3 }} 分钟</span>
            <span v-if="s.audioUrl">有音频</span>
            <span v-if="s.relatedRouteIds && s.relatedRouteIds.length">关联路径</span>
          </div>
        </div>
      </div>
      <div class="pagination-row">
        <el-pagination
          layout="prev, pager, next"
          :total="total"
          :page-size="size"
          :current-page="page"
          @current-change="(p) => { page = p; load() }"
        />
      </div>
    </template>
    <div class="footer-note">已收录 {{ total }} 个故事 · 全部标注史料来源</div>
  </div>
</template>

<style scoped>
.stories-page { padding-top: 120px; padding-bottom: var(--space-6); min-height: 60vh; }
.page-title { font-size: 40px; margin-bottom: 8px; }
.page-sub { color: var(--rock); margin-bottom: var(--space-4); }

.type-tabs { display: flex; gap: var(--space-2); border-bottom: 1px solid var(--line); margin-bottom: var(--space-4); flex-wrap: wrap; }
.type-tab {
  background: none; border: none; border-bottom: 2px solid transparent;
  padding: 10px 18px; font-size: 15px; color: var(--rock); cursor: pointer;
  transition: color 400ms ease, border-color 400ms ease;
}
.type-tab.active { color: var(--red); font-weight: 600; border-bottom-color: var(--red); }
.type-tab:hover { color: var(--red); }

.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: var(--space-4); gap: var(--space-2); flex-wrap: wrap; }

.story-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: var(--space-3); }
.story-card {
  background: var(--paper); padding: var(--space-4); border-radius: var(--radius);
  cursor: pointer; transition: transform 700ms ease;
}
.story-card:hover { transform: translateY(-4px); }
.sc-type { color: var(--red); font-size: 13px; letter-spacing: 0.15em; }
.sc-title { margin: var(--space-2) 0; font-size: 20px; }
.sc-summary {
  color: var(--rock); font-size: 14px;
  display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden;
}
.sc-meta { margin-top: var(--space-3); font-size: 12px; color: var(--rock); display: flex; gap: var(--space-2); }
.stories-empty { padding: var(--space-5) 0; }
.pagination-row { margin-top: var(--space-5); display: flex; justify-content: center; }
.footer-note { margin-top: var(--space-5); text-align: center; color: var(--rock); font-size: 13px; }

@media (max-width: 768px) {
  .story-grid { grid-template-columns: 1fr; }
}
</style>