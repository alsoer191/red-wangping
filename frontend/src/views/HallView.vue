<script setup>
import { useRouter } from 'vue-router'
import { useShareCard } from '../composables/useShareCard'
import wall1 from '../assets/hall/wall-1.webp'
import wall2 from '../assets/hall/wall-2.webp'
import wall3 from '../assets/hall/wall-3.webp'
import unknown1 from '../assets/hall/unknown-1.webp'
import unknown2 from '../assets/hall/unknown-2.webp'
import unknown3 from '../assets/hall/unknown-3.webp'
import keeper1 from '../assets/hall/keeper-1.webp'
import keeper2 from '../assets/hall/keeper-2.webp'
import keeper3 from '../assets/hall/keeper-3.webp'

const router = useRouter()
const { generate } = useShareCard()

const zones = [
  {
    key: 'history',
    title: '历史背景',
    desc: '1932—1934 年，川陕革命根据地的建立与红军在通江的岁月。红四方面军总医院迁驻王坪，伤病员牺牲后由战友安葬，王坪由此成为红军烈士的长眠之地。',
    images: [],
  },
  {
    key: 'build',
    title: '陵园建设',
    desc: '全国唯一由红军为牺牲战友修建的烈士陵园。2012 年，通江县 50 个散葬墓区的 17225 名无名烈士集中迁葬入园；2011 年改建扩建，核心区由 35 亩扩展到 350 亩。',
    images: [unknown1, unknown2, unknown3],
  },
  {
    key: 'martyr',
    title: '英烈事迹',
    desc: '25048 位烈士长眠于此，其中 17225 位没有留下姓名。英烈纪念墙长 102 米、高 5.9 米，刻录 7823 名烈士姓名，按籍贯分列，来自四川、湖北、河南等十余省。',
    images: [wall1, wall2, wall3],
  },
  {
    key: 'keeper',
    title: '守墓传承',
    desc: '从王成现到王建刚，王坪村祖孙三代义务守护陵园八十余载。王建刚守护陵园 40 余年，兼任义务讲解员，三个儿子接续守护——承诺不是说出来，是守出来的。',
    images: [keeper1, keeper2, keeper3],
  },
]

// 生成「独立学习卡」：不属于任何路径，单独成卡
function generateLearningCard(z) {
  router.push('/study/card/' + z.key)
}

function generateStoryCard(z) {
  generate({
    template: 'quote',
    title: z.title,
    quote: z.desc,
    source: '川陕革命根据地红军烈士陵园纪念馆',
  })
}
</script>

<template>
  <div class="hall-page container">
    <div class="page-head">
      <h1 class="page-title">烈士纪念馆</h1>
      <p class="page-sub">图文展陈、史料摘要与声音档案。每件展品都标注来源与授权状态。</p>
    </div>

    <div class="zone-list">
      <div v-for="z in zones" :key="z.key" class="zone-card">
        <div class="zone-body">
          <h3>{{ z.title }}</h3>
          <p class="zone-desc">{{ z.desc }}</p>

          <!-- 每个展区配 3 张实景图片 -->
          <div v-if="z.images.length" class="zone-gallery">
            <figure v-for="(img, i) in z.images" :key="i" class="zone-fig">
              <img :src="img" :alt="`${z.title} 展陈图片 ${i + 1}`" loading="lazy" />
            </figure>
          </div>

          <div class="zone-meta">
            <span>来源：陵园管理局公开资料 / 地方志</span>
            <span class="zone-auth">授权状态：已授权</span>
          </div>

          <div class="zone-actions">
            <button class="btn-red small" @click="generateLearningCard(z)">生成学习卡</button>
            <button class="btn-ghost small" @click="generateStoryCard(z)">生成故事卡</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.hall-page { padding-top: 120px; padding-bottom: var(--space-6); min-height: 60vh; }
.page-title { font-size: 40px; }
.page-sub { color: var(--rock); margin: 8px 0 var(--space-5); max-width: 640px; }
.zone-list { display: grid; gap: var(--space-5); }
.zone-card { background: var(--paper); border-radius: var(--radius); overflow: hidden; }
.zone-body { padding: var(--space-5); }
.zone-body h3 { font-size: 24px; margin-bottom: var(--space-2); }
.zone-desc { color: var(--text-main); font-size: 15px; line-height: 2; margin-bottom: var(--space-4); max-width: 900px; }
.zone-gallery { display: grid; grid-template-columns: repeat(3, 1fr); gap: var(--space-2); margin-bottom: var(--space-4); }
.zone-fig { margin: 0; border-radius: var(--radius); overflow: hidden; background: #d9d3c6; }
.zone-fig img { width: 100%; height: 220px; object-fit: cover; display: block; transition: transform 700ms ease; }
.zone-fig:hover img { transform: scale(1.04); }
.zone-meta { display: flex; gap: var(--space-4); flex-wrap: wrap; font-size: 12px; color: var(--rock); margin-bottom: var(--space-3); }
.zone-auth { color: var(--pine); }
.zone-actions { display: flex; gap: var(--space-2); flex-wrap: wrap; }
.small { font-size: 13px; padding: 8px 18px; }
@media (max-width: 768px) {
  .zone-gallery { grid-template-columns: 1fr; }
  .zone-fig img { height: 200px; }
}
</style>