package kr.co.seedssoft.platform.perfume.service;

import java.util.List;

import kr.co.seedssoft.platform.perfume.dto.Fragrance;

/**
 * @ClassName : FragranceNameService.java
 * @Description : 향수 목록에 한글명 채우기.
 * @author : 이건상
 * @since : 2026. 11. 27.
 */
public interface FragranceNameService {

  /* 향수 목록의 nameKo · brandKo 를 채운다 (실패해도 예외 없이 영문명만 남김) */
  void fillKoreanNames(List<Fragrance> fragranceList);
}
