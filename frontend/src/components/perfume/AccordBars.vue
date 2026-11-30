<script setup>
import { computed } from 'vue'
import { ACCORD_LABELS } from '@/utils/fragella'

/**
 * 메인 어코드를 계열별로 묶어 10칸으로 보여준다.
 * 칸 수 · 강도 이름은 Fragella 의 강도 단어가 아니라 "향 계열 비중(추정)"으로 정한다.
 * 계열이 100% 를 나눠 가지므로 30% 안팎도 높은 값이다 → 칸 수는 퍼센트에 비례하지 않고
 * 강도에 맞춘 고정 기준(LEVELS)을 쓴다. 실제 배합량이 아니다.
 */
const props = defineProps({
  /** buildProfile().familyRows (비중 큰 순, 계열마다 한 줄. inOther 는 "기타" 묶음) */
  families: { type: Array, required: true },
  /** buildProfile().unmappedAccords */
  unmapped: { type: Array, default: () => [] },
  /** 계열 분류 사전을 불러왔는지. 불러오기 전에는 계열을 판단할 수 없다 */
  ready: { type: Boolean, default: false },
  failed: { type: Boolean, default: false }
})

const CELLS = 10

/** 비중(%)이 min 이상이면 그 칸 수 · 강도 이름 (큰 기준부터, 0% 는 해당 없음) */
const LEVELS = [
  { min: 36, cells: 10, label: '매우 강함' },
  { min: 31, cells: 9, label: '매우 강함' },
  { min: 26, cells: 8, label: '강함' },
  { min: 21, cells: 7, label: '강함' },
  { min: 16, cells: 5, label: '보통' },
  { min: 11, cells: 4, label: '보통' },
  { min: 6, cells: 3, label: '은은함' },
  { min: 1, cells: 2, label: '은은함' }
]

const nameOf = (accord) => ACCORD_LABELS[accord.toLowerCase()] || accord

/** 점수가 있는 계열을 모두 보여준다 (어코드 없이 향료만 있는 계열 포함) */
const rows = computed(() =>
  props.families.map((f) => {
    const matched = LEVELS.find((l) => f.pct >= l.min)
    return {
      ...f,
      cells: matched?.cells || 0,
      level: matched?.label || '',
      notes: f.noteNames.join(' · '),
      accords: f.accordNames.map(nameOf).join(' · ')
    }
  })
)

/** 주요 계열 → "기타" 묶음 순. 묶음의 퍼센트는 도넛의 "기타"와 같은 합계 */
const groups = computed(() => {
  const main = rows.value.filter((r) => !r.inOther)
  const other = rows.value.filter((r) => r.inOther)
  return [
    { key: 'main', rows: main },
    { key: 'other', rows: other, pct: other.reduce((sum, r) => sum + r.pct, 0) }
  ].filter((g) => g.rows.length)
})
</script>

<template>
  <p v-if="!ready" class="empty" role="status">
    {{ failed ? '향 계열 정보를 불러오지 못해 계열별로 보여줄 수 없어요.' : '향 계열 정보를 불러오는 중이에요…' }}
  </p>
  <div v-else-if="rows.length || unmapped.length">
    <p v-if="rows.length" class="caption">
      숫자는 노트 위치와 어코드 강도 점수로 계산한 향 계열 비중(추정)이에요.
      막대 아래 향료는 같은 계열의 향료이며, 향료별 비율은 알 수 없어요.
    </p>
    <div v-for="g in groups" :key="g.key">
      <h3 v-if="g.key === 'other'" class="other-title">
        기타
        <span class="other-pct">{{ g.pct }}%</span>
      </h3>
      <ul class="accords">
        <li
          v-for="r in g.rows"
          :key="r.code"
          class="accord"
        >
          <span class="family">{{ r.label }}</span>
          <span class="cells" aria-hidden="true">
            <span
              v-for="n in CELLS"
              :key="n"
              class="cell"
              :class="{ on: n <= r.cells }"
            />
          </span>
          <span class="pct">{{ r.pct }}%</span>
          <span class="level">{{ r.level }}</span>
          <dl class="detail">
            <dt>향료</dt>
            <dd class="notes">{{ r.notes || '-' }}</dd>
            <dt>어코드</dt>
            <dd>{{ r.accords || '-' }}</dd>
          </dl>
        </li>
      </ul>
    </div>
    <p v-if="unmapped.length" class="note">
      * 계열이 정해지지 않아 계산에서 뺀 어코드: {{ unmapped.map(nameOf).join(' · ') }}
    </p>
    <p v-if="rows.length" class="note">
      * 게이지는 추정 비중을 정해진 기준에 따라 보여줘요. 칸 수는 퍼센트에 비례하지 않아요.
      31% 이상 매우 강함, 21~30% 강함, 11~20% 보통, 1~10% 은은함(0%는 빈 칸).
      실제 함량이 아니에요.
    </p>
  </div>
  <p v-else class="empty">계열별로 보여줄 수 있는 향료나 어코드가 없어요.</p>
</template>

<style scoped>
.accord {
  display: grid;
  grid-template-columns: 76px 1fr 40px 62px;
  align-items: center;
  column-gap: 12px;
  padding-block: 7px;
  font-size: 14px;
}

/* 도넛의 "기타"에 해당하는 계열의 제목: 위의 "메인 어코드" 제목과 같은 모양 */
.other-title {
  margin: 22px 0 8px;
  font-size: 19px;
  font-weight: 700;
}

.other-pct {
  margin-left: 6px;
  font-size: 13px;
  font-weight: 500;
  color: var(--c-muted);
}

.family {
  font-weight: 700;
  color: var(--c-text);
}

.cells {
  display: grid;
  grid-template-columns: repeat(10, 1fr);
  gap: 3px;
}

.cell {
  height: 12px;
  border-radius: 2px;
  background: var(--c-cell-empty);
}

.cell.on {
  background: var(--c-brown-600);
}

.pct {
  text-align: right;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}

.level {
  text-align: right;
}

.detail {
  grid-column: 2 / -1;
  display: grid;
  grid-template-columns: 44px 1fr;
  gap: 2px 8px;
  margin-top: 6px;
  font-size: 12px;
  color: var(--c-muted);
  word-break: keep-all;
}

.detail dd {
  margin: 0;
}

.detail .notes {
  font-size: 13px;
  font-weight: 600;
  color: var(--c-text);
}

.caption,
.note,
.empty {
  font-size: 12px;
  color: var(--c-muted);
}

.note {
  margin-top: 10px;
  word-break: keep-all;
}

@media (max-width: 767px) {
  .accord {
    grid-template-columns: 62px 1fr 36px 56px;
    column-gap: 8px;
    font-size: 13px;
  }

  .cells {
    gap: 2px;
  }

  .other-title {
    font-size: 18px;
  }
}
</style>
