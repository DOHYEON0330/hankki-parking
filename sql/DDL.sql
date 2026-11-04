-- Oracle DDL: PK inline; FK/UNIQUE/CHECK after columns.
-- Drawing elements reference their owning parking drawing.
-- Parent tables are created before child tables.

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

/* 요소 목록 */
CREATE TABLE tblElementType (
    element_type_id NUMBER(19) NOT NULL PRIMARY KEY, /* 요소 종류 번호 */
    element_name VARCHAR2(100) NOT NULL, /* 요소 이름 */
    element_code VARCHAR2(30) NOT NULL, /* 요소 구분 */
    base_width NUMBER(10,2), /* 기본 너비 */
    base_height NUMBER(10,2), /* 기본 높이 */
    sort_order NUMBER(6) DEFAULT 0 NOT NULL, /* 표시 순서 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19) /* 수정자 */
);

/* 식당 서비스 목록 */
CREATE TABLE tblRestaurantService (
    service_id NUMBER(19) NOT NULL PRIMARY KEY, /* 서비스 번호 */
    service_name VARCHAR2(100) NOT NULL, /* 서비스 이름 */
    description VARCHAR2(500), /* 설명 */
    sort_order NUMBER(6) DEFAULT 0 NOT NULL, /* 표시 순서 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19) /* 수정자 */
);

/* 리뷰 키워드 목록 */
CREATE TABLE tblReviewKeyword (
    keyword_id NUMBER(19) NOT NULL PRIMARY KEY, /* 키워드 번호 */
    keyword_name VARCHAR2(100) NOT NULL, /* 키워드 이름 */
    sort_order NUMBER(6) DEFAULT 0 NOT NULL, /* 표시 순서 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19) /* 수정자 */
);


