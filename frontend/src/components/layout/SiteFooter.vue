<script setup>
import { useRouter } from 'vue-router'
import siteLogo from '../../assets/logo.png'
const router = useRouter()
const links = [
  { path: '/stories', label: '故事' },
  { path: '/routes', label: '研学' },
  { path: '/ai', label: '讲述' },
  { path: '/exhibitions', label: '传播' },
  { path: '/about', label: '关于' },
]
const toolLinks = [
  { path: '/about', label: '史料来源' },
  { path: '/about', label: '隐私政策' },
  { path: '/about', label: '无障碍' },
  { path: '/about', label: '素材授权' },
  { path: '/about', label: '纠错' },
]
</script>

<template>
  <footer class="site-footer">
    <div class="container">
      <div class="footer-main">
        <div class="brand">
          <img class="brand-logo" :src="siteLogo" alt="红韵王坪" />
          <div class="brand-title">红韵王坪</div>
          <div class="brand-slogan">让每一个故事，被听见</div>
          <div class="brand-addr">川陕革命根据地红军烈士陵园 · 四川省巴中市通江县沙溪镇王坪村</div>
        </div>
        <div class="footer-links">
          <div class="col">
            <div class="col-title">站点</div>
            <a v-for="l in links" :key="l.label" href="javascript:void(0)" @click="router.push(l.path)">{{ l.label }}</a>
          </div>
          <div class="col">
            <div class="col-title">相关</div>
            <a v-for="l in toolLinks" :key="l.label" href="javascript:void(0)" @click="router.push(l.path)">{{ l.label }}</a>
          </div>
        </div>
      </div>
      <div class="footer-bottom">
        <span>© 2026 红韵王坪项目组</span>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.site-footer {
  background: var(--chestnut);
  color: rgba(243, 239, 230, 0.85);
  padding: var(--space-6) 0 var(--space-4);
  margin-top: var(--space-6);
}
.footer-main {
  display: flex;
  gap: var(--space-6);
  justify-content: space-between;
  flex-wrap: wrap;
}
.brand-logo {
  height: 56px;
  width: auto;
  display: block;
  margin-bottom: 10px;
  /* 深色页脚上让红色 logo 更清晰 */
  filter: drop-shadow(0 0 10px rgba(176, 138, 79, 0.25));
}
.brand-title {
  font-family: var(--font-serif);
  font-size: 24px;
  letter-spacing: 0.08em;
  margin-bottom: 8px;
}
.brand-slogan {
  color: var(--gold);
  font-size: 14px;
  margin-bottom: 12px;
}
.brand-addr {
  font-size: 13px;
  color: rgba(243, 239, 230, 0.6);
  max-width: 320px;
}
.footer-links {
  display: flex;
  gap: var(--space-6);
}
.col-title {
  font-size: 14px;
  color: var(--gold);
  margin-bottom: 12px;
  letter-spacing: 0.05em;
}
.col a {
  display: block;
  font-size: 13px;
  color: rgba(243, 239, 230, 0.7);
  padding: 4px 0;
  cursor: pointer;
}
.col a:hover { color: #fff; }
.footer-bottom {
  margin-top: var(--space-5);
  padding-top: var(--space-3);
  border-top: 1px solid rgba(243, 239, 230, 0.15);
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: rgba(243, 239, 230, 0.5);
}
@media (max-width: 768px) {
  .footer-bottom { flex-direction: column; gap: 8px; }
  .footer-links { gap: var(--space-4); }
  .site-footer { margin-bottom: 56px; }
}
</style>