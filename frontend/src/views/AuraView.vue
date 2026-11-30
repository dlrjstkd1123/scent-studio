<script setup>
import { computed, onMounted, ref } from 'vue'
import ScentAura from '@/components/aura/ScentAura.vue'
import AppIcon from '@/components/common/AppIcon.vue'
import SiteHeader from '@/components/layout/SiteHeader.vue'
import { useNoteDictionaryStore } from '@/stores/noteDictionary'
import { buildMood } from '@/utils/scentProfile'

/**
 * 향 아우라.
 * 계열을 고르고 비중을 조절하면, 그 조합의 연기 불꽃 아우라를 실시간으로 보여준다.
 * 색은 DB 의 향 계열 색(scent_family.hex_color_code)을 쓴다.
 */

/** 한 번에 섞을 수 있는 계열 수 (아우라가 상위 4개까지 표현) */
const MAX_PICK = 4
/** 새로 고른 향의 처음 값 (0~100). 100 이면 고르자마자 다른 향과 같은 비율로 들어간다 */
const DEFAULT_WEIGHT = 100

const PRESETS = [
  { name: '우디 · 머스크 · 플로럴', mix: { WOODY: 40, MUSK: 35, FLORAL: 25 } },
  { name: '시트러스 · 그린 · 아쿠아틱', mix: { CITRUS: 45, GREEN: 30, AQUATIC: 25 } },
  { name: '앰버 · 구르망 · 스파이시', mix: { AMBER: 45, GOURMAND: 35, SPICY: 20 } },
  { name: '플로럴 · 파우더리 · 머스크', mix: { FLORAL: 45, POWDERY: 30, MUSK: 25 } }
]

const dict = useNoteDictionaryStore()

/** 계열 코드 → 비중 (0~100, 화면에서 합이 100 이 되도록 다시 계산) */
/** 처음에는 아무것도 고르지 않은 상태 (별빛 배경만 보인다) */
const mix = ref({})

const picked = computed(() => Object.keys(mix.value))

/** 아우라 · 범례 · 비중 목록 (고른 순서 그대로, % 는 합 100 기준) */
/**
 * 슬라이더 값(0~100, 향마다 따로) → 비율(%).
 * 예: 100 · 100 · 100 → 33 · 33 · 34, 50 · 100 · 100 → 20 · 40 · 40. 합이 정확히 100 이 되게 반올림한다
 */
const toShares = (values) => {
  const total = values.reduce((a, b) => a + b, 0)
  if (!total) return values.map(() => 0)
  const raw = values.map((v) => (v / total) * 100)
  const shares = raw.map(Math.floor)
  let rest = 100 - shares.reduce((a, b) => a + b, 0)
  raw
    .map((r, i) => [r - shares[i], i])
    .sort((a, b) => b[0] - a[0])
    .forEach(([, i]) => {
      if (rest > 0) {
        shares[i] += 1
        rest -= 1
      }
    })
  return shares
}

const shares = computed(() => toShares(picked.value.map((code) => mix.value[code])))

const auraFamilies = computed(() =>
  picked.value
    .map((code, i) => {
      const family = dict.familyByCode.get(code)
      return {
        code,
        name: family?.familyNameKo || code,
        color: family?.hexColorCode || '#C9A46A',
        value: mix.value[code],
        pct: shares.value[i]
      }
    })
)

const auraLabel = computed(() =>
  `향 아우라: ${auraFamilies.value.map((f) => `${f.name} ${f.pct}%`).join(', ')}`
)

const activePreset = computed(() =>
  PRESETS.findIndex((p) => {
    const keys = Object.keys(p.mix)
    const sameKeys = keys.length === picked.value.length && keys.every((k) => k in mix.value)
    return sameKeys && keys.every((k) => p.mix[k] === mix.value[k])
  })
)

const applyPreset = (preset) => {
  mix.value = { ...preset.mix }
}

/** 비중이 큰 계열부터 보고 분위기 문장 · 키워드를 만든다 */
const mood = computed(() =>
  buildMood(
    [...auraFamilies.value]
      .filter((f) => f.pct > 0)
      .sort((a, b) => b.pct - a.pct)
      .map((f) => ({ family: { familyCode: f.code } }))
  )
)

// ------------------------------------------------------------------ 화면 이동 · 안내 · 크게 보기
const builderRef = ref(null)
const stageRef = ref(null)
const guideOpen = ref(false)
/** 아이폰 Safari 처럼 전체 화면을 지원하지 않으면 버튼을 숨긴다 */
const canFullscreen = Boolean(document.fullscreenEnabled)

