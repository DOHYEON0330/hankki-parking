-- 식당 시설 조건 목록 (지도 필터 · 식당 정보 관리, F-33-02)
-- 공유 DB에 한 번만 실행하세요. 이미 같은 이름이 있으면 넣지 않아요 (여러 번 실행해도 안전).
-- 이름은 지도 필터가 찾는 값과 같아야 해요 (FacilityService.SERVICE_FILTERS, map.js FOOD_FILTERS).
-- 업체 화면에는 시안 글자로 보여요: 개별 룸 → 룸, 유아용 의자 → 아기 의자, 유모차 → 유모차 진입, 반려동물 → 반려동물 동반
-- 이 표에는 시퀀스가 없어 지금 가장 큰 번호 다음부터 씁니다.

INSERT INTO tblRestaurantService (service_id, service_name, description, sort_order, created_at, usable_flag)
SELECT (SELECT NVL(MAX(service_id), 0) FROM tblRestaurantService) + ROW_NUMBER() OVER (ORDER BY src.sort_order),
       src.service_name, src.description, src.sort_order, SYSDATE, 'Y'
FROM (
    SELECT '단체석' service_name, '여러 명이 함께 앉을 수 있는 자리' description, 1 sort_order FROM dual
    UNION ALL SELECT '개별 룸', '문으로 나뉜 방', 2 FROM dual
    UNION ALL SELECT '유아용 의자', '아기 의자를 빌려줘요', 3 FROM dual
    UNION ALL SELECT '유모차', '유모차를 끌고 들어갈 수 있어요', 4 FROM dual
    UNION ALL SELECT '반려동물', '반려동물과 함께 들어갈 수 있어요', 5 FROM dual
) src
WHERE NOT EXISTS (SELECT 1 FROM tblRestaurantService s WHERE s.service_name = src.service_name);

-- 이미 있던 조건도 시안 순서로 맞춘다 (단체석 · 룸 · 아기 의자 · 유모차 진입 · 반려동물 동반)
UPDATE tblRestaurantService
SET sort_order = CASE service_name WHEN '단체석' THEN 1 WHEN '개별 룸' THEN 2 WHEN '유아용 의자' THEN 3 WHEN '유모차' THEN 4 ELSE 5 END,
    updated_at = SYSDATE
WHERE service_name IN ('단체석', '개별 룸', '유아용 의자', '유모차', '반려동물')
  AND sort_order <> CASE service_name WHEN '단체석' THEN 1 WHEN '개별 룸' THEN 2 WHEN '유아용 의자' THEN 3 WHEN '유모차' THEN 4 ELSE 5 END;

COMMIT;
