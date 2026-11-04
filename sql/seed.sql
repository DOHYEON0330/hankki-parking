SELECT COUNT(*) FROM tblParkingDetail
WHERE parking_id BETWEEN 9940001 AND 9940005;

SELECT COUNT(*) FROM tblParkingStatus
WHERE parking_status_id BETWEEN 9960001 AND 9960005;


SELECT TABLE_NAME 
FROM USER_TABLES 
ORDER BY TABLE_NAME;

SELECT USER FROM dual;

SELECT column_name
FROM user_tab_columns
WHERE table_name = 'TBLMEMBER'
ORDER BY column_id;



SELECT sequence_name, increment_by, cache_size, last_number
FROM user_sequences
WHERE sequence_name IN ('SEQPOST', 'SEQINQUIRY')
ORDER BY sequence_name;


SELECT member_id,
       login_id,
       email,
       nickname,
       TO_CHAR(created_at, 'YYYY-MM-DD HH24:MI:SS') AS created_at
FROM tblMember
WHERE LOWER(login_id) IN (LOWER('test'), LOWER('test2'))
ORDER BY member_id;


-- 한끼주차 화면 시연용 Oracle 데이터
-- 기준: 2026-10-30 공유된 DDL.sql
-- 절대 실행 금지: 팀 공용 HANKKI@192.168.10.51 DB
-- 별도로 만든 개인 로컬 개발 DB에서만 사용하세요.
-- 개발용 빈 스키마에서 DDL 실행 후 한 번 실행하세요.
-- ID는 9900000번대 시연 데이터 전용입니다. 실서비스 데이터로 사용하지 마세요.
-- 메뉴 사진 경로는 비워 두었습니다. 실제 이미지가 없으면 화면 기본 이미지를 사용하세요.

SET DEFINE OFF;

/* 시연 로그인 계정: demo01 / password, demo02 / password, demo03 / password
   아래 값은 BCrypt 테스트용 해시입니다. 개발 DB 전용 계정입니다. */
INSERT INTO tblMember
    (member_id, login_id, password_hash, nickname, member_name, email)
VALUES (9900001, 'demo01', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '성수산책', '시연회원1', 'demo01@example.test');

INSERT INTO tblMember
    (member_id, login_id, password_hash, nickname, member_name, email)
VALUES (9900002, 'demo02', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '맛집탐험', '시연회원2', 'demo02@example.test');

INSERT INTO tblMember
    (member_id, login_id, password_hash, nickname, member_name, email)
VALUES (9900003, 'demo03', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '주차초보', '시연회원3', 'demo03@example.test');

/* 화면 표시용 시설 10곳: 성수동 맛집 5곳 + 주차장 5곳 */
INSERT INTO tblFacility
    (facility_id, facility_type, facility_name, address, district_name,
     latitude, longitude, operation_status, api_source_type, api_source_id)
VALUES (9910001, 'RESTAURANT', '성수한끼식당', '서울특별시 성동구 연무장길 12', '성동구', 37.5440000, 127.0555000, 'OPEN', NULL, NULL);
INSERT INTO tblFacility
    (facility_id, api_source_id, facility_type, facility_name, address, address_detail, district_name,
     latitude, longitude, file_name, file_path, phone, operation_status, created_at, updated_at,
     usable_flag, created_by, updated_by, api_source_type)
VALUES (9910002, NULL, 'RESTAURANT', '서울숲 파스타', '서울특별시 성동구 서울숲2길 18', NULL, '성동구', 37.5450000, 127.0560000, NULL, NULL, NULL, 'OPEN', SYSDATE, NULL, 'Y', NULL, NULL, NULL);
INSERT INTO tblFacility
    (facility_id, api_source_id, facility_type, facility_name, address, address_detail, district_name,
     latitude, longitude, file_name, file_path, phone, operation_status, created_at, updated_at,
     usable_flag, created_by, updated_by, api_source_type)
VALUES (9910003, NULL, 'RESTAURANT', '성수김밥', '서울특별시 성동구 왕십리로 90', NULL, '성동구', 37.5433000, 127.0580000, NULL, NULL, NULL, 'OPEN', SYSDATE, NULL, 'Y', NULL, NULL, NULL);
INSERT INTO tblFacility
    (facility_id, api_source_id, facility_type, facility_name, address, address_detail, district_name,
     latitude, longitude, file_name, file_path, phone, operation_status, created_at, updated_at,
     usable_flag, created_by, updated_by, api_source_type)