const goBuilder = () => {
  builderRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

const toggleFullscreen = () => {
  if (document.fullscreenElement) document.exitFullscreen()
  else stageRef.value.requestFullscreen().catch((err) => console.log(err))
}

const toggle = (code) => {
  const next = { ...mix.value }
  if (code in next) {
    delete next[code]
  } else {
    if (picked.value.length >= MAX_PICK) return
    next[code] = DEFAULT_WEIGHT
  }
  mix.value = next
}

const setWeight = (code, value) => {
  mix.value = { ...mix.value, [code]: Number(value) }
}

const isFull = (code) => !(code in mix.value) && picked.value.length >= MAX_PICK

onMounted(() => {
  dict.load()
})
</script>

<template>
  <div class="aura-page">
    <SiteHeader />

    <section class="hero">
      <div class="hero-bg" aria-hidden="true" />
      <div class="hero-inner container">
        <p class="eyebrow">SCENT AURA</p>
        <h1 class="title">향이 빚어내는<br />당신만의 분위기</h1>
        <p class="desc">
          향 계열을 조합하고 비중을 조절해<br />
          지금, 당신의 무드를 향으로 시각화해 보세요.
        </p>
        <div class="actions">
          <button type="button" class="btn btn-primary" @click="goBuilder">
            아우라 만들기
            <AppIcon name="arrow" :size="18" />
          </button>
          <button
            type="button"
            class="btn btn-outline"
            :aria-expanded="guideOpen"
            aria-controls="aura-guide"
            @click="guideOpen = !guideOpen"
          >
            {{ guideOpen ? '가이드 닫기' : '가이드 보기' }}
          </button>
        </div>
        <ol v-if="guideOpen" id="aura-guide" class="guide">
          <li>추천 조합을 누르거나 향 계열을 최대 {{ MAX_PICK }}개 골라요.</li>
          <li>비중 막대를 움직이면 연기의 크기와 짙기가 달라져요.</li>
          <li>
            계열마다 연기의 성격이 달라요. 시트러스는 빠르고 가볍게, 우디 · 레더는 느리고 묵직하게,
            머스크 · 파우더리는 부드럽게 퍼져요.
          </li>
        </ol>
      </div>
    </section>

    <main ref="builderRef" class="layout container">
      <section ref="stageRef" class="stage" aria-label="아우라 미리보기">
        <ScentAura :families="auraFamilies" :label="auraLabel" />
        <p class="stage-title" aria-hidden="true">Your Scent Aura</p>
        <button
          v-if="canFullscreen"
          type="button"
          class="full-btn"
          aria-label="전체 화면으로 보기 · 닫기"
          @click="toggleFullscreen"
        >
          <AppIcon name="expand" :size="20" />
        </button>
        <ul class="legend">
          <li v-for="f in auraFamilies" :key="f.code">
            <i :style="{ background: f.color }" aria-hidden="true" />
            {{ f.name }} <b>{{ f.pct }}%</b>
          </li>
        </ul>
      </section>

      <section class="panel" aria-label="아우라 조합">
        <h2 class="panel-title main">향 조합 설정</h2>
        <div class="presets">
          <button
            v-for="(p, i) in PRESETS"
            :key="p.name"
            type="button"
            class="preset"
            :class="{ on: activePreset === i }"
            :aria-pressed="activePreset === i"
            @click="applyPreset(p)"
          >
            {{ p.name }}
          </button>
        </div>

        <h2 class="panel-title">
          향 계열 선택
          <small>최대 {{ MAX_PICK }}개</small>
        </h2>
        <p v-if="dict.error" class="notice" role="status">{{ dict.error }}</p>
        <div class="chips">
          <button
            v-for="f in dict.families"
            :key="f.familyCode"
            type="button"
            class="chip"
            :class="{ on: picked.includes(f.familyCode) }"
            :aria-pressed="picked.includes(f.familyCode)"
            :disabled="isFull(f.familyCode)"
            @click="toggle(f.familyCode)"
          >
            <i :style="{ background: f.hexColorCode }" aria-hidden="true" />{{ f.familyNameKo }}
          </button>
        </div>

        <h2 class="panel-title">비중 조절</h2>
        <p v-if="!auraFamilies.length" class="empty">
          향 계열을 골라 보세요. 고른 향의 연기가 피어올라요.
        </p>
        <ul v-else class="sliders">
          <li v-for="f in auraFamilies" :key="f.code">
            <label :for="`w-${f.code}`">
              <i :style="{ background: f.color }" aria-hidden="true" />
              {{ f.name }}
            </label>
            <input
              :id="`w-${f.code}`"
              type="range"
              min="0"
              max="100"
              step="5"
              :value="mix[f.code]"
              :style="{ '--fill': `${mix[f.code]}%` }"
              @input="setWeight(f.code, $event.target.value)"
            />
            <span class="value">{{ f.value }}</span>
            <b class="share" :title="`전체 중 ${f.pct}%`">{{ f.pct }}%</b>
          </li>
        </ul>

        <div v-if="mood.headline" class="mood">
          <h2 class="mood-title">무드 설명</h2>
          <p class="mood-headline">{{ mood.headline }}</p>
          <ul class="mood-words" aria-label="무드 키워드">
            <li v-for="w in mood.words" :key="w">#{{ w }}</li>
          </ul>
        </div>
      </section>
    </main>
  </div>
</template>

<style scoped>
.aura-page {
  min-height: 100vh;
  background: #f6f0e9;
  color: var(--c-text);
}

.container {
  width: min(var(--container), 100% - 48px);
  margin-inline: auto;
}

/* ------------------------------------------------------------------ 상단 소개 */
.hero {
  position: relative;
  display: flex;
  align-items: center;
  min-height: 480px;
  padding: calc(76px + 28px) 0 40px;
  background: var(--c-brown-950);
  color: #fbf4ea;
}

.hero-bg {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(
      90deg,
      rgba(36, 24, 16, 0.92) 0%,
      rgba(36, 24, 16, 0.66) 42%,
      rgba(36, 24, 16, 0.08) 76%
    ),
    url('../assets/images/home/hero-atelier.webp') 72% 100% / cover;
}

.hero-inner {
  position: relative;
}

.eyebrow {
  font-family: var(--f-serif-en);
  font-size: 14px;
  letter-spacing: 0.34em;
  color: var(--c-gold-light);
}

.title {
  margin-top: 14px;
  font-family: var(--f-serif-kr);
  font-size: clamp(32px, 3.6vw, 52px);
  font-weight: 500;
  line-height: 1.34;
}

.desc {
  margin-top: 16px;
  font-size: 16px;
  line-height: 1.7;
  color: rgba(251, 244, 234, 0.88);
}

.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 26px;
}

