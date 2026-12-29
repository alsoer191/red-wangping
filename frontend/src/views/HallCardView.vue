<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { addLearningRecord } from '../api'
import { auth } from '../stores/auth'
import SourceList from '../components/common/SourceList.vue'
import SpiritTag from '../components/common/SpiritTag.vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const excerpt = ref('')
const note = ref('')
const saving = ref(false)

// 独立学习卡：来自纪念馆各展区，不属于任何研学路径
const CARDS = {
  history: {
    name: '历史背景',
    stayMin: 20,
    spiritKeyword: '溯源',
    goal: '了解川陕革命根据地的建立与红军在通江的岁月，理解王坪为何成为烈士长眠之地。',
    source: '1932—1934 年，红四方面军在川陕边界创建革命根据地。1934 年红四方面军总医院迁驻王坪，伤病员牺牲后由战友就地安葬，王坪由此成为红军烈士的集中安葬地。',
    sources: [{ title: '陵园管理局公开资料' }, { title: '《通江县志》' }],
    question: '如果回到 1934 年，你最想了解当时哪一段日常？',
  },
  build: {
    name: '陵园建设',
    stayMin: 20,
    spiritKeyword: '铭记',
    goal: '理解这座陵园的独特性：全国唯一由红军为牺牲战友修建，以及无名烈士集中迁葬的意义。',
    source: '1934 年陵园始建，由时任红四方面军总医院政治部主任张琴秋主持修建。2011 年改建扩建，核心区由 35 亩扩展到 350 亩。2012 年，通江县 50 个散葬墓区的 17225 名无名烈士集中迁葬入园。',
    sources: [{ title: '陵园管理局公开资料' }, { title: '通江县人民政府公开资料' }],
    question: '为什么要把散葬各处的无名烈士集中迁葬？这对“被记住”意味着什么？',
  },
  martyr: {
    name: '英烈事迹',
    stayMin: 30,
    spiritKeyword: '信仰',
    goal: '从 25048 位烈士与 7823 个名字中，理解牺牲的规模与“被记住”的重量。',
    source: '陵园安葬红军烈士 25048 名，其中无名烈士 17225 名。英烈纪念墙长 102 米、高 5.9 米，刻录 7823 名烈士姓名，按籍贯分列，涉及四川、湖北、河南、陕西等十余省。',
    sources: [{ title: '英烈墙拓录' }, { title: '陵园管理局公开资料' }],
    question: '如果只能从墙上记住一个名字，你会选择谁？为什么？',
  },
  keeper: {
    name: '守墓传承',
    stayMin: 30,
    spiritKeyword: '坚守',
    goal: '通过三代守墓人的故事，体会平凡坚守与赓续传承的力量。',
    source: '王坪村王成现是第一位义务守墓人。第二代守墓人王建刚守护陵园 40 余年，兼任义务讲解员；他的三个儿子为第三代守墓人。祖孙三代义务守护陵园八十余载。',
    sources: [{ title: '人民网四川频道相关报道' }, { title: '川观新闻相关报道' }],
    question: '什么样的承诺，值得用三代人去守？',
  },
}

const card = computed(() => CARDS[route.params.key] || CARDS.history)

function requireLogin() {
  if (auth.loggedIn) return true
  ElMessage.warning('请先登录后再记录学习内容')
  router.push({ path: '/login', query: { redirect: `/study/card/${route.params.key}` } })
  return false
}

async function saveRecord(type) {
  if (!requireLogin()) return
  const content = type === 'excerpt' ? excerpt.value : note.value
  if (!content.trim()) { ElMessage.warning('请先写下内容'); return }
  saving.value = true
  try {
    await addLearningRecord({
      routeCode: null,
      stopName: card.value.name,
      recordType: type,
      content,
    })
    ElMessage.success('已记录，愿你把这段路记在心里。')
    if (type === 'excerpt') excerpt.value = ''
    else note.value = ''
  } catch (e) {
    if (e?.response?.status === 401) {
      ElMessage.warning('请先登录后再记录学习内容')
      router.push({ path: '/login', query: { redirect: `/study/card/${route.params.key}` } })
    } else {
      ElMessage.error('保存失败，请重试')
    }
  } finally {
    saving.value = false
  }
}