VALUES (9910004, NULL, 'RESTAURANT', '뚝섬 덮밥집', '서울특별시 성동구 상원길 25', NULL, '성동구', 37.5460000, 127.0548000, NULL, NULL, NULL, 'OPEN', SYSDATE, NULL, 'Y', NULL, NULL, NULL);
INSERT INTO tblFacility
    (facility_id, api_source_id, facility_type, facility_name, address, address_detail, district_name,
     latitude, longitude, file_name, file_path, phone, operation_status, created_at, updated_at,
     usable_flag, created_by, updated_by, api_source_type)
VALUES (9910005, NULL, 'RESTAURANT', '연무장 국수', '서울특별시 성동구 연무장7길 6', NULL, '성동구', 37.5425000, 127.0565000, NULL, NULL, NULL, 'OPEN', SYSDATE, NULL, 'Y', NULL, NULL, NULL);

INSERT INTO tblFacility
    (facility_id, api_source_id, facility_type, facility_name, address, address_detail, district_name,
     latitude, longitude, file_name, file_path, phone, operation_status, created_at, updated_at,
     usable_flag, created_by, updated_by, api_source_type)
VALUES (9920001, NULL, 'PARKING', '성수역 공영주차장', '서울특별시 성동구 아차산로 100', NULL, '성동구', 37.5448000, 127.0570000, NULL, NULL, NULL, 'OPEN', SYSDATE, NULL, 'Y', NULL, NULL, NULL);
INSERT INTO tblFacility
    (facility_id, api_source_id, facility_type, facility_name, address, address_detail, district_name,
     latitude, longitude, file_name, file_path, phone, operation_status, created_at, updated_at,
     usable_flag, created_by, updated_by, api_source_type)
VALUES (9920002, NULL, 'PARKING', '서울숲 주차장', '서울특별시 성동구 뚝섬로 273', NULL, '성동구', 37.5429000, 127.0545000, NULL, NULL, NULL, 'OPEN', SYSDATE, NULL, 'Y', NULL, NULL, NULL);
INSERT INTO tblFacility
    (facility_id, api_source_id, facility_type, facility_name, address, address_detail, district_name,
     latitude, longitude, file_name, file_path, phone, operation_status, created_at, updated_at,
     usable_flag, created_by, updated_by, api_source_type)
VALUES (9920003, NULL, 'PARKING', '뚝섬 공영주차장', '서울특별시 성동구 왕십리로 11', NULL, '성동구', 37.5465000, 127.0575000, NULL, NULL, NULL, 'OPEN', SYSDATE, NULL, 'Y', NULL, NULL, NULL);
INSERT INTO tblFacility
    (facility_id, api_source_id, facility_type, facility_name, address, address_detail, district_name,
     latitude, longitude, file_name, file_path, phone, operation_status, created_at, updated_at,
     usable_flag, created_by, updated_by, api_source_type)
VALUES (9920004, NULL, 'PARKING', '연무장길 주차장', '서울특별시 성동구 연무장길 40', NULL, '성동구', 37.5418000, 127.0580000, NULL, NULL, NULL, 'OPEN', SYSDATE, NULL, 'Y', NULL, NULL, NULL);
INSERT INTO tblFacility
    (facility_id, api_source_id, facility_type, facility_name, address, address_detail, district_name,
     latitude, longitude, file_name, file_path, phone, operation_status, created_at, updated_at,
     usable_flag, created_by, updated_by, api_source_type)
VALUES (9920005, NULL, 'PARKING', '성수2가 주차장', '서울특별시 성동구 성수이로 51', NULL, '성동구', 37.5470000, 127.0525000, NULL, NULL, NULL, 'OPEN', SYSDATE, NULL, 'Y', NULL, NULL, NULL);

/* 맛집 상세 */
INSERT INTO tblRestaurantDetail (restaurant_id, facility_id, food_type, intro_text, parking_text) VALUES
    (9930001, 9910001, '한식', '든든한 한 끼를 즐길 수 있는 시연용 식당입니다.', '인근 공영주차장을 이용해 주세요.');
INSERT INTO tblRestaurantDetail (restaurant_id, facility_id, food_type, intro_text, parking_text) VALUES
    (9930002, 9910002, '양식', '파스타와 샐러드를 제공하는 시연용 식당입니다.', '서울숲 주차장에서 도보로 이동할 수 있습니다.');
