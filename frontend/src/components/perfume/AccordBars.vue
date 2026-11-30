<script setup>
import { ACCORD_LABELS, ACCORD_LEVELS } from '@/utils/fragella'

const koreanOf = (name) => ACCORD_LABELS[name.toLowerCase()]

/**
 * 메인 어코드 강도. Fragella 는 %가 아니라 단어(Dominant/Prominent/Moderate/Subtle)로 주므로 4단계 막대로 표시.
 */
defineProps({
  /** [{ name, level: 'Dominant' | 'Prominent' | 'Moderate' | 'Subtle' }] */
  accords: { type: Array, default: () => [] }
})
</script>

<template>
  <ul v-if="accords.length" class="accords">
    <li v-for="a in accords" :key="a.name" class="accord">
      <span class="accord-name">
        <template v-if="koreanOf(a.name)">
          {{ koreanOf(a.name) }}
          <span class="accord-en">({{ a.name }})</span>
        </template>
        <span v-else class="capital">{{ a.name }}</span>
      </span>
      <span class="steps" aria-hidden="true">
        <span
          v-for="i in 4"
          :key="i"
          class="step"
          :class="{ on: i <= (ACCORD_LEVELS[a.level]?.step || 0) }"
        />
      </span>
      <span class="accord-level">{{ ACCORD_LEVELS[a.level]?.label || '-' }}</span>
    </li>
  </ul>
  <p v-else class="empty">어코드 정보가 없어요.</p>
</template>

<style scoped>
/* 두 칸: 강한 순서를 왼쪽 위 → 아래, 이어서 오른쪽으로 읽는다 */
.accords {
  columns: 2;
  column-gap: 57px;
  column-rule: 1px solid var(--c-line, #e9e3db);
}

.accord {
  display: grid;
  grid-template-columns: 180px 1fr 64px;
  align-items: center;
  gap: 10px;
  padding-block: 5px;
  break-inside: avoid;
  font-size: 14px;
}

.accord-name {
  color: var(--c-text);
}

.accord-en {
  font-size: 0.85em;
  text-transform: capitalize;
  color: var(--c-muted);
}

.capital {
  text-transform: capitalize;
}

.steps {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 2px;
  height: 8px;
}

.step {
  border-radius: 2px;
  background: #efe6da;
}

.step:first-child {
  border-radius: 4px 2px 2px 4px;
}

.step:last-child {
  border-radius: 2px 4px 4px 2px;
}

.step.on {
  background: var(--c-brown-500);
}

.accord-level {
  text-align: right;
  font-weight: 700;
}

.empty {
  font-size: 13px;
  color: var(--c-muted);
}

@media (max-width: 767px) {
  .accords {
    columns: 1;
  }

  .accord {
    grid-template-columns: 156px 1fr 56px;
  }
}
</style>
