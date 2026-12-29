import { reactive } from 'vue'
import { isLoggedIn, isAdmin, logoutUser } from '../api/http'

/**
 * 全局响应式登录态。
 * 数据源仍是 localStorage（持久化，刷新无需重登），
 * 这里只是包一层 reactive，让各组件能即时响应登录/退出。
 */
export const auth = reactive({
  loggedIn: isLoggedIn(),
  isAdmin: isAdmin(),
  phone: localStorage.getItem('wp_login_phone') || '',
  nick: localStorage.getItem('wp_user_nick') || '',
  role: localStorage.getItem('wp_user_role') || '',
})

export function refreshAuth() {
  auth.loggedIn = isLoggedIn()
  auth.isAdmin = isAdmin()
  auth.phone = localStorage.getItem('wp_login_phone') || ''
  auth.nick = localStorage.getItem('wp_user_nick') || ''
  auth.role = localStorage.getItem('wp_user_role') || ''
}

/** 登录态生效后的分流入口：管理员进后台，普通用户进个人中心 */
export function entryPath() {
  return auth.isAdmin ? '/admin/dashboard' : '/me'
}

export function roleLabel() {
  return auth.role === 'super' ? '超级管理员' : auth.role === 'admin' ? '管理员' : '研学者'
}

export function signOut() {
  logoutUser()
  refreshAuth()
}
