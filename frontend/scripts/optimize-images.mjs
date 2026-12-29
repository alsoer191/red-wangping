/**
 * 图片压缩脚本：PNG/JPG -> WebP
 * 用法：node scripts/optimize-images.mjs
 *
 * 策略：
 *  - 保持文件名不变，只改扩展名为 .webp，并删除原图；
 *  - 代码里的 import 语句同步换成 .webp；
 *  - 宽度超过 maxWidth 的等比缩小；
 *  - 质量 78，肉眼看不出差别，体积通常降 85%~92%。
 */
import { readdir, stat, unlink, writeFile, readFile } from 'node:fs/promises'
import { join, extname, basename, dirname } from 'node:path'
import { fileURLToPath } from 'node:url'
import sharp from 'sharp'

const ROOT = join(dirname(fileURLToPath(import.meta.url)), '..')
const ASSETS = join(ROOT, 'src', 'assets')
const SRC_DIR = join(ROOT, 'src')

const MAX_WIDTH = 1600   // 详情页大图足够，避免 4K 原图
const QUALITY = 78

async function walk(dir) {
  const out = []
  for (const entry of await readdir(dir, { withFileTypes: true })) {
    const full = join(dir, entry.name)
    if (entry.isDirectory()) out.push(...await walk(full))
    else out.push(full)
  }
  return out
}

async function walkCode(dir) {
  const out = []
  for (const entry of await readdir(dir, { withFileTypes: true })) {
    const full = join(dir, entry.name)
    if (entry.isDirectory()) out.push(...await walkCode(full))
    else if (/\.(vue|js|ts|mjs)$/.test(entry.name)) out.push(full)
  }
  return out
}

const files = (await walk(ASSETS)).filter((f) => /\.(png|jpe?g)$/i.test(f))
if (!files.length) {
  console.log('没有找到需要压缩的图片。')
  process.exit(0)
}

let before = 0
let after = 0
const renamed = new Map()   // 旧文件名 -> 新文件名

for (const file of files) {
  const sizeBefore = (await stat(file)).size
  const isPng = /\.png$/i.test(file)
  const outFile = file.replace(/\.(png|jpe?g)$/i, '.webp')

  let pipeline = sharp(file).resize({
    width: MAX_WIDTH,
    withoutEnlargement: true,
    fit: 'inside',
  })

  // PNG（多为插画/截图）用无损感更强的参数；照片类用常规有损
  pipeline = pipeline.webp({
    quality: QUALITY,
    effort: 5,
    ...(isPng ? { nearLossless: true, quality: 82 } : {}),
  })

  await pipeline.toFile(outFile)
  const sizeAfter = (await stat(outFile)).size

  await unlink(file)
  renamed.set(basename(file), basename(outFile))

  before += sizeBefore
  after += sizeAfter
  const pct = (100 - (sizeAfter / sizeBefore) * 100).toFixed(0)
  console.log(
    `${basename(file).padEnd(18)} ${(sizeBefore / 1024).toFixed(0).padStart(5)} KB -> ` +
    `${(sizeAfter / 1024).toFixed(0).padStart(5)} KB  (-${pct}%)`
  )
}

// 同步修改代码里的 import 引用
const codeFiles = await walkCode(SRC_DIR)
let patched = 0
for (const f of codeFiles) {
  const original = await readFile(f, 'utf8')
  let next = original
  for (const [oldName, newName] of renamed) {
    const re = new RegExp(oldName.replace(/[.*+?^${}()|[\]\\]/g, '\\$&'), 'g')
    next = next.replace(re, newName)
  }
  if (next !== original) {
    await writeFile(f, next, 'utf8')
    patched++
  }
}

console.log('\n────────────────────────────────')
console.log(`图片数量：${files.length}`)
console.log(`压缩前：  ${(before / 1024 / 1024).toFixed(2)} MB`)
console.log(`压缩后：  ${(after / 1024 / 1024).toFixed(2)} MB`)
console.log(`总体积：  减少 ${(100 - (after / before) * 100).toFixed(1)}%`)
console.log(`已更新引用：${patched} 个代码文件`)