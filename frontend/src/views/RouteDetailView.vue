<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getRoute, createBooking } from '../api'
import { auth } from '../stores/auth'
import { exportPdf } from '../composables/useShareCard'
import LoadingStars from '../components/common/LoadingStars.vue'
import SpiritTag from '../components/common/SpiritTag.vue'
import { ElMessage } from 'element-plus'
import mapR01 from '../assets/routes/r01.webp'
import mapR02 from '../assets/routes/r02.webp'
import mapR03 from '../assets/routes/r03.webp'
import mapR04 from '../assets/routes/r04.webp'
import mapR05 from '../assets/routes/r05.webp'

const ROUTE_MAPS = {
  martyr: mapR01,
  hospital: mapR02,
  slogan: mapR03,
  keeper: mapR04,
  comprehensive: mapR05,
}

const route = useRoute()
const router = useRouter()
const r = ref(null)
const loading = ref(true)

// 按主题对应步行路线图
const routeMapImg = computed(() => {
  const theme = r.value?.theme
  return ROUTE_MAPS[theme] || mapR01
})

// 团队预约
const showBooking = ref(false)
const booking = ref({ teamName: '', realName: '', contact: '', bookDate: '', groupSize: '10-50', remark: '' })
const bookingBusy = ref(false)

function startLearning() {
  const first = r.value?.stops?.[0]
  if (first && r.value) {
    router.push(`/routes/${r.value.id}/cards/${first.id}`)
  } else {
    ElMessage.info('该路径暂无学习卡')
  }
}

function goLogin() {
  router.push({ path: '/login', query: { redirect: `/routes/${route.params.id}` } })
}

function openBooking() {
  // 预约需先登录
  if (!auth.loggedIn) {
    ElMessage.warning('请先登录后再预约')
    goLogin()
    return
  }
  booking.value.teamName = ''
  booking.value.realName = ''
  booking.value.contact = auth.phone || ''
  booking.value.bookDate = ''
  booking.value.groupSize = '10-50'
  booking.value.remark = ''
  showBooking.value = true
}

async function submitBooking() {
  if (!auth.loggedIn) {
    showBooking.value = false
    ElMessage.warning('请先登录后再预约')
    goLogin()
    return
  }
  if (!booking.value.realName.trim()) { ElMessage.warning('请填写真实姓名'); return }
  if (!/^1\d{10}$/.test(booking.value.contact.trim())) { ElMessage.warning('请填写正确的 11 位手机号'); return }
  bookingBusy.value = true
  try {
    await createBooking({
      teamName: booking.value.teamName,
      realName: booking.value.realName.trim(),
      contact: booking.value.contact.trim(),
      bookDate: booking.value.bookDate || null,
      groupSize: booking.value.groupSize,
      routeCode: r.value?.code,
      routeTitle: r.value?.title,
      remark: booking.value.remark,
    })
    showBooking.value = false
    ElMessage.success('预约已提交，工作人员会尽快联系你')
  } catch (e) {
    const d = e?.response?.data
    if (e?.response?.status === 401 || d?.needLogin) {
      showBooking.value = false
      ElMessage.warning(d?.message || '请先登录后再预约')
      goLogin()
    } else {
      ElMessage.error(d?.message || '预约提交失败，请重试')
    }
  } finally {
    bookingBusy.value = false
  }
}

function parseJson(s) { try { return typeof s === 'string' ? JSON.parse(s || '[]') : (s || []) } catch { return [] } }
function fmtDuration(min) {
  if (min >= 480) return '1 天'
  if (min >= 240) return '半天'
  return ((min || 0) / 60) + ' 小时'
}

onMounted(async () => {
  try {
    const res = await getRoute(route.params.id)
    r.value = res.data
  } catch (e) { r.value = null } finally { loading.value = false }
})
</script>

