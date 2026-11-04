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
