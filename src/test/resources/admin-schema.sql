-- Test-only DDL extracted from the supplied DDL (1).sql. Never executed against Oracle.
CREATE TABLE tblPointRewardType (reward_type_id NUMBER(19) PRIMARY KEY,reward_type VARCHAR2(30 CHAR) NOT NULL UNIQUE);
CREATE TABLE tblPointPolicy (
 policy_id NUMBER(19) PRIMARY KEY,reward_type_id NUMBER(19) NOT NULL UNIQUE REFERENCES tblPointRewardType(reward_type_id),
 point_amount NUMBER(19) NOT NULL CHECK(point_amount>=0),limit_amount NUMBER(19) NOT NULL CHECK(limit_amount>=0),
 limit_period VARCHAR2(30 CHAR) NOT NULL,start_at DATE DEFAULT SYSDATE NOT NULL,created_at DATE DEFAULT SYSDATE NOT NULL,
 updated_at DATE,usable_flag CHAR(1) DEFAULT 'Y' NOT NULL,created_by NUMBER(19),updated_by NUMBER(19)
);
CREATE TABLE tblMember (
    member_id NUMBER(19) NOT NULL PRIMARY KEY, /* 회원 번호 */
    login_id VARCHAR2(50 CHAR) NOT NULL, /* 로그인 아이디 */
    password_hash VARCHAR2(255 CHAR) NOT NULL, /* 암호화 비밀번호 */
    nickname VARCHAR2(50 CHAR) NOT NULL, /* 닉네임 */
    member_name VARCHAR2(50 CHAR) NOT NULL, /* 이름 */
    email VARCHAR2(254 CHAR) NOT NULL, /* 이메일 */
    phone VARCHAR2(30 CHAR), /* 전화번호 */
    profile_path VARCHAR2(1000 CHAR), /* 프로필 사진 위치 */
    blocked_flag CHAR(1) DEFAULT 'N' NOT NULL, /* 차단 여부 */
    block_reason VARCHAR2(500 CHAR), /* 차단 사유 */
    blocked_at DATE, /* 차단 시각 */
    withdrawn_flag CHAR(1) DEFAULT 'N' NOT NULL, /* 탈퇴 여부 */
    withdrawn_at DATE, /* 탈퇴 시각 */
    point_balance NUMBER(19) DEFAULT 0 NOT NULL, /* 포인트 잔액 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19) /* 수정자 */
);
CREATE TABLE tblFacility (
    facility_id NUMBER(19) NOT NULL PRIMARY KEY, /* 시설 번호 */
    api_source_id VARCHAR2(150 CHAR), /* API 관리 ID */
    facility_type VARCHAR2(20 CHAR) NOT NULL, /* 시설 종류 */
    facility_name VARCHAR2(200 CHAR) NOT NULL, /* 시설 이름 */
    file_name VARCHAR2(255), /* 대표 사진 원래 이름 */
    file_path VARCHAR2(1000), /* 대표 사진 주소 */
    address VARCHAR2(300 CHAR), /* 주소 */
    address_detail VARCHAR2(200 CHAR), /* 상세 주소 */
    district_name VARCHAR2(30 CHAR), /* 구 이름 */
    latitude NUMBER(10,7), /* 위도 */
    longitude NUMBER(10,7), /* 경도 */
    phone VARCHAR2(30 CHAR), /* 전화번호 */
    operation_status VARCHAR2(20 CHAR) DEFAULT 'UNKNOWN' NOT NULL, /* 운영 상태 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */
    api_source_type VARCHAR2(30 CHAR), /* API 원본 종류 */

    CONSTRAINT ck_facility_api_source_pair CHECK ((api_source_type IS NULL AND api_source_id IS NULL) OR (api_source_type IS NOT NULL AND api_source_id IS NOT NULL)),
    CONSTRAINT ck_facility_api_source_type CHECK (api_source_type IN ('PARKING_API','RESTAURANT_API'))
);
-- 시설 조회 기록: 관리자 시설 목록 · 상세의 조회수(view_count)가 읽는다
CREATE TABLE tblFacilityViewLogs (
 facility_view_log_id NUMBER(19) NOT NULL PRIMARY KEY,
 facility_id NUMBER(19) NOT NULL REFERENCES tblFacility(facility_id),
 log_date DATE NOT NULL,
 view_path VARCHAR2(50) NOT NULL,
 view_count NUMBER(19) DEFAULT 0 NOT NULL,
 created_at DATE DEFAULT SYSDATE NOT NULL,
 updated_at DATE,
 CONSTRAINT uq_fviewlogs_bucket UNIQUE (facility_id, log_date, view_path)
);
CREATE SEQUENCE seq_facility_view_log START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE TABLE tblReview (
    review_id NUMBER(19) NOT NULL PRIMARY KEY, /* 리뷰 번호 */
    facility_id NUMBER(19) NOT NULL, /* 시설 번호 */
    member_id NUMBER(19), /* 회원 번호 */
    score NUMBER(1) NOT NULL, /* 별점 */
    content CLOB NOT NULL, /* 리뷰 내용 */
    hidden_flag CHAR(1) DEFAULT 'N' NOT NULL, /* 숨김 여부 */
    hidden_reason VARCHAR2(500 CHAR), /* 숨김 사유 */
    hidden_at DATE, /* 숨김 시각 */
    request_key VARCHAR2(100 CHAR), /* 중복 요청 확인값 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_review_facility_id FOREIGN KEY ( facility_id ) REFERENCES tblFacility ( facility_id ),
    CONSTRAINT fk_review_member_id FOREIGN KEY ( member_id ) REFERENCES tblMember ( member_id )
);
CREATE TABLE tblPost (
    post_id NUMBER(19) NOT NULL PRIMARY KEY, /* 게시글 번호 */
    member_id NUMBER(19), /* 회원 번호 */
    post_type VARCHAR2(20 CHAR) NOT NULL, /* 게시글 종류 */
    title VARCHAR2(200 CHAR) NOT NULL, /* 제목 */
    content CLOB NOT NULL, /* 본문 */
    hidden_flag CHAR(1) DEFAULT 'N' NOT NULL, /* 숨김 여부 */
    hidden_reason VARCHAR2(500 CHAR), /* 숨김 사유 */
    hidden_at DATE, /* 숨김 시각 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_post_member_id FOREIGN KEY ( member_id ) REFERENCES tblMember ( member_id )
);
CREATE TABLE tblServiceNotice (
    notice_id NUMBER(19) NOT NULL PRIMARY KEY, /* 공지 번호 */
    admin_member_id NUMBER(19) NOT NULL, /* 관리자 회원 번호 */
    title VARCHAR2(200 CHAR) NOT NULL, /* 제목 */
    content CLOB NOT NULL, /* 공지 내용 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_notice_admin_member_id FOREIGN KEY ( admin_member_id ) REFERENCES tblMember ( member_id )
);
CREATE TABLE tblMemberBlockHistory (
 history_id NUMBER(19) NOT NULL PRIMARY KEY,
 member_id NUMBER(19) NOT NULL REFERENCES tblMember(member_id),
 action_type VARCHAR2(20) NOT NULL,
 reason VARCHAR2(500) NOT NULL,
 created_at DATE DEFAULT SYSDATE NOT NULL,
 created_by NUMBER(19)
);
CREATE SEQUENCE seq_member_block_history START WITH 100001 INCREMENT BY 1 NOCACHE;
-- Actual team Oracle metadata differs from the supplied DDL for tblAuth.
CREATE TABLE tblAuth (
 auth_id NUMBER(19) NOT NULL PRIMARY KEY,
 member_id NUMBER(19) NOT NULL REFERENCES tblMember(member_id),
 role_id NUMBER(19) NOT NULL
);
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
CREATE TABLE tblInquiry (
    inquiry_id NUMBER(19) NOT NULL PRIMARY KEY, /* 문의 번호 */
    member_id NUMBER(19), /* 회원 번호 */
    inquiry_type VARCHAR2(30 CHAR) NOT NULL, /* 문의 종류 */
    title VARCHAR2(200 CHAR) NOT NULL, /* 제목 */
    content CLOB NOT NULL, /* 본문 */
    public_flag CHAR(1) NOT NULL, /* 공개 여부 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_inquiry_member_id FOREIGN KEY ( member_id ) REFERENCES tblMember ( member_id )
);
CREATE TABLE tblReviewActionRequest (
    review_request_id NUMBER(19) NOT NULL PRIMARY KEY, /* 요청 번호 */
    review_id NUMBER(19), /* 리뷰 번호 */
    business_manager_id NUMBER(19) NOT NULL, /* 업체 관리자 정보 번호 */
    request_type VARCHAR2(20 CHAR) NOT NULL, /* 요청 종류 */
    reason VARCHAR2(1000 CHAR) NOT NULL, /* 요청 사유 */
    process_status VARCHAR2(20 CHAR) DEFAULT 'PENDING' NOT NULL, /* 처리 상태 */
    result_note VARCHAR2(1000 CHAR), /* 처리 내용 */
    processed_at DATE, /* 처리 시각 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_rreq_review_id FOREIGN KEY ( review_id ) REFERENCES tblReview ( review_id ),
    CONSTRAINT fk_rreq_business_manager_id FOREIGN KEY ( business_manager_id ) REFERENCES tblBusinessManager ( business_manager_id )
);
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
CREATE TABLE tblBusinessApplication (
    application_id NUMBER(19) NOT NULL PRIMARY KEY, /* 신청 번호 */
    facility_id NUMBER(19) NOT NULL, /* 시설 번호 */
    member_id NUMBER(19), /* 회원 번호 */
    place_type VARCHAR2(20 CHAR) NOT NULL, /* 업체 종류 */
    proof_note VARCHAR2(1000 CHAR), /* 증빙 확인 메모 */
    approval_status VARCHAR2(20 CHAR) DEFAULT 'PENDING' NOT NULL, /* 신청 상태 */
    review_note VARCHAR2(1000 CHAR), /* 심사 메모 */
    reviewed_at DATE, /* 심사 시각 */
    approved_at DATE, /* 승인 시각 */
    revoked_reason VARCHAR2(500 CHAR), /* 권한 회수 사유 */
    revoked_at DATE, /* 권한 회수 시각 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_bapp_member_id FOREIGN KEY ( member_id ) REFERENCES tblMember ( member_id ),
    CONSTRAINT fk_bapp_facility_id FOREIGN KEY ( facility_id ) REFERENCES tblFacility ( facility_id )
);
CREATE TABLE tblPointTransaction (
 transaction_id NUMBER(19) PRIMARY KEY,member_id NUMBER(19) NOT NULL REFERENCES tblMember(member_id),
 original_transaction_id NUMBER(19) UNIQUE REFERENCES tblPointTransaction(transaction_id),policy_id NUMBER(19) REFERENCES tblPointPolicy(policy_id),
 transaction_type VARCHAR2(30 CHAR) NOT NULL,point_amount NUMBER(19) NOT NULL CHECK(point_amount<>0),balance_after NUMBER(19) NOT NULL,
 source_type VARCHAR2(30 CHAR) NOT NULL,reward_type VARCHAR2(30 CHAR),request_key VARCHAR2(100 CHAR) NOT NULL UNIQUE,
 cancel_reason VARCHAR2(500 CHAR),processed_at DATE NOT NULL,created_at DATE DEFAULT SYSDATE NOT NULL,updated_at DATE,
 usable_flag CHAR(1) DEFAULT 'Y' NOT NULL,created_by NUMBER(19),updated_by NUMBER(19),source_id NUMBER(19),
 CHECK(original_transaction_id IS NULL OR original_transaction_id<>transaction_id)
);

-- Fixture-only copy of confirmed table structure; no shared DB schema changes.
CREATE TABLE tblReportCategory (
    report_item_id NUMBER(19) NOT NULL PRIMARY KEY, /* 제보 항목 번호 */
    item_code VARCHAR2(30 CHAR) NOT NULL, /* 제보 항목 코드 */
    item_name VARCHAR2(100 CHAR) NOT NULL /* 제보 항목 명 */
);

