import axios from 'axios'

const http = axios.create({
  baseURL: '/api',
  timeout: 60000,
})

// —— 登录态管理 ——
const TOKEN_KEY = 'wp_token'
const USER_KEY = 'wp_login_phone'
const USER_ROLE = 'wp_user_role'
const USER_NICK = 'wp_user_nick'

function getUserKey() {
  const logged = localStorage.getItem(USER_KEY)
  if (logged) return logged
  let k = localStorage.getItem('wp_user_key')
  if (!k) {
    k = 'guest-' + Math.random().toString(36).slice(2, 10)
    localStorage.setItem('wp_user_key', k)
  }
  return k
}

function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

function isLoggedIn() {
  return Boolean(localStorage.getItem(TOKEN_KEY) && localStorage.getItem(USER_KEY))
}

function isAdmin() {
  const role = localStorage.getItem(USER_ROLE)
  return role && role !== 'user'
}

// 登录成功后写入登录态（phone 同时作为业务 userKey）
function setLogin({ token, phone, role, nickname }) {
  localStorage.setItem(TOKEN_KEY, token || '')
  localStorage.setItem(USER_KEY, phone || '')
  localStorage.setItem(USER_ROLE, role || 'user')
  localStorage.setItem(USER_NICK, nickname || phone || '')
}

function logoutUser() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
  localStorage.removeItem(USER_ROLE)
  localStorage.removeItem(USER_NICK)
}

http.interceptors.request.use((config) => {
  const token = getToken()
  if (token) config.headers.Authorization = 'Bearer ' + token
  const userKey = getUserKey()
  if (config.method === 'post' || config.method === 'put') {
    config.data = { ...(config.data || {}), userKey }
  }
  return config
})

export default http
export { getUserKey, getToken, isLoggedIn, isAdmin, setLogin, logoutUser }