.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  min-width: 160px;
  height: 48px;
  padding: 0 26px;
  border-radius: 999px;
  font-size: 15px;
  font-weight: 500;
}

.btn-primary {
  border: 1px solid rgba(255, 228, 196, 0.35);
  background: var(--c-brown-500);
  color: #fff;
}

.btn-primary:hover {
  background: #9b6a42;
}

.btn-outline {
  border: 1px solid rgba(255, 244, 230, 0.7);
  color: #fff;
}

.btn-outline:hover {
  background: rgba(255, 244, 230, 0.12);
}

.guide {
  max-width: 520px;
  margin: 18px 0 0;
  padding: 14px 18px 14px 36px;
  border: 1px solid rgba(251, 244, 234, 0.22);
  border-radius: 14px;
  background: rgba(24, 15, 9, 0.72);
  font-size: 13px;
  line-height: 1.7;
  word-break: keep-all;
}

/* ------------------------------------------------------------------ 아우라 · 설정 */
.layout {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(0, 1fr);
  gap: 56px;
  align-items: stretch;
  padding: 32px 0 72px;
  scroll-margin-top: 76px;
}

.stage {
  position: relative;
  min-height: 700px;
  overflow: hidden;
  border-radius: 6px;
  background: #120b07;
  color: #f3e9dc;
  box-shadow: 0 18px 40px rgba(75, 52, 40, 0.18);
}

/* 캔버스의 크기가 칸 높이를 밀어 늘리지 않게, 칸에 맞춰 깐다 */
.stage :deep(.aura) {
  position: absolute;
  inset: 0;
}

.stage:fullscreen {
  height: 100%;
  min-height: 0;
  border-radius: 0;
}

.panel {
  display: flex;
  flex-direction: column;
}

.stage-title {
  position: absolute;
  top: 22px;
  left: 32px;
  font-family: var(--f-serif-en);
  font-size: 20px;
  letter-spacing: 0.04em;
  pointer-events: none;
}

.full-btn {
  position: absolute;
  top: 16px;
  right: 16px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 10px;
  color: #f3e9dc;
}

.full-btn:hover {
  background: rgba(243, 233, 220, 0.14);
}

.legend {
  position: absolute;
  left: 16px;
  right: 16px;
  bottom: 20px;
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 6px 22px;
  font-size: 13px;
  pointer-events: none;
}

