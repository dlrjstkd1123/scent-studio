<script setup>
import { computed, ref } from 'vue'
import AppIcon from '@/components/common/AppIcon.vue'
import BottleIllust from './BottleIllust.vue'

const props = defineProps({
  /** fromFragella() 결과 */
  perfume: { type: Object, required: true },
  /** buildProfile() 결과 */
  profile: { type: Object, required: true }
})

defineEmits(['back', 'detail'])

/** 이 길이를 넘는 영문명은 제목 글자를 줄인다 */
const LONG_NAME = 14

/** 노트 앞의 2개를 "카다멈 · 클로브" 로 */
const noteText = (type) =>
  props.profile.notesByType[type]
    .slice(0, 2)
    .map((n) => n.nameKo || n.nameEn)
    .join(' · ')

/** Fragella 는 설명 글을 주지 않아서, 노트와 대표 계열로 정해진 문장을 만든다 */
const description = computed(() => {
  const top = noteText('top')
  const base = noteText('base') || noteText('middle')
  const family = props.profile.families[0]?.family.familyNameKo
  const lines = []
  if (top) lines.push(`${top} 향으로 시작해,`)
  if (base && family) lines.push(`${base} 잔향으로 이어지는 ${family} 계열의 향.`)
  return lines
})

/**
 * 정사각형 사진은 병 둘레에 빈 여백이 있는 경우가 많아 조금 키워서 보여준다.
 * (여백 크기는 알 수 없으므로, 여백이 없어도 영역 밖으로 잘리지 않는 정도만 키운다)
 */
const square = ref(false)
const checkShape = (event) => {
  const { naturalWidth, naturalHeight } = event.target
  square.value = naturalWidth === naturalHeight
}

const meta = computed(() =>
  [props.perfume.year, props.perfume.gender, props.perfume.concentration].filter(Boolean)
)
</script>

<template>
  <section class="perfume-hero" aria-labelledby="analysis-title">
    <div class="inner">
      <button type="button" class="back-btn" @click="$emit('back')">
        <AppIcon name="arrow" :size="16" />
        다른 향수 검색
      </button>

      <!-- 배경이 투명한 사진은 배경의 빛 위에 그대로, 배경이 있는 사진은 밝은 빛에 섞는다 -->
      <div class="stage" :class="{ blend: !perfume.hasCutout }">
        <div class="photo" :class="{ roomy: square }" @load.capture="checkShape">
          <BottleIllust
            :color="profile.mainColor"
            :label="perfume.brand"
            :image="perfume.image"
          />
        </div>
      </div>

      <div class="info">
        <div class="top-line">
          <p class="brand">
            {{ perfume.brand }}
            <span v-if="perfume.brandKo" class="brand-ko">{{ perfume.brandKo }}</span>
          </p>
          <ul class="meta">
            <li v-for="m in meta" :key="m">{{ m }}</li>
            <li v-if="perfume.rating" class="rating">
              <span aria-hidden="true">★</span>
              <span class="sr-only">평점</span>
              {{ perfume.rating }}
            </li>
          </ul>
        </div>

        <h1
          id="analysis-title"
          class="name"
          :class="{ long: perfume.name.length > LONG_NAME }"
        >
          {{ perfume.name }}
        </h1>
        <p v-if="perfume.nameKo" class="name-ko">{{ perfume.nameKo }}</p>

        <p v-if="profile.mood.headline" class="mood">{{ profile.mood.headline }}</p>
        <p v-if="description.length" class="desc">
          <span v-for="line in description" :key="line">{{ line }}</span>
        </p>
        <ul v-if="profile.mood.words.length" class="words">
          <li v-for="w in profile.mood.words" :key="w">{{ w }}</li>
        </ul>

        <button type="button" class="detail-btn" @click="$emit('detail')">
          향의 상세 정보 보기
          <AppIcon name="arrow" :size="18" />
        </button>
      </div>
    </div>
  </section>
</template>

<style scoped>
.perfume-hero {
  padding-top: 76px;
  overflow: hidden;
  /* 비스듬히 들어오는 넓은 빛 + 아래로 어두워지는 바닥. 둥근 테두리가 보이지 않게 직선 그라데이션만 쓴다 */
  background:
    linear-gradient(180deg, transparent 62%, rgba(20, 11, 5, 0.42) 100%),
    linear-gradient(
      104deg,
      #3d291b 0%,
      #68492f 16%,
      #805e43 27%,
      #5c402c 40%,
      #38251a 56%,
      #24170f 100%
    );
  color: #f7eee3;
}

.inner {
  position: relative;
  display: grid;
  grid-template-columns: 5fr 6fr;
  gap: 40px;
  align-items: center;
  width: min(var(--container), 100% - 48px);
  min-height: 520px;
  margin-inline: auto;
  padding-block: 56px 44px;
}

.back-btn {
  position: absolute;
  top: 18px;
  left: 0;
  z-index: 2;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: rgba(247, 238, 227, 0.82);
}

