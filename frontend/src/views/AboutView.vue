<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { submitMessage } from '../api'

const correction = ref('')
const sourceList = [
  '人民网四川频道《在全国最大红军烈士陵园 他默默守墓40余年》',
  '川观新闻《在全国最大的红军烈士陵园，他默默守墓四十余载》',
  '通江县人民政府《铭记历史悼英烈 赓续血脉启新程》',
  '川陕革命根据地红军烈士陵园管理局公开资料',
  '《通江县志》及相关地方志',
]

async function submitCorrection() {
  if (!correction.value.trim()) { ElMessage.warning('请填写纠错内容'); return }
  try {
    await submitMessage({ msgType: 'correction', content: correction.value })
    correction.value = ''
    ElMessage.success('感谢你的反馈，我们会尽快核实。')
  } catch (e) { ElMessage.error('提交失败，请重试') }
}
</script>

<template>
  <div class="about-page container">
    <div class="page-head">
      <h1 class="page-title">关于</h1>
      <p class="page-sub">红韵王坪 · 让每一个故事，被听见</p>
    </div>

    <div class="about-grid">
      <div class="about-block">
        <h3>项目说明</h3>
        <p>红韵王坪是红色文化传播类的数字服务设计，位于川陕革命根据地红军烈士陵园所在地王坪村。平台用「读、听、走、讲」四种方式，把散落在碑、墙、山、人身上的红色故事整理成可阅读、可收听、可行走、可传播的数字内容。</p>
        <p>设计主张：史实优先，宁缺毋滥；故事为主，技术退后；学习有目标，行走有路径；传播不煽情，纪念不娱乐。</p>
      </div>

      <div class="about-block">
        <h3>史料来源清单</h3>
        <ol class="src-list">
          <li v-for="(s, i) in sourceList" :key="i">{{ s }}</li>
        </ol>
        <button class="btn-ghost small">下载史料来源 PDF</button>
      </div>

      <div class="about-block">
        <h3>素材授权说明</h3>
        <p>所有烈士姓名、家书、口述史、图片、音频必须取得授权后使用。未授权内容显示「内容整理中」，不上线。不使用 AI 生成烈士肖像，不使用航拍素材。</p>
      </div>

      <div class="about-block">
        <h3>隐私政策 · 用户协议</h3>
        <p>照片、心得、留言涉及个人信息，均明示授权、可删除、后台审核。照片默认不公开，仅本人与带队教师可见。分享卡片不含用户身份信息。</p>
      </div>

      <div class="about-block">
        <h3>无障碍说明</h3>
        <p>所有图片有 alt 文本；正文对比度 ≥ 4.5:1；键盘可完成导航、搜索、播放、献花、表单；音频提供文字稿；支持 prefers-reduced-motion 减少动效。</p>
      </div>

      <div class="about-block">
        <h3>纠错</h3>
        <p>发现史料错误？请告诉我们，我们会进入后台审核。</p>
        <el-input v-model="correction" type="textarea" :rows="3" placeholder="请描述你发现的史料问题…" />
        <button class="btn-red small" style="margin-top: 12px" @click="submitCorrection">提交纠错</button>
      </div>
    </div>

    <div class="about-foot">
      <p>川陕革命根据地红军烈士陵园 · 四川省巴中市通江县沙溪镇王坪村</p>
      <p>© 2026 红韵王坪项目组</p>
    </div>
  </div>
</template>

<style scoped>
.about-page { padding-top: 120px; padding-bottom: var(--space-6); min-height: 60vh; }
.page-title { font-size: 40px; }
.page-sub { color: var(--rock); margin: 8px 0 var(--space-5); }
.about-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: var(--space-4); }
.about-block { background: var(--paper); border-radius: var(--radius); padding: var(--space-4); }
.about-block h3 { font-size: 20px; margin-bottom: var(--space-2); color: var(--red); }
.about-block p { color: var(--text-main); font-size: 14px; line-height: 2; margin-bottom: 8px; }
.src-list { padding-left: 18px; color: var(--rock); font-size: 13px; line-height: 2; }
.small { font-size: 13px; padding: 6px 14px; margin-top: 8px; }
.about-foot { margin-top: var(--space-6); text-align: center; color: var(--rock); font-size: 13px; line-height: 2; }
@media (max-width: 768px) { .about-grid { grid-template-columns: 1fr; } }
</style>