<script setup>
import { ref, onMounted } from 'vue'
import AdminLayout from '../../components/admin/AdminLayout.vue'
import { adminGetMartyrs, adminUpdateMartyr, adminDeleteMartyr } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([])
const loading = ref(true)
const q = ref('')
const editing = ref(null)
const saving = ref(false)

async function load() {
  loading.value = true
  try {
    const res = await adminGetMartyrs({ q: q.value || undefined, size: 200 })
    list.value = res.data?.data || res.data || []
  } finally { loading.value = false }
}

async function save() {
  if (!editing.value) return
  // 姓名约束：2~5 个汉字
  const nm = (editing.value.name || '').trim()
  if (!nm) { ElMessage.warning('姓名必填'); return }
  if (!nm.includes('无名') && !/^[\u4e00-\u9fa5]{2,5}$/.test(nm)) {
    ElMessage.warning('姓名必须是 2 到 5 个汉字（不能含字母、数字、空格或标点）')
    return
  }
  editing.value.name = nm
  saving.value = true
  try {
    await adminUpdateMartyr(editing.value.id, editing.value)
    ElMessage.success('已保存')
    editing.value = null
    await load()
  } catch (e) { ElMessage.error(e?.response?.data?.message || '保存失败') } finally { saving.value = false }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm('确定删除该烈士记录吗？', '提示', { type: 'warning' })
    await adminDeleteMartyr(row.id)
    ElMessage.success('已删除')
    await load()
  } catch (e) {}
}

onMounted(load)
</script>

<template>
  <AdminLayout>
    <div class="head-row">
      <h1 class="page-title">烈士史料</h1>
      <div class="tools">
        <el-input v-model="q" placeholder="搜索姓名/籍贯/部队" style="width: 240px" clearable @keyup.enter="load" />
        <button class="btn-ghost" @click="load">检索</button>
      </div>
    </div>
    <el-table :data="list" v-loading="loading" border style="width: 100%" height="560">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="姓名" width="110" />
      <el-table-column label="生卒" width="110">
        <template #default="{ row }">{{ row.birthYear || '?' }}–{{ row.deathYear || '?' }}</template>
      </el-table-column>
      <el-table-column prop="nativePlace" label="籍贯" min-width="140" />
      <el-table-column prop="unit" label="部队" min-width="140" />
      <el-table-column prop="cemeteryArea" label="墓区" width="150" />
      <el-table-column label="授权" width="100">
        <template #default="{ row }">{{ row.authorization }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">{{ row.status }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="editing = { ...row }">编辑</el-button>
          <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <p class="rule">规则：source 必填；未授权不可公开；批量导入需先校验重名与空缺字段。</p>

    <el-dialog v-model="editing" :title="editing ? '编辑：' + editing.name : ''" width="700px">
      <template v-if="editing">
        <el-form label-width="90px">
          <el-form-item label="姓名"><el-input v-model="editing.name" /></el-form-item>
          <el-form-item label="籍贯"><el-input v-model="editing.nativePlace" /></el-form-item>
          <el-form-item label="部队"><el-input v-model="editing.unit" /></el-form-item>
          <el-form-item label="墓区"><el-input v-model="editing.cemeteryArea" /></el-form-item>
          <el-form-item label="碑文"><el-input v-model="editing.epitaph" type="textarea" :rows="2" /></el-form-item>
          <el-form-item label="生平"><el-input v-model="editing.bio" type="textarea" :rows="3" /></el-form-item>
          <el-form-item label="史料来源"><el-input v-model="editing.sources" type="textarea" :rows="2" /></el-form-item>
          <el-form-item label="授权状态">
            <el-select v-model="editing.authorization" style="width:100%">
              <el-option label="已授权" value="authorized" />
              <el-option label="待核" value="pending" />
              <el-option label="受限" value="restricted" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="editing.status" style="width:100%">
              <el-option label="草稿" value="draft" />
              <el-option label="已发布" value="published" />
              <el-option label="已下架" value="offline" />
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