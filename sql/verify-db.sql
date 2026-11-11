-- 검증용 조회 스크립트. DDL.sql과 시연 데이터를 실행한 뒤 사용하세요.
SET DEFINE OFF;
SELECT TABLE_NAME FROM USER_TABLES;


SELECT * FROM tabs;

SELECT * FROM user_tab_columns WHERE table_name = 'TBLRESTAURANTSTATUS';

WITH latest_status AS (
    SELECT
        restaurant_id,
        crowd_level,
        crowd_member_count,
        calculated_at,
        crowd_last_at,
        ROW_NUMBER() OVER (
            PARTITION BY restaurant_id
            ORDER BY NVL(calculated_at, crowd_last_at) DESC NULLS LAST,
                     restaurant_status_id DESC
        ) AS rn
    FROM tblRestaurantStatus
    WHERE usable_flag = 'Y'
)
SELECT
    f.facility_id,
    f.facility_name,
    s.crowd_level AS crowd_code,
    CASE s.crowd_level
        WHEN 'LOW' THEN '한산'
        WHEN 'MEDIUM' THEN '보통'
        WHEN 'HIGH' THEN '혼잡'
        ELSE '정보 없음'
    END AS crowd_name,
    s.crowd_member_count AS 제보회원수,
    NVL(s.calculated_at, s.crowd_last_at) AS 기준시각
FROM tblFacility f
JOIN tblRestaurantDetail rd
    ON rd.facility_id = f.facility_id
   AND rd.usable_flag = 'Y'
LEFT JOIN latest_status s
    ON s.restaurant_id = rd.restaurant_id
   AND s.rn = 1
WHERE f.facility_type = 'RESTAURANT'
  AND f.usable_flag = 'Y'
ORDER BY f.facility_id;


SELECT restaurant_status_id, restaurant_id, crowd_level,
       crowd_member_count, calculated_at
FROM tblRestaurantStatus
WHERE usable_flag = 'Y'
ORDER BY restaurant_id, calculated_at DESC;


-- 시연 데이터 건수
SELECT
    (SELECT COUNT(*) FROM tblFacility WHERE facility_id BETWEEN 9910001 AND 9920005) AS facilities,
    (SELECT COUNT(*) FROM tblRestaurantDetail WHERE restaurant_id BETWEEN 9930001 AND 9930005) AS restaurants,
    (SELECT COUNT(*) FROM tblParkingDetail WHERE parking_id BETWEEN 9940001 AND 9940005) AS parking_lots,
    (SELECT COUNT(*) FROM tblFacilityHours WHERE hours_id BETWEEN 9970001 AND 9970070) AS hours_rows,
    (SELECT COUNT(*) FROM tblReview WHERE review_id BETWEEN 9921001 AND 9921015) AS reviews,
    (SELECT COUNT(*) FROM tblChatRoom WHERE room_id BETWEEN 9990001 AND 9990010) AS chat_rooms
FROM dual;