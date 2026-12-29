<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import TerrainScene from '../components/home/TerrainScene.vue'

const router = useRouter()

const loading = ref(false)
const activeKey = ref('overview')

// 只保留首页地图上的 7 个地标（内容暂为空，后续补充）
const LANDMARKS = [
  { key: 'heart', name: '铁血丹心广场', to: '/routes/1' },
  { key: 'avenue', name: '千秋大道', to: '/routes/1' },
  { key: 'monument', name: '英勇烈士纪念碑', to: '/routes/1' },
  { key: 'wall', name: '英烈纪念墙', to: '/memorial/wall' },
  { key: 'unknown', name: '无名烈士纪念园', to: '/memorial/unknown' },
  { key: 'hospital', name: '总医院旧址', to: '/routes/2' },
  { key: 'village', name: '王坪村守墓点', to: '/routes/4' },
]

function goOverview() {
  activeKey.value = 'overview'
}

function pickLandmark(item) {
  activeKey.value = item.key
  if (item.to) router.push(item.to)
}

// 点击地形图上的地点 → 跳转
function onTerrainSelect(key) {
  const hit = LANDMARKS.find((l) => l.key === key)
  if (hit) pickLandmark(hit)
}

onMounted(() => { loading.value = false })
</script>

<template>
  <div class="memorial-page">
    <div class="page-head container">
      <h1 class="page-title">云上陵园</h1>
      <p class="page-sub">用克制的 3D 沙盘建立空间认知，服务于故事与路径，不炫技。</p>
    </div>

    <div class="memorial-layout">
      <!-- 总览：首页同款 3D 王坪村地形图，点击地标可跳转 -->
      <div class="scene-area">
        <TerrainScene clickable-labels @select="onTerrainSelect" />
        <div class="scene-tip">拖拽旋转 · 滚轮缩放 · 点击地标标签可跳转</div>
      </div>

      <div class="side-panel">
        <div class="landmark-list">
          <h4>地标</h4>

          <div
            class="lm-item lm-overview"
            :class="{ active: activeKey === 'overview' }"
            @click="goOverview"
          >
            总览（地形图）
          </div>

          <div
            v-for="lm in LANDMARKS"
            :key="lm.key"
            class="lm-item"
            :class="{ active: activeKey === lm.key }"
            @click="pickLandmark(lm)"
          >
            {{ lm.name }}
          </div>
        </div>
      </div>
    </div>

    <div class="detail-bar container">
      <div class="detail-info">
        <template v-if="activeKey === 'overview'">
          <h3>总览</h3>
          <p>王坪村与陵园核心区地形示意。点击地图上的地标，或右侧地标名称即可进入对应内容。</p>
        </template>
        <template v-else>
          <h3>{{ (LANDMARKS.find(l => l.key === activeKey) || {}).name }}</h3>
          <p></p>
        </template>
      </div>
      <div class="detail-actions">
        <button class="btn-red" @click="router.push('/stories')">读故事</button>
        <button class="btn-ghost" @click="router.push('/routes')">查看路径</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.memorial-page { padding-top: 100px; min-height: 80vh; }
.page-head { padding-top: 20px; padding-bottom: var(--space-3); }
.page-title { font-size: 40px; }
.page-sub { color: var(--rock); margin-top: 4px; }
.memorial-layout { display: grid; grid-template-columns: 1fr 240px; gap: 0; height: 560px; border-radius: var(--radius); overflow: hidden; }
.scene-area { position: relative; background: var(--ink); min-height: 560px; }
.scene-tip {
  position: absolute; left: 16px; bottom: 14px;
  font-size: 12px; color: rgba(159, 216, 255, 0.55); letter-spacing: 0.05em;
}
.side-panel { background: var(--paper); padding: var(--space-4); overflow-y: auto; }
.landmark-list h4 { margin-bottom: var(--space-2); font-size: 14px; color: var(--rock); }
.landmark-list .lm-item {
  padding: 9px 10px; font-size: 14px; cursor: pointer; border-radius: var(--radius);
  margin-bottom: 2px;
}
.landmark-list .lm-item:hover { background: var(--lime-white); }
.landmark-list .lm-item.active { background: var(--red); color: #fff; }
.lm-overview { border-bottom: 1px solid var(--line); margin-bottom: var(--space-2) !important; padding-bottom: 12px !important; }
.detail-bar {
  display: flex; justify-content: space-between; align-items: center; padding-top: 16px; padding-bottom: 16px; gap: var(--space-4);
}
.detail-info h3 { font-size: 20px; }
.detail-info p { color: var(--rock); font-size: 14px; margin-top: 4px; }
.detail-actions { display: flex; gap: var(--space-2); }
@media (max-width: 768px) {
  .memorial-layout { grid-template-columns: 1fr; height: auto; }
  .scene-area { min-height: 380px; }
  .side-panel { max-height: 260px; }
  .detail-bar { flex-direction: column; align-items: flex-start; }
}
</style>