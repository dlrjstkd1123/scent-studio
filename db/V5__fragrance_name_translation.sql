-- =====================================================================
-- V5: 향수 · 브랜드 영문명 → 한글명
--   Fragella 는 이름을 영문으로만 준다. 화면에 한글명을 함께 보여주기 위해
--   AI(Gemini)로 한 번 만든 한글명을 저장해 두고 다시 쓴다.
--   관리자가 CSV 로 직접 넣거나 고친 값(ADMIN)은 AI 결과보다 우선한다.
--   이름만 저장한다 (향 정보 · 이미지 등 다른 Fragella 데이터는 저장하지 않음).
-- =====================================================================
BEGIN;

CREATE TABLE fragrance_name_translation (
    fragrance_name_translation_id  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name_type                      VARCHAR(10)  NOT NULL CHECK (name_type IN ('BRAND', 'FRAGRANCE')),
    name_en                        VARCHAR(200) NOT NULL CHECK (trim(name_en) <> ''),
    name_ko                        VARCHAR(200) NOT NULL CHECK (trim(name_ko) <> ''),
    source_type                    VARCHAR(10)  NOT NULL CHECK (source_type IN ('AI', 'ADMIN')),
    created_at                     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at                     TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX ux_fragrance_name_translation_en
    ON fragrance_name_translation (name_type, lower(name_en));
COMMENT ON TABLE fragrance_name_translation IS '향수 · 브랜드 영문명 → 한글명 (AI 변환 결과 저장 · 관리자 수정)';
COMMENT ON COLUMN fragrance_name_translation.name_type IS 'BRAND: 브랜드명, FRAGRANCE: 향수명';
COMMENT ON COLUMN fragrance_name_translation.name_en IS '영문명 (대소문자 무시하고 비교)';
COMMENT ON COLUMN fragrance_name_translation.name_ko IS '화면에 보여줄 한글명';
COMMENT ON COLUMN fragrance_name_translation.source_type IS 'AI: Gemini 자동 변환, ADMIN: 관리자 입력 (AI 가 덮어쓰지 않음)';

ALTER TABLE fragrance_name_translation ENABLE ROW LEVEL SECURITY;

COMMIT;
