<script setup>
import { NOTE_TYPES, UNCLASSIFIED_COLOR } from '@/utils/scentProfile'

/**
 * 삼각형의 단(위 → 아래). viewBox 300x100 을 줄 높이에 맞춰 늘린다.
 * 단마다 위 · 아래 폭이 이어지도록 좌표를 맞췄다 (50 → 100 → 150 씩 넓어짐).
 */
const SHAPES = [
  {
    path: 'M150 4C156 4 160 10 164 18L196 82Q202 96 186 95C165 93 150 102 128 96'
      + 'C112 92 96 98 104 82L136 18C140 10 144 4 150 4Z',
    from: '#f2dfc4',
    to: '#e6c9a3'
  },
  {
    path: 'M102 6C125 12 140 0 170 5C185 8 192 3 198 8L246 84Q253 97 236 96'
      + 'C200 90 170 103 130 96C100 91 80 99 62 96Q47 95 54 82Z',
    from: '#dcb995',
    to: '#c39a74'
  },
  {
    path: 'M52 6C90 14 120 0 165 6C200 12 225 2 248 7L294 82Q303 96 282 96'
      + 'L18 96Q-3 96 6 82Z',
    from: '#a67c52',
    to: '#6b4936'
  }
]

defineProps({
  /** buildProfile().notesByType */
  notesByType: { type: Object, required: true }
})
</script>

<template>
  <div class="pyramid">
    <section v-for="(type, i) in NOTE_TYPES" :key="type.key" class="tier" :class="`tier-${i}`">
      <!-- 삼각형의 한 단 -->
      <div class="slice" aria-hidden="true">
        <svg viewBox="0 0 300 100" preserveAspectRatio="none">
          <defs>
            <linearGradient :id="`note-tier-${i}`" x1="0" y1="0" x2="0.4" y2="1">
              <stop offset="0" :stop-color="SHAPES[i].from" />
              <stop offset="1" :stop-color="SHAPES[i].to" />
            </linearGradient>
          </defs>
          <path :d="SHAPES[i].path" :fill="`url(#note-tier-${i})`" />
        </svg>
        <span class="slice-label">{{ type.label }}</span>
      </div>
      <div class="tier-body">
        <header class="tier-head">
          <span class="tier-label">{{ type.label }}</span>
          <span class="tier-desc">{{ type.desc }}</span>
        </header>
        <ul class="notes">
          <li
            v-for="note in notesByType[type.key]"
            :key="note.nameEn"
            class="note"
            :style="{ '--dot': note.family?.hexColorCode || UNCLASSIFIED_COLOR }"
            :title="`${note.nameEn} · ${note.family ? note.family.familyNameKo : '계열 미분류'}`"
          >
            <span class="dot" aria-hidden="true" />
            {{ note.nameKo || note.nameEn }}
            <span class="sr-only">
              ({{ note.family ? note.family.familyNameKo : '계열 미분류' }})
            </span>
          </li>
          <li v-if="!notesByType[type.key].length" class="empty">정보 없음</li>
        </ul>
      </div>
    </section>
  </div>
</template>

<style scoped>
/* 세 단의 높이를 같게 해야 삼각형의 빗변이 꺾이지 않는다 */
.pyramid {
  display: grid;
  grid-auto-rows: 1fr;
}

.tier {
  display: grid;
  grid-template-columns: 260px 1fr;
  gap: 40px;
  padding-left: 24px;
}

.slice {
  position: relative;
  filter: drop-shadow(0 6px 8px rgba(75, 52, 40, 0.14));
}

.slice svg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.slice-label {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  padding-top: 8px;
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.12em;
  color: #4b3428;
}

/* 꼭대기 단은 위가 뾰족해 글자를 아래로 */
.tier-0 {
  --tone: #e6c9a3;
}

.tier-0 .slice-label {
  padding-top: 32px;
}

.tier-1 {
  --tone: #c39a74;
}

.tier-2 {
  --tone: #6b4936;
}

.tier-2 .slice-label {
  color: #fff;
}

.tier-body {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 12px;
  min-height: 96px;
  padding-block: 16px;
}

.tier + .tier .tier-body {
  border-top: 1px solid var(--c-line, #e9e3db);
}

.tier-head {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.tier-label {
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0.18em;
  color: var(--c-text);
}

.tier-desc {
  font-size: 12px;
  color: var(--c-muted);
}

.notes {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 22px;
}

.note {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-size: 15px;
  font-weight: 500;
}

.dot {
  width: 9px;
  height: 9px;
  border-radius: 50%;
  background: var(--dot);
  box-shadow: 0 0 0 1px rgba(58, 36, 22, 0.15);
}

.empty {
  font-size: 13px;
  color: var(--c-muted);
}

@media (max-width: 1023px) {
  .tier {
    grid-template-columns: 220px 1fr;
    gap: 24px;
    padding-left: 0;
  }
}

/* 모바일: 삼각형 대신 단 색의 세로 띠, 높이는 내용만큼 */
@media (max-width: 767px) {
  .pyramid {
    grid-auto-rows: auto;
    row-gap: 6px;
  }

  .tier {
    grid-template-columns: 4px 1fr;
    gap: 14px;
    padding-left: 0;
  }

  .slice {
    border-radius: 4px;
    background: var(--tone);
    filter: none;
  }

  .slice svg,
  .slice-label {
    display: none;
  }

  .tier-body {
    gap: 8px;
    min-height: 0;
    padding-block: 10px;
  }

  .tier + .tier .tier-body {
    border-top: 0;
  }

  .notes {
    gap: 6px 16px;
  }

  .note {
    font-size: 14px;
  }
}
</style>