INSERT INTO tblRestaurantDetail (restaurant_id, facility_id, food_type, intro_text, parking_text) VALUES
    (9930003, 9910003, '분식', '간단한 식사와 포장 메뉴가 있는 시연용 식당입니다.', '매장 전용 주차 공간은 없습니다.');
INSERT INTO tblRestaurantDetail (restaurant_id, facility_id, food_type, intro_text, parking_text) VALUES
    (9930004, 9910004, '일식', '덮밥 메뉴를 중심으로 운영하는 시연용 식당입니다.', '성수역 공영주차장을 이용해 주세요.');
INSERT INTO tblRestaurantDetail (restaurant_id, facility_id, food_type, intro_text, parking_text) VALUES
    (9930005, 9910005, '한식', '따뜻한 국수와 만두를 제공하는 시연용 식당입니다.', '연무장길 주차장이 가깝습니다.');

/* 주차장 상세: 전체 면수와 메인 화면 주차 현황을 맞춤 */
INSERT INTO tblParkingDetail (parking_id, facility_id, parking_type, total_spaces, fee_text, base_minutes, base_fee, extra_minutes, extra_fee, daily_fee, free_flag, large_car_flag, guide_text) VALUES
    (9940001, 9920001, 'PUBLIC', 12, '5분당 250원', 5, 250, 5, 250, 20000, 'N', 'N', '지하 1층과 지하 2층을 운영하는 시연용 주차장입니다.');
INSERT INTO tblParkingDetail (parking_id, facility_id, parking_type, total_spaces, fee_text, base_minutes, base_fee, extra_minutes, extra_fee, daily_fee, free_flag, large_car_flag, guide_text) VALUES
    (9940002, 9920002, 'PUBLIC', 80, '10분당 300원', 10, 300, 10, 300, 25000, 'N', '서울숲 방문객이 이용할 수 있는 시연용 주차장입니다.');
INSERT INTO tblParkingDetail (parking_id, facility_id, parking_type, total_spaces, fee_text, base_minutes, base_fee, extra_minutes, extra_fee, daily_fee, free_flag, large_car_flag, guide_text) VALUES
    (9940003, 9920003, 'PUBLIC', 120, '5분당 200원', 5, 200, 5, 200, 18000, 'N', '뚝섬 인근 시연용 공영주차장입니다.');
INSERT INTO tblParkingDetail (parking_id, facility_id, parking_type, total_spaces, fee_text, base_minutes, base_fee, extra_minutes, extra_fee, daily_fee, free_flag, large_car_flag, guide_text) VALUES
    (9940004, 9920004, 'PRIVATE', 200, '10분당 500원', 10, 500, 10, 500, 30000, 'N', '연무장길 인근 시연용 주차장입니다.');
INSERT INTO tblParkingDetail (parking_id, facility_id, parking_type, total_spaces, fee_text, base_minutes, base_fee, extra_minutes, extra_fee, daily_fee, free_flag, large_car_flag, guide_text) VALUES
    (9940005, 9920005, 'PRIVATE', 100, '10분당 400원', 10, 400, 10, 400, 25000, 'N', '성수2가 인근 시연용 주차장입니다.');

/* 맛집 혼잡도: 대기 팀 수는 시연하지 않고 혼잡도만 표시 */
INSERT INTO tblRestaurantStatus (restaurant_status_id, restaurant_id, crowd_level, wait_minutes, wait_member_count, crowd_last_at, crowd_member_count, calculated_at)
VALUES (9950001, 9930001, 'MEDIUM', NULL, 0, SYSDATE, 4, SYSDATE);
INSERT INTO tblRestaurantStatus (restaurant_status_id, restaurant_id, crowd_level, wait_minutes, wait_member_count, crowd_last_at, crowd_member_count, calculated_at)
VALUES (9950002, 9930002, 'LOW', NULL, 0, SYSDATE, 3, SYSDATE);
INSERT INTO tblRestaurantStatus (restaurant_status_id, restaurant_id, crowd_level, wait_minutes, wait_member_count, crowd_last_at, crowd_member_count, calculated_at)
VALUES (9950003, 9930003, 'HIGH', NULL, 0, SYSDATE, 5, SYSDATE);
INSERT INTO tblRestaurantStatus (restaurant_status_id, restaurant_id, crowd_level, wait_minutes, wait_member_count, crowd_last_at, crowd_member_count, calculated_at)
VALUES (9950004, 9930004, 'MEDIUM', NULL, 0, SYSDATE, 2, SYSDATE);
INSERT INTO tblRestaurantStatus (restaurant_status_id, restaurant_id, crowd_level, wait_minutes, wait_member_count, crowd_last_at, crowd_member_count, calculated_at)
VALUES (9950005, 9930005, 'LOW', NULL, 0, SYSDATE, 3, SYSDATE);

