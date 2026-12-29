<script setup>
import { ref, onMounted, computed } from 'vue'
import AdminLayout from '../../components/admin/AdminLayout.vue'
import { adminGetBookings, adminUpdateBooking } from '../../api'
import { ElMessage } from 'element-plus'

const list = ref([])
const loading = ref(true)
const detail = ref(null)
const q = ref('')

const statusLabels = { pending: '待确认', confirmed: '已确认', done: '已完成', cancelled: '已取消' }

const shown = computed(() => {
  const kw = q.value.trim()
  if (!kw) return list.value
  return list.value.filter((b) =>
    (b.realName || '').includes(kw) || (b.contact || '').includes(kw) ||
    (b.teamName || '').includes(kw) || (b.routeTitle || '').includes(kw))
})

async function load() {
  loading.value = true
  try {
    const res = await adminGetBookings()
    list.value = res.data || []
  } catch (e) { list.value = [] } finally { loading.value = false }
}

function open(row) { detail.value = { ...row } }

async function setStatus(status) {
  if (!detail.value) return
  try {
    await adminUpdateBooking(detail.value.id, { status })
    detail.value.status = status
    ElMessage.success('已更新为：' + (statusLabels[status] || status))
    await load()
  } catch (e) { ElMessage.error('更新失败') }
}

onMounted(load)
</script>

<template>
  <AdminLayout>
    <div class="head-row">
      <h1 class="page-title">团队预约</h1>
      <el-input v-model="q" placeholder="搜索姓名 / 手机号 / 团队" style="width: 260px" clearable />
    </div>

    <el-table :data="shown" v-loading="loading" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="realName" label="申请人" width="120" />
      <el-table-column prop="contact" label="联系电话" width="140" />
      <el-table-column prop="teamName" label="团队名称" min-width="180" show-overflow-tooltip />
      <el-table-column prop="bookDate" label="到访日期" width="130" />
      <el-table-column prop="groupSize" label="人数" width="110" />
      <el-table-column prop="routeTitle" label="预约路径" min-width="160" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag size="small" :type="row.status === 'confirmed' ? 'success' : row.status === 'pending' ? 'warning' : 'info'">
            {{ statusLabels[row.status] || row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="110">
        <template #default="{ row }">
          <el-button size="small" @click="open(row)">查看详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <p class="rule">预约需登录并填写真实姓名与手机号，个人信息仅用于联络，不公开展示。</p>

    <!-- 申请人详情 -->
    <el-dialog v-model="detail" title="预约详情" width="520px">
      <template v-if="detail">
        <div class="detail-grid">
          <div class="kv"><label>申请人</label><span>{{ detail.realName || '—' }}</span></div>
          <div class="kv"><label>联系电话</label><span>{{ detail.contact || '—' }}</span></div>
          <div class="kv"><label>团队名称</label><span>{{ detail.teamName || '—' }}</span></div>
          <div class="kv"><label>到访日期</label><span>{{ detail.bookDate || '—' }}</span></div>
          <div class="kv"><label>团队人数</label><span>{{ detail.groupSize || '—' }}</span></div>
          <div class="kv"><label>预约路径</label><span>{{ detail.routeTitle || '—' }}</span></div>
          <div class="kv full"><label>备注</label><span>{{ detail.remark || '—' }}</span></div>
          <div class="kv full"><label>提交时间</label><span>{{ (detail.createdAt || '').replace('T', ' ').slice(0, 16) }}</span></div>
        </div>
        <div class="ops">
          <span class="ops-label">状态：</span>
          <el-button size="small" type="success" @click="setStatus('confirmed')">确认</el-button>
          <el-button size="small" @click="setStatus('done')">已完成</el-button>
          <el-button size="small" type="danger" @click="setStatus('cancelled')">取消</el-button>
        </div>
      </template>
      <template #footer>
        <el-button @click="detail = null">关闭</el-button>
      </template>
    </el-dialog>
  </AdminLayout>
</template>

<style scoped>
.head-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; gap: 12px; flex-wrap: wrap; }
.page-title { font-size: 26px; }
.rule { margin-top: 12px; color: var(--rock); font-size: 13px; }
.detail-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px 20px; }
.kv { display: flex; gap: 10px; font-size: 14px; }
.kv.full { grid-column: 1 / -1; }
.kv label { color: var(--rock); width: 76px; flex-shrink: 0; }
.ops { margin-top: 20px; padding-top: 14px; border-top: 1px solid var(--line); display: flex; align-items: center; gap: 8px; }
.ops-label { color: var(--rock); font-size: 13px; }
</style>