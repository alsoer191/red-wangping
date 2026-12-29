import http, { getUserKey } from './http'

// 用户认证（手机号+密码登录；管理员需邀请码）
export const userLogin = (data) => http.post('/user/login', data)
export const userRegister = (data) => http.post('/user/register', data)
export const getMe = (phone) => http.get('/user/me', { params: { phone } })
export const userExists = (phone) => http.get('/user/exists', { params: { phone } })

// 首页
export const getHomeStats = () => http.get('/home/stats')
export const getLandmarks = () => http.get('/landmarks')

// 故事
export const getStories = (params) => http.get('/stories', { params })
export const getStory = (id) => http.get(`/stories/${id}`)
export const getStoryRelated = (id) => http.get(`/stories/${id}/related`)

// 烈士
export const getMartyrs = (params) => http.get('/martyrs', { params })
export const getMartyr = (id) => http.get(`/martyrs/${id}`)
export const getMartyrInitials = () => http.get('/martyrs/initials')

// 无名 / 纪念
export const getUnknownStats = () => http.get('/unknown/stats', { params: { userKey: getUserKey() } })
export const getApprovedMessages = () => http.get('/messages/approved')
export const submitMessage = (data) => http.post('/messages', data)

// AI 讲述人（支持多轮上下文）
export const aiChat = (question, history) => http.post('/ai/chat', { question, history: history || [] })

// 路径
export const getRoutes = () => http.get('/routes')
export const getRoute = (id) => http.get(`/routes/${id}`)
export const planRoute = (data) => http.post('/routes/plan', data)
export const getLearningCard = (routeId, stopId, audience) =>
  http.get(`/routes/${routeId}/cards/${stopId}`, { params: { audience } })

// 学习
export const getMyRecords = () => http.get('/learning/records', { params: { userKey: getUserKey() } })
export const addLearningRecord = (data) => http.post('/learning/records', data)
export const generateReport = (data) => http.post('/learning/reports', data)
export const getReport = (code) => http.get(`/learning/reports/${code}`)

// 线上展
export const getExhibitions = () => http.get('/exhibitions')
export const getExhibition = (id) => http.get(`/exhibitions/${id}`)

// 故事卡
export const createShareCard = (data) => http.post('/share-cards', data)
export const getShareCard = (id) => http.get(`/share-cards/${id}`)

// 预约
export const createBooking = (data) => http.post('/bookings', data)

// ============ 管理端 ============
export const adminLogin = (data) => http.post('/admin/login', data)
export const adminGetStories = (params) => http.get('/admin/stories', { params })
export const adminCreateStory = (data) => http.post('/admin/stories', data)
export const adminUpdateStory = (id, data) => http.put(`/admin/stories/${id}`, data)
export const adminDeleteStory = (id) => http.delete(`/admin/stories/${id}`)
export const adminGetMartyrs = (params) => http.get('/admin/martyrs', { params })
export const adminCreateMartyr = (data) => http.post('/admin/martyrs', data)
export const adminUpdateMartyr = (id, data) => http.put(`/admin/martyrs/${id}`, data)
export const adminDeleteMartyr = (id) => http.delete(`/admin/martyrs/${id}`)
export const adminGetRoutes = () => http.get('/admin/routes')
export const adminUpdateRoute = (id, data) => http.put(`/admin/routes/${id}`, data)
export const adminUpdateRouteStops = (id, data) => http.put(`/admin/routes/${id}/stops`, data)
export const adminGetMessages = () => http.get('/admin/messages')
export const adminAuditMessage = (id, data) => http.put(`/admin/messages/${id}`, data)
export const adminGetBookings = () => http.get('/admin/bookings')
export const adminUpdateBooking = (id, data) => http.put(`/admin/bookings/${id}`, data)
export const adminGetLearningRecords = () => http.get('/admin/learning/records')
export const adminGetUsers = () => http.get('/admin/users')
export const adminAnalyticsOverview = () => http.get('/admin/analytics/overview')
export const adminAnalyticsAiTopics = () => http.get('/admin/analytics/ai-topics')
export const adminAnalyticsPropagation = () => http.get('/admin/analytics/propagation')
export const adminGetSettings = () => http.get('/admin/settings')
export const adminUpdateSettings = (data) => http.put('/admin/settings', data)