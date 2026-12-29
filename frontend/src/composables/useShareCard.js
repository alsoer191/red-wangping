import { useRouter } from 'vue-router'
import { createShareCard } from '../api'
import { ElMessage } from 'element-plus'

/**
 * 生成故事卡并跳转到分享页。
 * payload: { template: 'name'|'quote'|'route', title, quote?, source?, storyId?, martyrId?, routeId? }
 */
export function useShareCard() {
  const router = useRouter()

  async function generate(payload) {
    try {
      const res = await createShareCard({
        template: payload.template || 'quote',
        title: payload.title || '红韵王坪',
        quote: payload.quote || null,
        source: payload.source || null,
        storyId: payload.storyId || null,
        martyrId: payload.martyrId || null,
        routeId: payload.routeId || null,
      })
      const card = res.data || {}
      ElMessage.success('故事卡已生成')
      const key = card.id != null ? card.id : card.cardHash
      if (key != null) router.push('/share/' + key)
    } catch (e) {
      ElMessage.error('生成故事卡失败，请稍后重试')
    }
  }

  return { generate }
}

/** 复制当前页面链接 */
export async function copyLink() {
  const url = window.location.href
  try {
    await navigator.clipboard.writeText(url)
    ElMessage.success('链接已复制，可以分享给他人')
  } catch {
    ElMessage.info(url)
  }
}

/** 触发浏览器打印 / 导出 PDF */
export function exportPdf() {
  window.print()
}
