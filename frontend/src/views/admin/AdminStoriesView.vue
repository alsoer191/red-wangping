<script setup>
import { ref, onMounted } from 'vue'
import AdminLayout from '../../components/admin/AdminLayout.vue'
import { adminGetStories, adminUpdateStory, adminDeleteStory } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([])
const loading = ref(true)
const q = ref('')
const editing = ref(null)
const saving = ref(false)

const typeLabels = { martyr: '英烈', battle: '战斗', civilian: '军民', keeper: '守墓', village: '村庄' }
const statusLabels = { draft: '草稿', reviewing: '审核中', published: '已发布', offline: '已下架' }

async function load() {
  loading.value = true
  try {
    const res = await adminGetStories({ q: q.value || undefined, size: 100 })
    list.value = res.data?.data || res.data || []
  } finally { loading.value = false }
}

async function save() {
  if (!editing.value) return
  saving.value = true
  try {
    await adminUpdateStory(editing.value.id, editing.value)
    ElMessage.success('已保存')
    editing.value = null
    await load()
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '保存失败')
  } finally { saving.value = false }
}

async function toggleStatus(row) {
  try {
    await adminUpdateStory(row.id, { ...row, status: row.status === 'published' ? 'offline' : 'published' })
    ElMessage.success(row.status === 'published' ? '已下架' : '已发布')
    await load()
  } catch (e) { ElMessage.error('操作失败') }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm('确定删除该故事吗？', '提示', { type: 'warning' })
    await adminDeleteStory(row.id)
    ElMessage.success('已删除')
    await load()
  } catch (e) {}
}

onMounted(load)
</script>

<template>
  <AdminLayout>
    <div class="head-row">
      <h1 class="page-title">故事与史料</h1>
      <div class="tools">
        <el-input v-model="q" placeholder="搜索标题" style="width: 220px" clearable @keyup.enter="load" />
        <button class="btn-ghost" @click="load">检索</button>
      </div>
    </div>

    <el-table :data="list" v-loading="loading" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="标题" min-width="200" />
      <el-table-column label="类型" width="90">
        <template #default="{ row }">{{ typeLabels[row.type] || row.type }}</template>
      </el-table-column>
      <el-table-column label="授权" width="100">
        <template #default="{ row }">{{ row.authorization }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'published' ? 'success' : 'info'" size="small">{{ statusLabels[row.status] || row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="viewCount" label="阅读" width="90" />
      <el-table-column label="操作" width="240">
        <template #default="{ row }">
          <el-button size="small" @click="editing = { ...row }">编辑</el-button>
          <el-button size="small" :type="row.status === 'published' ? 'warning' : 'success'" @click="toggleStatus(row)">
            {{ row.status === 'published' ? '下架' : '发布' }}
          </el-button>
          <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <p class="rule">规则：source 必填；authorization 为「未授权」时不可公开展示。</p>

    <el-dialog v-model="editing" :title="editing ? '编辑：' + editing.title : ''" width="720px">
      <template v-if="editing">
        <el-form label-width="90px">
          <el-form-item label="标题"><el-input v-model="editing.title" /></el-form-item>
          <el-form-item label="类型">
            <el-select v-model="editing.type" style="width:100%">
              <el-option v-for="(v, k) in typeLabels" :key="k" :label="v" :value="k" />
            </el-select>
          </el-form-item>
          <el-form-item label="摘要"><el-input v-model="editing.summary" type="textarea" :rows="2" /></el-form-item>
          <el-form-item label="正文"><el-input v-model="editing.content" type="textarea" :rows="6" /></el-form-item>
          <el-form-item label="史料来源"><el-input v-model="editing.sources" type="textarea" :rows="2" placeholder='JSON，如 [{"title":"..."}]' /></el-form-item>
          <el-form-item label="授权状态">
            <el-select v-model="editing.authorization" style="width:100%">
              <el-option label="已授权" value="authorized" />
              <el-option label="待核" value="pending" />
              <el-option label="受限" value="restricted" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="editing.status" style="width:100%">
              <el-option v-for="(v, k) in statusLabels" :key="k" :label="v" :value="k" />
            </el-select>
          </el-form-item>
        </el-form>
      </template>
      <template #footer>
        <el-button @click="editing = null">取消</el-button>
        <el-button type="danger" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </AdminLayout>
</template>

<style scoped>
.head-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-title { font-size: 26px; }
.tools { display: flex; gap: 8px; }
.rule { margin-top: 12px; color: var(--rock); font-size: 13px; }
</style>