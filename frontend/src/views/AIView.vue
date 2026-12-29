<script setup>
import { ref } from 'vue'
import { aiChat } from '../api'
import SourceList from '../components/common/SourceList.vue'
import tellerAvatar from '../assets/ai-teller.webp'

const input = ref('')
const messages = ref([])
const typing = ref(false)

const suggested = [
  '为什么王坪会有这么多无名烈士？',
  '红四方面军总医院在王坪做了什么？',
  '千秋大道为什么要修 341 级台阶？',
  '守墓人一家守了多少年？',
  '第一次来王坪，推荐怎么走？',
  '英烈墙上为什么按籍贯排列？',
]

const welcome = {
  role: 'ai',
  content: '你好，我是王坪的讲述人。这里的每一块墓碑背后，都有一段从 1932 年开始的故事。\n你可以随便聊——问历史、问路线、问某一段你想不通的地方都行；凡是馆藏有记载的，我会把出处一并告诉你。',
  sources: [],
}

messages.value = [{ ...welcome }]

function pushSuggested(q) {
  ask(q)
}

async function ask(q) {
  const text = (q ?? input.value).trim()
  if (!text || typing.value) return
  input.value = ''
  messages.value.push({ role: 'user', content: text })
  typing.value = true
  // 临时占位
  messages.value.push({ role: 'ai', content: '', sources: null, pending: true })

  // 携带最近的多轮上下文，让对话连贯
  const history = messages.value
    .filter((m) => !m.pending && m.content && (m.role === 'user' || m.role === 'ai'))
    .slice(-7, -1)
    .map((m) => ({ role: m.role === 'ai' ? 'assistant' : 'user', content: m.content }))

  try {
    const res = await aiChat(text, history)
    const last = messages.value[messages.value.length - 1]
    last.content = res.data?.answer || ''
    last.sources = res.data?.sources || []
    last.refusal = res.data?.refusal || false
    last.mode = res.data?.mode || ''
    last.pending = false
  } catch (e) {
    const last = messages.value[messages.value.length - 1]
    last.content = '这条史料正在整理中。你可以到烈士纪念馆查看展陈资料。'
    last.sources = []
    last.pending = false
  } finally {
    typing.value = false
  }
}

function onSend() { ask() }
</script>

<template>
  <div class="ai-page container">
    <div class="page-head">
      <div class="disclaimer">我是虚拟讲述人，回答基于公开史料，不代表任何烈士本人。</div>
      <h1 class="page-title">王坪讲述人</h1>
      <p class="page-sub">一个基于史料回答问题的虚拟讲解员。把“跨时空对话”做成可信的史料服务。</p>
    </div>

    <div class="chat-wrap">
      <div class="teller-side">
        <div class="teller-avatar">
          <img :src="tellerAvatar" alt="王坪讲述人虚拟形象（非真实人物）" />
        </div>
        <div class="teller-name">王坪讲述人</div>
        <div class="teller-status">倾听中…</div>
        <button class="btn-ghost small">史料出处</button>
        <button class="btn-ghost small">换个问题</button>
      </div>

      <div class="chat-side">
        <div class="chat-body">
          <div v-for="(m, i) in messages" :key="i" class="chat-row" :class="m.role">
            <div class="bubble">
              <span v-if="m.role === 'ai' && !m.pending && m.mode" class="mode-badge" :class="'mode-' + m.mode">
                {{ m.mode === 'grounded' ? '有据可查' : m.mode === 'general' ? '通用解答' : m.mode === 'offline' ? '馆藏摘录' : m.mode === 'refusal' ? '不便回答' : '史料兜底' }}
              </span>
              <p class="content">{{ m.content || '正在查阅史料…' }}</p>
              <div class="typing-dots" v-if="m.pending">…</div>
              <div v-if="m.sources && m.sources.length" class="sources">
                <div class="src-title">史料来源</div>
                <SourceList :sources="m.sources" />
              </div>
              <div v-if="m.refusal" class="refusal-hint">这个问题涉及没有可靠记载的内容，我不能替你猜测。可以换个角度问，或到烈士纪念馆查看展陈。</div>
            </div>
          </div>
        </div>

        <div class="chat-input">
          <div class="suggest" v-if="messages.length <= 2">
            <button v-for="s in suggested" :key="s" class="sug-btn" @click="pushSuggested(s)">{{ s }}</button>
          </div>
          <div class="input-row">
            <el-input v-model="input" placeholder="输入你要了解的历史…" @keyup.enter="onSend" :disabled="typing" />
            <button class="btn-red" @click="onSend" :disabled="typing">发送</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.ai-page { padding-top: 120px; padding-bottom: var(--space-6); min-height: 60vh; }