.legend li,
.sliders label {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.legend i,
.sliders i,
.chip i {
  flex: none;
  width: 11px;
  height: 11px;
  border-radius: 50%;
  box-shadow: 0 0 0 1px rgba(58, 36, 22, 0.15);
}

.panel-title {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin: 24px 0 12px;
  font-size: 17px;
  font-weight: 700;
}

.panel-title.main {
  margin-top: 0;
  font-size: 22px;
}

.panel-title small {
  font-size: 12px;
  font-weight: 400;
  color: var(--c-muted);
}

.presets,
.chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.preset,
.chip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 36px;
  padding: 0 14px;
  border: 1px solid #dccbb8;
  border-radius: 999px;
  background: #faf5ee;
  font-size: 13px;
  white-space: nowrap;
  transition:
    background-color 0.2s ease,
    border-color 0.2s ease,
    color 0.2s ease;
}

.preset:hover,
.chip:hover:not(:disabled) {
  border-color: var(--c-brown-500);
}

.preset.on,
.chip.on {
  border-color: #6b4a35;
  background: #6b4a35;
  color: #fff;
}

.chip.on i {
  box-shadow: 0 0 0 2px #fff;
}

.chip:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.sliders li {
  display: grid;
  grid-template-columns: 100px 1fr 32px 54px;
  align-items: center;
  gap: 14px;
  padding-block: 7px;
  font-size: 14px;
}

.sliders input {
  width: 100%;
  height: 22px;
  margin: 0;
  appearance: none;
  background: transparent;
  cursor: pointer;
}

.sliders input::-webkit-slider-runnable-track {
  height: 8px;
  border-radius: 999px;
  background: linear-gradient(90deg, #6b4a35 var(--fill), #e4d9cc var(--fill));
}

.sliders input::-webkit-slider-thumb {
  width: 18px;
  height: 18px;
  margin-top: -5px;
  appearance: none;
  border: 2px solid #fff;
  border-radius: 50%;
  background: #b08568;
  box-shadow: 0 2px 6px rgba(75, 52, 40, 0.3);
}

.sliders input::-moz-range-track {
  height: 8px;
  border-radius: 999px;
  background: #e4d9cc;
}

.sliders input::-moz-range-progress {
  height: 8px;
  border-radius: 999px;
  background: #6b4a35;
}

.sliders input::-moz-range-thumb {
  width: 14px;
  height: 14px;
  border: 2px solid #fff;
  border-radius: 50%;
  background: #b08568;
}

.value {
  text-align: right;
  font-variant-numeric: tabular-nums;
  color: var(--c-muted);
}

.share {
  padding: 3px 0;
  border-radius: 999px;
  background: #e6d8c8;
  font-size: 13px;
  text-align: center;
  font-variant-numeric: tabular-nums;
}

.sliders {
  margin-bottom: 22px;
}

.mood {
  margin-top: auto;
  padding: 18px 22px 20px;
  border: 1px solid #e0d3c4;
  border-radius: 14px;
  background: #f1e9df;
}

.mood-title {
  margin: 0;
  font-size: 14px;
  font-weight: 700;
}

.mood-headline {
  margin-top: 8px;
  font-family: var(--f-serif-kr);
  font-size: 19px;
  font-weight: 500;
  text-align: center;
}

.mood-words {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 4px 14px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #ddcfbf;
  font-size: 13px;
  color: #6b4a35;
}

.empty,
.notice {
  font-size: 13px;
  line-height: 1.6;
  color: var(--c-muted);
}

@media (max-width: 1023px) {
  .hero {
    padding-top: 44px;
  }

  .layout {
    grid-template-columns: 1fr;
    gap: 28px;
    scroll-margin-top: 58px;
  }

  .stage {
    height: 62vh;
    min-height: 420px;
  }
}

@media (max-width: 767px) {
  .container {
    width: calc(100% - 32px);
  }

  .hero {
    min-height: 0;
    padding: 40px 0 36px;
  }

  .hero-bg {
    background:
      linear-gradient(180deg, rgba(28, 18, 11, 0.76), rgba(28, 18, 11, 0.62)),
      url('../assets/images/home/hero-atelier.webp') 74% 100% / cover;
  }

  .desc {
    font-size: 14px;
  }

  .btn {
    flex: 1;
    min-width: 0;
    padding: 0 12px;
  }

  .layout {
    padding: 20px 0 48px;
  }

  .stage {
    height: 52vh;
    min-height: 360px;
  }

  .stage:fullscreen {
    height: 100%;
  }

  .stage-title {
    left: 18px;
    font-size: 17px;
  }

  .sliders li {
    grid-template-columns: 1fr 32px 54px;
    row-gap: 2px;
  }

  .sliders label {
    grid-column: 1;
  }

  .sliders input {
    grid-column: 1 / -1;
    grid-row: 2;
  }
}
</style>
