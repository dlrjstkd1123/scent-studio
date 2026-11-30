/**
 * Fragella 향수 응답(Fragrance Object) → 화면용 형태로 변환.
 * 응답 형식: https://api.fragella.com/docs.html (GET /fragrances, /fragrances/similar)
 * 백엔드(/api/perfume/fragrances...)가 Fragella 필드명 그대로 돌려준다.
 */

/** Main Accords Percentage 값(단어) → 4단계 강도 */
export const ACCORD_LEVELS = {
  Dominant: { step: 4, label: '매우 강함' },
  Prominent: { step: 3, label: '강함' },
  Moderate: { step: 2, label: '보통' },
  Subtle: { step: 1, label: '은은함' }
}

/** Main Accords 값(영문 소문자) → 한글 표기. 목록에 없는 어코드는 영문만 보여준다 */
export const ACCORD_LABELS = {
  aldehydic: '알데하이드', almond: '아몬드', amber: '앰버', animalic: '애니멀릭', anis: '아니스',
  aquatic: '아쿠아틱', aromatic: '아로마틱', balsamic: '발사믹', beeswax: '밀랍', bergamot: '베르가못',
  cacao: '카카오', camphor: '캠퍼', caramel: '캐러멜', cherry: '체리', chocolate: '초콜릿',
  cinnamon: '시나몬', citrus: '시트러스', coconut: '코코넛', coffee: '커피', conifer: '침엽수',
  earthy: '흙내음', floral: '플로럴', fresh: '프레시', 'fresh spicy': '프레시 스파이시', fruity: '프루티',
  gourmand: '구르망', green: '그린', herbal: '허벌', honey: '허니', incense: '인센스', iris: '아이리스',
  lactonic: '밀키', lavender: '라벤더', leather: '레더', marine: '마린', metallic: '메탈릭',
  mineral: '미네랄', mossy: '모스', musky: '머스크', nutty: '너티', oud: '오우드', ozonic: '오조닉',
  patchouli: '패출리', pepper: '페퍼', powdery: '파우더리', rose: '로즈', rum: '럼', salty: '솔티',
  smoky: '스모키', soapy: '비누향', 'soft spicy': '소프트 스파이시', sour: '새콤한 향', sweet: '스위트',
  tea: '티', terpenic: '테르펜', tobacco: '타바코', tropical: '트로피컬', tuberose: '튜베로즈',
  vanilla: '바닐라', violet: '바이올렛', 'warm spicy': '웜 스파이시', whiskey: '위스키',
  'white floral': '화이트 플로럴', woody: '우디', 'yellow floral': '옐로 플로럴'
}

/** Season Ranking / Occasion Ranking 의 name 값 */
export const SEASON_OPTIONS = [
  { value: 'spring', label: '봄' },
  { value: 'summer', label: '여름' },
  { value: 'fall', label: '가을' },
  { value: 'winter', label: '겨울' }
]

export const OCCASION_OPTIONS = [
  { value: 'casual', label: '데일리' },
  { value: 'professional', label: '오피스' },
  { value: 'night out', label: '저녁 외출' }
]

/**
 * 계절/상황은 모든 항목이 점수 순위로 온다 → 상위 몇 개를 "잘 어울린다"로 본다.
 * (계절 4개 중 상위 2개, 상황 3개 중 1위)
 */
const TOP_SEASONS = 2
const TOP_OCCASIONS = 1

const noteNames = (list) => (list || []).map((n) => n.name)

const topNames = (ranking, count) =>
  [...(ranking || [])]
    .sort((a, b) => b.score - a.score)
    .slice(0, count)
    .map((r) => r.name)

/** 보여줄 한글명. 없거나 영문명과 같으면 빈 문자열 */
const koreanOf = (ko, en) => {
  const hasKorean = Boolean(ko) && ko.toLowerCase() !== (en || '').toLowerCase()
  return hasKorean ? ko : ''
}

/** "한글명 (영문명)", 한글명이 없으면 영문명만 */
const koreanFirst = (ko, en) => (koreanOf(ko, en) ? `${ko} (${en})` : en)

/** name · brand 는 영문 그대로 (API 호출 · 계산용), 화면 표시는 displayName · displayBrand */
export const fromFragella = (f) => ({
  id: f._id,
  name: f.Name,
  brand: f.Brand,
  // NameKo · BrandKo 는 우리 백엔드가 채우는 값 (Fragella 필드 아님)
  nameKo: koreanOf(f.NameKo, f.Name),
  displayName: koreanFirst(f.NameKo, f.Name),
  displayBrand: koreanFirst(f.BrandKo, f.Brand),
  year: f.Year,
  concentration: f.OilType,
  rating: f.rating ? Number(f.rating) : null,
  image: f['Image URL Transparent'] || f['Image URL'] || '',
  notes: {
    top: noteNames(f.Notes?.Top),
    middle: noteNames(f.Notes?.Middle),
    base: noteNames(f.Notes?.Base)
  },
  accords: (f['Main Accords'] || []).map((name) => ({
    name,
    level: f['Main Accords Percentage']?.[name] || ''
  })),
  seasons: topNames(f['Season Ranking'], TOP_SEASONS),
  occasions: topNames(f['Occasion Ranking'], TOP_OCCASIONS),
  // 비슷한 향수 응답에만 있음
  similarity: f.SimilarityScore ?? null
})