-- Fixture-only copy of confirmed table structure; no shared DB schema changes.
CREATE TABLE tblChatRoom (
    room_id NUMBER(19) NOT NULL PRIMARY KEY, /* 방 번호 */
    facility_id NUMBER(19) NOT NULL, /* 시설 번호 */
    room_name VARCHAR2(200 CHAR), /* 방 이름 */
    place_type VARCHAR2(20 CHAR) NOT NULL, /* 장소 종류 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_croom_facility_id FOREIGN KEY ( facility_id ) REFERENCES tblFacility ( facility_id )
);

-- Fixture-only copy of confirmed table structure; no shared DB schema changes.
CREATE TABLE tblChatMessage (
    message_id NUMBER(19) NOT NULL PRIMARY KEY, /* 메시지 번호 */
    room_id NUMBER(19), /* 방 번호 */
    member_id NUMBER(19), /* 회원 번호 */
    message_type VARCHAR2(20 CHAR) NOT NULL, /* 메시지 종류 */
    content VARCHAR2(300 CHAR) NOT NULL, /* 메시지 내용 */
    request_key VARCHAR2(100 CHAR) NOT NULL, /* 중복 전송 확인값 */
    sent_at DATE NOT NULL, /* 보낸 시각 */
    gps_status VARCHAR2(30 CHAR) DEFAULT 'NOT_CHECKED' NOT NULL, /* 위치 확인 결과 */
    gps_checked_at DATE, /* 위치 확인 시각 */
    analysis_status VARCHAR2(20 CHAR), /* 분석 상태 */
    analysis_at DATE, /* 분석 시각 */
    analysis_note VARCHAR2(500 CHAR), /* 분석 안내 */
    hidden_flag CHAR(1) DEFAULT 'N' NOT NULL, /* 숨김 여부 */
    hidden_at DATE, /* 숨김 시각 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_cmsg_room_id FOREIGN KEY ( room_id ) REFERENCES tblChatRoom ( room_id ),
    CONSTRAINT fk_cmsg_member_id FOREIGN KEY ( member_id ) REFERENCES tblMember ( member_id )
);

-- Fixture-only copy of confirmed table structure; no shared DB schema changes.
CREATE TABLE tblMemberReport (
    report_id NUMBER(19) NOT NULL PRIMARY KEY, /* 제보 번호 */
    facility_id NUMBER(19) NOT NULL, /* 시설 번호 */
    message_id NUMBER(19), /* 메시지 번호 */
    report_item_id NUMBER(19) NOT NULL, /* 제보 항목 번호 */
    report_source VARCHAR2(20 CHAR) NOT NULL, /* 제보 방식 */
    text_value VARCHAR2(30 CHAR), /* 선택한 값 */
    unit_name VARCHAR2(20 CHAR), /* 단위 */
    reported_at DATE NOT NULL, /* 제보 시각 */
    check_status VARCHAR2(20 CHAR) DEFAULT 'PENDING' NOT NULL, /* 인정 상태 */
    check_reason VARCHAR2(500 CHAR), /* 판정 사유 */
    checked_at DATE, /* 판정 시각 */
    gps_status VARCHAR2(30 CHAR) DEFAULT 'NOT_CHECKED' NOT NULL, /* 위치 확인 결과 */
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
-- Facility detail tables, copied from the same supplied DDL for the admin facility pages.
CREATE TABLE tblFacilityHoursException (
    hours_exception_id NUMBER(19) NOT NULL PRIMARY KEY,
    facility_id NUMBER(19) NOT NULL,
    apply_date DATE NOT NULL,
    start_time VARCHAR2(5 CHAR),
    end_time VARCHAR2(5 CHAR),
    end_day_offset NUMBER(1) DEFAULT 0 NOT NULL,
    closed_flag CHAR(1) NOT NULL,
    all_day_flag CHAR(1) DEFAULT 'N' NOT NULL,
    notice_text VARCHAR2(500 CHAR),
    created_at DATE DEFAULT SYSDATE NOT NULL,
    updated_at DATE,
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL,
    created_by NUMBER(19),
    updated_by NUMBER(19)
);
CREATE TABLE tblFacilityHours (
    hours_id NUMBER(19) NOT NULL PRIMARY KEY,
    facility_id NUMBER(19) NOT NULL,
    day_type VARCHAR2(10 CHAR) NOT NULL,
    start_time VARCHAR2(5 CHAR),
    end_time VARCHAR2(5 CHAR),
    end_day_offset NUMBER(1) DEFAULT 0 NOT NULL,
    closed_flag CHAR(1),
    all_day_flag CHAR(1) DEFAULT 'N' NOT NULL,
    created_at DATE DEFAULT SYSDATE NOT NULL,
    updated_at DATE,
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL,
    created_by NUMBER(19),
    updated_by NUMBER(19)
);
CREATE TABLE tblParkingDetail (
    parking_id NUMBER(19) NOT NULL PRIMARY KEY,
    facility_id NUMBER(19) NOT NULL,
    parking_type VARCHAR2(30 CHAR),
    total_spaces NUMBER(8),
    fee_text VARCHAR2(1000 CHAR),
    base_minutes NUMBER(6),
    base_fee NUMBER(12),
    extra_minutes NUMBER(6),
    extra_fee NUMBER(12),
    daily_fee NUMBER(12),
    free_flag CHAR(1),
    large_car_flag CHAR(1),
    guide_text VARCHAR2(1000 CHAR),
    created_at DATE DEFAULT SYSDATE NOT NULL,
    updated_at DATE,
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL,
    created_by NUMBER(19),
    updated_by NUMBER(19)
);
CREATE TABLE tblParkingDrawing (
    drawing_id NUMBER(19) NOT NULL PRIMARY KEY,
    parking_id NUMBER(19),
    floor_name VARCHAR2(30 CHAR) NOT NULL,
    floor_order NUMBER(5),
    drawing_name VARCHAR2(100 CHAR),
    width NUMBER(12,2) NOT NULL,
    height NUMBER(12,2) NOT NULL,
    created_at DATE DEFAULT SYSDATE NOT NULL,
    updated_at DATE,
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL,
    created_by NUMBER(19),
    updated_by NUMBER(19)
);
CREATE TABLE tblParkingStatus (
    parking_status_id NUMBER(19) NOT NULL PRIMARY KEY,
    parking_id NUMBER(19),
    input_mode VARCHAR2(30 CHAR) NOT NULL,
    free_spaces NUMBER(8),
    space_available CHAR(1),
    base_spaces NUMBER(8),
    occupied_rate NUMBER(5,2),
    crowd_level VARCHAR2(20 CHAR),
    checked_at DATE,
    calculated_at DATE,
    valid_until DATE,
    created_at DATE DEFAULT SYSDATE NOT NULL,
    updated_at DATE,
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL,
    created_by NUMBER(19),
    updated_by NUMBER(19)
);
CREATE TABLE tblRestaurantDetail (
    restaurant_id NUMBER(19) NOT NULL PRIMARY KEY,
    facility_id NUMBER(19) NOT NULL,
    food_type VARCHAR2(50 CHAR),
    intro_text VARCHAR2(1000 CHAR),
    parking_text VARCHAR2(500 CHAR),
    created_at DATE DEFAULT SYSDATE NOT NULL,
    updated_at DATE,
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL,
    created_by NUMBER(19),
    updated_by NUMBER(19)
);
CREATE TABLE tblRestaurantService (
    service_id NUMBER(19) NOT NULL PRIMARY KEY,
    service_name VARCHAR2(100 CHAR) NOT NULL,
    description VARCHAR2(500 CHAR),
    sort_order NUMBER(6) DEFAULT 0 NOT NULL,
    created_at DATE DEFAULT SYSDATE NOT NULL,
    updated_at DATE,
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL,
    created_by NUMBER(19),
    updated_by NUMBER(19)
);
CREATE TABLE tblRestaurantServiceSelection (
    service_selection_id NUMBER(19) NOT NULL PRIMARY KEY,
    service_id NUMBER(19),
    restaurant_id NUMBER(19),
    created_at DATE DEFAULT SYSDATE NOT NULL,
    updated_at DATE,
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL,
    created_by NUMBER(19),
    updated_by NUMBER(19)
);
CREATE TABLE tblParkingApi (
    api_source_id VARCHAR2(150 CHAR) NOT NULL PRIMARY KEY,
    parking_name VARCHAR2(200 CHAR),
    address VARCHAR2(300 CHAR),
    latitude NUMBER(10,7),
    longitude NUMBER(10,7),
    total_spaces NUMBER(8),
    city_name VARCHAR2(50 CHAR),
    district_name VARCHAR2(50 CHAR),
    fee_type_code VARCHAR2(30 CHAR),
    fee_type_name VARCHAR2(100 CHAR),
    operator_code VARCHAR2(50 CHAR),
    operator_name VARCHAR2(200 CHAR)
);
CREATE TABLE tblRestaurantApi (
    api_source_id VARCHAR2(150 CHAR) NOT NULL PRIMARY KEY,
    restaurant_name VARCHAR2(200 CHAR),
    road_address VARCHAR2(500 CHAR),
    lot_address VARCHAR2(500 CHAR),
    permit_date DATE,
    business_status_name VARCHAR2(100 CHAR),
    business_status_code VARCHAR2(30 CHAR),
    detail_status_name VARCHAR2(100 CHAR),
    detail_status_code VARCHAR2(30 CHAR),
    local_gov_code VARCHAR2(30 CHAR),
    building_owner_type VARCHAR2(100 CHAR),
    update_type VARCHAR2(30 CHAR),
    source_updated_at DATE,
    road_postal_code VARCHAR2(10 CHAR),
    site_area NUMBER(14,2),
    total_area NUMBER(14,2),
    business_type_name VARCHAR2(100 CHAR),
    surrounding_type_name VARCHAR2(100 CHAR),
    monthly_rent NUMBER(19),
    hygiene_type_name VARCHAR2(100 CHAR),
    traditional_food VARCHAR2(200 CHAR),
    traditional_store_no VARCHAR2(100 CHAR),
    phone VARCHAR2(30 CHAR),
    coord_x NUMBER(18,8),
    coord_y NUMBER(18,8),
    closed_date DATE,
    homepage_url VARCHAR2(1000 CHAR),
    lot_postal_code VARCHAR2(10 CHAR),
    source_modified_at DATE
);
CREATE TABLE tblRestaurantMenu (
    menu_id NUMBER(19) NOT NULL PRIMARY KEY,
    restaurant_id NUMBER(19),
    menu_name VARCHAR2(100 CHAR) NOT NULL,
    price NUMBER(12),
    description VARCHAR2(500 CHAR),
    sort_order NUMBER(6) DEFAULT 0 NOT NULL,
    created_at DATE DEFAULT SYSDATE NOT NULL,
    updated_at DATE,
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL,
    created_by NUMBER(19),
    updated_by NUMBER(19)
);

CREATE TABLE tblUploadedImage (
    file_path VARCHAR2(200) NOT NULL PRIMARY KEY, /* 화면에서 부르는 사진 주소 */
    content_type VARCHAR2(30) NOT NULL, /* 파일 형식 */
    file_size NUMBER(10) NOT NULL, /* 파일 크기 */
    image_data BLOB NOT NULL, /* 사진 내용 */
    created_at DATE DEFAULT SYSDATE NOT NULL /* 등록일 */
);
