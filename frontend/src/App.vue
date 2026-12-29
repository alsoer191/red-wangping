<script setup>
import { computed, ref, watch, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import SiteHeader from './components/layout/SiteHeader.vue'
import SiteFooter from './components/layout/SiteFooter.vue'
import MobileTab from './components/layout/MobileTab.vue'

const route = useRoute()
const showHeader = ref(false)

function onScroll() {
  showHeader.value = window.scrollY > 200
}

const isAdmin = computed(() => route.path.startsWith('/admin'))
const isShare = computed(() => route.path.startsWith('/share'))

onMounted(() => {
  window.addEventListener('scroll', onScroll)
  onScroll()
})
onUnmounted(() => window.removeEventListener('scroll', onScroll))
</script>

<template>
  <div id="app-shell">
    <!-- 分享页独立布局，无导航 -->
    <template v-if="isShare">
      <RouterView />
    </template>
    <template v-else-if="isAdmin">
      <RouterView />
    </template>
    <template v-else>
      <SiteHeader :solid="showHeader || !route.meta.transparentHeader" />
      <main>
        <RouterView v-slot="{ Component }">
          <transition name="page" mode="out-in">
            <component :is="Component" />
          </transition>
        </RouterView>
      </main>
      <SiteFooter />
      <MobileTab />
    </template>
  </div>
</template>

<style scoped>
main {
  min-height: 60vh;
}
.page-enter-active,
.page-leave-active {
  transition: opacity 500ms ease, transform 500ms ease;
}
.page-enter-from {
  opacity: 0;
  transform: translateY(12px);
}
.page-leave-to {
  opacity: 0;
  transform: translateY(-12px);
}
</style>