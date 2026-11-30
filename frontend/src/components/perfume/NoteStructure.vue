<script setup>
import { NOTE_TYPES } from '@/utils/scentProfile'

defineProps({
  /** buildProfile().notesByType */
  notesByType: { type: Object, required: true }
})

const familyName = (note) => (note.family ? note.family.familyNameKo : '계열 미분류')
</script>

<template>
  <ol class="structure">
    <li v-for="(type, i) in NOTE_TYPES" :key="type.key" class="row">
      <span class="number" aria-hidden="true">0{{ i + 1 }}</span>
      <h3 class="head">
        <span class="label">{{ type.label }}</span>
        <span class="desc">{{ type.desc }}</span>
      </h3>
      <ul class="notes">
        <li
          v-for="note in notesByType[type.key]"
          :key="note.nameEn"
          :title="`${note.nameEn} · ${familyName(note)}`"
        >
          {{ note.nameKo || note.nameEn }}
          <span class="sr-only">({{ familyName(note) }})</span>
        </li>
        <li v-if="!notesByType[type.key].length" class="empty">정보 없음</li>
      </ul>
    </li>
  </ol>
</template>

<style scoped>
.structure {
  margin: 0;
  padding: 0;
  list-style: none;
}

.row {
  display: grid;
  grid-template-columns: 44px 190px 1fr;
  align-items: center;
  gap: 16px;
  padding-block: 18px;
}

.row + .row {
  border-top: 1px solid #ded2c4;
}

.number {
  font-family: var(--f-serif-en);
  font-size: 19px;
  font-weight: 600;
}

.head {
  display: flex;
  flex-direction: column;
  margin: 0;
  font-weight: 400;
}

.label {
  font-family: var(--f-serif-en);
  font-size: 21px;
  font-weight: 600;
  line-height: 1.2;
}

.desc {
  font-size: 13px;
  color: var(--c-muted);
}

.notes {
  display: flex;
  flex-wrap: wrap;
  align-self: stretch;
  align-content: center;
  row-gap: 4px;
  padding-left: 40px;
  border-left: 1px solid #cdbba8;
  font-size: 15px;
  font-weight: 600;
}

.notes li + li::before {
  content: '·';
  margin-inline: 10px;
}

.empty {
  font-weight: 400;
  color: var(--c-muted);
}

@media (max-width: 767px) {
  .row {
    grid-template-columns: 32px 1fr;
    gap: 8px 12px;
    padding-block: 14px;
  }

  .head {
    flex-direction: row;
    align-items: baseline;
    gap: 8px;
  }

  .notes {
    grid-column: 2;
    padding-left: 0;
    border-left: 0;
    font-size: 14px;
  }

  .notes li + li::before {
    margin-inline: 7px;
  }
}
</style>
