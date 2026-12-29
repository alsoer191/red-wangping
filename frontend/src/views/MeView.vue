<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyRecords } from '../api'
import { auth, signOut } from '../stores/auth'

const router = useRouter()
const records = ref([])
const reports = ref([])
const loading = ref(true)
const loggedIn = computed(() => auth.loggedIn)
const admin = computed(() => auth.isAdmin)
const userPhone = computed(() => auth.phone)
const userNick = computed(() => auth.nick || '研学者')
const userRole = computed(() => auth.role)

function doLogout() {
  signOut()
  router.push('/login')
}

function goLogin(redirect) {
  router.push({ path: '/login', query: redirect ? { redirect } : {} })
}

function masked(phone) {
  if (!phone || phone.length < 7) return phone || ''
  return phone.substring(0, 3) + '****' + phone.slice(-4)
}

onMounted(async () => {
  if (!loggedIn.value) { loading.value = false; return }
  try {
    const res = await getMyRecords()
    records.value = res.data?.records || []
    reports.value = res.data?.reports || []
  } catch (e) {} finally { loading.value = false }
})

function fmt(s) { return (s || '').slice(0, 10) }
</script>

<template>
  <div class="me-page container">
    <div class="page-head">
      <h1 class="page-title">个人中心</h1>
      <p class="page-sub">我的学习、我的纪念、我的故事卡。</p>
    </div>

    <!-- 未登录：登录引导 -->
    <div v-if="!loggedIn" class="login-gate">
      <div class="lg-icon">登</div>
      <h3>登录后，开始记录你的研学</h3>
      <p>用手机号 + 密码登录，你的学习记录、心得与学习报告都会按账号保存。</p>
      <div class="lg-actions">
        <button class="btn-red" @click="goLogin('/me')">手机号登录 / 注册</button>
      </div>
      <p class="lg-hint">演示：普通用户 13900000000 / 123456</p>
    </div>

    <!-- 已登录：账号卡片 -->
    <div v-else class="user-card">
      <div class="uc-avatar">{{ (userNick || '研')[0] }}</div>
      <div class="uc-info">
        <div class="uc-name">
          {{ userNick }}
          <span v-if="admin" class="uc-badge">管理员</span>
        </div>
        <div class="uc-meta">
          <span>{{ masked(userPhone) }}</span>
          <span v-if="userRole" class="uc-role">{{ userRole === 'super' ? '超级管理员' : userRole === 'admin' ? '管理员' : '普通用户' }}</span>
        </div>
      </div>
      <div class="uc-actions">
        <button v-if="admin" class="btn-ghost small" @click="router.push('/admin/dashboard')">进入后台</button>
        <button class="btn-ghost small" @click="doLogout">退出登录</button>
      </div>
    </div>

    <div v-if="loggedIn" class="me-grid">
      <div class="me-block">
        <div class="mb-head">
          <h3>我的学习</h3>
          <button class="link" @click="router.push('/study/record')">全部记录 →</button>
        </div>
        <div class="mb-stat">
          <div class="stat"><div class="num">{{ records.length }}</div><div class="lab">学习记录</div></div>
          <div class="stat"><div class="num">{{ reports.length }}</div><div class="lab">学习报告</div></div>
        </div>
        <button class="btn-red" @click="router.push('/routes')">继续学习</button>
      </div>

      <div class="me-block">
        <div class="mb-head"><h3>我的学习报告</h3></div>
        <div v-if="reports.length === 0" class="muted">还没有生成学习报告。</div>
        <div v-else class="mini-list">
          <div v-for="r in reports" :key="r.code" class="mini-item" @click="router.push('/study/report/' + r.code)">
            <span>{{ r.routeTitle }}</span>
            <span class="code">{{ r.code }}</span>
          </div>
        </div>
      </div>

      <div class="me-block">
        <div class="mb-head"><h3>我的纪念</h3></div>
        <p class="muted">献花记录、点亮记录与留言状态可在无名烈士共缅页查看。</p>
        <button class="btn-ghost" @click="router.push('/memorial/unknown')">前往共缅</button>
      </div>

      <div class="me-block">
        <div class="mb-head"><h3>隐私设置</h3></div>
        <p class="muted">照片默认不公开，仅本人与带队教师可见。留言须经审核后展示。</p>
        <button class="btn-ghost">注销与删除数据</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.me-page { padding-top: 120px; padding-bottom: var(--space-6); min-height: 60vh; }
.page-title { font-size: 36px; }
.page-sub { color: var(--rock); margin: 8px 0 var(--space-5); }
.me-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: var(--space-4); }
.me-block { background: var(--paper); border-radius: var(--radius); padding: var(--space-4); }
.mb-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: var(--space-3); }
.mb-head h3 { font-size: 20px; }
.link { background: none; border: none; color: var(--red); cursor: pointer; font-size: 13px; }
.mb-stat { display: flex; gap: var(--space-6); margin-bottom: var(--space-4); }
.stat .num { font-family: var(--font-serif); font-size: 32px; color: var(--red); font-weight: 600; }
.stat .lab { color: var(--rock); font-size: 13px; }
.muted { color: var(--rock); font-size: 14px; margin-bottom: var(--space-3); }
.mini-list { display: grid; gap: 8px; }
.mini-item { display: flex; justify-content: space-between; font-size: 14px; cursor: pointer; padding: 6px 0; border-bottom: 1px solid var(--line); }
.code { color: var(--rock); font-size: 12px; }
@media (max-width: 768px) { .me-grid { grid-template-columns: 1fr; } }

/* 未登录引导 */
.login-gate {
  background: var(--paper); border-radius: var(--radius); padding: var(--space-6) var(--space-4);
  text-align: center; max-width: 520px; margin: 0 auto;
}
.lg-icon {
  width: 56px; height: 56px; margin: 0 auto var(--space-3);
  border-radius: 50%; background: var(--red); color: #fff;
  display: flex; align-items: center; justify-content: center;
  font-family: var(--font-serif); font-size: 24px;
}
.login-gate h3 { font-size: 20px; margin-bottom: 8px; }
.login-gate p { color: var(--rock); font-size: 14px; line-height: 1.9; margin-bottom: var(--space-4); }
.lg-actions { display: flex; justify-content: center; }
.lg-hint { color: var(--rock); font-size: 12px; margin-top: var(--space-3); margin-bottom: 0 !important; }

/* 已登录账号卡片 */
.user-card {
  display: flex; align-items: center; gap: var(--space-3);
  background: var(--chestnut); color: var(--lime-white);
  border-radius: var(--radius); padding: var(--space-4);
  margin-bottom: var(--space-4);
}
.uc-avatar {
  width: 48px; height: 48px; border-radius: 50%; flex-shrink: 0;
  background: var(--gold); color: var(--chestnut);
  display: flex; align-items: center; justify-content: center;
  font-family: var(--font-serif); font-size: 20px;
}
.uc-info { flex: 1; min-width: 0; }
.uc-name { font-size: 17px; display: flex; align-items: center; gap: 8px; }
.uc-badge {
  font-size: 11px; padding: 1px 8px; border-radius: 2px;
  background: var(--red); color: #fff; letter-spacing: 0.05em;
}
.uc-meta { font-size: 13px; color: rgba(243,239,230,0.65); margin-top: 4px; display: flex; gap: 12px; }
.uc-role { color: var(--gold); }
.uc-actions { display: flex; gap: 8px; flex-shrink: 0; }
.small { font-size: 12px; padding: 5px 12px; }
@media (max-width: 768px) {
  .user-card { flex-wrap: wrap; }
  .uc-actions { width: 100%; }
}
</style>