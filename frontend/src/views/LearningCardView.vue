<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getLearningCard, addLearningRecord } from '../api'
import { auth } from '../stores/auth'
import LoadingStars from '../components/common/LoadingStars.vue'
import SourceList from '../components/common/SourceList.vue'
import SpiritTag from '../components/common/SpiritTag.vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const card = ref(null)
const loading = ref(true)
const excerpt = ref('')
const note = ref('')
const saving = ref(false)

function parseSources(s) { try { return typeof s === 'string' ? JSON.parse(s || '[]') : (s || []) } catch { return [] } }

onMounted(async () => {
  try {
    const res = await getLearningCard(route.params.id, route.params.stopId)
    card.value = res.data
  } catch (e) { card.value = null } finally { loading.value = false }
})

// 学习卡必须登录后才能记录
function requireLogin() {
  if (auth.loggedIn) return true
  ElMessage.warning('请先登录后再记录学习内容')
  router.push({ path: '/login', query: { redirect: route.fullPath } })
  return false
}

async function saveRecord(type) {
  if (!requireLogin()) return
  const content = type === 'excerpt' ? excerpt.value : note.value
  if (!content.trim()) { ElMessage.warning('请先写下内容'); return }
  saving.value = true
  try {
    await addLearningRecord({
      routeId: Number(route.params.id),
      stopId: Number(route.params.stopId),
      stopName: card.value?.name,
      recordType: type,
      content,
    })
    ElMessage.success('已记录，愿你把这段路记在心里。')
    if (type === 'excerpt') excerpt.value = ''
    else note.value = ''
  } catch (e) {
    if (e?.response?.status === 401) {
      ElMessage.warning('请先登录后再记录学习内容')
      router.push({ path: '/login', query: { redirect: route.fullPath } })
    } else {
      ElMessage.error('保存失败，请重试')
    }
  } finally { saving.value = false }
}
</script>

<template>
  <div class="card-page container">
    <LoadingStars v-if="loading" />
    <template v-else-if="card">
      <div class="back-row">
        <button class="back-btn" @click="router.push('/routes/' + route.params.id)">← 返回路径</button>
      </div>
      <div class="card-sheet">
        <div class="card-head">
          <h1 class="card-name">{{ card.name }}</h1>
          <div class="card-meta">
            <span>停留 {{ card.stayMin }} 分钟</span>
            <SpiritTag v-if="card.spiritKeyword" :text="`精神关键词：${card.spiritKeyword}`" tone="red" />
          </div>
        </div>

        <div class="card-block">
          <h3>学习目标</h3>
          <p>{{ card.goal || card.learningGoal }}</p>
        </div>

        <div class="card-block" v-if="card.sourceContent">
          <h3>史料</h3>
          <blockquote class="quote">「{{ card.sourceContent }}」</blockquote>
          <SourceList :sources="parseSources(card.sources)" />
        </div>

        <div class="card-block">
          <h3>思考题</h3>
          <p class="question">{{ card.questionFinal || card.question }}</p>
          <p class="q-hint">思考题没有标准答案，不做评分。</p>
        </div>

        <div class="card-block">
          <h3>记一句摘录</h3>
          <p v-if="!auth.loggedIn" class="login-tip">
            记录学习内容需要先登录。<a href="javascript:void(0)" @click="router.push({ path: '/login', query: { redirect: route.fullPath } })">去登录</a>
          </p>
          <el-input v-model="excerpt" type="textarea" :rows="2" placeholder="写下一句让你印象最深的话…" />
          <button class="btn-red small-btn" :disabled="saving" @click="saveRecord('excerpt')">保存摘录</button>
        </div>

        <div class="card-block">
          <h3>写一段心得</h3>
          <el-input v-model="note" type="textarea" :rows="3" placeholder="写下你的心得（80 字以内）…" maxlength="200" show-word-limit />
          <button class="btn-red small-btn" :disabled="saving" @click="saveRecord('note')">保存心得</button>
        </div>

        <div class="card-actions">
          <button class="btn-ghost" v-if="card.audioUrl">听讲解</button>
          <button class="btn-ghost" @click="router.push('/study/record')">查看学习记录</button>
        </div>
      </div>
    </template>
    <p v-else class="not-found">没有找到这张学习卡。</p>
  </div>
</template>

<style scoped>
.card-page { padding-top: 120px; padding-bottom: var(--space-6); min-height: 60vh; }
.back-row { margin-bottom: var(--space-3); }
.back-btn { background: none; border: none; color: var(--red); cursor: pointer; font-size: 15px; }
.card-sheet { max-width: 760px; margin: 0 auto; background: var(--lime-white); border: 1px solid var(--line); border-radius: var(--radius); padding: var(--space-6); }
.card-head { border-bottom: 2px solid var(--red); padding-bottom: var(--space-4); }
.card-name { font-size: 30px; }
.card-meta { display: flex; gap: var(--space-3); align-items: center; margin-top: var(--space-2); color: var(--rock); font-size: 14px; }
.card-block { margin-top: var(--space-4); }
.card-block h3 { font-size: 17px; margin-bottom: var(--space-2); color: var(--red); }
.login-tip { background: var(--paper); border-left: 3px solid var(--gold); padding: 8px 12px; font-size: 13px; color: var(--rock); margin-bottom: var(--space-2); }
.login-tip a { color: var(--red); }
.quote { border-left: 3px solid var(--gold); padding-left: var(--space-3); font-size: 16px; line-height: 2; color: var(--text-main); margin-bottom: var(--space-2); }
.question { font-size: 17px; line-height: 2; }
.q-hint { color: var(--rock); font-size: 12px; margin-top: 4px; }
.small-btn { margin-top: var(--space-2); font-size: 14px; padding: 8px 18px; }
.card-actions { margin-top: var(--space-5); display: flex; gap: var(--space-2); }
.not-found { text-align: center; color: var(--rock); }
</style>