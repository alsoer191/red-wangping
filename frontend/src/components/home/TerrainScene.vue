<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as THREE from 'three'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js'

const mountRef = ref(null)
const labels = ref([]) // 屏幕上的浮动标注 {id,text,sub,x,y,visible}
const ready = ref(false)

const props = defineProps({
  // 允许点击地图上的地标（云上陵园「总览」使用）
  clickableLabels: { type: Boolean, default: false },
})
const emit = defineEmits(['select'])

function onLabelClick(id, text) {
  if (!props.clickableLabels) return
  emit('select', id, text)
}

let renderer, scene, camera, controls, animId
let ro, resizeHandler
let terrainMesh = null
let marks = []

// 王坪乡（王坪村）行政边界近似轮廓：归一化坐标 (x 右, y 下)
const BOUNDARY = [
  [0.44, 0.02], [0.50, 0.03], [0.55, 0.07], [0.57, 0.12], [0.55, 0.17],
  [0.60, 0.21], [0.63, 0.26], [0.60, 0.31], [0.65, 0.36], [0.69, 0.40],
  [0.67, 0.45], [0.72, 0.49], [0.76, 0.53], [0.73, 0.58], [0.78, 0.63],
  [0.75, 0.68], [0.79, 0.72], [0.74, 0.77], [0.77, 0.82], [0.70, 0.86],
  [0.66, 0.91], [0.60, 0.94], [0.54, 0.97], [0.47, 0.98], [0.41, 0.96],
  [0.35, 0.92], [0.29, 0.88], [0.24, 0.82], [0.20, 0.76], [0.23, 0.70],
  [0.18, 0.64], [0.21, 0.58], [0.16, 0.53], [0.20, 0.48], [0.15, 0.43],
  [0.19, 0.38], [0.24, 0.34], [0.21, 0.29], [0.26, 0.25], [0.23, 0.20],
  [0.29, 0.16], [0.33, 0.12], [0.38, 0.08],
]

// 归一化坐标 → 世界坐标（XZ 平面），用于标注与光柱
const W = 26
const D = 34
function toWorld([x, y]) {
  return { x: (x - 0.5) * W, z: (y - 0.5) * D }
}

// 归一化坐标 → 挤出截面坐标（模型绕 X 轴 -90° 后，shape.y 会映射为 -world.z）
function toShape([x, y]) {
  return { x: (x - 0.5) * W, y: (0.5 - y) * D }
}

// 关键点位（用归一化坐标放在地形面上）
const MARK_DEFS = [
  { key: 'heart', name: '铁血丹心广场', value: '19 尊石雕', at: [0.42, 0.34] },
  { key: 'avenue', name: '千秋大道', value: '341 级', at: [0.40, 0.44] },
  { key: 'monument', name: '英勇烈士纪念碑', value: '核心墓区', at: [0.45, 0.52] },
  { key: 'wall', name: '英烈纪念墙', value: '7823 名', at: [0.53, 0.60] },
  { key: 'unknown', name: '无名烈士纪念园', value: '17225 位', at: [0.56, 0.70] },
  { key: 'hospital', name: '总医院旧址', value: '1934 年', at: [0.32, 0.62] },
  { key: 'village', name: '王坪村守墓点', value: '三代守墓', at: [0.38, 0.78] },
]

function initScene() {
  const el = mountRef.value
  if (!el) return
  const width = el.clientWidth
  const height = el.clientHeight

  scene = new THREE.Scene()
  scene.fog = new THREE.FogExp2(0x050d1a, 0.008)

  camera = new THREE.PerspectiveCamera(45, width / height, 0.1, 400)
  camera.position.set(0, 30, 44)

  renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true })
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2))
  renderer.setSize(width, height)
  renderer.setClearColor(0x050d1a, 1)
  el.appendChild(renderer.domElement)

  controls = new OrbitControls(camera, renderer.domElement)
  controls.enableDamping = true
  controls.dampingFactor = 0.07
  controls.enablePan = false
  controls.minDistance = 26
  controls.maxDistance = 78
  controls.minPolarAngle = 0.35
  controls.maxPolarAngle = Math.PI / 2.25
  controls.autoRotate = true
  controls.autoRotateSpeed = 0.35
  controls.target.set(0, 2, 0)

  // 灯光
  scene.add(new THREE.AmbientLight(0x8fd8ff, 0.75))
  const key = new THREE.DirectionalLight(0x7fe6ff, 1.2)
  key.position.set(14, 26, 12)
  scene.add(key)
  const rim = new THREE.DirectionalLight(0x2f6bff, 0.9)
  rim.position.set(-16, 12, -14)
  scene.add(rim)

  buildTerrain()
  buildBaseRings()
  buildStars()

  resizeHandler = () => onResize()
  window.addEventListener('resize', resizeHandler)
  if (window.ResizeObserver) {
    ro = new ResizeObserver(() => onResize())
    ro.observe(el)
  }

  ready.value = true
  animate()
}

