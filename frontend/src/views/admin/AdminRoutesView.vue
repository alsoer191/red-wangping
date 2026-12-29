<script setup>
import { ref, onMounted } from 'vue'
import AdminLayout from '../../components/admin/AdminLayout.vue'
import { adminGetRoutes, adminUpdateRouteStops } from '../../api'
import { ElMessage } from 'element-plus'

const routes = ref([])
const loading = ref(true)
const editing = ref(null)
const saving = ref(false)

async function load() {
  loading.value = true
  try {
    const res = await adminGetRoutes()
    routes.value = res.data || []
  } finally { loading.value = false }
}

function edit(r) {
  editing.value = JSON.parse(JSON.stringify(r))
  if (!editing.value.stops) editing.value.stops = []
}

function addStop() {
  editing.value.stops.push({ name: '', stayMin: 20, spiritKeyword: '', learningGoal: '', question: '' })
}
function removeStop(i) { editing.value.stops.splice(i, 1) }

async function save() {
  saving.value = true
  try {
    await adminUpdateRouteStops(editing.value.id, {
      routeId: editing.value.id,
      stops: editing.value.stops.map((s, i) => ({ ...s, sortOrder: i + 1 })),
    })
    ElMessage.success('学习卡已保存')
    editing.value = null
    await load()
  } catch (e) { ElMessage.error('保存失败') } finally { saving.value = false }
}

onMounted(load)
</script>

<template>
  <AdminLayout>
    <h1 class="page-title">路径与学习卡</h1>
    <el-table :data="routes" v-loading="loading" border style="width: 100%">
      <el-table-column prop="code" label="编号" width="80" />
      <el-table-column prop="title" label="路径名" min-width="200" />
      <el-table-column label="时长" width="100">
        <template #default="{ row }">{{ Math.round((row.durationMin || 0) / 60 * 10) / 10 }} 小时</template>
      </el-table-column>
      <el-table-column label="站点数" width="90">
        <template #default="{ row }">{{ (row.stops || []).length }}</template>
      </el-table-column>
      <el-table-column label="步行" width="90">
        <template #default="{ row }">{{ row.walkDistanceKm }}km</template>
      </el-table-column>
      <el-table-column label="无障碍" width="90">
        <template #default="{ row }">{{ row.isAccessible ? '支持' : '—' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="140">
        <template #default="{ row }">
          <el-button size="small" @click="edit(row)">配置学习卡</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="editing" :title="editing ? '学习卡配置：' + editing.title : ''" width="860px">
      <template v-if="editing">
        <div v-for="(s, i) in editing.stops" :key="i" class="stop-edit">
          <div class="stop-head">
            <span class="stop-no">第 {{ i + 1 }} 站</span>
            <el-button size="small" type="danger" text @click="removeStop(i)">删除</el-button>
          </div>
          <el-form label-width="80px" size="small">
            <el-form-item label="站点名称"><el-input v-model="s.name" /></el-form-item>
            <el-form-item label="停留">
              <el-input-number v-model="s.stayMin" :min="5" :max="120" /> 分钟
            </el-form-item>
            <el-form-item label="精神关键词"><el-input v-model="s.spiritKeyword" /></el-form-item>
            <el-form-item label="学习目标"><el-input v-model="s.learningGoal" type="textarea" :rows="2" /></el-form-item>
            <el-form-item label="思考题"><el-input v-model="s.question" type="textarea" :rows="2" /></el-form-item>
          </el-form>
        </div>
        <el-button size="small" @click="addStop">+ 添加站点</el-button>
      </template>
      <template #footer>
        <el-button @click="editing = null">取消</el-button>
        <el-button type="danger" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </AdminLayout>
</template>

<style scoped>
.page-title { font-size: 26px; margin-bottom: 20px; }
.stop-edit { border: 1px solid var(--line); border-radius: 2px; padding: 14px; margin-bottom: 12px; background: #faf8f3; }
.stop-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.stop-no { font-weight: 600; color: var(--red); font-size: 14px; }
</style>