/* 주차 현황: 혼잡도는 빈자리 비율 기준으로 사전 계산한 시연값 */
INSERT INTO tblParkingStatus (parking_status_id, parking_id, input_mode, free_spaces, space_available, base_spaces, occupied_rate, crowd_level, checked_at, calculated_at, valid_until)
VALUES (9960001, 9940001, 'SAMPLE', 7, 'Y', 12, 41.67, 'MEDIUM', SYSDATE, SYSDATE, SYSDATE + 20/1440);
INSERT INTO tblParkingStatus (parking_status_id, parking_id, input_mode, free_spaces, space_available, base_spaces, occupied_rate, crowd_level, checked_at, calculated_at, valid_until)
VALUES (9960002, 9940002, 'SAMPLE', 18, 'Y', 80, 77.50, 'HIGH', SYSDATE, SYSDATE, SYSDATE + 20/1440);
INSERT INTO tblParkingStatus (parking_status_id, parking_id, input_mode, free_spaces, space_available, base_spaces, occupied_rate, crowd_level, checked_at, calculated_at, valid_until)
VALUES (9960003, 9940003, 'SAMPLE', 84, 'Y', 120, 30.00, 'LOW', SYSDATE, SYSDATE, SYSDATE + 20/1440);
INSERT INTO tblParkingStatus (parking_status_id, parking_id, input_mode, free_spaces, space_available, base_spaces, occupied_rate, crowd_level, checked_at, calculated_at, valid_until)
VALUES (9960004, 9940004, 'SAMPLE', 32, 'Y', 200, 84.00, 'HIGH', SYSDATE, SYSDATE, SYSDATE + 20/1440);
INSERT INTO tblParkingStatus (parking_status_id, parking_id, input_mode, free_spaces, space_available, base_spaces, occupied_rate, crowd_level, checked_at, calculated_at, valid_until)
VALUES (9960005, 9940005, 'SAMPLE', 45, 'Y', 100, 55.00, 'MEDIUM', SYSDATE, SYSDATE, SYSDATE + 20/1440);

/* 운영시간: 요일별 7행씩 생성. 주차장은 24시간, 식당은 평일·주말 영업 */
INSERT INTO tblFacilityHours (hours_id, facility_id, day_type, start_time, end_time, end_day_offset, closed_flag, all_day_flag)
WITH facilities AS (
    SELECT 9910001 facility_id, 'RESTAURANT' facility_type FROM dual UNION ALL
    SELECT 9910002, 'RESTAURANT' FROM dual UNION ALL SELECT 9910003, 'RESTAURANT' FROM dual UNION ALL
    SELECT 9910004, 'RESTAURANT' FROM dual UNION ALL SELECT 9910005, 'RESTAURANT' FROM dual UNION ALL
    SELECT 9920001, 'PARKING' FROM dual UNION ALL SELECT 9920002, 'PARKING' FROM dual UNION ALL
    SELECT 9920003, 'PARKING' FROM dual UNION ALL SELECT 9920004, 'PARKING' FROM dual UNION ALL
    SELECT 9920005, 'PARKING' FROM dual
), days AS (
    SELECT 1 day_order, 'MON' day_type FROM dual UNION ALL SELECT 2, 'TUE' FROM dual UNION ALL
    SELECT 3, 'WED' FROM dual UNION ALL SELECT 4, 'THU' FROM dual UNION ALL
    SELECT 5, 'FRI' FROM dual UNION ALL SELECT 6, 'SAT' FROM dual UNION ALL SELECT 7, 'SUN' FROM dual
)
SELECT 9970000 + ROW_NUMBER() OVER (ORDER BY f.facility_id, d.day_order), f.facility_id, d.day_type,
       CASE WHEN f.facility_type = 'PARKING' THEN NULL ELSE '11:00' END,
       CASE WHEN f.facility_type = 'PARKING' THEN NULL WHEN d.day_type IN ('FRI','SAT') THEN '23:00' ELSE '22:00' END,
       0, 'N', CASE WHEN f.facility_type = 'PARKING' THEN 'Y' ELSE 'N' END
