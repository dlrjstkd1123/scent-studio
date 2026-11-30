package kr.co.seedssoft.platform.perfume.service.impl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.annotation.Resource;

import kr.co.seedssoft.platform.cmmn.util.KeywordUtil;
import kr.co.seedssoft.platform.perfume.dto.Fragrance;
import kr.co.seedssoft.platform.perfume.dto.NameTransliteration;
import kr.co.seedssoft.platform.perfume.service.FragranceNameService;
import kr.co.seedssoft.platform.perfume.service.GeminiService;
import kr.co.seedssoft.platform.perfume.service.PerfumeService;
import kr.co.seedssoft.platform.perfume.vo.FragranceNameTranslation;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * @ClassName : FragranceNameServiceImpl.java
 * @Description : 향수 목록에 한글명 채우기 (저장된 한글명 → 없는 것만 모아 Gemini 한 번 호출 → 저장)
 *                DB 처리는 PerfumeService 가 각각의 트랜잭션으로 한다.
 *                Gemini 응답을 기다리는 동안 DB 연결을 붙잡지 않도록 트랜잭션 대상에서 제외되어 있다
 *                (EgovConfigAppTransaction).
 * @author : 이건상
 * @since : 2026. 11. 27.
 */
@Service("fragranceNameService")
public class FragranceNameServiceImpl extends EgovAbstractServiceImpl implements FragranceNameService {

  private static final Logger LOG = LoggerFactory.getLogger(FragranceNameServiceImpl.class);

  /** fragrance_name_translation.name_en · name_ko 길이 */
  private static final int MAX_NAME_LENGTH = 200;

  @Resource(name = "perfumeService")
  private PerfumeService perfumeService;

  @Resource(name = "geminiService")
  private GeminiService geminiService;

  /**
   * @Program Name : fillKoreanNames()
   * @Describe : 향수 탐색 > 검색 결과 · 비슷한 향수 > 향수명 · 브랜드 한글명 채우기
   * @Param1 : fragranceList(List<Fragrance>) Fragella 응답 목록 (nameKo · brandKo 를 채움)
   * @Date : 2026. 11. 27.
   * @Writer : 이건상
   * @History : 2026. 11. 27. | 이건상 | 최초작성
   */
  @Override
  public void fillKoreanNames(
    List<Fragrance> fragranceList
  ) {
    // 구분 + 영문명(소문자) 하나당 한 건
    Map<String, FragranceNameTranslation> names = new LinkedHashMap<>();
    for (Fragrance fragrance : fragranceList) {
      addName(names, FragranceNameTranslation.TYPE_BRAND, fragrance.getBrand());
      addName(names, FragranceNameTranslation.TYPE_FRAGRANCE, fragrance.getName());
    }
    if (names.isEmpty()) {
      return;
    }

    // 1) 저장된 한글명, 2) 없는 것만 AI. 실패해도 검색 결과는 보여줘야 하므로 예외를 넘기지 않는다
    try {
      for (FragranceNameTranslation saved
          : perfumeService.selectNameTranslationList(new ArrayList<>(names.values()))) {
        names.get(key(saved.getNameType(), saved.getNameEn())).setNameKo(saved.getNameKo());
      }
      List<FragranceNameTranslation> missing = new ArrayList<>();
      for (FragranceNameTranslation name : names.values()) {
        if (name.getNameKo() == null) {
          missing.add(name);
        }
      }
      if (!missing.isEmpty()) {
        perfumeService.insertNameTranslationList(translate(missing));
      }
    } catch (Exception e) {
      LOG.error("향수 한글명 처리 실패 (영문명으로 표시)", e);
    }

    // AI 변환 후 저장만 실패한 경우에도 만든 한글명은 보여준다
    for (Fragrance fragrance : fragranceList) {
      fragrance.setBrandKo(koreanOf(names, FragranceNameTranslation.TYPE_BRAND, fragrance.getBrand()));
      fragrance.setNameKo(koreanOf(names, FragranceNameTranslation.TYPE_FRAGRANCE, fragrance.getName()));
    }
  }

  /** Gemini 로 한글 표기 → 쓸 수 있는 결과만 nameKo 를 채워 돌려준다 */
  private List<FragranceNameTranslation> translate(List<FragranceNameTranslation> missing) throws Exception {
    List<FragranceNameTranslation> translated = new ArrayList<>();
    for (NameTransliteration result : geminiService.translateNameList(missing)) {
      Integer id = result.getId();
      if (id == null || id < 0 || id >= missing.size() || result.getNameKo() == null) {
        continue;
      }
      FragranceNameTranslation name = missing.get(id);
      String nameKo = result.getNameKo().trim();
      // 한글이 없으면 숫자 · 기호 이름처럼 원문 그대로인 경우만 받는다
      boolean usable = !nameKo.isEmpty()
          && nameKo.length() <= MAX_NAME_LENGTH
          && (KeywordUtil.hasHangul(nameKo) || nameKo.equalsIgnoreCase(name.getNameEn()));
      if (!usable || name.getNameKo() != null) {
        continue;
      }
      name.setNameKo(nameKo);
      name.setSourceType("AI");
      translated.add(name);
    }
    return translated;
  }

  private static void addName(
    Map<String, FragranceNameTranslation> names,
    String nameType,
    String nameEn
  ) {
    if (nameEn == null || nameEn.trim().isEmpty() || nameEn.trim().length() > MAX_NAME_LENGTH) {
      return;
    }
    FragranceNameTranslation name = new FragranceNameTranslation();
    name.setNameType(nameType);
    name.setNameEn(nameEn.trim());
    names.putIfAbsent(key(nameType, nameEn), name);
  }

  private static String koreanOf(
    Map<String, FragranceNameTranslation> names,
    String nameType,
    String nameEn
  ) {
    if (nameEn == null) {
      return null;
    }
    FragranceNameTranslation name = names.get(key(nameType, nameEn));
    return name == null ? null : name.getNameKo();
  }

  private static String key(String nameType, String nameEn) {
    return nameType + "|" + nameEn.trim().toLowerCase(Locale.ROOT);
  }
}
