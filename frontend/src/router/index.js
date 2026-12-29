import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'home', component: () => import('../views/HomeView.vue'), meta: { transparentHeader: true } },
  { path: '/stories', name: 'stories', component: () => import('../views/StoriesView.vue') },
  { path: '/stories/:id', name: 'story-detail', component: () => import('../views/StoryDetailView.vue') },
  { path: '/memorial', name: 'memorial', component: () => import('../views/MemorialView.vue') },
  { path: '/memorial/wall', name: 'wall', component: () => import('../views/NameWallView.vue') },
  { path: '/memorial/martyr/:id', name: 'martyr-detail', component: () => import('../views/MartyrDetailView.vue') },
  { path: '/memorial/unknown', name: 'unknown', component: () => import('../views/UnknownMemorialView.vue') },
  { path: '/memorial/hall', name: 'hall', component: () => import('../views/HallView.vue') },
  { path: '/exhibitions', name: 'exhibitions', component: () => import('../views/ExhibitionsView.vue') },
  { path: '/exhibitions/:id', name: 'exhibition-detail', component: () => import('../views/ExhibitionDetailView.vue') },
  { path: '/ai', name: 'ai', component: () => import('../views/AIView.vue') },
  { path: '/routes', name: 'routes', component: () => import('../views/RoutesView.vue') },
  { path: '/routes/planner', name: 'planner', component: () => import('../views/PlannerView.vue') },
  { path: '/routes/:id', name: 'route-detail', component: () => import('../views/RouteDetailView.vue') },
  { path: '/routes/:id/cards/:stopId', name: 'learning-card', component: () => import('../views/LearningCardView.vue') },
  { path: '/study/card/:key', name: 'hall-card', component: () => import('../views/HallCardView.vue') },
  { path: '/study/record', name: 'study-record', component: () => import('../views/StudyRecordView.vue') },
  { path: '/study/report/:code', name: 'study-report', component: () => import('../views/StudyReportView.vue') },
  { path: '/share/:cardId', name: 'share-card', component: () => import('../views/ShareCardView.vue') },
  { path: '/me', name: 'me', component: () => import('../views/MeView.vue') },
  { path: '/login', name: 'login', component: () => import('../views/LoginView.vue') },
  { path: '/about', name: 'about', component: () => import('../views/AboutView.vue') },

  // 管理端
  { path: '/admin/login', name: 'admin-login', component: () => import('../views/admin/AdminLoginView.vue') },
  { path: '/admin/dashboard', name: 'admin-dashboard', component: () => import('../views/admin/AdminDashboardView.vue') },
  { path: '/admin/stories', name: 'admin-stories', component: () => import('../views/admin/AdminStoriesView.vue') },
  { path: '/admin/martyrs', name: 'admin-martyrs', component: () => import('../views/admin/AdminMartyrsView.vue') },
  { path: '/admin/routes', name: 'admin-routes', component: () => import('../views/admin/AdminRoutesView.vue') },
  { path: '/admin/messages', name: 'admin-messages', component: () => import('../views/admin/AdminMessagesView.vue') },
  { path: '/admin/learning', name: 'admin-learning', component: () => import('../views/admin/AdminLearningView.vue') },
  { path: '/admin/bookings', name: 'admin-bookings', component: () => import('../views/admin/AdminBookingsView.vue') },
  { path: '/admin/analytics', name: 'admin-analytics', component: () => import('../views/admin/AdminAnalyticsView.vue') },
  { path: '/admin/settings', name: 'admin-settings', component: () => import('../views/admin/AdminSettingsView.vue') },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    return { top: 0 }
  },
})

// 路由守卫：游客可自由浏览；管理端页面需管理员身份
router.beforeEach((to) => {
  const loggedIn = Boolean(localStorage.getItem('wp_token') && localStorage.getItem('wp_login_phone'))
  const role = localStorage.getItem('wp_user_role') || ''
  const isAdminRole = role && role !== 'user'
  const entry = isAdminRole ? '/admin/dashboard' : '/me'

  // 已登录再访问登录页/旧管理登录页 → 直接进入各自后台（免重复登录）
  if (to.path === '/login' || to.path === '/admin/login') {
    if (loggedIn) return { path: entry }
    if (to.path === '/admin/login') return { path: '/login' }
    return true
  }

  // 管理端页面需要管理员身份，否则引导登录
  if (to.path.startsWith('/admin') && !isAdminRole) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  return true
})

export default router