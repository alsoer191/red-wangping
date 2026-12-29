<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { userLogin, userRegister, adminLogin } from '../api'
import { setLogin } from '../api/http'
import { refreshAuth, entryPath } from '../stores/auth'
import { ElMessage } from 'element-plus'
import siteLogo from '../assets/logo.png'

const router = useRouter()
const route = useRoute()

const mode = ref('login') // login | register
const isAdminMode = ref(false) // 是否以管理员身份（需邀请码）
const form = ref({ phone: '', password: '', inviteCode: '', nickname: '' })
const busy = ref(false)
const showPwd = ref(false)

function isValidPhone(p) {
  return /^1\d{10}$/.test(p)
}

/** 一键填入演示账号，避免账号/格式记错 */
function fillDemo(type) {
  mode.value = 'login'
  if (type === 'admin') {
    isAdminMode.value = true
    form.value.phone = '18888888888'
    form.value.password = 'admin123'
    form.value.inviteCode = 'admin'
  } else if (type === 'legacy') {
    isAdminMode.value = false
    form.value.phone = 'admin'
    form.value.password = 'admin123'
    form.value.inviteCode = ''
  } else {
    isAdminMode.value = false
    form.value.phone = '13900000000'
    form.value.password = '123456'
    form.value.inviteCode = ''
  }
}

async function submit() {
  const account = form.value.phone.trim()
  const pwd = form.value.password
  if (!account) { ElMessage.warning('请输入手机号或管理员账号'); return }
  if (!pwd) { ElMessage.warning('请输入密码'); return }

  const byPhone = isValidPhone(account)

  // 手机号走新用户体系；非手机号（如 admin/editor）走旧管理员账号
  if (!byPhone && mode.value === 'register') {
    ElMessage.warning('注册请使用 11 位手机号')
    return
  }
  if (byPhone && pwd.length < 6) { ElMessage.warning('密码至少 6 位'); return }
  if (mode.value === 'register') {
    if (!form.value.nickname.trim()) { form.value.nickname = '研学者' }
  }
  if (byPhone && isAdminMode.value && mode.value === 'register' && form.value.inviteCode.trim() !== 'admin') {
    ElMessage.warning('管理员邀请码不正确')
    return
  }

  busy.value = true
  try {
    if (mode.value === 'login') {
      if (byPhone) {
        const res = await userLogin({
          phone: account,
          password: pwd,
          inviteCode: isAdminMode.value ? form.value.inviteCode : undefined,
        })
        const d = res.data
        setLogin({ token: d.token, phone: d.phone, role: d.role, nickname: d.nickname })
        ElMessage.success('登录成功，欢迎回来！')
      } else {
        // 管理员用户名登录（兼容旧的 admin / editor / auditor 账号）
        const res = await adminLogin({ username: account, password: pwd })
        const d = res.data
        setLogin({ token: d.token, phone: d.username, role: d.role || 'admin', nickname: d.displayName || d.username })
        ElMessage.success('管理员登录成功')
      }
      goAfterLogin()
    } else {
      const res = await userRegister({
        phone: account,
        password: pwd,
        nickname: form.value.nickname.trim(),
        inviteCode: isAdminMode.value ? form.value.inviteCode : undefined,
      })
      const d = res.data
      setLogin({ token: d.token, phone: d.phone, role: d.role, nickname: d.nickname })
      ElMessage.success('注册成功，已自动登录')
      goAfterLogin()
    }
  } catch (e) {
    const data = e?.response?.data
    const status = e?.response?.status
    if (data?.needInvite && !isAdminMode.value) {
      isAdminMode.value = true
      ElMessage.warning('该账号是管理员，请补填邀请码（admin）')
    } else if (status === 401) {
      ElMessage.error(data?.message || '账号或密码错误')
    } else if (status === 400) {
      ElMessage.error(data?.message || '提交的信息有误')
    } else if (!e?.response) {
      ElMessage.error('无法连接服务，请确认后端已启动（:8080）')
    } else {
      ElMessage.error(data?.message || `操作失败（${status || '未知'}）`)
    }
  } finally {
    busy.value = false
  }
}

function goAfterLogin() {
  refreshAuth()
  const redirect = route.query.redirect
  if (redirect) router.push(String(redirect))
  else router.push(entryPath())
}
</script>