// —— 地形主体 ——
function buildTerrain() {
  const shape = new THREE.Shape()
  BOUNDARY.forEach((p, i) => {
    const { x, y } = toShape(p)
    if (i === 0) shape.moveTo(x, y)
    else shape.lineTo(x, y)
  })
  shape.closePath()

  const depth = 2.6
  const geo = new THREE.ExtrudeGeometry(shape, {
    depth,
    bevelEnabled: true,
    bevelSize: 0.16,
    bevelThickness: 0.16,
    bevelSegments: 2,
    steps: 1,
  })

  const mat = new THREE.MeshStandardMaterial({
    color: 0x0b2748,
    metalness: 0.55,
    roughness: 0.42,
    emissive: 0x062c4d,
    emissiveIntensity: 0.85,
  })
  terrainMesh = new THREE.Mesh(geo, mat)
  // 让挤出方向朝上：绕 X 轴 -90°
  terrainMesh.rotation.x = -Math.PI / 2
  terrainMesh.position.y = 0
  scene.add(terrainMesh)

  // 发光轮廓（顶面边缘）
  const outlinePts = BOUNDARY.map((p) => {
    const { x, z } = toWorld(p)
    return new THREE.Vector3(x, depth + 0.02, z)
  })
  const curve = new THREE.CatmullRomCurve3(outlinePts, true)
  const smooth = curve.getPoints(BOUNDARY.length * 3)
  const edgeGeo = new THREE.BufferGeometry().setFromPoints(smooth)

  const edgeLine = new THREE.Line(
    edgeGeo,
    new THREE.LineBasicMaterial({ color: 0x5fe0ff, transparent: true, opacity: 0.95 })
  )
  scene.add(edgeLine)

  // 外发光（更粗更透的一层）
  const glowLine = new THREE.Line(
    edgeGeo.clone(),
    new THREE.LineBasicMaterial({ color: 0x2fb6ff, transparent: true, opacity: 0.35 })
  )
  glowLine.scale.set(1.015, 1, 1.015)
  glowLine.position.y = 0.02
  scene.add(glowLine)

  // 点位光柱
  marks = MARK_DEFS.map((def, idx) => {
    const { x, z } = toWorld(def.at)
    const topY = depth

    // 光柱（高度错开，让顶部标注不相互遮挡）
    const beamH = 4.6 + (idx % 3) * 1.9
    const beamGeo = new THREE.CylinderGeometry(0.055, 0.11, beamH, 10, 1, true)
    const beamMat = new THREE.MeshBasicMaterial({
      color: 0x6fe8ff,
      transparent: true,
      opacity: 0.55,
      blending: THREE.AdditiveBlending,
      depthWrite: false,
      side: THREE.DoubleSide,
    })
    const beam = new THREE.Mesh(beamGeo, beamMat)
    beam.position.set(x, topY + beamH / 2, z)
    scene.add(beam)

    // 光柱底部光圈
    const ringGeo = new THREE.RingGeometry(0.42, 0.62, 28)
    const ringMat = new THREE.MeshBasicMaterial({
      color: 0x7feaff,
      transparent: true,
      opacity: 0.7,
      side: THREE.DoubleSide,
      blending: THREE.AdditiveBlending,
      depthWrite: false,
    })
    const ring = new THREE.Mesh(ringGeo, ringMat)
    ring.rotation.x = -Math.PI / 2
    ring.position.set(x, topY + 0.06, z)
    scene.add(ring)

    // 顶部光点
    const dot = new THREE.Mesh(
      new THREE.SphereGeometry(0.16, 12, 12),
      new THREE.MeshBasicMaterial({ color: 0xd8f7ff })
    )
    dot.position.set(x, topY + beamH, z)
    scene.add(dot)

    return { ...def, pos: new THREE.Vector3(x, topY + beamH + 0.5, z), ring, beam, phase: Math.random() * Math.PI * 2 }
  })

  // 初始化屏幕标注
  labels.value = marks.map((m, i) => ({
    id: m.key,
    text: m.name,
    sub: m.value,
    x: 0,
    y: 0,
    visible: false,
  }))
}

