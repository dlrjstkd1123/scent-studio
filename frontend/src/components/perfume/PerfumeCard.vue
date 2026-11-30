<script setup>
import { computed } from 'vue'
import BottleIllust from './BottleIllust.vue'
import PerfumeName from './PerfumeName.vue'

const MAX_CHIPS = 3

const props = defineProps({
  perfume: { type: Object, required: true },
  /** buildProfile() 결과 */
  profile: { type: Object, required: true },
  /** 좌상단 배지 (예: "같은 향료 3개") */
  badge: { type: String, default: '' },
  /** 배지 아래 겹치는 항목 칩 */
  chips: { type: Array, default: () => [] },
  active: { type: Boolean, default: false },
  /** 사진 왼쪽 · 글 오른쪽 */
  horizontal: { type: Boolean, default: false }
})

defineEmits(['select'])

/** 겹치는 항목이 없으면 향 계열 이름을 칩으로 보여준다 */
const tags = computed(() =>
  props.chips.length ? props.chips : props.profile.families.map((f) => f.family.familyNameKo)
)
</script>

<template>
  <article
    class="card"
    :class="{ active, horizontal }"
    role="button"
    tabindex="0"
    :aria-label="`${perfume.displayBrand} ${perfume.displayName} 분석 보기`"
    :aria-pressed="active"
    @click="$emit('select', perfume)"
    @keydown.enter.prevent="$emit('select', perfume)"
    @keydown.space.prevent="$emit('select', perfume)"
  >
    <div class="thumb">
      <BottleIllust :color="profile.mainColor" :label="perfume.brand" :image="perfume.image" />
      <span v-if="badge" class="badge">{{ badge }}</span>
    </div>
    <div class="body">
      <p class="brand">{{ perfume.displayBrand }}</p>
      <h3 class="name"><PerfumeName :perfume="perfume" stacked /></h3>
      <ul v-if="tags.length" class="chips">
        <li v-for="c in tags.slice(0, MAX_CHIPS)" :key="c">{{ c }}</li>
        <li v-if="tags.length > MAX_CHIPS">+{{ tags.length - MAX_CHIPS }}</li>
      </ul>
      <p v-if="perfume.rating" class="rating">
        <span aria-hidden="true">★</span> {{ perfume.rating }}
      </p>
    </div>
  </article>
</template>

<style scoped>
.card {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
  overflow: hidden;
  border: 1px solid var(--c-line, #e9e3db);
  border-radius: 16px;
  background: var(--c-surface, #fff);
  text-align: left;
  cursor: pointer;
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease,
    border-color 0.2s ease;
}

.card:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 28px rgba(91, 58, 34, 0.1);
}

.card.active {
  border-color: var(--c-brown-600);
  box-shadow: 0 0 0 2px var(--c-brown-600);
}

.thumb {
  position: relative;
  aspect-ratio: 1 / 0.92;
}

/* 칸 크기를 먼저 정하고 사진을 맞춘다 (긴 사진이 칸을 늘리면 카드마다 높이가 달라진다) */
.thumb :deep(.bottle) {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, #f9f5f0, #f1e9de);
}

.thumb :deep(img) {
  object-fit: contain;
  padding: 18px;
  mix-blend-mode: multiply;
}

.badge {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 4px 10px;
  border-radius: 999px;
  background: var(--c-brown-800);
  color: #fff;
  font-size: 12px;
  font-weight: 700;
}

.body {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 4px;
  padding: 14px 14px 16px;
}

.brand {
  font-size: 12px;
  color: var(--c-muted);
}

.name {
  font-size: 15px;
  font-weight: 600;
  line-height: 1.4;
  word-break: keep-all;
  overflow-wrap: anywhere;
}

.name :deep(.stacked) {
  font-size: 12px;
}

.chips {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  margin-top: 8px;
}

.chips li {
  padding: 6px 10px;
  border-radius: 999px;
  background: #f5f0ea;
  font-size: 12px;
  font-weight: 500;
  line-height: 1;
  color: var(--c-primary, #4b3428);
}

.rating {
  margin-top: auto;
  padding-top: 8px;
  font-size: 13px;
  font-weight: 700;
}

.rating span[aria-hidden] {
  color: #a8743c;
}

.card.horizontal {
  flex-direction: row;
}

.horizontal .thumb {
  flex: none;
  width: 42%;
  min-height: 196px;
  aspect-ratio: auto;
}

.horizontal .thumb :deep(img) {
  padding: 8px;
}

.horizontal .body {
  min-width: 0;
}

/* 좁은 카드에서 배지는 사진 폭 안에서 줄인다 */
.horizontal .badge {
  top: 8px;
  left: 8px;
  padding: 3px 8px;
  font-size: 11px;
}

@media (max-width: 767px) {
  .body {
    padding: 12px;
  }

  .name {
    font-size: 15px;
  }
}
</style>
