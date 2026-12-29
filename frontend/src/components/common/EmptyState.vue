<script setup>
defineProps({
  text: { type: String, default: '' },
  hint: { type: String, default: '' },
})
</script>

<template>
  <div class="empty-state">
    <p class="empty-text">{{ text || '暂无内容' }}</p>
    <p v-if="hint" class="empty-hint">{{ hint }}</p>
    <slot />
  </div>
</template>

<style scoped>
.empty-state {
  border: 1px solid var(--line);
  padding: var(--space-6) var(--space-4);
  text-align: center;
}
.empty-text { color: var(--rock); font-size: 16px; }
.empty-hint { color: var(--rock); font-size: 13px; margin-top: 8px; opacity: 0.8; }
</style>