.back-btn svg {
  transform: scaleX(-1);
}

.back-btn:hover {
  color: #fff;
}

.stage {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 420px;
}

/* 배경이 있는 사진만: 경계가 보이지 않도록 사진 영역보다 크게 깔고, 끝은 완전히 투명하게 */
.stage.blend::before {
  content: '';
  position: absolute;
  inset: -18% -22%;
  background: radial-gradient(
    closest-side,
    rgba(246, 235, 220, 0.97) 0%,
    rgba(233, 214, 190, 0.9) 34%,
    rgba(190, 154, 122, 0.55) 62%,
    rgba(120, 86, 60, 0.18) 82%,
    rgba(74, 50, 34, 0) 100%
  );
}

.photo {
  position: relative;
  z-index: 1;
  width: 400px;
  max-width: 100%;
  height: 360px;
}

.photo :deep(.bottle) {
  background: none;
}

.photo :deep(img) {
  object-fit: contain;
  filter:
    drop-shadow(0 7px 5px rgba(12, 5, 1, 0.6))
    drop-shadow(0 20px 22px rgba(12, 5, 1, 0.4));
}

.stage:not(.blend) .photo.roomy :deep(img) {
  transform: scale(1.25);
}

/* 배경이 있는 사진: 흰색은 빛에 섞고, 가장자리는 서서히 지운다 */
.stage.blend .photo :deep(img) {
  filter: none;
  mix-blend-mode: multiply;
  -webkit-mask-image: radial-gradient(#000 69%, transparent 80%);
  mask-image: radial-gradient(#000 69%, transparent 80%);
}

/* 섞기 효과가 바닥의 빛까지 닿도록 별도 레이어를 만들지 않는다 */
.stage.blend .photo {
  z-index: auto;
}

.info {
  position: relative;
  min-width: 0;
}

.top-line {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 8px 20px;
}

.brand {
  font-family: var(--f-serif-en);
  font-size: 15px;
  letter-spacing: 0.28em;
  text-transform: uppercase;
}

.brand-ko {
  margin-left: 4px;
  font-family: var(--f-sans);
  font-size: 12px;
  letter-spacing: 0;
  opacity: 0.7;
}

.meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  row-gap: 4px;
  font-size: 12px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: rgba(247, 238, 227, 0.78);
}

.meta li + li::before {
  content: '·';
  margin-inline: 8px;
}

.meta .rating {
  letter-spacing: 0;
  font-size: 14px;
  color: #fff;
}

.meta .rating > span[aria-hidden] {
  color: #e2b45c;
}

.name {
  margin-top: 14px;
  font-family: var(--f-serif-en);
  font-size: clamp(44px, 5.2vw, 72px);
  font-weight: 500;
  line-height: 1.08;
  text-transform: uppercase;
  overflow-wrap: anywhere;
  /* 마지막 단어만 다음 줄에 남지 않게 */
  text-wrap: balance;
}

.name.long {
  font-size: clamp(32px, 3.4vw, 48px);
}

.name-ko {
  margin-top: 10px;
  font-size: 22px;
  font-weight: 500;
  word-break: keep-all;
}

.mood {
  margin-top: 22px;
  font-size: 18px;
  font-weight: 500;
}

.desc {
  margin-top: 8px;
  font-size: 14px;
  line-height: 1.75;
  color: rgba(247, 238, 227, 0.82);
  word-break: keep-all;
}

.desc span {
  display: block;
}

.words {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 18px;
}

.words li {
  padding: 8px 16px;
  border: 1px solid rgba(247, 238, 227, 0.28);
  border-radius: 999px;
  background: rgba(247, 238, 227, 0.08);
  font-size: 12px;
  font-weight: 500;
  line-height: 1;
}

.detail-btn {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  margin-top: 28px;
  padding-bottom: 6px;
  border-bottom: 1px solid rgba(247, 238, 227, 0.7);
  font-size: 14px;
  color: #f7eee3;
}

.detail-btn:hover {
  color: #fff;
  border-bottom-color: #fff;
}

@media (max-width: 1279px) {
  .stage:not(.blend) .photo.roomy :deep(img) {
    transform: scale(1.15);
  }
}

@media (max-width: 1023px) {
  .perfume-hero {
    padding-top: 0;
  }
}

@media (max-width: 767px) {
  .perfume-hero {
    background: linear-gradient(
      180deg,
      #4a3222 0%,
      #755439 26%,
      #38251a 52%,
      #24170f 100%
    );
  }

  .inner {
    grid-template-columns: 1fr;
    gap: 28px;
    width: calc(100% - 32px);
    min-height: 0;
    padding-block: 52px 36px;
  }

  .stage {
    height: 280px;
  }

  .stage.blend::before {
    inset: -14% -12%;
  }

  .photo {
    width: 280px;
    height: 244px;
  }

  .name {
    font-size: 40px;
  }

  .name.long {
    font-size: 30px;
  }

  .name-ko {
    font-size: 18px;
  }
}
</style>