/* 회원 기본정보 */
CREATE TABLE tblMember (
    member_id NUMBER(19) NOT NULL PRIMARY KEY, /* 회원 번호 */
    login_id VARCHAR2(50) NOT NULL, /* 로그인 아이디 */
    password_hash VARCHAR2(255) NOT NULL, /* 암호화 비밀번호 */
    nickname VARCHAR2(50) NOT NULL, /* 닉네임 */
    member_name VARCHAR2(50) NOT NULL, /* 이름 */
    email VARCHAR2(254) NOT NULL, /* 이메일 */
    phone VARCHAR2(30), /* 전화번호 */
    profile_path VARCHAR2(1000), /* 프로필 사진 위치 */
    blocked_flag CHAR(1) DEFAULT 'N' NOT NULL, /* 차단 여부 */
    block_reason VARCHAR2(500), /* 차단 사유 */
    blocked_at DATE, /* 차단 시각 */
    withdrawn_flag CHAR(1) DEFAULT 'N' NOT NULL, /* 탈퇴 여부 */
    withdrawn_at DATE, /* 탈퇴 시각 */
    point_balance NUMBER(19) DEFAULT 0 NOT NULL, /* 포인트 잔액 */
    terms_agreed_at DATE, /* 이용약관 동의 시각 */
    privacy_agreed_at DATE, /* 개인정보 처리 동의 시각 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT uq_member_login_id UNIQUE ( login_id ),
    CONSTRAINT uq_member_email UNIQUE ( email )
);

/* 회원 번호 */
CREATE SEQUENCE seqMember
    START WITH 10000000
    INCREMENT BY 1
    NOCACHE
    NOCYCLE;


/* 주차장 API 저장 */
CREATE TABLE tblParkingApi (
    api_source_id VARCHAR2(150) NOT NULL PRIMARY KEY, /* API 관리 ID */
    parking_name VARCHAR2(200), /* 주차장 이름 */
    address VARCHAR2(300), /* 주소 */
    latitude NUMBER(10,7), /* 위도 */
    longitude NUMBER(10,7), /* 경도 */
    total_spaces NUMBER(8), /* 총 주차 구획 수 */
    city_name VARCHAR2(50), /* 주소(시도) */
    district_name VARCHAR2(50), /* 주소(시군구) */
    fee_type_code VARCHAR2(30), /* 주차요금구분 */
    fee_type_name VARCHAR2(100), /* 주차요금 구분명 */
    operator_code VARCHAR2(50), /* 관리주체 */
    operator_name VARCHAR2(200) /* 관리주체명 */
);

/* 식당 API 저장 */
CREATE TABLE tblRestaurantApi (
    api_source_id VARCHAR2(150) NOT NULL PRIMARY KEY, /* 관리번호 */
    restaurant_name VARCHAR2(200), /* 사업장명 */
    road_address VARCHAR2(500), /* 도로명주소 */
    lot_address VARCHAR2(500), /* 지번주소 */
    permit_date DATE, /* 인허가일자 */
    business_status_name VARCHAR2(100), /* 영업상태명 */
    business_status_code VARCHAR2(30), /* 영업상태코드 */
    detail_status_name VARCHAR2(100), /* 상세영업상태명 */
    detail_status_code VARCHAR2(30), /* 상세영업상태코드 */
    local_gov_code VARCHAR2(30), /* 개방자치단체코드 */
    building_owner_type VARCHAR2(100), /* 건물소유구분명 */
    update_type VARCHAR2(30), /* 데이터 갱신구분 */
    source_updated_at DATE, /* 데이터갱신시점 */
    road_postal_code VARCHAR2(10), /* 도로명우편번호 */
    site_area NUMBER(14,2), /* 소재지면적 */
    total_area NUMBER(14,2), /* 시설총규모 */
    business_type_name VARCHAR2(100), /* 업태구분명 */
    surrounding_type_name VARCHAR2(100), /* 영업장주변구분명 */
    monthly_rent NUMBER(19), /* 월세액 */
    hygiene_type_name VARCHAR2(100), /* 위생업태명 */
    traditional_food VARCHAR2(200), /* 전통업소주된음식 */
    traditional_store_no VARCHAR2(100), /* 전통업소지정번호 */
    phone VARCHAR2(30), /* 전화번호 */
    coord_x NUMBER(18,8), /* 좌표X */
    coord_y NUMBER(18,8), /* 좌표Y */
    closed_date DATE, /* 폐업일자 */
    homepage_url VARCHAR2(1000), /* 홈페이지 */
    lot_postal_code VARCHAR2(10), /* 소재지우편번호 */
    source_modified_at DATE /* 최종수정시점 */
);

/* 시설 테이블 */
CREATE TABLE tblFacility (
    facility_id NUMBER(19) NOT NULL PRIMARY KEY, /* 시설 번호 */
    api_source_id VARCHAR2(150), /* API 관리 ID */
    facility_type VARCHAR2(20) NOT NULL, /* 시설 종류 */
    facility_name VARCHAR2(200) NOT NULL, /* 시설 이름 */
    address VARCHAR2(300), /* 주소 */
    address_detail VARCHAR2(200), /* 상세 주소 */
    district_name VARCHAR2(30), /* 구 이름 */
    latitude NUMBER(10,7), /* 위도 */
    longitude NUMBER(10,7), /* 경도 */
    file_name VARCHAR2(255), /* 파일 이름 */ 
    file_path VARCHAR2(1000), /* 파일 위치 */
    phone VARCHAR2(30), /* 전화번호 */
    operation_status VARCHAR2(20) DEFAULT 'UNKNOWN' NOT NULL, /* 운영 상태 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */
    api_source_type VARCHAR2(30), /* API 원본 종류 */

    CONSTRAINT ck_facility_api_source_pair CHECK ((api_source_type IS NULL AND api_source_id IS NULL) OR (api_source_type IS NOT NULL AND api_source_id IS NOT NULL)),
    CONSTRAINT ck_facility_api_source_type CHECK (api_source_type IN ('PARKING_API','RESTAURANT_API'))
);

/* 시설 조회 이력 */
CREATE TABLE tblFacilityViewLogs (
    facility_view_log_id NUMBER(19) NOT NULL PRIMARY KEY, /* 시설 조회 이력 번호 */
    facility_id NUMBER(19) NOT NULL, /* 시설 번호 */
    log_date DATE NOT NULL, /* 조회 날짜 */
    view_path VARCHAR2(50) NOT NULL, /* 조회 경로 */
    view_count NUMBER(19) DEFAULT 0 NOT NULL, /* 조회 수 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    
    CONSTRAINT uq_fviewlogs_bucket UNIQUE ( facility_id, log_date, view_path ),
    CONSTRAINT ck_fviewlogs_count CHECK ( view_count >= 0 ),
    CONSTRAINT ck_fviewlogs_log_date_day CHECK ( log_date = TRUNC(log_date) ),
    CONSTRAINT fk_fviewlogs_facility_id FOREIGN KEY ( facility_id ) REFERENCES tblFacility ( facility_id )
);


/* 제보 항목 */
CREATE TABLE tblReportCategory (
    report_item_id NUMBER(19) NOT NULL PRIMARY KEY, /* 제보 항목 번호 */
    item_code VARCHAR2(30) NOT NULL, /* 제보 항목 코드 */
    item_name VARCHAR2(100) NOT NULL /* 제보 항목 명 */
);

/* 신고 사유 */
CREATE TABLE tblReportReason (
    report_reason_id NUMBER(19) NOT NULL PRIMARY KEY, /* 신고 사유 번호 */
    reason_name VARCHAR2(100) NOT NULL /* 신고 사유 명 */
);

/* 포인트 지급 종류 */
CREATE TABLE tblPointRewardType (
    reward_type_id NUMBER(19) NOT NULL PRIMARY KEY, /* 포인트 지급 종류 번호 */
    reward_type VARCHAR2(30) NOT NULL, /* 포인트 지급 종류 */

    CONSTRAINT uq_rtype_reward_type UNIQUE ( reward_type )
);

/* 주차장 상세정보 */
CREATE TABLE tblParkingDetail (
    parking_id NUMBER(19) NOT NULL PRIMARY KEY, /* 주차장 번호 */
    facility_id NUMBER(19) NOT NULL, /* 시설 번호 */
    parking_type VARCHAR2(30), /* 주차장 종류 */
    total_spaces NUMBER(8), /* 전체 면수 */
    fee_text VARCHAR2(1000), /* 요금 안내 */
    base_minutes NUMBER(6), /* 기본 시간 분 */
    base_fee NUMBER(12), /* 기본 요금 */
    extra_minutes NUMBER(6), /* 추가 시간 분 */
    extra_fee NUMBER(12), /* 추가 요금 */
    daily_fee NUMBER(12), /* 하루 최대 요금 */
    free_flag CHAR(1), /* 무료 여부 */
    large_car_flag CHAR(1), /* 대형차 가능 여부 */
    guide_text VARCHAR2(1000), /* 이용 안내 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT uq_pdetail_facility_id UNIQUE ( facility_id ),
    CONSTRAINT fk_pdetail_facility_id FOREIGN KEY ( facility_id ) REFERENCES tblFacility ( facility_id )
);

/* 식당 상세정보 */
CREATE TABLE tblRestaurantDetail (
    restaurant_id NUMBER(19) NOT NULL PRIMARY KEY, /* 식당 번호 */
    facility_id NUMBER(19) NOT NULL, /* 시설 번호 */
    food_type VARCHAR2(50), /* 음식 종류 */
    intro_text VARCHAR2(1000), /* 식당 소개 */
    parking_text VARCHAR2(500), /* 주차 안내 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT uq_rdetail_facility_id UNIQUE ( facility_id ),
    CONSTRAINT fk_rdetail_facility_id FOREIGN KEY ( facility_id ) REFERENCES tblFacility ( facility_id )
);

/* 리뷰 기본정보 */
CREATE TABLE tblReview (
    review_id NUMBER(19) NOT NULL PRIMARY KEY, /* 리뷰 번호 */
    facility_id NUMBER(19) NOT NULL, /* 시설 번호 */
    member_id NUMBER(19) NOT NULL, /* 회원 번호 */
    score NUMBER(1) NOT NULL, /* 별점 */
    content CLOB NOT NULL, /* 리뷰 내용 */
    hidden_flag CHAR(1) DEFAULT 'N' NOT NULL, /* 숨김 여부 */
    hidden_reason VARCHAR2(500), /* 숨김 사유 */
    hidden_at DATE, /* 숨김 시각 */
    request_key VARCHAR2(100) NOT NULL, /* 중복 요청 확인값 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT uq_review_member_request UNIQUE ( member_id, request_key ),
    CONSTRAINT fk_review_facility_id FOREIGN KEY ( facility_id ) REFERENCES tblFacility ( facility_id ),
    CONSTRAINT fk_review_member_id FOREIGN KEY ( member_id ) REFERENCES tblMember ( member_id )
);

/* 그룹톡 방 */
CREATE TABLE tblChatRoom (
    room_id NUMBER(19) NOT NULL PRIMARY KEY, /* 방 번호 */
    facility_id NUMBER(19) NOT NULL, /* 시설 번호 */
    room_name VARCHAR2(200), /* 방 이름 */
    place_type VARCHAR2(20) NOT NULL, /* 장소 종류 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_croom_facility_id FOREIGN KEY ( facility_id ) REFERENCES tblFacility ( facility_id )
);

/* 업체 신청 및 승인 */
CREATE TABLE tblBusinessApplication (
    application_id NUMBER(19) NOT NULL PRIMARY KEY, /* 신청 번호 */
    facility_id NUMBER(19) NOT NULL, /* 시설 번호 */
    member_id NUMBER(19), /* 회원 번호 */
    place_type VARCHAR2(20) NOT NULL, /* 업체 종류 */
    proof_note VARCHAR2(1000), /* 증빙 확인 메모 */
    approval_status VARCHAR2(20) DEFAULT 'PENDING' NOT NULL, /* 신청 상태 */
    review_note VARCHAR2(1000), /* 심사 메모 */
    reviewed_at DATE, /* 심사 시각 */
    approved_at DATE, /* 승인 시각 */
    revoked_reason VARCHAR2(500), /* 권한 회수 사유 */
    revoked_at DATE, /* 권한 회수 시각 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_bapp_member_id FOREIGN KEY ( member_id ) REFERENCES tblMember ( member_id ),
    CONSTRAINT fk_bapp_facility_id FOREIGN KEY ( facility_id ) REFERENCES tblFacility ( facility_id )
);

/* 콘텐츠 신고 */
CREATE TABLE tblContentReport (
    content_report_id NUMBER(19) NOT NULL PRIMARY KEY, /* 신고 번호 */
    report_reason_id NUMBER(19) NOT NULL, /* 신고 사유 번호 */
    target_id NUMBER(19) NOT NULL, /* 신고 대상 번호 */
    target_type VARCHAR2(30) NOT NULL, /* 신고 대상 종류 */
    report_detail VARCHAR2(1000) NOT NULL, /* 신고 상세 내용 */
    process_status VARCHAR2(20) DEFAULT 'PENDING' NOT NULL, /* 처리 상태 */
    result_note VARCHAR2(1000), /* 처리 내용 */
    processed_at DATE, /* 처리 시각 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT ck_report_target_type CHECK (target_type IN ('REVIEW','POST','FACILITY','MESSAGE','COMMENT')),
    CONSTRAINT fk_report_report_reason_id FOREIGN KEY ( report_reason_id ) REFERENCES tblReportReason ( report_reason_id )
);

/* 게시글 */
CREATE TABLE tblPost (
    post_id NUMBER(19) NOT NULL PRIMARY KEY, /* 게시글 번호 */
    member_id NUMBER(19), /* 회원 번호 */
    post_type VARCHAR2(20) NOT NULL, /* 게시글 종류 */
    title VARCHAR2(200) NOT NULL, /* 제목 */
    content CLOB NOT NULL, /* 본문 */
    hidden_flag CHAR(1) DEFAULT 'N' NOT NULL, /* 숨김 여부 */
    hidden_reason VARCHAR2(500), /* 숨김 사유 */
    hidden_at DATE, /* 숨김 시각 */
    view_count NUMBER(19) DEFAULT 0 NOT NULL, /* 조회수 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_post_member_id FOREIGN KEY ( member_id ) REFERENCES tblMember ( member_id )
);

/* 게시글 번호 */
CREATE SEQUENCE seqPost
    START WITH 10000000
    INCREMENT BY 1
    NOCACHE
    NOCYCLE;

/* 서비스 공지사항 */
CREATE TABLE tblServiceNotice (
    notice_id NUMBER(19) NOT NULL PRIMARY KEY, /* 공지 번호 */
    admin_member_id NUMBER(19) NOT NULL, /* 관리자 회원 번호 */
    title VARCHAR2(200) NOT NULL, /* 제목 */
    content CLOB NOT NULL, /* 공지 내용 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_notice_admin_member_id FOREIGN KEY ( admin_member_id ) REFERENCES tblMember ( member_id )
);

/* 포인트 정책 */
CREATE TABLE tblPointPolicy (
    policy_id NUMBER(19) NOT NULL PRIMARY KEY, /* 정책 번호 */
    reward_type_id NUMBER(19) NOT NULL, /* 포인트 지급 종류 번호 */
    point_amount NUMBER(19) NOT NULL, /* 지급 포인트 */
    limit_amount NUMBER(19) NOT NULL, /* 지급 한도 */
    limit_period VARCHAR2(30) NOT NULL, /* 한도 기간 */
    start_at DATE DEFAULT SYSDATE NOT NULL, /* 적용 시작 시각 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT uq_ppolicy_reward_type_id UNIQUE ( reward_type_id ),
    CONSTRAINT ck_ppolicy_point_limit CHECK (point_amount >= 0 AND limit_amount >= 0),
    CONSTRAINT fk_ppolicy_reward_type_id FOREIGN KEY ( reward_type_id ) REFERENCES tblPointRewardType ( reward_type_id )
);

/* 시설 운영시간 */
CREATE TABLE tblFacilityHours (
    hours_id NUMBER(19) NOT NULL PRIMARY KEY, /* 시설 운영시간 번호 */
    facility_id NUMBER(19) NOT NULL, /* 시설 번호 */
    day_type VARCHAR2(10) NOT NULL, /* 요일 구분 */
    start_time VARCHAR2(5), /* 시작 시간 */
    end_time VARCHAR2(5), /* 종료 시간 */
    end_day_offset NUMBER(1) DEFAULT 0 NOT NULL, /* 종료일 차이 */
    closed_flag CHAR(1), /* 휴무 여부 */
    all_day_flag CHAR(1) DEFAULT 'N' NOT NULL, /* 24시간 여부 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_fhours_facility_id FOREIGN KEY ( facility_id ) REFERENCES tblFacility ( facility_id )
);

/* 시설 예외 운영시간 */
CREATE TABLE tblFacilityHoursException (
    hours_exception_id NUMBER(19) NOT NULL PRIMARY KEY, /* 예외 운영시간 번호 */
    facility_id NUMBER(19) NOT NULL, /* 시설 번호 */
    apply_date DATE NOT NULL, /* 적용 날짜 */
    start_time VARCHAR2(5), /* 시작 시간 */
    end_time VARCHAR2(5), /* 종료 시간 */
    end_day_offset NUMBER(1) DEFAULT 0 NOT NULL, /* 종료일 차이 */
    closed_flag CHAR(1) NOT NULL, /* 휴무 여부 */
    all_day_flag CHAR(1) DEFAULT 'N' NOT NULL, /* 24시간 여부 */
    notice_text VARCHAR2(500), /* 안내 내용 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_fhex_facility_id FOREIGN KEY ( facility_id ) REFERENCES tblFacility ( facility_id )
);

/* 주차장 API 상세 저장 */
CREATE TABLE tblParkingApiDetail (
    api_detail_id NUMBER(19) NOT NULL PRIMARY KEY, /* API 상세 자료번호 */
    api_source_id VARCHAR2(150) NOT NULL, /* API 관리 ID */
    free_minutes NUMBER(8), /* 주차장 기본무료시간 */
    sun_hours_text VARCHAR2(200), /* 일요일 주차장 운영시간 */
    sun_start_time VARCHAR2(20), /* 일요일 주차장 운영시작시간 */
    sun_end_time VARCHAR2(20), /* 일요일 주차장 운영종료시간 */
    mon_hours_text VARCHAR2(200), /* 월요일 주차장 운영시간 */
    mon_start_time VARCHAR2(20), /* 월요일 주차장 운영시작시간 */
    mon_end_time VARCHAR2(20), /* 월요일 주차장 운영종료시간 */
    tue_hours_text VARCHAR2(200), /* 화요일 주차장 운영시간 */
    tue_start_time VARCHAR2(20), /* 화요일 주차장 운영시작시간 */
    tue_end_time VARCHAR2(20), /* 화요일 주차장 운영종료시간 */
    wed_hours_text VARCHAR2(200), /* 수요일 주차장 운영시간 */
    wed_start_time VARCHAR2(20), /* 수요일 주차장 운영시작시간 */
    wed_end_time VARCHAR2(20), /* 수요일 주차장 운영종료시간 */
    thu_hours_text VARCHAR2(200), /* 목요일 주차장 운영시간 */
    thu_start_time VARCHAR2(20), /* 목요일 주차장 운영시작시간 */
    thu_end_time VARCHAR2(20), /* 목요일 주차장 운영종료시간 */
    fri_hours_text VARCHAR2(200), /* 금요일 주차장 운영시간 */
    fri_start_time VARCHAR2(20), /* 금요일 주차장 운영시작시간 */
    fri_end_time VARCHAR2(20), /* 금요일 주차장 운영종료시간 */
    sat_hours_text VARCHAR2(200), /* 토요일 주차장 운영시간 */
    sat_start_time VARCHAR2(20), /* 토요일 주차장 운영시작시간 */
    sat_end_time VARCHAR2(20), /* 토요일 주차장 운영종료시간 */
    holiday_hours_text VARCHAR2(200), /* 휴일 주차장 운영시간 */
    holiday_start_time VARCHAR2(20), /* 휴일 주차장 운영시작시간 */
    holiday_end_time VARCHAR2(20), /* 휴일 주차장 운영종료시간 */
    fee_text VARCHAR2(1000), /* 주차요금 정보 */
    base_minutes NUMBER(8), /* 기본시간 */
    base_fee NUMBER(12), /* 기본요금 */
    extra_minutes NUMBER(8), /* 추가단위시간 */
    extra_fee NUMBER(12), /* 추가단위요금 */
    flat_fee NUMBER(12), /* 정액요금 */
    daily_fee NUMBER(12), /* 1일 요금 */

    CONSTRAINT fk_papid_api_source_id FOREIGN KEY ( api_source_id ) REFERENCES tblParkingApi ( api_source_id )
);

/* 권한 */
CREATE TABLE tblAuth (
    auth_id NUMBER(19) NOT NULL PRIMARY KEY, /* 회원 권한 할당 번호 */
    member_id NUMBER(19) NOT NULL, /* 회원 번호 */
    role_id NUMBER(19) NOT NULL, /* 권한 번호 */

    CONSTRAINT uq_auth_member_role UNIQUE ( member_id, role_id ),
    CONSTRAINT fk_auth_member_id FOREIGN KEY ( member_id ) REFERENCES tblMember ( member_id )
);

/* 업체 관리자 정보 */
CREATE TABLE tblBusinessManager (
    business_manager_id NUMBER(19) NOT NULL PRIMARY KEY, /* 업체 관리자 정보 번호 */
    facility_id NUMBER(19) NOT NULL, /* 시설 번호 */
    member_id NUMBER(19), /* 회원 번호 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_bmanager_member_id FOREIGN KEY ( member_id ) REFERENCES tblMember ( member_id ),
    CONSTRAINT fk_bmanager_facility_id FOREIGN KEY ( facility_id ) REFERENCES tblFacility ( facility_id )
);

/* 문의 */
CREATE TABLE tblInquiry (
    inquiry_id NUMBER(19) NOT NULL PRIMARY KEY, /* 문의 번호 */
    member_id NUMBER(19), /* 회원 번호 */
    inquiry_type VARCHAR2(30) NOT NULL, /* 문의 종류 */
    title VARCHAR2(200) NOT NULL, /* 제목 */
    content CLOB NOT NULL, /* 본문 */
    public_flag CHAR(1) NOT NULL, /* 공개 여부 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_inquiry_member_id FOREIGN KEY ( member_id ) REFERENCES tblMember ( member_id )
);

/* 문의·건의 번호 */
CREATE SEQUENCE seqInquiry
    START WITH 10000000
    INCREMENT BY 1
    NOCACHE
    NOCYCLE;

/* 주차장 도면 */
CREATE TABLE tblParkingDrawing (
    drawing_id NUMBER(19) NOT NULL PRIMARY KEY, /* 도면 번호 */
    parking_id NUMBER(19), /* 주차장 번호 */
    floor_name VARCHAR2(30) NOT NULL, /* 층 이름 */
    floor_order NUMBER(5), /* 층 순서 */
    drawing_name VARCHAR2(100), /* 도면 이름 */
    width NUMBER(12,2) NOT NULL, /* 도면 너비 */
    height NUMBER(12,2) NOT NULL, /* 도면 높이 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_pdraw_parking_id FOREIGN KEY ( parking_id ) REFERENCES tblParkingDetail ( parking_id )
);

/* 주차장 상태 */
CREATE TABLE tblParkingStatus (
    parking_status_id NUMBER(19) NOT NULL PRIMARY KEY, /* 현황 번호 */
    parking_id NUMBER(19), /* 주차장 번호 */
    input_mode VARCHAR2(30) NOT NULL, /* 입력 방식 */
    free_spaces NUMBER(8), /* 빈자리 수 */
    space_available CHAR(1), /* 빈자리 여부 */
    base_spaces NUMBER(8), /* 계산 기준 면수 */
    occupied_rate NUMBER(5,2), /* 점유율 */
    crowd_level VARCHAR2(20), /* 계산 혼잡도 */
    checked_at DATE, /* 현황 확인 시각 */
    calculated_at DATE, /* 계산 시각 */
    valid_until DATE, /* 현황 만료 시각 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_pstatus_parking_id FOREIGN KEY ( parking_id ) REFERENCES tblParkingDetail ( parking_id )
);

/* 식당 메뉴 */
CREATE TABLE tblRestaurantMenu (
    menu_id NUMBER(19) NOT NULL PRIMARY KEY, /* 메뉴 번호 */
    restaurant_id NUMBER(19), /* 식당 번호 */
    menu_name VARCHAR2(100) NOT NULL, /* 메뉴 이름 */
    file_name VARCHAR2(255), /* 파일(사진) 이름 */
    file_path VARCHAR2(1000), /* 파일 위치 */
    price NUMBER(12), /* 가격 */
    description VARCHAR2(500), /* 설명 */
    sort_order NUMBER(6) DEFAULT 0 NOT NULL, /* 표시 순서 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_rmenu_restaurant_id FOREIGN KEY ( restaurant_id ) REFERENCES tblRestaurantDetail ( restaurant_id )
);

/* 식당 소식 */
CREATE TABLE tblRestaurantNews (
    news_id NUMBER(19) NOT NULL PRIMARY KEY, /* 소식 번호 */
    restaurant_id NUMBER(19), /* 식당 번호 */
    title VARCHAR2(200) NOT NULL, /* 제목 */
    content CLOB NOT NULL, /* 내용 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_rnews_restaurant_id FOREIGN KEY ( restaurant_id ) REFERENCES tblRestaurantDetail ( restaurant_id )
);

/* 리뷰 사진 */
CREATE TABLE tblReviewPhoto (
    photo_id NUMBER(19) NOT NULL PRIMARY KEY, /* 사진 번호 */
    review_id NUMBER(19), /* 리뷰 번호 */
    file_name VARCHAR2(255) NOT NULL, /* 파일 이름 */
    file_path VARCHAR2(1000) NOT NULL, /* 파일 위치 */
    file_type VARCHAR2(50), /* 파일 형식 */
    file_size NUMBER(19), /* 파일 크기 */
    description VARCHAR2(500), /* 사진 설명 */
    sort_order NUMBER(6) DEFAULT 0 NOT NULL, /* 표시 순서 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_rphoto_review_id FOREIGN KEY ( review_id ) REFERENCES tblReview ( review_id )
);

/* 식당 상태 */
CREATE TABLE tblRestaurantStatus (
    restaurant_status_id NUMBER(19) NOT NULL PRIMARY KEY, /* 현황 번호 */
    restaurant_id NUMBER(19), /* 식당 번호 */
    crowd_level VARCHAR2(20), /* 회원 혼잡도 */
    wait_minutes NUMBER(8,2), /* 대기시간 분 */
    wait_member_count NUMBER(8) DEFAULT 0 NOT NULL, /* 대기시간 제보 회원 수 */
    crowd_last_at DATE, /* 최근 혼잡도 제보 시각 */
    wait_last_at DATE, /* 최근 대기시간 제보 시각 */
    crowd_member_count NUMBER(8) DEFAULT 0 NOT NULL, /* 혼잡도 제보 회원 수 */
    calculated_at DATE, /* 집계 시각 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_rstatus_restaurant_id FOREIGN KEY ( restaurant_id ) REFERENCES tblRestaurantDetail ( restaurant_id )
);

/* 그룹톡 메시지 */
CREATE TABLE tblChatMessage (
    message_id NUMBER(19) NOT NULL PRIMARY KEY, /* 메시지 번호 */
    room_id NUMBER(19) NOT NULL, /* 방 번호 */
    member_id NUMBER(19) NOT NULL, /* 회원 번호 */
    message_type VARCHAR2(20) NOT NULL, /* 메시지 종류 */
    content VARCHAR2(300) NOT NULL, /* 메시지 내용 */
    request_key VARCHAR2(100) NOT NULL, /* 중복 전송 확인값 */
    sent_at DATE NOT NULL, /* 보낸 시각 */
    gps_status VARCHAR2(30) DEFAULT 'NOT_CHECKED' NOT NULL, /* 위치 확인 결과 */
    gps_checked_at DATE, /* 위치 확인 시각 */
    analysis_status VARCHAR2(20), /* 분석 상태 */
    analysis_at DATE, /* 분석 시각 */
    analysis_note VARCHAR2(500), /* 분석 안내 */
    hidden_flag CHAR(1) DEFAULT 'N' NOT NULL, /* 숨김 여부 */
    hidden_at DATE, /* 숨김 시각 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT uq_cmsg_member_request UNIQUE ( member_id, request_key ),
    CONSTRAINT fk_cmsg_room_id FOREIGN KEY ( room_id ) REFERENCES tblChatRoom ( room_id ),
    CONSTRAINT fk_cmsg_member_id FOREIGN KEY ( member_id ) REFERENCES tblMember ( member_id )
);

/* 그룹톡 메시지 번호 */
CREATE SEQUENCE seqChatMessage
    START WITH 1
    INCREMENT BY 1
    NOCACHE
    NOCYCLE;

/* 리뷰 조치 요청 */
CREATE TABLE tblReviewActionRequest (
    review_request_id NUMBER(19) NOT NULL PRIMARY KEY, /* 요청 번호 */
    review_id NUMBER(19), /* 리뷰 번호 */
    business_manager_id NUMBER(19) NOT NULL, /* 업체 관리자 정보 번호 */
    request_type VARCHAR2(20) NOT NULL, /* 요청 종류 */
    reason VARCHAR2(1000) NOT NULL, /* 요청 사유 */
    process_status VARCHAR2(20) DEFAULT 'PENDING' NOT NULL, /* 처리 상태 */
    result_note VARCHAR2(1000), /* 처리 내용 */
    processed_at DATE, /* 처리 시각 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_rreq_review_id FOREIGN KEY ( review_id ) REFERENCES tblReview ( review_id ),
    CONSTRAINT fk_rreq_business_manager_id FOREIGN KEY ( business_manager_id ) REFERENCES tblBusinessManager ( business_manager_id )
);

/* 댓글 */
CREATE TABLE tblComment (
    comment_id NUMBER(19) NOT NULL PRIMARY KEY, /* 댓글 번호 */
    post_id NUMBER(19), /* 게시글 번호 */
    parent_comment_id NUMBER(19), /* 부모 댓글 번호 */
    content CLOB NOT NULL, /* 댓글 내용 */
    hidden_flag CHAR(1) DEFAULT 'N' NOT NULL, /* 숨김 여부 */
    hidden_at DATE, /* 숨김 시각 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_comment_post_id FOREIGN KEY ( post_id ) REFERENCES tblPost ( post_id ),
    CONSTRAINT fk_comment_parent_comment_id FOREIGN KEY ( parent_comment_id ) REFERENCES tblComment ( comment_id )
);

/* 건의 공식 답변 */
CREATE TABLE tblSuggestionReply (
    reply_id NUMBER(19) NOT NULL PRIMARY KEY, /* 답변 번호 */
    inquiry_id NUMBER(19) NOT NULL, /* 문의 번호 */
    admin_member_id NUMBER(19) NOT NULL, /* 관리자 회원 번호 */
    content CLOB NOT NULL, /* 답변 내용 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_reply_inquiry_id FOREIGN KEY ( inquiry_id ) REFERENCES tblInquiry ( inquiry_id ),
    CONSTRAINT fk_reply_admin_member_id FOREIGN KEY ( admin_member_id ) REFERENCES tblMember ( member_id )
);

/* 포인트 거래 내역 */
CREATE TABLE tblPointTransaction (
    transaction_id NUMBER(19) NOT NULL PRIMARY KEY, /* 거래 번호 */
    member_id NUMBER(19) NOT NULL, /* 회원 번호 */
    original_transaction_id NUMBER(19), /* 취소 원거래 번호 */
    policy_id NUMBER(19), /* 적용 정책 번호 */
    transaction_type VARCHAR2(30) NOT NULL, /* 거래 종류 */
    point_amount NUMBER(19) NOT NULL, /* 증감 포인트 */
    balance_after NUMBER(19) NOT NULL, /* 거래 후 잔액 */
    source_type VARCHAR2(30) NOT NULL, /* 발생 원인 종류 */
    reward_type VARCHAR2(30), /* 지급 종류 기록 */
    request_key VARCHAR2(100) NOT NULL, /* 중복 처리 확인값 */
    cancel_reason VARCHAR2(500), /* 지급 취소 사유 */
    processed_at DATE NOT NULL, /* 거래 처리 시각 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */
    source_id NUMBER(19), /* 발생 원인 번호 */

    CONSTRAINT uq_ptx_request_key UNIQUE ( request_key ),
    CONSTRAINT uq_ptx_original_transaction_id UNIQUE ( original_transaction_id ),
    CONSTRAINT ck_ptx_point_amount CHECK (point_amount <> 0),
    CONSTRAINT ck_ptx_original_transaction_id CHECK (original_transaction_id IS NULL OR original_transaction_id <> transaction_id),
    CONSTRAINT fk_ptx_member_id FOREIGN KEY ( member_id ) REFERENCES tblMember ( member_id ),
    CONSTRAINT fk_ptx_policy_id FOREIGN KEY ( policy_id ) REFERENCES tblPointPolicy ( policy_id ),
    CONSTRAINT fk_ptx_original_transaction_id FOREIGN KEY ( original_transaction_id ) REFERENCES tblPointTransaction ( transaction_id )
);

/* 식당 서비스 선택 */
CREATE TABLE tblRestaurantServiceSelection (
    service_selection_id NUMBER(19) NOT NULL PRIMARY KEY, /* 식당 서비스 선택 번호 */
    service_id NUMBER(19) NOT NULL, /* 서비스 번호 */
    restaurant_id NUMBER(19) NOT NULL, /* 식당 번호 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT uq_rselect_restaurant_service UNIQUE ( restaurant_id, service_id ),
    CONSTRAINT fk_rselect_service_id FOREIGN KEY ( service_id ) REFERENCES tblRestaurantService ( service_id ),
    CONSTRAINT fk_rselect_restaurant_id FOREIGN KEY ( restaurant_id ) REFERENCES tblRestaurantDetail ( restaurant_id )
);

/* 리뷰 키워드 선택 */
CREATE TABLE tblReviewKeywordSelection (
    keyword_selection_id NUMBER(19) NOT NULL PRIMARY KEY, /* 리뷰 키워드 선택 번호 */
    review_id NUMBER(19) NOT NULL, /* 리뷰 번호 */
    keyword_id NUMBER(19) NOT NULL, /* 키워드 번호 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT uq_kselect_review_keyword UNIQUE ( review_id, keyword_id ),
    CONSTRAINT fk_kselect_review_id FOREIGN KEY ( review_id ) REFERENCES tblReview ( review_id ),
    CONSTRAINT fk_kselect_keyword_id FOREIGN KEY ( keyword_id ) REFERENCES tblReviewKeyword ( keyword_id )
);

/* 도면 배치 */
CREATE TABLE tblDrawingElement (
    element_id NUMBER(19) NOT NULL PRIMARY KEY, /* 배치 번호 */
    drawing_id NUMBER(19) NOT NULL, /* 도면 번호 */
    element_type_id NUMBER(19), /* 요소 종류 번호 */
    space_type VARCHAR2(30), /* 주차면 종류 */
    angle NUMBER(6,2) DEFAULT 0 NOT NULL, /* 회전 각도 */
    group_id NUMBER(19), /* 묶음 번호 */
    height NUMBER(10,2) NOT NULL, /* 높이 */
    display_name VARCHAR2(100), /* 표시 이름 */
    width NUMBER(10,2) NOT NULL, /* 너비 */
    pos_y NUMBER(12,2) NOT NULL, /* 세로 위치 */
    pos_x NUMBER(12,2) NOT NULL, /* 가로 위치 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_delem_element_type_id FOREIGN KEY ( element_type_id ) REFERENCES tblElementType ( element_type_id ),
    CONSTRAINT fk_delem_drawing_id FOREIGN KEY (drawing_id) REFERENCES tblParkingDrawing (drawing_id)
);

/* 회원 제보 */
CREATE TABLE tblMemberReport (
    report_id NUMBER(19) NOT NULL PRIMARY KEY, /* 제보 번호 */
    facility_id NUMBER(19) NOT NULL, /* 시설 번호 */
    message_id NUMBER(19), /* 메시지 번호 */
    report_item_id NUMBER(19) NOT NULL, /* 제보 항목 번호 */
    report_source VARCHAR2(20) NOT NULL, /* 제보 방식 */
    text_value VARCHAR2(30), /* 선택한 값 */
    unit_name VARCHAR2(20), /* 단위 */
    reported_at DATE NOT NULL, /* 제보 시각 */
    check_status VARCHAR2(20) DEFAULT 'PENDING' NOT NULL, /* 인정 상태 */
    check_reason VARCHAR2(500), /* 판정 사유 */
    checked_at DATE, /* 판정 시각 */
    gps_status VARCHAR2(30) DEFAULT 'NOT_CHECKED' NOT NULL, /* 위치 확인 결과 */
    gps_checked_at DATE, /* 위치 확인 시각 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_mreport_facility_id FOREIGN KEY ( facility_id ) REFERENCES tblFacility ( facility_id ),
    CONSTRAINT fk_mreport_message_id FOREIGN KEY ( message_id ) REFERENCES tblChatMessage ( message_id ),
    CONSTRAINT fk_mreport_report_item_id FOREIGN KEY ( report_item_id ) REFERENCES tblReportCategory ( report_item_id )
);

/* 현장 제보 번호 */
CREATE SEQUENCE seqMemberReport
    START WITH 1
    INCREMENT BY 1
    NOCACHE
    NOCYCLE;

/* 주차면 상태 */
CREATE TABLE tblParkingSpaceStatus (
    space_status_id NUMBER(19) NOT NULL PRIMARY KEY, /* 자리 상태 번호 */
    element_id NUMBER(19), /* 배치 번호 */
    space_status VARCHAR2(20) DEFAULT 'UNKNOWN' NOT NULL, /* 자리 상태 */
    checked_at DATE, /* 자리 확인 시각 */
    change_no NUMBER(10) DEFAULT 0 NOT NULL, /* 변경 번호 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_pspace_element_id FOREIGN KEY ( element_id ) REFERENCES tblDrawingElement ( element_id )
);
