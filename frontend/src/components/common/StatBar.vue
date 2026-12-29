<script setup>
import { ref, onMounted } from 'vue'

const props = defineProps({
  items: { type: Array, required: true }, // [{value:Number,label:String}]
})

const displayed = ref(props.items.map((i) => ({ ...i, shown: 0 })))
let started = false

function animate() {
  const dur = 900
  const t0 = performance.now()
  const targets = props.items.map((i) => i.value)
  function tick(now) {
    const p = Math.min(1, (now - t0) / dur)
    const eased = 1 - Math.pow(1 - p, 3)
    props.items.forEach((item, idx) => {
      displayed.value[idx].shown = Math.round(targets[idx] * eased)
    })
    if (p < 1) requestAnimationFrame(tick)
  }
  requestAnimationFrame(tick)
}

onMounted(() => {
  const el = document.querySelector('.stat-bar')
  if (el) {
    const io = new IntersectionObserver((entries) => {
      if (entries[0].isIntersecting && !started) {
        started = true
        animate()
        io.disconnect()
      }
    }, { threshold: 0.3 })
    io.observe(el)
  } else {
    animate()
  }
})

defineEmits(['select'])
</script>

<template>
  <div class="stat-bar">
    <div
      v-for="(item, idx) in displayed"
      :key="idx"
      class="stat-cell"
      @click="$emit('select', idx)"
    >
      <div class="stat-value">{{ item.shown.toLocaleString('en-US') }}</div>
      <div class="stat-label">{{ item.label }}</div>
    </div>
  </div>
</template>

<style scoped>
.stat-bar {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--space-4);
  padding: var(--space-6) 0;
}
.stat-cell {
  text-align: center;
  cursor: pointer;
  padding: var(--space-3) var(--space-2);
  border-right: 1px solid var(--line);
  transition: background 500ms ease;
}
.stat-cell:last-child { border-right: none; }
.stat-cell:hover { background: var(--paper); }
.stat-value {
  font-family: var(--font-serif);
  font-weight: 600;
  font-size: clamp(36px, 5vw, 56px);
  color: var(--red);
  line-height: 1.1;
  letter-spacing: 0.02em;
}
.stat-label {
  margin-top: 8px;
  color: var(--rock);
  font-size: 15px;
  letter-spacing: 0.1em;
}
@media (max-width: 768px) {
  .stat-bar { grid-template-columns: repeat(2, 1fr); gap: var(--space-2); }
  .stat-cell:nth-child(2) { border-right: none; }
}
</style>