// —— 底座光环 ——
function buildBaseRings() {
  const group = new THREE.Group()
  for (let i = 0; i < 3; i++) {
    const r = 16 + i * 4.5
    const ring = new THREE.Mesh(
      new THREE.RingGeometry(r, r + 0.14, 96),
      new THREE.MeshBasicMaterial({
        color: 0x2f8fd8,
        transparent: true,
        opacity: 0.28 - i * 0.06,
        side: THREE.DoubleSide,
        blending: THREE.AdditiveBlending,
        depthWrite: false,
      })
    )
    ring.rotation.x = -Math.PI / 2
    ring.position.y = -0.9 - i * 0.5
    group.add(ring)
  }
  // 底部圆盘光晕
  const disc = new THREE.Mesh(
    new THREE.CircleGeometry(21, 64),
    new THREE.MeshBasicMaterial({ color: 0x0a3a63, transparent: true, opacity: 0.28, depthWrite: false })
  )
  disc.rotation.x = -Math.PI / 2
  disc.position.y = -1.2
  group.add(disc)
  scene.add(group)
  group.userData.spin = true
  buildBaseRings.group = group
}

// —— 背景星点 ——
function buildStars() {
  const N = 420
  const pos = new Float32Array(N * 3)
  for (let i = 0; i < N; i++) {
    pos[i * 3] = (Math.random() - 0.5) * 160
    pos[i * 3 + 1] = Math.random() * 60 - 4
    pos[i * 3 + 2] = (Math.random() - 0.5) * 160
  }
  const geo = new THREE.BufferGeometry()
  geo.setAttribute('position', new THREE.BufferAttribute(pos, 3))
  const pts = new THREE.Points(
    geo,
    new THREE.PointsMaterial({ color: 0x9fd8ff, size: 0.34, transparent: true, opacity: 0.75, depthWrite: false })
  )
  scene.add(pts)
}

// —— 每帧渲染 + 标注投影 ——
const tmpV = new THREE.Vector3()
function animate() {
  animId = requestAnimationFrame(animate)
  const t = performance.now() / 1000

  if (controls) controls.update()

  // 保证投影矩阵是最新的（否则首帧标注位置会偏移）
  camera.updateMatrixWorld()

  // 光柱呼吸
  marks.forEach((m, i) => {
    const pulse = 0.45 + Math.sin(t * 1.6 + m.phase) * 0.25
    if (m.beam) m.beam.material.opacity = pulse
    if (m.ring) {
      const s = 1 + Math.sin(t * 1.6 + m.phase) * 0.18
      m.ring.scale.set(s, s, s)
    }
    // 标注投影
    const label = labels.value[i]
    if (label && renderer) {
      tmpV.copy(m.pos).project(camera)
      const el = mountRef.value
      if (el) {
        const w = el.clientWidth
        const h = el.clientHeight
        label.x = (tmpV.x * 0.5 + 0.5) * w
        label.y = (-tmpV.y * 0.5 + 0.5) * h
        label.visible = tmpV.z < 1
      }
    }
  })

  if (buildBaseRings.group) buildBaseRings.group.rotation.y += 0.0009

  renderer.render(scene, camera)
}

function onResize() {
  const el = mountRef.value
  if (!el || !renderer || !camera) return
  const w = el.clientWidth
  const h = el.clientHeight
  if (w === 0 || h === 0) return
  renderer.setSize(w, h)
  camera.aspect = w / h
  camera.updateProjectionMatrix()
}