.disclaimer {
  background: var(--paper); border-left: 3px solid var(--gold);
  padding: 10px 16px; font-size: 13px; color: var(--rock); margin-bottom: var(--space-3);
}
.page-title { font-size: 36px; }
.page-sub { color: var(--rock); margin: 8px 0 var(--space-5); max-width: 680px; }
.chat-wrap { display: grid; grid-template-columns: 240px 1fr; gap: var(--space-4); height: 580px; }
.teller-side { background: var(--chestnut); border-radius: var(--radius); padding: var(--space-4); color: var(--lime-white); display: flex; flex-direction: column; align-items: center; gap: var(--space-2); }
.teller-avatar {
  width: 168px; height: 190px; border-radius: var(--radius); overflow: hidden;
  border: 1px solid rgba(176, 138, 79, 0.45);
  box-shadow: 0 0 26px rgba(176, 138, 79, 0.18);
  background: #14231c;
}
.teller-avatar img { width: 100%; height: 100%; object-fit: cover; object-position: center top; display: block; }
.teller-name { font-family: var(--font-serif); font-size: 16px; letter-spacing: 0.12em; color: var(--lime-white); }
.teller-status { color: var(--gold); font-size: 13px; }
.small { font-size: 12px; padding: 5px 12px; border-color: var(--gold); color: var(--gold); }
.small:hover { background: var(--gold); color: var(--chestnut); }

.chat-side { display: flex; flex-direction: column; background: var(--lime-white); border: 1px solid var(--line); border-radius: var(--radius); overflow: hidden; }
.chat-body { flex: 1; padding: var(--space-4); overflow-y: auto; display: flex; flex-direction: column; gap: var(--space-3); }
.chat-row { max-width: 78%; }
.chat-row.user { align-self: flex-end; }
.chat-row.ai { align-self: flex-start; }
.bubble { padding: var(--space-3); border-radius: var(--radius); line-height: 1.8; font-size: 15px; }
.chat-row.user .bubble { background: var(--red); color: #fff; }
.chat-row.ai .bubble { background: #fff; border: 1px solid var(--line); }
.content { white-space: pre-wrap; }
.typing-dots { color: var(--gold); }
.sources { margin-top: var(--space-2); padding-top: var(--space-2); border-top: 1px dashed var(--line); }
.src-title { font-size: 12px; color: var(--gold); margin-bottom: 4px; font-weight: 600; }
.refusal-hint { margin-top: var(--space-2); font-size: 12px; color: var(--gold); }
.mode-badge {
  display: inline-block; font-size: 11px; padding: 2px 9px; border-radius: 10px;
  margin-bottom: 8px; letter-spacing: 0.06em;
}
.mode-grounded { background: rgba(47, 106, 79, 0.12); color: var(--pine); border: 1px solid var(--pine); }
.mode-general { background: rgba(176, 138, 79, 0.12); color: var(--gold); border: 1px solid var(--gold); }
.mode-offline { background: rgba(122, 114, 104, 0.12); color: var(--rock); border: 1px solid var(--line); }
.mode-refusal { background: rgba(139, 30, 30, 0.10); color: var(--red); border: 1px solid var(--red); }
.mode-fallback { background: rgba(122, 114, 104, 0.12); color: var(--rock); border: 1px solid var(--line); }

.chat-input { border-top: 1px solid var(--line); padding: var(--space-3); }
.suggest { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: var(--space-2); }
.sug-btn {
  padding: 4px 12px; border: 1px solid var(--red); background: none; color: var(--red);
  font-size: 12px; border-radius: var(--radius-btn); cursor: pointer;
}
.sug-btn:hover { background: var(--red); color: #fff; }
.input-row { display: flex; gap: var(--space-2); }
@media (max-width: 768px) {
  .chat-wrap { grid-template-columns: 1fr; height: auto; }
  .teller-side { flex-direction: row; height: auto; flex-wrap: wrap; justify-content: center; }
  .teller-avatar { width: 76px; height: 76px; border-radius: 50%; }
  .teller-name { font-size: 14px; }
}
</style>