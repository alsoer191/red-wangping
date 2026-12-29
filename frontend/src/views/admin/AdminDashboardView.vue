<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import AdminLayout from '../../components/admin/AdminLayout.vue'
import { adminAnalyticsOverview, adminGetMessages, adminGetBookings } from '../../api'

const router = useRouter()
const overview = ref({})
const pending = ref([])
const bookings = ref([])
const loading = ref(true)

onMounted(async () => {
  try {
    const [o, m, b] = await Promise.all([adminAnalyticsOverview(), adminGetMessages(), adminGetBookings()])
    overview.value = o.data || {}
    pending.value = (m.data || []).filter((x) => x.status === 'pending').slice(0, 5)
    bookings.value = (b.data || []).slice(0, 5)
  } catch (e) {} finally { loading.value = false }
})
</script>

<template>
  <AdminLayout>
    <h1 class="page-title">工作台</h1>
    <div class="stat-row">
      <div class="card"><div class="num">{{ overview.totalBookings ?? 0 }}</div><div class="lab">团队预约</div></div>
      <div class="card"><div class="num">{{ overview.userCount ?? 0 }}</div><div class="lab">注册用户</div></div>
      <div class="card"><div class="num">{{ overview.recordCount ?? 0 }}</div><div class="lab">学习记录</div></div>
      <div class="card"><div class="num">{{ overview.reportCount ?? 0 }}</div><div class="lab">学习报告</div></div>
      <div class="card"><div class="num">{{ overview.pendingMessages ?? 0 }}</div><div class="lab">待审核留言</div></div>
      <div class="card"><div class="num">{{ overview.totalStoryViews ?? 0 }}</div><div class="lab">故事阅读量</div></div>
      <div class="card"><div class="num">{{ overview.totalFlowers ?? 0 }}</div><div class="lab">云献花</div></div>
      <div class="card"><div class="num">{{ overview.totalStarsLit ?? 0 }}</div><div class="lab">点亮红星</div></div>
    </div>

    <div class="quick-row">
      <button class="btn-red" @click="router.push('/admin/stories')">新增故事</button>
      <button class="btn-ghost" @click="router.push('/admin/routes')">配置路径</button>
      <button class="btn-ghost" @click="router.push('/admin/learning')">学习记录</button>
      <button class="btn-ghost" @click="router.push('/admin/bookings')">团队预约</button>
      <button class="btn-ghost" @click="router.push('/admin/messages')">审核留言</button>
      <button class="btn-ghost" @click="router.push('/admin/analytics')">传播大屏</button>
    </div>

    <div class="two-col">
      <div class="panel">
        <h3>待审核留言</h3>
        <div v-if="pending.length === 0" class="muted">暂无待审核内容。</div>
        <div v-for="m in pending" :key="m.id" class="row-item">
          <span class="tag">{{ m.msgType }}</span>
          <span class="content">{{ m.content }}</span>
          <span class="time">{{ (m.createdAt || '').slice(5, 16) }}</span>
        </div>
      </div>
      <div class="panel">
        <div class="panel-head">
          <h3>最近预约</h3>
          <button class="link" @click="router.push('/admin/bookings')">全部预约 →</button>
        </div>
        <div v-if="bookings.length === 0" class="muted">暂无预约。</div>
        <div v-for="b in bookings" :key="b.id" class="row-item clickable" @click="router.push('/admin/bookings')">
          <span class="content">{{ b.realName || b.teamName || '申请人' }} · {{ b.contact || '' }}</span>
          <span class="time">{{ b.bookDate || '' }}</span>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<style scoped>
.page-title { font-size: 26px; margin-bottom: 20px; }
.stat-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; margin-bottom: 20px; }
.card { background: #fff; border-radius: 2px; padding: 16px; border-top: 2px solid var(--red); }
.num { font-family: var(--font-serif); font-size: 26px; color: var(--red); font-weight: 600; }
.lab { color: var(--rock); font-size: 12px; margin-top: 4px; }
.quick-row { display: flex; gap: 10px; margin-bottom: 24px; }
.two-col { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.panel { background: #fff; border-radius: 2px; padding: 18px; }
.panel h3 { font-size: 16px; margin-bottom: 12px; }
.panel-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.panel-head h3 { margin-bottom: 0; }
.link { background: none; border: none; color: var(--red); cursor: pointer; font-size: 13px; }
.clickable { cursor: pointer; }
.clickable:hover { background: #faf8f3; }
.muted { color: var(--rock); font-size: 13px; }
.row-item { display: flex; gap: 10px; align-items: center; padding: 8px 0; border-bottom: 1px solid var(--line); font-size: 13px; }
.tag { background: var(--paper); padding: 1px 8px; border-radius: 2px; font-size: 11px; color: var(--rock); }
.content { flex: 1; }
.time { color: var(--rock); font-size: 12px; }
@media (max-width: 1100px) { .stat-row { grid-template-columns: repeat(3, 1fr); } .two-col { grid-template-columns: 1fr; } }
</style>