package kr.co.seedssoft.platform.perfume.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.*;

/**
 * @ClassName : NameTransliteration
 * @Description : Gemini 이름 한글 표기 결과 한 건 (Gemini 가 돌려주는 JSON 배열의 항목)
 *                예) {"id": 0, "nameKo": "디올"}
 * @author : 이건상
 * @since : 2026. 11. 27.
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class NameTransliteration {
	private Integer id; // 요청 목록에서의 순번 (0부터)
	private String nameKo; // 한글 표기
}