onMounted(() => {
  // 地标名称使用组件内置定义（7 个），保证与地图点位一一对应
  initScene()
})

onBeforeUnmount(() => {
  if (animId) cancelAnimationFrame(animId)
  if (resizeHandler) window.removeEventListener('resize', resizeHandler)
  if (ro) ro.disconnect()
  if (renderer) {
    renderer.dispose()
    const el = mountRef.value
    if (el && renderer.domElement && el.contains(renderer.domElement)) {
      el.removeChild(renderer.domElement)
    }
  }
  scene = null
  camera = null
  controls = null
})
</script>

<template>
  <div class="terrain-wrap">
    <div ref="mountRef" class="terrain-canvas"></div>

    <!-- 地标浮动标注 -->
    <div
      v-for="l in labels"
      :key="l.id"
      class="map-label"
      :class="{ clickable: clickableLabels }"
      :style="{ left: l.x + 'px', top: l.y + 'px', opacity: l.visible ? 1 : 0 }"
      @click="onLabelClick(l.id, l.text)"
    >
      <span class="ml-dot"></span>
      <span class="ml-name">{{ l.text }}</span>
      <span class="ml-sub">{{ l.sub }}</span>
    </div>

    <!-- 底部标题（参考图 2） -->
    <div class="terrain-caption">
      <div class="tc-cn">王坪村 · 川陕革命根据地</div>
      <div class="tc-en">WANGPING VILLAGE · SICHUAN</div>
    </div>

    <div class="terrain-tip">拖拽旋转 · 滚轮缩放</div>
  </div>
</template>

<style scoped>
.terrain-wrap {
  position: absolute;
  inset: 0;
  overflow: hidden;
  background: radial-gradient(ellipse at 50% 30%, #0a1c33 0%, #050d1a 55%, #03070f 100%);
}
.terrain-canvas {
  position: absolute;
  inset: 0;
}
.map-label {
  position: absolute;
  transform: translate(-50%, -100%);
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 10px;
  background: rgba(8, 28, 48, 0.78);
  border: 1px solid rgba(111, 232, 255, 0.45);
  border-radius: 3px;
  white-space: nowrap;
  pointer-events: none;
  transition: opacity 300ms ease;
  box-shadow: 0 0 16px rgba(47, 182, 255, 0.25);
}
.ml-dot {
  width: 5px; height: 5px; border-radius: 50%;
  background: #7feaff;
  box-shadow: 0 0 8px #7feaff;
}
.ml-name { font-size: 12px; color: #d7f6ff; letter-spacing: 0.02em; }
.map-label.clickable { pointer-events: auto; cursor: pointer; }
.map-label.clickable:hover {
  background: rgba(30, 90, 140, 0.92);
  border-color: #7feaff;
  box-shadow: 0 0 22px rgba(95, 224, 255, 0.55);
}
.ml-sub {
  font-size: 11px;
  color: #6fe8ff;
  border-left: 1px solid rgba(111, 232, 255, 0.35);
  padding-left: 6px;
}
.terrain-caption {
  position: absolute;
  left: 50%;
  bottom: 26px;
  transform: translateX(-50%);
  text-align: center;
  pointer-events: none;
}
.tc-cn {
  font-family: var(--font-serif);
  font-size: 22px;
  letter-spacing: 0.24em;
  color: #d8f4ff;
  text-shadow: 0 0 18px rgba(95, 224, 255, 0.55);
}
.tc-en {
  margin-top: 4px;
  font-size: 10px;
  letter-spacing: 0.34em;
  color: rgba(111, 232, 255, 0.6);
}
.terrain-tip {
  position: absolute;
  right: 20px;
  bottom: 18px;
  font-size: 11px;
  color: rgba(159, 216, 255, 0.5);
  letter-spacing: 0.08em;
  pointer-events: none;
}
@media (max-width: 768px) {
  .map-label { padding: 2px 7px; }
  .ml-name { font-size: 10px; }
  .ml-sub { display: none; }
  .tc-cn { font-size: 16px; }
  .terrain-tip { display: none; }
}
</style>
