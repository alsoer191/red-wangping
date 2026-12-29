<script setup>
defineProps({
  text: { type: String, default: '' },
  tone: { type: String, default: 'pine' }, // pine | red | gold
})
</script>

<template>
  <span class="spirit-tag" :class="'tone-' + tone">{{ text }}</span>
</template>

<style scoped>
.spirit-tag {
  display: inline-block;
  font-size: 12px;
  padding: 3px 10px;
  border-radius: var(--radius-btn);
  letter-spacing: 0.05em;
  border: 1px solid;
}
.tone-pine { color: var(--pine); border-color: var(--pine); background: rgba(61,90,76,0.06); }
.tone-red { color: var(--red); border-color: var(--red); background: rgba(139,30,30,0.05); }
.tone-gold { color: var(--gold); border-color: var(--gold); background: rgba(176,138,79,0.08); }
</style>