FROM facilities f CROSS JOIN days d;

/* 맛집 메뉴 10개: 이미지 파일은 아직 연결하지 않음 */
INSERT INTO tblRestaurantMenu (menu_id, restaurant_id, menu_name, price, description, sort_order) VALUES (9980001, 9930001, '제육 한상', 11000, '시연용 대표 메뉴', 1);
INSERT INTO tblRestaurantMenu (menu_id, restaurant_id, menu_name, price, description, sort_order) VALUES (9980002, 9930001, '김치찌개', 9000, '시연용 메뉴', 2);
INSERT INTO tblRestaurantMenu (menu_id, restaurant_id, menu_name, price, description, sort_order) VALUES (9980003, 9930002, '새우 크림 파스타', 16000, '시연용 대표 메뉴', 1);
INSERT INTO tblRestaurantMenu (menu_id, restaurant_id, menu_name, price, description, sort_order) VALUES (9980004, 9930002, '바질 토마토 파스타', 15000, '시연용 메뉴', 2);
INSERT INTO tblRestaurantMenu (menu_id, restaurant_id, menu_name, price, description, sort_order) VALUES (9980005, 9930003, '참치김밥', 5000, '시연용 대표 메뉴', 1);
INSERT INTO tblRestaurantMenu (menu_id, restaurant_id, menu_name, price, description, sort_order) VALUES (9980006, 9930003, '떡볶이', 6000, '시연용 메뉴', 2);
INSERT INTO tblRestaurantMenu (menu_id, restaurant_id, menu_name, price, description, sort_order) VALUES (9980007, 9930004, '연어 덮밥', 14000, '시연용 대표 메뉴', 1);
INSERT INTO tblRestaurantMenu (menu_id, restaurant_id, menu_name, price, description, sort_order) VALUES (9980008, 9930004, '규동', 12000, '시연용 메뉴', 2);
INSERT INTO tblRestaurantMenu (menu_id, restaurant_id, menu_name, price, description, sort_order) VALUES (9980009, 9930005, '멸치국수', 8000, '시연용 대표 메뉴', 1);
INSERT INTO tblRestaurantMenu (menu_id, restaurant_id, menu_name, price, description, sort_order) VALUES (9980010, 9930005, '고기만두', 6000, '시연용 메뉴', 2);

/* 그룹톡 버튼이 연결할 시설별 방 */
INSERT INTO tblChatRoom (room_id, facility_id, room_name, place_type) VALUES (9990001, 9910001, '성수한끼식당 그룹톡', 'RESTAURANT');
INSERT INTO tblChatRoom (room_id, facility_id, room_name, place_type) VALUES (9990002, 9910002, '서울숲 파스타 그룹톡', 'RESTAURANT');
INSERT INTO tblChatRoom (room_id, facility_id, room_name, place_type) VALUES (9990003, 9910003, '성수김밥 그룹톡', 'RESTAURANT');
INSERT INTO tblChatRoom (room_id, facility_id, room_name, place_type) VALUES (9990004, 9910004, '뚝섬 덮밥집 그룹톡', 'RESTAURANT');
INSERT INTO tblChatRoom (room_id, facility_id, room_name, place_type) VALUES (9990005, 9910005, '연무장 국수 그룹톡', 'RESTAURANT');
INSERT INTO tblChatRoom (room_id, facility_id, room_name, place_type) VALUES (9990006, 9920001, '성수역 공영주차장 그룹톡', 'PARKING');
INSERT INTO tblChatRoom (room_id, facility_id, room_name, place_type) VALUES (9990007, 9920002, '서울숲 주차장 그룹톡', 'PARKING');
INSERT INTO tblChatRoom (room_id, facility_id, room_name, place_type) VALUES (9990008, 9920003, '뚝섬 공영주차장 그룹톡', 'PARKING');
INSERT INTO tblChatRoom (room_id, facility_id, room_name, place_type) VALUES (9990009, 9920004, '연무장길 주차장 그룹톡', 'PARKING');
INSERT INTO tblChatRoom (room_id, facility_id, room_name, place_type) VALUES (9990010, 9920005, '성수2가 주차장 그룹톡', 'PARKING');

