package kr.co.seedssoft.platform.perfume.service;

import java.util.List;

import kr.co.seedssoft.platform.perfume.dto.KeywordTranslation;
import kr.co.seedssoft.platform.perfume.dto.NameTransliteration;
import kr.co.seedssoft.platform.perfume.vo.FragranceNameTranslation;

/**
 * @ClassName : GeminiService.java
 * @Description : Google Gemini API 호출 (DB 사용 안 함). 한글 향수 검색어 → 영문 변환,
 *                향수 · 브랜드 영문명 → 한글 표기.
 * @author : 이건상
 * @since : 2026. 10. 20.
 */
public interface GeminiService {

  /* 한글 향수 검색어 → 영문 검색어 (키가 없으면 IllegalStateException, 호출 실패는 RestClientException) */
  KeywordTranslation translateKeyword(String keyword) throws Exception;

  /* 향수 · 브랜드 영문명 목록 → 한글 표기 (한 번 호출, 오류는 translateKeyword 와 같음) */
  List<NameTransliteration> translateNameList(List<FragranceNameTranslation> nameList) throws Exception;
}