onMounted(() => { /* 卡片内容为静态史料，无需请求 */ })
</script>

<template>
  <div class="card-page container">
    <div class="back-row">
      <button class="back-btn" @click="router.push('/memorial/hall')">← 返回纪念馆</button>
    </div>

    <div class="card-sheet">
      <div class="card-head">
        <div class="card-tag">独立学习卡 · 不隶属于研学路径</div>
        <h1 class="card-name">{{ card.name }}</h1>
        <div class="card-meta">
          <span>建议停留 {{ card.stayMin }} 分钟</span>
          <SpiritTag :text="`精神关键词：${card.spiritKeyword}`" tone="red" />
        </div>
      </div>

      <div class="card-block">
        <h3>学习目标</h3>
        <p>{{ card.goal }}</p>
      </div>

      <div class="card-block">
        <h3>史料</h3>
        <blockquote class="quote">「{{ card.source }}」</blockquote>
        <SourceList :sources="card.sources" />
      </div>

      <div class="card-block">
        <h3>思考题</h3>
        <p class="question">{{ card.question }}</p>
        <p class="q-hint">思考题没有标准答案，不做评分。</p>
      </div>

      <div v-if="!auth.loggedIn" class="login-tip">
        记录摘录与心得需要先登录。<button class="link" @click="router.push({ path: '/login', query: { redirect: `/study/card/${route.params.key}` } })">去登录</button>
      </div>

      <div class="card-block">
        <h3>记一句摘录</h3>
        <el-input v-model="excerpt" type="textarea" :rows="2" placeholder="写下一句让你印象最深的话…" />
        <button class="btn-red small-btn" :disabled="saving" @click="saveRecord('excerpt')">保存摘录</button>
      </div>

      <div class="card-block">
        <h3>写一段心得</h3>
        <el-input v-model="note" type="textarea" :rows="3" placeholder="写下你的心得…" maxlength="200" show-word-limit />
        <button class="btn-red small-btn" :disabled="saving" @click="saveRecord('note')">保存心得</button>
      </div>

      <div class="card-actions">
        <button class="btn-ghost" @click="router.push('/study/record')">查看学习记录</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.card-page { padding-top: 120px; padding-bottom: var(--space-6); min-height: 60vh; }
.back-row { margin-bottom: var(--space-3); }
.back-btn { background: none; border: none; color: var(--red); cursor: pointer; font-size: 15px; }
.card-sheet { max-width: 760px; margin: 0 auto; background: var(--lime-white); border: 1px solid var(--line); border-radius: var(--radius); padding: var(--space-6); }
.card-head { border-bottom: 2px solid var(--red); padding-bottom: var(--space-4); }
.card-tag { display: inline-block; font-size: 12px; color: var(--gold); border: 1px solid var(--gold); border-radius: var(--radius-btn); padding: 2px 10px; margin-bottom: 10px; }
.card-name { font-size: 30px; }
.card-meta { display: flex; gap: var(--space-3); align-items: center; margin-top: var(--space-2); color: var(--rock); font-size: 14px; }
.card-block { margin-top: var(--space-4); }
.card-block h3 { font-size: 17px; margin-bottom: var(--space-2); color: var(--red); }
.quote { border-left: 3px solid var(--gold); padding-left: var(--space-3); font-size: 16px; line-height: 2; color: var(--text-main); margin-bottom: var(--space-2); }
.question { font-size: 17px; line-height: 2; }
.q-hint { color: var(--rock); font-size: 12px; margin-top: 4px; }
.login-tip { margin-top: var(--space-4); background: var(--paper); border-left: 3px solid var(--gold); padding: 10px 14px; font-size: 13px; color: var(--rock); }
.login-tip .link { background: none; border: none; color: var(--red); cursor: pointer; font-size: 13px; margin-left: 6px; }
.small-btn { margin-top: var(--space-2); font-size: 14px; padding: 8px 18px; }
.card-actions { margin-top: var(--space-5); display: flex; gap: var(--space-2); }
</style>