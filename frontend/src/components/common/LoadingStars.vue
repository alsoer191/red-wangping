<script setup>
defineProps({
  text: { type: String, default: '正在翻开一页史料…' },
})
</script>

<template>
  <div class="loading-stars" role="status" aria-live="polite">
    <div class="stars">
      <span v-for="i in 3" :key="i" class="star" :style="{ animationDelay: (i * 1.2) + 's' }"></span>
    </div>
    <p>{{ text }}</p>
  </div>
</template>

<style scoped>
.loading-stars {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: var(--space-6);
  color: var(--gold);
  font-size: 14px;
  letter-spacing: 0.05em;
}
.stars {
  display: flex;
  gap: 16px;
  margin-bottom: var(--space-3);
}
.star {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--gold);
  animation: breathe 3.6s ease-in-out infinite;
  opacity: 0.3;
}
@keyframes breathe {
  0%, 100% { opacity: 0.3; transform: scale(0.9); }
  50% { opacity: 1; transform: scale(1.2); }
}
</style>