<template>
  <div class="route-detail container">
    <LoadingStars v-if="loading" />
    <template v-else-if="r">
      <div class="back-row">
        <button class="back-btn" @click="router.push('/routes')">← 返回研学路径</button>
      </div>
      <div class="head">
        <h1 class="title">{{ r.title }}</h1>
        <div class="meta">
          <span>{{ fmtDuration(r.durationMin) }}</span>
          <span>{{ r.stops?.length || r.stopCount }} 站</span>
          <span>步行 {{ r.walkDistanceKm || 0 }}km</span>
          <span v-if="r.isAccessible">无障碍支持</span>
        </div>
        <div class="spirits" v-if="r.spiritKeywords?.length">
          精神主线：
          <SpiritTag v-for="kw in r.spiritKeywords" :key="kw" :text="kw" tone="pine" />
        </div>
        <p class="summary">{{ r.summary }}</p>
      </div>

      <!-- 步行路线图 -->
      <div class="route-map">
        <img :src="routeMapImg" :alt="`${r.title} 步行路线图`" />
      </div>

      <!-- 站点列表 -->
      <div class="stops">
        <div v-for="(s, i) in r.stops || []" :key="s.id" class="stop">
          <div class="stop-index">{{ i + 1 }}</div>
          <div class="stop-body">
            <div class="stop-head">
              <h3 class="stop-name">{{ s.name }}</h3>
              <span class="stop-stay">{{ s.stayMin }}min</span>
            </div>
            <div class="stop-desc">
              <p><strong>学习目标：</strong>{{ s.learningGoal }}</p>
              <p v-if="s.spiritKeyword"><strong>精神关键词：</strong>{{ s.spiritKeyword }}</p>
            </div>
            <button class="btn-ghost stop-card-btn" @click="router.push(`/routes/${r.id}/cards/${s.id}`)">学习卡</button>
          </div>
        </div>
      </div>

      <div class="bottom-actions">
        <button class="btn-ghost" @click="exportPdf">下载研学手册</button>
        <button class="btn-red" @click="startLearning">开始学习</button>
        <button class="btn-ghost" @click="openBooking">团队预约</button>
      </div>

      <!-- 团队预约弹窗 -->
      <el-dialog v-model="showBooking" title="团队预约" width="460px">
        <el-form label-width="90px">
          <el-form-item label="真实姓名" required>
            <el-input v-model="booking.realName" placeholder="请填写真实姓名" maxlength="20" />
          </el-form-item>
          <el-form-item label="联系电话" required>
            <el-input v-model="booking.contact" placeholder="11 位手机号" maxlength="11" />
          </el-form-item>
          <el-form-item label="团队名称">
            <el-input v-model="booking.teamName" placeholder="如：XX中学高一（3）班（选填）" />
          </el-form-item>
          <el-form-item label="到访日期">
            <el-date-picker v-model="booking.bookDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%" />
          </el-form-item>
          <el-form-item label="团队人数">
            <el-select v-model="booking.groupSize" style="width: 100%">
              <el-option label="10 人以下" value="below-10" />
              <el-option label="10–50 人" value="10-50" />
              <el-option label="50 人以上" value="above-50" />
            </el-select>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="booking.remark" type="textarea" :rows="2" placeholder="特殊需求（选填）" />
          </el-form-item>
        </el-form>
        <p class="booking-privacy">个人信息仅用于预约联络，不会公开。</p>
        <template #footer>
          <el-button @click="showBooking = false">取消</el-button>
          <el-button type="danger" :loading="bookingBusy" @click="submitBooking">提交预约</el-button>
        </template>
      </el-dialog>
    </template>
  </div>
</template>

<style scoped>
.route-detail { padding-top: 120px; padding-bottom: var(--space-6); min-height: 60vh; }
.back-row { margin-bottom: var(--space-3); }
.back-btn { background: none; border: none; color: var(--red); cursor: pointer; font-size: 15px; }
.title { font-size: 36px; }
.meta { display: flex; gap: var(--space-4); color: var(--rock); margin: var(--space-2) 0; font-size: 14px; }
.spirits { display: flex; gap: 8px; align-items: center; margin-bottom: var(--space-3); }
.summary { color: var(--rock); max-width: 720px; }
.route-map {
  margin: var(--space-5) 0;
  border-radius: var(--radius);
  overflow: hidden;
  background: #10261c;
}
.route-map img { width: 100%; display: block; }
.stops { display: grid; gap: var(--space-3); }
.stop {
  display: flex; gap: var(--space-3); background: var(--paper); border-radius: var(--radius);
  padding: var(--space-4); align-items: flex-start;
}
.stop-index {
  width: 34px; height: 34px; border-radius: 50%; background: var(--red); color: #fff;
  display: flex; align-items: center; justify-content: center; font-weight: 600; flex-shrink: 0;
}
.stop-body { flex: 1; }
.stop-head { display: flex; justify-content: space-between; align-items: center; }
.stop-name { font-size: 20px; }
.stop-stay { color: var(--rock); font-size: 13px; }
.stop-desc { margin-top: 8px; color: var(--text-main); font-size: 14px; line-height: 1.9; }
.stop-card-btn { margin-top: var(--space-2); font-size: 13px; padding: 6px 14px; }
.bottom-actions { margin-top: var(--space-5); display: flex; gap: var(--space-2); flex-wrap: wrap; }
.booking-privacy { color: var(--rock); font-size: 12px; margin-top: 4px; }
</style>