<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getShareCard } from '../api'
import { copyLink } from '../composables/useShareCard'
import LoadingStars from '../components/common/LoadingStars.vue'
import { ElMessage } from 'element-plus'

const route = useRoute()

const card = ref(null)
const loading = ref(true)
const saving = ref(false)

const TYPE_LABEL = { name: '名字卡', quote: '语录卡', route: '路径卡' }
const typeLabel = computed(() => TYPE_LABEL[card.value?.template] || '故事卡')

// 每个模板的配色（页面与导出图片共用同一套色值）
const PALETTE = {
  quote: { bg1: '#1f3a2e', bg2: '#14261e', accent: '#b08a4f' },
  name: { bg1: '#3a2521', bg2: '#241614', accent: '#c8a262' },
  route: { bg1: '#7a1a16', bg2: '#520f0d', accent: '#e0b96f' },
}
const pal = computed(() => PALETTE[card.value?.template] || PALETTE.quote)

onMounted(async () => {
  try {
    const res = await getShareCard(route.params.cardId)
    card.value = res.data
  } catch (e) { card.value = null } finally { loading.value = false }
})

/* ---------- 导出为图片：原生 Canvas 绘制，无需第三方库 ---------- */

const W = 440          // 逻辑宽度
const SCALE = 3        // 3 倍图，输出清晰
let ctx = null

function fillRoundRect(x, y, w, h, r, color) {
  ctx.beginPath()
  ctx.moveTo(x + r, y)
  ctx.arcTo(x + w, y, x + w, y + h, r)
  ctx.arcTo(x + w, y + h, x, y + h, r)
  ctx.arcTo(x, y + h, x, y, r)
  ctx.arcTo(x, y, x + w, y, r)
  ctx.closePath()
  ctx.fillStyle = color
  ctx.fill()
}

/** 按宽度逐字换行，返回行数组 */
function wrapText(text, maxWidth) {
  const lines = []
  let line = ''
  for (const ch of String(text || '')) {
    if (ch === '\n') { lines.push(line); line = ''; continue }
    const test = line + ch
    if (ctx.measureText(test).width > maxWidth && line) {
      lines.push(line)
      line = ch
    } else {
      line = test
    }
  }
  if (line) lines.push(line)
  return lines
}

function drawStar(cx, cy, outer, inner, color) {
  ctx.beginPath()
  for (let i = 0; i < 10; i++) {
    const r = i % 2 === 0 ? outer : inner
    const a = (i / 10) * Math.PI * 2 - Math.PI / 2
    const x = cx + Math.cos(a) * r
    const y = cy + Math.sin(a) * r
    if (i === 0) ctx.moveTo(x, y); else ctx.lineTo(x, y)
  }
  ctx.closePath()
  ctx.fillStyle = color
  ctx.fill()
}