/* 맛집 별점 시연용 리뷰 15건 */
INSERT INTO tblReview (review_id, facility_id, member_id, score, content, request_key, created_at) VALUES (9921001, 9910001, 9900001, 5, '음식이 맛있고 한 끼 식사하기 좋았어요.', 'SEED-REVIEW-9921001', SYSDATE-2);
INSERT INTO tblReview (review_id, facility_id, member_id, score, content, request_key, created_at) VALUES (9921002, 9910001, 9900002, 4, '양이 넉넉하고 직원분들이 친절합니다.', 'SEED-REVIEW-9921002', SYSDATE-4);
INSERT INTO tblReview (review_id, facility_id, member_id, score, content, request_key, created_at) VALUES (9921003, 9910001, 9900003, 5, '근처 주차장을 이용하기 편했어요.', 'SEED-REVIEW-9921003', SYSDATE-6);
INSERT INTO tblReview (review_id, facility_id, member_id, score, content, request_key, created_at) VALUES (9921004, 9910002, 9900001, 4, '파스타가 맛있고 분위기가 좋아요.', 'SEED-REVIEW-9921004', SYSDATE-3);
INSERT INTO tblReview (review_id, facility_id, member_id, score, content, request_key, created_at) VALUES (9921005, 9910002, 9900002, 4, '점심에 방문하기 괜찮았습니다.', 'SEED-REVIEW-9921005', SYSDATE-5);
INSERT INTO tblReview (review_id, facility_id, member_id, score, content, request_key, created_at) VALUES (9921006, 9910002, 9900003, 5, '메뉴가 다양하고 맛있어요.', 'SEED-REVIEW-9921006', SYSDATE-7);
INSERT INTO tblReview (review_id, facility_id, member_id, score, content, request_key, created_at) VALUES (9921007, 9910003, 9900001, 5, '김밥이 깔끔하고 든든합니다.', 'SEED-REVIEW-9921007', SYSDATE-1);
INSERT INTO tblReview (review_id, facility_id, member_id, score, content, request_key, created_at) VALUES (9921008, 9910003, 9900002, 5, '포장해서 먹기 좋았어요.', 'SEED-REVIEW-9921008', SYSDATE-4);
INSERT INTO tblReview (review_id, facility_id, member_id, score, content, request_key, created_at) VALUES (9921009, 9910003, 9900003, 4, '가격 대비 만족스러운 식사였습니다.', 'SEED-REVIEW-9921009', SYSDATE-8);
INSERT INTO tblReview (review_id, facility_id, member_id, score, content, request_key, created_at) VALUES (9921010, 9910004, 9900001, 3, '무난하게 식사하기 좋습니다.', 'SEED-REVIEW-9921010', SYSDATE-2);
INSERT INTO tblReview (review_id, facility_id, member_id, score, content, request_key, created_at) VALUES (9921011, 9910004, 9900002, 4, '덮밥 양이 적당하고 깔끔해요.', 'SEED-REVIEW-9921011', SYSDATE-5);
INSERT INTO tblReview (review_id, facility_id, member_id, score, content, request_key, created_at) VALUES (9921012, 9910004, 9900003, 4, '다음에 다른 메뉴도 먹어 보고 싶어요.', 'SEED-REVIEW-9921012', SYSDATE-9);
INSERT INTO tblReview (review_id, facility_id, member_id, score, content, request_key, created_at) VALUES (9921013, 9910005, 9900001, 5, '국물이 따뜻하고 맛있어요.', 'SEED-REVIEW-9921013', SYSDATE-1);
INSERT INTO tblReview (review_id, facility_id, member_id, score, content, request_key, created_at) VALUES (9921014, 9910005, 9900002, 4, '빠르게 식사하기 좋았습니다.', 'SEED-REVIEW-9921014', SYSDATE-6);
INSERT INTO tblReview (review_id, facility_id, member_id, score, content, request_key, created_at) VALUES (9921015, 9910005, 9900003, 4, '만두와 국수를 함께 먹기 좋아요.', 'SEED-REVIEW-9921015', SYSDATE-10);

/* 도면 요소 종류 */
INSERT INTO tblElementType (element_type_id, element_name, element_code, base_width, base_height, sort_order) VALUES (9911001, '일반 주차면', 'PARKING_SPACE', 120, 60, 1);
INSERT INTO tblElementType (element_type_id, element_name, element_code, base_width, base_height, sort_order) VALUES (9911002, '차량 통로', 'AISLE', 520, 45, 2);
INSERT INTO tblElementType (element_type_id, element_name, element_code, base_width, base_height, sort_order) VALUES (9911003, '입구', 'ENTRY', 80, 55, 3);

