<script setup>
import { ref, onMounted } from 'vue'
import AdminLayout from '../../components/admin/AdminLayout.vue'
import { adminGetSettings, adminUpdateSettings } from '../../api'
import { ElMessage } from 'element-plus'

const settings = ref({})
const loading = ref(true)
const saving = ref(false)

const fields = [
  { key: 'site_title', label: '站点标题' },
  { key: 'site_slogan', label: '站点主张' },
  { key: 'site_subtitle', label: '副说明' },
  { key: 'hero_eyebrow', label: '首页眉标' },
  { key: 'open_time', label: '开放时间' },
  { key: 'contact', label: '联系方式' },
]

async function load() {
  loading.value = true
  try {
    const res = await adminGetSettings()
    settings.value = res.data || {}
  } finally { loading.value = false }
}

async function save() {
  saving.value = true
  try {
    await adminUpdateSettings(settings.value)
    ElMessage.success('已保存')
  } catch (e) { ElMessage.error('保存失败') } finally { saving.value = false }
}

onMounted(load)
</script>

<template>
  <AdminLayout>
    <h1 class="page-title">站点配置与权限</h1>
    <div class="two-col">
      <div class="panel">
        <h3>站点文案</h3>
        <el-form label-width="100px" v-loading="loading">
          <el-form-item v-for="f in fields" :key="f.key" :label="f.label">
            <el-input v-model="settings[f.key]" />
          </el-form-item>
        </el-form>
        <button class="btn-red" :loading="saving" @click="save">保存配置</button>
      </div>

      <div class="panel">
        <h3>首页数字</h3>
        <div class="num-list">
          <div class="num-row"><span>烈士总数</span><strong>25048</strong></div>
          <div class="num-row"><span>无名烈士</span><strong>17225</strong></div>
          <div class="num-row"><span>有名烈士</span><strong>7823</strong></div>
          <div class="num-row"><span>千秋大道台阶</span><strong>341</strong></div>
        </div>
        <p class="note">数字与史料须保持一致，引用时注明日期。</p>

        <h3 style="margin-top: 24px">管理员账号与角色</h3>
        <div class="role-list">
          <div class="role-row"><span>超级管理员</span><em>super</em></div>
          <div class="role-row"><span>内容编辑</span><em>editor</em></div>
          <div class="role-row"><span>审核员</span><em>auditor</em></div>
          <div class="role-row"><span>路径编辑</span><em>route_editor</em></div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<style scoped>
.page-title { font-size: 26px; margin-bottom: 20px; }
.two-col { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.panel { background: #fff; border-radius: 2px; padding: 20px; }
.panel h3 { font-size: 16px; margin-bottom: 14px; }
.num-list { display: grid; gap: 10px; }
.num-row { display: flex; justify-content: space-between; font-size: 14px; border-bottom: 1px solid var(--line); padding-bottom: 8px; }
.num-row strong { color: var(--red); font-family: var(--font-serif); }
.note { color: var(--rock); font-size: 12px; margin-top: 12px; }
.role-list { display: grid; gap: 8px; }
.role-row { display: flex; justify-content: space-between; font-size: 14px; }
.role-row em { color: var(--rock); font-style: normal; font-size: 12px; }
@media (max-width: 1100px) { .two-col { grid-template-columns: 1fr; } }
</style>