/** 把故事卡画到 canvas 上 */
function renderCanvas() {
  const p = pal.value
  const padX = 40
  const innerW = W - padX * 2

  // 先量一遍高度
  const canvas = document.createElement('canvas')
  const c = canvas.getContext('2d')
  ctx = c

  const serif = '"Noto Serif SC","Songti SC","SimSun",serif'
  const sans = '"Noto Sans SC","Microsoft YaHei",sans-serif'

  // 标题
  c.font = `700 30px ${serif}`
  const titleLines = wrapText(card.value.title, innerW)

  // 引文
  c.font = `400 18px ${serif}`
  const quoteLines = card.value.quote ? wrapText(card.value.quote, innerW - 24) : []

  // 来源
  c.font = `400 13px ${sans}`
  const sourceLines = wrapText('史料来源：' + (card.value.source || '标注于详情页'), innerW)

  // 计算总高
  let cursor = 0
  const HEAD = 132            // 品牌区
  cursor = HEAD
  cursor += titleLines.length * 46 + 26
  if (quoteLines.length) cursor += quoteLines.length * 34 + 60
  cursor += sourceLines.length * 24 + 40
  const FOOT = 110
  // 最矮不低于 560，避免内容少时比例失衡
  const H = Math.max(560, cursor + FOOT)

  canvas.width = W * SCALE
  canvas.height = H * SCALE
  ctx.scale(SCALE, SCALE)

  // 背景
  const grad = ctx.createLinearGradient(0, 0, W, H)
  grad.addColorStop(0, p.bg1)
  grad.addColorStop(1, p.bg2)
  ctx.fillStyle = grad
  ctx.fillRect(0, 0, W, H)

  // 背景点缀：细网格 + 星点
  ctx.strokeStyle = 'rgba(255,255,255,0.035)'
  ctx.lineWidth = 1
  for (let x = 0; x < W; x += 34) { ctx.beginPath(); ctx.moveTo(x, 0); ctx.lineTo(x, H); ctx.stroke() }
  for (let y = 0; y < H; y += 34) { ctx.beginPath(); ctx.moveTo(0, y); ctx.lineTo(W, y); ctx.stroke() }
  for (let i = 0; i < 26; i++) {
    const sx = ((i * 97) % W)
    const sy = ((i * 173) % H)
    ctx.beginPath()
    ctx.arc(sx, sy, 1.1, 0, Math.PI * 2)
    ctx.fillStyle = 'rgba(255,255,255,0.16)'
    ctx.fill()
  }

  // 内描边
  ctx.strokeStyle = 'rgba(255,255,255,0.12)'
  ctx.lineWidth = 1
  ctx.strokeRect(14.5, 14.5, W - 29, H - 29)

  // 顶部品牌
  const cx = W / 2
  ctx.textAlign = 'center'
  ctx.textBaseline = 'middle'

  ctx.fillStyle = p.accent
  ctx.font = `600 15px ${serif}`
  ctx.letterSpacing = '6px'
  ctx.fillText('红 韵 王 坪', cx, 56)
  ctx.letterSpacing = '0px'

  // 品牌下小星
  drawStar(cx, 82, 6, 2.6, p.accent)

  // 类型标签
  ctx.font = `400 12px ${sans}`
  const typeW = ctx.measureText(typeLabel.value).width + 26
  fillRoundRect(cx - typeW / 2, 96, typeW, 24, 12, 'rgba(255,255,255,0.10)')
  ctx.fillStyle = 'rgba(243,239,230,0.85)'
  ctx.fillText(typeLabel.value, cx, 108)

  // 金色分隔线
  const divGrad = ctx.createLinearGradient(padX, 0, W - padX, 0)
  divGrad.addColorStop(0, 'rgba(255,255,255,0)')
  divGrad.addColorStop(0.5, p.accent)
  divGrad.addColorStop(1, 'rgba(255,255,255,0)')
  ctx.fillStyle = divGrad
  ctx.fillRect(padX, HEAD - 16, innerW, 1)

  // 标题
  cursor = HEAD
  ctx.fillStyle = '#f3efe6'
  ctx.font = `700 30px ${serif}`
  titleLines.forEach((ln) => {
    ctx.fillText(ln, cx, cursor + 23)
    cursor += 46
  })
  cursor += 26

  // 引文
  if (quoteLines.length) {
    const qh = quoteLines.length * 34 + 36
    fillRoundRect(padX, cursor, innerW, qh, 8, 'rgba(255,255,255,0.055)')
    ctx.fillStyle = p.accent
    ctx.font = `700 42px ${serif}`
    ctx.textAlign = 'left'
    ctx.fillText('「', padX + 12, cursor + 26)
    ctx.textAlign = 'center'

    ctx.fillStyle = 'rgba(243,239,230,0.94)'
    ctx.font = `400 18px ${serif}`
    let qy = cursor + 32
    quoteLines.forEach((ln) => {
      ctx.fillText(ln, cx, qy)
      qy += 34
    })
    cursor += qh + 24
  }

  // 来源
  ctx.textAlign = 'center'
  ctx.fillStyle = 'rgba(243,239,230,0.55)'
  ctx.font = `400 13px ${sans}`
  sourceLines.forEach((ln) => {
    ctx.fillText(ln, cx, cursor + 12)
    cursor += 24
  })
  cursor += 16

  // 页脚
  const footY = H - 62
  ctx.fillStyle = divGrad
  ctx.fillRect(padX, footY - 26, innerW, 1)
  ctx.fillStyle = p.accent
  ctx.font = `400 13px ${serif}`
  ctx.letterSpacing = '3px'
  ctx.fillText('让每一个故事，被听见', cx, footY)
  ctx.letterSpacing = '0px'

  return canvas
}

