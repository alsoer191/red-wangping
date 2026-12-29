<script setup>
import { ref, onMounted, computed } from 'vue'
import AdminLayout from '../../components/admin/AdminLayout.vue'
import { adminGetLearningRecords, adminGetUsers } from '../../api'

const records = ref([])
const users = ref([])
const loading = ref(true)
const filter = ref('all')
const q = ref('')

// 手机号 → 昵称映射，便于识别提交人
const userMap = computed(() => {
  const m = {}
  users.value.forEach((u) => { m[u.phone] = u.nickname || u.phone })
  return m
})

const shown = computed(() => {
  let list = records.value
  if (filter.value !== 'all') list = list.filter((r) => r.recordType === filter.value)
  const kw = q.value.trim()
  if (kw) list = list.filter((r) => (r.content || '').includes(kw) || (r.userKey || '').includes(kw) || (r.stopName || '').includes(kw))
  return list
})

const stats = computed(() => ({
  total: records.value.length,
  excerpt: records.value.filter((r) => r.recordType === 'excerpt').length,
  note: records.value.filter((r) => r.recordType === 'note').length,
  users: new Set(records.value.map((r) => r.userKey)).size,
}))

async function load() {
  loading.value = true
  try {
    const [r, u] = await Promise.all([adminGetLearningRecords(), adminGetUsers()])
    records.value = r.data || []
    users.value = u.data || []
  } catch (e) {
    records.value = []
  } finally { loading.value = false }
}

function fmt(s) { return (s || '').replace('T', ' ').slice(0, 16) }
function typeLabel(t) { return t === 'excerpt' ? '摘录' : t === 'note' ? '心得' : t }

onMounted(load)
</script>

<template>
  <AdminLayout>
    <div class="head-row">
      <h1 class="page-title">学习记录</h1>
      <div class="tools">
        <el-input v-model="q" placeholder="搜索内容 / 手机号 / 站点" style="width: 240px" clearable />
        <el-radio-group v-model="filter" size="small">
          <el-radio-button value="all">全部</el-radio-button>
          <el-radio-button value="excerpt">摘录</el-radio-button>
          <el-radio-button value="note">心得</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <div class="stat-row">
      <div class="card"><div class="num">{{ stats.total }}</div><div class="lab">学习记录总数</div></div>
      <div class="card"><div class="num">{{ stats.excerpt }}</div><div class="lab">摘录</div></div>
      <div class="card"><div class="num">{{ stats.note }}</div><div class="lab">心得</div></div>
      <div class="card"><div class="num">{{ stats.users }}</div><div class="lab">参与用户数</div></div>
    </div>

    <el-table :data="shown" v-loading="loading" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="提交人" width="180">
        <template #default="{ row }">
          <div class="who">
            {{ userMap[row.userKey] || row.userKey || '游客' }}
            <span class="phone">{{ row.userKey }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="stopName" label="站点 / 学习卡" width="180" />
      <el-table-column label="类型" width="90">
        <template #default="{ row }"><el-tag size="small" :type="row.recordType === 'note' ? 'warning' : 'info'">{{ typeLabel(row.recordType) }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
      <el-table-column label="时间" width="160">
        <template #default="{ row }">{{ fmt(row.createdAt) }}</template>
      </el-table-column>
    </el-table>

    <p class="rule">数据来源：用户在学习卡中提交的摘录与心得（需登录）。</p>
  </AdminLayout>
</template>

<style scoped>
.head-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; gap: 12px; flex-wrap: wrap; }
.page-title { font-size: 26px; }
.tools { display: flex; gap: 10px; align-items: center; flex-wrap: wrap; }
.stat-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; margin-bottom: 18px; }
.card { background: #fff; border-radius: 2px; padding: 16px; border-top: 2px solid var(--red); }
.num { font-family: var(--font-serif); font-size: 26px; color: var(--red); font-weight: 600; }
.lab { color: var(--rock); font-size: 12px; margin-top: 4px; }
.who { font-size: 13px; }
.phone { display: block; color: var(--rock); font-size: 11px; }
.rule { margin-top: 12px; color: var(--rock); font-size: 13px; }
</style>