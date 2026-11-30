package kr.co.seedssoft.platform.perfume.vo;

import lombok.*;

/**
 * @ClassName : FragranceNameTranslation
 * @Description : 향수 · 브랜드 영문명 → 한글명 (fragrance_name_translation)
 * @author : 이건상
 * @since : 2026. 11. 27.
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class FragranceNameTranslation {
	private Long fragranceNameTranslationId; // 변환ID
	private String nameType; // 구분 (BRAND / FRAGRANCE)
	private String nameEn; // 영문명
	private String nameKo; // 한글명
	private String sourceType; // 출처 (AI / ADMIN)
	private String createdAt; // 등록일시
	private String updatedAt; // 수정일시

	public static final String TYPE_BRAND = "BRAND";
	public static final String TYPE_FRAGRANCE = "FRAGRANCE";
}
