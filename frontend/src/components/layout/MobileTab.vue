<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { auth } from '../../stores/auth'

const route = useRoute()

// 图标用内联 SVG，避免额外依赖
const ICONS = {
  home: 'M3 10.5 12 3l9 7.5V21H3z',
  book: 'M4 4h7v16H4zM13 4h7v16h-7z',
  route: 'M6 3v12a3 3 0 0 0 3 3h6a3 3 0 0 1 0 6H6',
  star: 'M12 2l3.1 6.3 6.9 1-5 4.9 1.2 6.8L12 17.8 5.8 21l1.2-6.8-5-4.9 6.9-1z',
  chat: 'M21 12a8 8 0 0 1-8 8H7l-4 3V12a8 8 0 0 1 8-8h2a8 8 0 0 1 8 8z',
  user: 'M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM4 21a8 8 0 0 1 16 0',
}

const tabs = computed(() => [
  { path: '/', label: '首页', icon: 'home' },
  { path: '/stories', label: '故事', icon: 'book' },
  { path: '/memorial/wall', label: '英烈墙', icon: 'star' },
  { path: '/routes', label: '研学', icon: 'route' },
  { path: '/ai', label: '讲述', icon: 'chat' },
  {
    path: auth.loggedIn ? (auth.isAdmin ? '/admin/dashboard' : '/me') : '/login',
    label: auth.loggedIn ? '我的' : '登录',
    icon: 'user',
  },
])

// 当前项高亮：支持子路由（如 /stories/1 高亮「故事」）
function isActive(path) {
  const p = route.path
  if (path === '/') return p === '/'
  return p === path || p.startsWith(path + '/')
}
</script>

<template>
  <nav class="mobile-tab" aria-label="移动端主导航">
    <RouterLink
      v-for="t in tabs"
      :key="t.path"
      :to="t.path"
      class="tab"
      :class="{ active: isActive(t.path) }"
    >
      <svg class="tab-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"
           stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
        <path :d="ICONS[t.icon]" />
      </svg>
      <span class="tab-label">{{ t.label }}</span>
    </RouterLink>
  </nav>
</template>

<style scoped>
.mobile-tab {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 200;
  display: none;
  background: var(--lime-white);
  border-top: 1px solid var(--line);
  box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.06);
}
.tab {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 3px;
  padding: 8px 0 10px;
  font-size: 11px;
  color: var(--rock);
  position: relative;
  transition: color 200ms ease;
}
.tab-icon {
  width: 22px;
  height: 22px;
}
.tab-label {
  letter-spacing: 0.04em;
}
.tab.active {
  color: var(--red);
  font-weight: 600;
}
.tab.active .tab-icon {
  stroke-width: 2.1;
}
.tab.active::after {
  content: "";
  position: absolute;
  top: 0;
  left: 26%;
  right: 26%;
  height: 2px;
  background: var(--red);
  border-radius: 0 0 2px 2px;
}
@media (max-width: 768px) {
  .mobile-tab { display: flex; }
}
</style>