/* 첫 번째 주차장의 B1·B2 도면 */
INSERT INTO tblParkingDrawing (drawing_id, parking_id, floor_name, floor_order, drawing_name, width, height)
VALUES (9912001, 9940001, 'B1', 1, '지하 1층 주차 도면', 700, 480);
INSERT INTO tblParkingDrawing (drawing_id, parking_id, floor_name, floor_order, drawing_name, width, height)
VALUES (9912002, 9940001, 'B2', 2, '지하 2층 주차 도면', 700, 480);

/* 층마다 주차면 6개와 통로·입구를 배치 */
INSERT INTO tblDrawingElement (element_id, drawing_id, element_type_id, space_type, angle, height, display_name, width, pos_y, pos_x)
WITH floors AS (
    SELECT 1 floor_order, 9912001 drawing_id, 'B1' floor_name FROM dual UNION ALL
    SELECT 2, 9912002, 'B2' FROM dual
), spots AS (SELECT LEVEL spot_no FROM dual CONNECT BY LEVEL <= 6)
SELECT 9913000 + f.floor_order * 10 + s.spot_no, f.drawing_id, 9911001, 'GENERAL', 0, 60,
       f.floor_name || '-' || LPAD(s.spot_no, 2, '0'), 120,
       80 + FLOOR((s.spot_no-1)/3)*125, 50 + MOD(s.spot_no-1,3)*180
FROM floors f CROSS JOIN spots s;

INSERT INTO tblDrawingElement (element_id, drawing_id, element_type_id, angle, height, display_name, width, pos_y, pos_x)
VALUES (9913017, 9912001, 9911002, 0, 45, '차량 통로', 520, 340, 50);
INSERT INTO tblDrawingElement (element_id, drawing_id, element_type_id, angle, height, display_name, width, pos_y, pos_x)
VALUES (9913018, 9912001, 9911003, 0, 55, '입구', 80, 410, 570);
INSERT INTO tblDrawingElement (element_id, drawing_id, element_type_id, angle, height, display_name, width, pos_y, pos_x)
VALUES (9913019, 9912002, 9911002, 0, 45, '차량 통로', 520, 340, 50);
INSERT INTO tblDrawingElement (element_id, drawing_id, element_type_id, angle, height, display_name, width, pos_y, pos_x)
VALUES (9913020, 9912002, 9911003, 0, 55, '출구', 80, 410, 570);

/* B1 4면 + B2 3면 빈자리, 나머지는 사용 중 */
INSERT INTO tblParkingSpaceStatus (space_status_id, element_id, space_status, checked_at, change_no)
WITH spots AS (
    SELECT 1 floor_order, LEVEL spot_no FROM dual CONNECT BY LEVEL <= 6
    UNION ALL
    SELECT 2 floor_order, LEVEL spot_no FROM dual CONNECT BY LEVEL <= 6
)
SELECT 9914000 + s.floor_order*10 + s.spot_no,
       9913000 + s.floor_order*10 + s.spot_no,
       CASE WHEN (s.floor_order = 1 AND s.spot_no <= 4) OR (s.floor_order = 2 AND s.spot_no <= 3)
            THEN 'AVAILABLE' ELSE 'OCCUPIED' END,
       SYSDATE, 1
FROM spots s;

COMMIT;

/*
검증용 조회 예시:
SELECT f.facility_type, f.facility_name, f.latitude, f.longitude
FROM tblFacility f WHERE f.facility_id BETWEEN 9910001 AND 9920005
ORDER BY f.facility_type, f.facility_id;

SELECT f.facility_name, p.total_spaces, s.free_spaces, s.occupied_rate, s.crowd_level
FROM tblFacility f
JOIN tblParkingDetail p ON p.facility_id = f.facility_id
JOIN tblParkingStatus s ON s.parking_id = p.parking_id
WHERE f.facility_id BETWEEN 9920001 AND 9920005
ORDER BY f.facility_id;
*/



-- seed.sql 부분 실패 복구용: 실패했던 주차장 2~5번 상세·현황만 삽입합니다.
-- 반드시 개인 로컬 HR@localhost DB에서만 실행하세요.
-- 팀 공용 HANKKI@192.168.10.51 DB에서는 실행하지 마세요.
-- seed.sql의 다른 행은 이미 COMMIT된 상태이므로 전체 seed.sql을 재실행하지 마세요.

