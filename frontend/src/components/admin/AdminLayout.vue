<script setup>
import { useRouter, useRoute } from 'vue-router'
import { computed } from 'vue'
import { auth, signOut } from '../../stores/auth'
import siteLogo from '../../assets/logo.png'

const router = useRouter()
const route = useRoute()

const nav = [
  { path: '/admin/dashboard', label: '工作台' },
  { path: '/admin/stories', label: '故事与史料' },
  { path: '/admin/martyrs', label: '烈士史料' },
  { path: '/admin/routes', label: '路径与学习卡' },
  { path: '/admin/learning', label: '学习记录' },
  { path: '/admin/bookings', label: '团队预约' },
  { path: '/admin/messages', label: '留言与献花' },
  { path: '/admin/analytics', label: '传播数据大屏' },
  { path: '/admin/settings', label: '站点配置' },
]

const adminName = computed(() => auth.nick || '管理员')

function logout() {
  signOut()
  localStorage.removeItem('wp_admin_token')
  localStorage.removeItem('wp_admin_name')
  router.push('/login')
}
</script>

<template>
  <div class="admin-shell">
    <aside class="admin-side">
      <div class="brand" @click="router.push('/')">
        <img class="brand-logo" :src="siteLogo" alt="红韵王坪" />
        <span class="brand-text">红韵王坪 · 后台</span>
      </div>
      <nav>
        <RouterLink
          v-for="n in nav"
          :key="n.path"
          :to="n.path"
          class="side-link"
          :class="{ active: route.path === n.path }"
        >{{ n.label }}</RouterLink>
      </nav>
      <div class="side-foot">
        <span>{{ adminName }}</span>
        <div class="foot-ops">
          <button class="home" @click="router.push('/')">返回首页</button>
          <button class="logout" @click="logout">退出</button>
        </div>
      </div>
    </aside>
    <main class="admin-main">
      <div class="main-top">
        <button class="back-home" @click="router.push('/')">← 返回首页</button>
      </div>
      <slot />
    </main>
  </div>
</template>

<style scoped>
.admin-shell { display: flex; min-height: 100vh; background: #f5f2ea; }
.admin-side {
  width: 220px; background: var(--chestnut); color: var(--lime-white);
  display: flex; flex-direction: column; position: fixed; top: 0; bottom: 0; left: 0;
}
.brand {
  display: flex; align-items: center; gap: 8px; padding: 20px 18px; font-family: var(--font-serif);
  font-size: 16px; letter-spacing: 0.05em; cursor: pointer; border-bottom: 1px solid rgba(243,239,230,0.15);
}
.brand .motif-stele { height: 1.3em; }
.brand-logo { height: 30px; width: auto; display: block; flex-shrink: 0; }
.brand-text { white-space: nowrap; }
nav { flex: 1; padding: 12px 0; }
.side-link {
  display: block; padding: 11px 20px; font-size: 14px; color: rgba(243,239,230,0.75);
  border-left: 2px solid transparent;
}
.side-link:hover { color: #fff; background: rgba(255,255,255,0.04); }
.side-link.active { color: var(--gold); border-left-color: var(--gold); background: rgba(176,138,79,0.1); }
.side-foot {
  padding: 16px 18px; border-top: 1px solid rgba(243,239,230,0.15);
  display: flex; justify-content: space-between; align-items: center; font-size: 13px; gap: 8px;
}
.foot-ops { display: flex; gap: 6px; }
.home {
  background: none; border: 1px solid var(--gold); color: var(--gold);
  font-size: 12px; padding: 3px 8px; border-radius: 2px; cursor: pointer;
}
.home:hover { background: var(--gold); color: var(--chestnut); }
.logout { background: none; border: 1px solid rgba(243,239,230,0.3); color: rgba(243,239,230,0.8); font-size: 12px; padding: 3px 10px; border-radius: 2px; cursor: pointer; }
.admin-main { flex: 1; margin-left: 220px; padding: 20px 32px 28px; }
.main-top { margin-bottom: 14px; }
.back-home {
  background: none; border: 1px solid var(--line); color: var(--red);
  font-size: 13px; padding: 6px 14px; border-radius: var(--radius-btn); cursor: pointer;
}
.back-home:hover { border-color: var(--red); background: rgba(139,30,30,0.05); }
@media (max-width: 768px) {
  .admin-side { width: 100%; position: static; flex-direction: row; overflow-x: auto; }
  .admin-main { margin-left: 0; }
}
</style>