async function saveImage() {
  if (!card.value) return
  saving.value = true
  try {
    const canvas = renderCanvas()
    const url = canvas.toDataURL('image/png')
    const a = document.createElement('a')
    const safe = String(card.value.title || '故事卡').replace(/[\\/:*?"<>|]/g, '')
    a.href = url
    a.download = `红韵王坪-${typeLabel.value}-${safe}.png`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    ElMessage.success('图片已保存')
  } catch (e) {
    ElMessage.error('保存失败，请重试')
  } finally {
    saving.value = false
  }
}

async function doCopy() {
  await copyLink()
}
</script>

<template>
  <div class="share-page">
    <LoadingStars v-if="loading" />

    <div v-else-if="card" class="wrap">
      <!-- 故事卡 -->
      <div class="share-card" :class="'tpl-' + card.template">
        <div class="sc-deco" aria-hidden="true"></div>

        <div class="sc-head">
          <div class="sc-brand">红 韵 王 坪</div>
          <div class="sc-star">★</div>
          <div class="sc-type">{{ typeLabel }}</div>
        </div>

        <div class="sc-rule"></div>

        <h1 class="sc-title">{{ card.title }}</h1>

        <div v-if="card.quote" class="sc-quote">
          <span class="qmark">「</span>
          <p>{{ card.quote }}</p>
        </div>

        <div class="sc-source">史料来源：{{ card.source || '标注于详情页' }}</div>

        <div class="sc-foot">
          <div class="sc-rule soft"></div>
          <p>让每一个故事，被听见</p>
        </div>
      </div>

      <!-- 操作 -->
      <div class="ops">
        <button class="btn-red" :disabled="saving" @click="saveImage">
          {{ saving ? '正在生成…' : '保存为图片' }}
        </button>
        <button class="btn-ghost" @click="doCopy">复制链接</button>
      </div>
      <p class="ops-tip">保存后可分享到微信、朋友圈或打印。</p>
    </div>

    <p v-else class="not-found">这张故事卡暂时没有找到。</p>
  </div>
</template>

<style scoped>
.share-page { min-height: 100vh; background: var(--lime-white); display: flex; align-items: center; justify-content: center; padding: var(--space-6) var(--space-5); }
.wrap { display: flex; flex-direction: column; align-items: center; gap: var(--space-4); }

.share-card {
  position: relative; width: 380px; border-radius: 6px; overflow: hidden;
  padding: 34px 30px 30px; text-align: center; color: var(--lime-white);
  box-shadow: 0 24px 60px rgba(43,26,23,0.28);
}
.tpl-quote { background: linear-gradient(160deg, #1f3a2e, #14261e); }
.tpl-name { background: linear-gradient(160deg, #3a2521, #241614); }
.tpl-route { background: linear-gradient(160deg, #7a1a16, #520f0d); }

/* 背景细网格 */
.sc-deco {
  position: absolute; inset: 0; pointer-events: none;
  background-image:
    linear-gradient(90deg, rgba(255,255,255,0.04) 1px, transparent 1px),
    linear-gradient(0deg, rgba(255,255,255,0.04) 1px, transparent 1px);
  background-size: 34px 34px;
}
.share-card::after {
  content: ""; position: absolute; inset: 13px; border: 1px solid rgba(255,255,255,0.12);
  border-radius: 3px; pointer-events: none;
}

.sc-head, .sc-rule, .sc-title, .sc-quote, .sc-source, .sc-foot { position: relative; }
.sc-brand { font-family: var(--font-serif); font-size: 15px; letter-spacing: 0.32em; color: var(--gold); text-indent: 0.32em; }
.sc-star { color: var(--gold); font-size: 11px; margin-top: 6px; }
.sc-type {
  display: inline-block; margin-top: 10px; padding: 3px 14px; font-size: 12px;
  border-radius: 12px; background: rgba(255,255,255,0.10); color: rgba(243,239,230,0.9);
  letter-spacing: 0.1em;
}
.sc-rule {
  height: 1px; margin: 18px 0 22px;
  background: linear-gradient(90deg, transparent, var(--gold), transparent);
}
.sc-rule.soft { margin: 0 0 14px; background: linear-gradient(90deg, transparent, rgba(255,255,255,0.25), transparent); }

.sc-title { font-size: 27px; line-height: 1.55; color: var(--lime-white); margin: 0 0 22px; letter-spacing: 0.02em; }

.sc-quote {
  position: relative; padding: 22px 16px 22px 22px; border-radius: 8px;
  background: rgba(255,255,255,0.055); text-align: left; margin-bottom: 20px;
}
.sc-quote .qmark {
  position: absolute; left: 8px; top: 6px; font-family: var(--font-serif);
  font-size: 40px; line-height: 1; color: var(--gold); opacity: 0.85;
}
.sc-quote p { font-size: 16px; line-height: 1.95; color: rgba(243,239,230,0.95); }

.sc-source { font-size: 12px; color: rgba(243,239,230,0.55); line-height: 1.8; }

.sc-foot { margin-top: 26px; }
.sc-foot p { font-family: var(--font-serif); font-size: 13px; letter-spacing: 0.2em; color: var(--gold); }

.ops { display: flex; gap: var(--space-2); }
.ops-tip { font-size: 12px; color: var(--rock); }
.not-found { color: var(--rock); }
</style>