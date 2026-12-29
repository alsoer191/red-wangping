<script setup>
import { computed, ref, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { auth } from '../../stores/auth'
import siteLogo from '../../assets/logo.png'

const router = useRouter()
const route = useRoute()
const props = defineProps({
  solid: { type: Boolean, default: false },
})

// 移动端抽屉菜单
const drawer = ref(false)
watch(() => route.path, () => { drawer.value = false })

const navItems = [
  { path: '/', label: '首页', exact: true },
  { path: '/stories', label: '故事库' },
  { path: '/memorial/wall', label: '数字英烈墙', exact: true },
  { path: '/memorial', label: '云上陵园', exact: true },
  { path: '/memorial/hall', label: '烈士纪念馆', exact: true },
  { path: '/routes', label: '研学路径', exact: true },
  { path: '/routes/planner', label: '路径规划', exact: true },
  { path: '/ai', label: 'AI 讲述人' },
  { path: '/exhibitions', label: '线上主题展' },
]

const logged = computed(() => auth.loggedIn)
const userNick = computed(() => auth.nick || '我的')
const entry = computed(() => (auth.isAdmin ? '/admin/dashboard' : '/me'))

function go(path) {
  drawer.value = false
  router.push(path)
}

/** 高亮判断：精确匹配项用全等，其余用前缀匹配 */
function isActive(item) {
  if (item.exact) return route.path === item.path
  return route.path.startsWith(item.path)
}
</script>

<template>
  <header class="site-header" :class="{ solid, 'drawer-open': drawer }">
    <div class="container header-inner">
      <div class="logo" @click="go('/')">
        <img class="logo-img" :src="siteLogo" alt="红韵王坪" />
        <span class="logo-text">红韵王坪</span>
      </div>
      <nav class="nav" aria-label="主导航">
        <RouterLink
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          class="nav-link"
          :class="{ active: isActive(item) }"
        >{{ item.label }}</RouterLink>
      </nav>
      <RouterLink v-if="!logged" to="/login" class="login-link">个人中心</RouterLink>
      <RouterLink v-else :to="entry" class="login-link user-link">个人中心{{ auth.isAdmin ? ' · 后台' : '' }}</RouterLink>
      <button class="btn-red cta" @click="go('/routes/planner')">规划我的路径</button>

      <!-- 移动端菜单按钮 -->
      <button
        class="menu-btn"
        :aria-expanded="drawer"
        aria-label="打开菜单"
        @click="drawer = !drawer"
      >
        <span class="bar" :class="{ x1: drawer }"></span>
        <span class="bar" :class="{ x2: drawer }"></span>
        <span class="bar" :class="{ x3: drawer }"></span>
      </button>
    </div>

    <!-- 移动端抽屉 -->
    <transition name="drawer">
      <div v-if="drawer" class="drawer">
        <div class="drawer-links">
          <RouterLink
            v-for="item in navItems"
            :key="item.path"
            :to="item.path"
            class="drawer-link"
            :class="{ active: isActive(item) }"
            @click="drawer = false"
          >{{ item.label }}</RouterLink>
        </div>
        <div class="drawer-foot">
          <button class="btn-red drawer-cta" @click="go('/routes/planner')">规划我的路径</button>
        </div>
      </div>
    </transition>
    <div v-if="drawer" class="drawer-mask" @click="drawer = false"></div>
  </header>
</template>

<style scoped>
.site-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  color: #fff;
  transition: background 700ms ease, box-shadow 700ms ease, padding 400ms ease;
  padding: 20px 0;
}
.site-header.solid {
  background: var(--lime-white);
  color: var(--text-main);
  padding: 12px 0;
  box-shadow: 0 1px 0 var(--line);
}
.header-inner {
  display: flex;
  align-items: center;
  gap: 24px;
}
.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  font-family: var(--font-serif);
  font-weight: 700;
  font-size: 20px;
  letter-spacing: 0.08em;
  white-space: nowrap;
}
.motif-stele {
  height: 1.6em;
}
.logo-img {
  height: 38px;
  width: auto;
  display: block;
  flex-shrink: 0;
}
.nav {
  display: flex;
  gap: 20px;
  margin-left: auto;
}
.nav-link {
  position: relative;
  font-size: 14px;
  color: inherit;
  padding-bottom: 6px;
  white-space: nowrap;
  transition: color 400ms ease;
}
.nav-link.active {
  color: var(--red);
}
.nav-link.active::after {
  content: "";
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 2px;
  background: var(--red);
}
.cta {
  white-space: nowrap;
  font-size: 13px;
  padding: 9px 16px;
}
.login-link {
  font-size: 13px;
  white-space: nowrap;
  color: inherit;
  border: 1px solid currentColor;
  border-radius: var(--radius-btn);
  padding: 6px 12px;
  transition: color 400ms ease, border-color 400ms ease, background 400ms ease;
  max-width: 110px;
  overflow: hidden;
  text-overflow: ellipsis;
}
.login-link:hover {
  color: var(--red);
  border-color: var(--red);
}
.user-link {
  color: var(--gold);
  border-color: var(--gold);
}
@media (max-width: 768px) {
  .header-inner { gap: 12px; }
  .nav { display: none; }
  .cta { display: none; }
  .login-link { margin-left: auto; font-size: 13px; padding: 6px 12px; }
  .menu-btn { display: flex; }
}

/* ---------- 移动端菜单按钮 ---------- */
.menu-btn {
  display: none;
  flex-direction: column;
  justify-content: center;
  gap: 4px;
  width: 44px;
  height: 44px;
  padding: 0 10px;
  background: none;
  border: 1px solid rgba(255, 255, 255, 0.35);
  border-radius: var(--radius-btn);
  cursor: pointer;
}
.site-header.solid .menu-btn { border-color: var(--line); }
.menu-btn .bar {
  display: block;
  height: 2px;
  width: 100%;
  background: currentColor;
  border-radius: 1px;
  transition: transform 260ms ease, opacity 200ms ease;
}
.menu-btn .x1 { transform: translateY(6px) rotate(45deg); }
.menu-btn .x2 { opacity: 0; }
.menu-btn .x3 { transform: translateY(-6px) rotate(-45deg); }

/* ---------- 移动端抽屉 ---------- */
.drawer {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  background: var(--lime-white);
  color: var(--text-main);
  border-top: 1px solid var(--line);
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.14);
  max-height: calc(100vh - 64px);
  overflow-y: auto;
  z-index: 101;
}
.drawer-links { padding: 8px 0; }
.drawer-link {
  display: flex;
  align-items: center;
  min-height: 48px;
  padding: 0 20px;
  font-size: 15px;
  color: var(--text-main);
  border-left: 3px solid transparent;
}
.drawer-link.active {
  color: var(--red);
  font-weight: 600;
  border-left-color: var(--red);
  background: rgba(139, 30, 30, 0.05);
}
.drawer-foot {
  padding: 12px 20px calc(20px + env(safe-area-inset-bottom, 0px));
  border-top: 1px solid var(--line);
}
.drawer-cta { width: 100%; }
.drawer-mask {
  position: fixed;
  inset: 0;
  top: 64px;
  background: rgba(20, 18, 16, 0.35);
  z-index: 99;
}
.drawer-enter-active, .drawer-leave-active { transition: opacity 220ms ease, transform 220ms ease; }
.drawer-enter-from, .drawer-leave-to { opacity: 0; transform: translateY(-8px); }
</style>