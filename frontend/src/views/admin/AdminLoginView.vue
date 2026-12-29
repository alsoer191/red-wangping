<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { adminLogin } from '../../api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const form = ref({ username: 'admin', password: 'admin123' })
const loading = ref(false)

async function onLogin() {
  loading.value = true
  try {
    const res = await adminLogin(form.value)
    localStorage.setItem('wp_admin_token', res.data.token)
    localStorage.setItem('wp_admin_name', res.data.displayName || res.data.username)
    ElMessage.success('登录成功')
    router.push('/admin/dashboard')
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '用户名或密码错误')
  } finally { loading.value = false }
}
</script>

<template>
  <div class="login-page">
    <div class="login-card">
      <div class="brand">红韵王坪 · 后台</div>
      <p class="sub">内容治理 · 传播数据</p>
      <el-form @submit.prevent="onLogin">
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password @keyup.enter="onLogin" />
        </el-form-item>
        <button class="btn-red login-btn" type="button" :disabled="loading" @click="onLogin">
          {{ loading ? '登录中…' : '登录' }}
        </button>
      </el-form>
      <p class="hint">演示账号：admin / admin123</p>
      <p class="back"><a href="javascript:void(0)" @click="router.push('/')">← 返回网站首页</a></p>
    </div>
  </div>
</template>

<style scoped>
.login-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: radial-gradient(circle at 50% 30%, #241a17, var(--ink)); }
.login-card { width: 380px; background: var(--lime-white); padding: var(--space-6); border-radius: 4px; }
.brand { font-family: var(--font-serif); font-size: 22px; color: var(--red); text-align: center; letter-spacing: 0.1em; }
.sub { text-align: center; color: var(--rock); font-size: 13px; margin: 8px 0 var(--space-5); }
.login-btn { width: 100%; padding: 12px; }
.hint { text-align: center; color: var(--rock); font-size: 12px; margin-top: var(--space-3); }
.back { text-align: center; margin-top: var(--space-3); font-size: 13px; }
.back a { color: var(--red); }
</style>