<script setup>
import { computed, ref } from 'vue'

/**
 * 계열 비중(추정): 노트 위치 · 어코드 강도로 매긴 점수의 비율 → 도넛 차트. 실제 배합량이 아니다.
 * 색은 비중 순서대로 진한 갈색 → 연한 갈색. 색이 비슷하므로 이름 · % 를 항상 함께 표시한다.
 * 비율은 노트 + 메인 어코드로 계산한다 (scentProfile.js).
 */
const props = defineProps({
  /** buildProfile().segments (비중 큰 순) */
  segments: { type: Array, required: true },
  unclassified: { type: Number, default: 0 }
})

const TONES = ['#5a311c', '#85563a', '#b0805c', '#c9a889', '#d8c0a8', '#e5d7c8']
const RADIUS = 40
const LENGTH = 2 * Math.PI * RADIUS

const hovered = ref(null)

const slices = computed(() => {
  let start = 0
  return props.segments.map((s, i) => {
    const slice = {
      ...s,
      tone: TONES[i % TONES.length],
      dash: (s.pct / 100) * LENGTH,
      offset: (-start / 100) * LENGTH
    }
    start += s.pct
    return slice
  })
})

/** 가운데 글자: 가리킨 계열, 없으면 비중이 가장 큰 계열 */
const focused = computed(
  () => slices.value.find((s) => s.code === hovered.value) || slices.value[0]
)

/** 설명: 이 계열에 들어간 노트 · 어코드 수 */
const sourceText = (s) => {
  const parts = []
  if (s.noteCount) parts.push(`노트 ${s.noteCount}개`)
  if (s.accordCount) parts.push(`어코드 ${s.accordCount}개`)
  if (s.members) parts.push(s.members.join(', '))
  return parts.join(' · ')
}
</script>

<template>
  <div class="composition">
    <template v-if="slices.length">
      <p class="lead">
        <span class="lead-pct">{{ slices[0].pct }}%</span>
        {{ slices[0].label }}
      </p>

      <div class="chart">
        <div class="donut">
          <svg viewBox="0 0 100 100" aria-hidden="true">
            <circle
              v-for="s in slices"
              :key="s.code"
              cx="50"
              cy="50"
              :r="RADIUS"
              fill="none"
              :stroke="s.tone"
              stroke-width="18"
              :stroke-dasharray="`${s.dash} ${LENGTH - s.dash}`"
              :stroke-dashoffset="s.offset"
              :class="{ dim: hovered && hovered !== s.code }"
              @mouseenter="hovered = s.code"
              @mouseleave="hovered = null"
            />
          </svg>
          <p class="center" aria-hidden="true">
            <span>{{ focused.label }}</span>
            <b>{{ focused.pct }}%</b>
          </p>
        </div>

        <!-- 범례 겸 표 (값을 글자로 확인) -->
        <ul class="legend">
          <li
            v-for="s in slices"
            :key="s.code"
            :class="{ active: hovered === s.code }"
            :title="sourceText(s)"
            @mouseenter="hovered = s.code"
            @mouseleave="hovered = null"
          >
            <span class="swatch" :style="{ background: s.tone }" aria-hidden="true" />
            <span>{{ s.label }}</span>
            <span class="legend-pct">{{ s.pct }}%</span>
          </li>
        </ul>
      </div>
    </template>
    <p v-else class="empty">계열을 알 수 있는 노트 · 어코드가 없어 비율을 계산할 수 없어요.</p>

    <p v-if="unclassified" class="note">
      * 계열이 정해지지 않은 노트 {{ unclassified }}개는 비율에서 제외했어요.
    </p>
  </div>
</template>

<style scoped>
.lead {
  font-size: 24px;
  font-weight: 700;
}

.lead-pct {
  margin-right: 6px;
  font-family: var(--f-serif-en);
  font-size: 52px;
  font-style: italic;
  font-weight: 500;
  line-height: 1.1;
}

.chart {
  display: flex;
  align-items: center;
  gap: 40px;
  margin-top: 16px;
}

.donut {
  position: relative;
  flex: none;
  width: 180px;
  height: 180px;
}

.donut svg {
  width: 100%;
  height: 100%;
  /* 12시 방향에서 시작 */
  transform: rotate(-90deg);
}

.donut circle {
  transition: opacity 0.15s ease;
}

.donut circle.dim {
  opacity: 0.4;
}

.center {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  pointer-events: none;
}

.center b {
  font-size: 20px;
}

.legend {
  flex: 1;
  min-width: 0;
  max-width: 220px;
}

.legend li {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 4px 6px;
  border-radius: 6px;
  font-size: 14px;
}

.legend li.active {
  background: rgba(255, 255, 255, 0.7);
}

.swatch {
  flex: none;
  width: 13px;
  height: 13px;
  border-radius: 3px;
}

.legend-pct {
  margin-left: auto;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}

.empty,
.note {
  font-size: 12px;
  color: var(--c-muted);
}

.note {
  margin-top: 12px;
}

@media (max-width: 767px) {
  .chart {
    gap: 20px;
  }

  .donut {
    width: 132px;
    height: 132px;
  }
}
</style>
