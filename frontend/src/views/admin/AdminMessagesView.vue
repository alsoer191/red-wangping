<script setup>
import { ref, onMounted } from 'vue'
import AdminLayout from '../../components/admin/AdminLayout.vue'
import { adminGetMessages, adminAuditMessage } from '../../api'
import { ElMessage } from 'element-plus'

const list = ref([])
const loading = ref(true)
const filter = ref('all')

const typeLabels = { flower: '献花', light: '点亮', message: '留言', correction: '纠错' }
const statusLabels = { pending: '待审核', approved: '已通过', rejected: '已驳回', hidden: '已隐藏' }

async function load() {
  loading.value = true
  try {
    const res = await adminGetMessages()
    list.value = res.data || []
  } finally { loading.value = false }
}

async function audit(row, status) {
  try {
    await adminAuditMessage(row.id, { status, auditedBy: localStorage.getItem('wp_admin_name') || 'admin' })
    ElMessage.success('已更新')
    await load()
  } catch (e) { ElMessage.error('操作失败') }
}

onMounted(load)
</script>

<template>
  <AdminLayout>
    <div class="head-row">
      <h1 class="page-title">留言与献花审核</h1>
      <el-radio-group v-model="filter" size="small">
        <el-radio-button value="all">全部</el-radio-button>
        <el-radio-button value="pending">待审核</el-radio-button>
      </el-radio-group>
    </div>
    <el-table :data="list.filter(x => filter === 'all' || x.status === 'pending')" v-loading="loading" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="类型" width="80">
        <template #default="{ row }">{{ typeLabels[row.msgType] || row.msgType }}</template>
      </el-table-column>
      <el-table-column prop="content" label="内容" min-width="260" />
      <el-table-column prop="targetName" label="对象" width="120" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag size="small" :type="row.status === 'approved' ? 'success' : row.status === 'pending' ? 'warning' : 'info'">
            {{ statusLabels[row.status] || row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="时间" width="150">
        <template #default="{ row }">{{ (row.createdAt || '').replace('T', ' ').slice(0, 16) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button size="small" type="success" @click="audit(row, 'approved')">通过</el-button>
          <el-button size="small" type="danger" @click="audit(row, 'rejected')">驳回</el-button>
          <el-button size="small" @click="audit(row, 'hidden')">隐藏</el-button>
        </template>
      </el-table-column>
    </el-table>
    <p class="rule">规则：敏感词自动标记；涉及英烈的负面/戏谑内容直接驳回。</p>
  </AdminLayout>
</template>

<style scoped>
.head-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-title { font-size: 26px; }
.rule { margin-top: 12px; color: var(--rock); font-size: 13px; }
</style>