<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="brand-row">
        <img class="brand-logo" :src="siteLogo" alt="红韵王坪" />
        <span class="brand">红韵王坪</span>
      </div>
      <p class="slogan">让每一个故事，被听见</p>

      <div class="mode-tabs">
        <button class="mode-tab" :class="{ on: mode === 'login' }" @click="mode = 'login'">登录</button>
        <button class="mode-tab" :class="{ on: mode === 'register' }" @click="mode = 'register'">注册</button>
      </div>

      <el-form @submit.prevent="submit">
        <el-form-item>
          <el-input
            v-model="form.phone"
            size="large"
            :placeholder="mode === 'register' ? '手机号（11 位）' : '手机号，或管理员账号（如 admin）'"
            :maxlength="mode === 'register' ? 11 : 32"
            clearable
          />
        </el-form-item>

        <el-form-item v-if="mode === 'register'">
          <el-input v-model="form.nickname" size="large" placeholder="昵称（选填）" maxlength="20" clearable />
        </el-form-item>

        <el-form-item>
          <el-input
            v-model="form.password"
            size="large"
            :type="showPwd ? 'text' : 'password'"
            placeholder="密码"
            show-password
            @keyup.enter="submit"
          />
        </el-form-item>

        <!-- 管理员邀请码 -->
        <el-checkbox v-model="isAdminMode" class="admin-toggle">
          以管理员身份{{ mode === 'login' ? '登录' : '注册' }}（需邀请码）
        </el-checkbox>
        <el-form-item v-if="isAdminMode" class="invite-item">
          <el-input v-model="form.inviteCode" size="large" placeholder="请输入管理员邀请码（admin）" clearable />
        </el-form-item>

        <button class="btn-red submit-btn" type="button" :disabled="busy" @click="submit">
          {{ busy ? '请稍候…' : (mode === 'register' ? '注册并登录' : '登 录') }}
        </button>
      </el-form>

      <p class="hint">没有账号？注册页用 11 位手机号即可。演示账号可一键填入：</p>
      <div class="quick-fill">
        <button class="qf-btn" @click="fillDemo('user')">普通用户</button>
        <button class="qf-btn" @click="fillDemo('admin')">管理员</button>
        <button class="qf-btn" @click="fillDemo('legacy')">admin 账号</button>
      </div>
      <p class="back-link"><a href="javascript:void(0)" @click="router.push('/')">← 返回首页</a></p>
    </div>
  </div>
</template>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex; align-items: center; justify-content: center;
  background: radial-gradient(circle at 50% 28%, #241a17 0%, var(--chestnut) 55%, var(--ink) 100%);
  padding: 24px;
}
.auth-card {
  width: 400px; max-width: 100%;
  background: var(--lime-white); border-radius: 4px; padding: var(--space-6);
}
.brand-row { display: flex; align-items: center; justify-content: center; gap: 10px; }
.brand { font-family: var(--font-serif); font-size: 24px; letter-spacing: 0.1em; color: var(--red); }
.motif-stele { height: 1.5em; }
.brand-logo { height: 42px; width: auto; display: block; }
.slogan { text-align: center; color: var(--rock); font-size: 13px; margin: 8px 0 var(--space-5); letter-spacing: 0.05em; }

.mode-tabs { display: flex; border-bottom: 1px solid var(--line); margin-bottom: var(--space-4); }
.mode-tab {
  flex: 1; background: none; border: none; border-bottom: 2px solid transparent;
  padding: 10px 0; font-size: 16px; color: var(--rock); cursor: pointer;
}
.mode-tab.on { color: var(--red); font-weight: 600; border-bottom-color: var(--red); }

.admin-toggle { margin-bottom: 12px; display: flex; width: 100%; }
.invite-item { margin-bottom: 8px; }
.submit-btn { width: 100%; padding: 13px; font-size: 16px; margin-top: 4px; }
.hint { color: var(--rock); font-size: 12px; margin-top: var(--space-3); line-height: 1.8; }
.quick-fill { display: flex; gap: 8px; margin-top: 8px; }
.qf-btn {
  flex: 1; background: var(--paper); border: 1px dashed var(--rock);
  color: var(--text-main); font-size: 12px; padding: 7px 0;
  border-radius: var(--radius-btn); cursor: pointer;
}
.qf-btn:hover { border-color: var(--red); color: var(--red); }
.back-link { text-align: center; margin-top: var(--space-3); font-size: 13px; }
.back-link a { color: var(--red); }
</style>