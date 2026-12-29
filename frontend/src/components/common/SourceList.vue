<script setup>
defineProps({
  sources: { type: Array, default: () => [] },
})
</script>

<template>
  <div class="source-list">
    <div v-if="sources.length === 0" class="empty">· 《待补充》</div>
    <div v-for="(s, i) in sources" :key="i" class="source-item">
      <span class="dot">·</span>
      <span class="title">{{ s.title || s.source || '史料来源' }}</span>
      <span v-if="s.page" class="page">第 {{ s.page }} 页</span>
      <span v-if="s.archiveNo" class="page">档案：{{ s.archiveNo }}</span>
    </div>
  </div>
</template>

<style scoped>
.source-list { font-size: 13px; color: var(--rock); line-height: 1.9; }
.source-item { display: flex; gap: 6px; align-items: baseline; }
.dot { color: var(--gold); }
.empty { color: var(--rock); opacity: 0.7; }
</style>