<script setup>
/** 향수명 "한글명 (영문명)". 영문명은 작고 연하게, 한글명이 없으면 영문명만 */
defineProps({
  /** fromFragella() 결과 */
  perfume: { type: Object, required: true },
  /** 영문명을 다음 줄에 (괄호 없이) */
  stacked: { type: Boolean, default: false }
})
</script>

<template>
  <template v-if="perfume.nameKo">
    {{ perfume.nameKo }}
    <span v-if="stacked" class="name-en stacked">{{ perfume.name }}</span>
    <span v-else class="name-en">({{ perfume.name }})</span>
  </template>
  <template v-else>{{ perfume.name }}</template>
</template>

<style scoped>
.name-en {
  font-size: 0.85em;
  font-weight: 400;
  color: var(--c-muted);
}

.stacked {
  display: block;
  margin-top: 2px;
  font-size: 0.6em;
  line-height: 1.4;
  letter-spacing: 0;
}
</style>