SET DEFINE OFF;

INSERT INTO tblParkingDetail (parking_id, facility_id, parking_type, total_spaces, fee_text,
    base_minutes, base_fee, extra_minutes, extra_fee, daily_fee, free_flag, large_car_flag, guide_text)
VALUES (9940002, 9920002, 'PUBLIC', 80, '10분당 300원', 10, 300, 10, 300, 25000,
    'N', 'N', '서울숲 방문객이 이용할 수 있는 시연용 주차장입니다.');

INSERT INTO tblParkingDetail (parking_id, facility_id, parking_type, total_spaces, fee_text,
    base_minutes, base_fee, extra_minutes, extra_fee, daily_fee, free_flag, large_car_flag, guide_text)
VALUES (9940003, 9920003, 'PUBLIC', 120, '5분당 200원', 5, 200, 5, 200, 18000,
    'N', 'N', '뚝섬 인근 시연용 공영주차장입니다.');

INSERT INTO tblParkingDetail (parking_id, facility_id, parking_type, total_spaces, fee_text,
    base_minutes, base_fee, extra_minutes, extra_fee, daily_fee, free_flag, large_car_flag, guide_text)
VALUES (9940004, 9920004, 'PRIVATE', 200, '10분당 500원', 10, 500, 10, 500, 30000,
    'N', 'N', '연무장길 인근 시연용 주차장입니다.');

INSERT INTO tblParkingDetail (parking_id, facility_id, parking_type, total_spaces, fee_text,
    base_minutes, base_fee, extra_minutes, extra_fee, daily_fee, free_flag, large_car_flag, guide_text)
VALUES (9940005, 9920005, 'PRIVATE', 100, '10분당 400원', 10, 400, 10, 400, 25000,
    'N', 'N', '성수2가 인근 시연용 주차장입니다.');

INSERT INTO tblParkingStatus (parking_status_id, parking_id, input_mode, free_spaces, space_available,
    base_spaces, occupied_rate, crowd_level, checked_at, calculated_at, valid_until)
VALUES (9960002, 9940002, 'SAMPLE', 18, 'Y', 80, 77.50, 'HIGH', SYSDATE, SYSDATE, SYSDATE + 20/1440);

INSERT INTO tblParkingStatus (parking_status_id, parking_id, input_mode, free_spaces, space_available,
    base_spaces, occupied_rate, crowd_level, checked_at, calculated_at, valid_until)
VALUES (9960003, 9940003, 'SAMPLE', 84, 'Y', 120, 30.00, 'LOW', SYSDATE, SYSDATE, SYSDATE + 20/1440);

INSERT INTO tblParkingStatus (parking_status_id, parking_id, input_mode, free_spaces, space_available,
    base_spaces, occupied_rate, crowd_level, checked_at, calculated_at, valid_until)
VALUES (9960004, 9940004, 'SAMPLE', 32, 'Y', 200, 84.00, 'HIGH', SYSDATE, SYSDATE, SYSDATE + 20/1440);

INSERT INTO tblParkingStatus (parking_status_id, parking_id, input_mode, free_spaces, space_available,
    base_spaces, occupied_rate, crowd_level, checked_at, calculated_at, valid_until)
VALUES (9960005, 9940005, 'SAMPLE', 45, 'Y', 100, 55.00, 'MEDIUM', SYSDATE, SYSDATE, SYSDATE + 20/1440);

COMMIT;


SELECT
    (SELECT COUNT(*) FROM tblFacility
      WHERE facility_id BETWEEN 9910001 AND 9920005) AS facilities,
    (SELECT COUNT(*) FROM tblRestaurantDetail
      WHERE restaurant_id BETWEEN 9930001 AND 9930005) AS restaurants,
    (SELECT COUNT(*) FROM tblParkingDetail
      WHERE parking_id BETWEEN 9940001 AND 9940005) AS parking_lots,
    (SELECT COUNT(*) FROM tblFacilityHours
      WHERE hours_id BETWEEN 9970001 AND 9970070) AS hours_rows,
    (SELECT COUNT(*) FROM tblReview
      WHERE review_id BETWEEN 9921001 AND 9921015) AS reviews,
    (SELECT COUNT(*) FROM tblChatRoom
      WHERE room_id BETWEEN 9990001 AND 9990010) AS chat_rooms
FROM dual;