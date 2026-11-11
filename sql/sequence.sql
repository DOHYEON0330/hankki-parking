-- 공유 DB에 한 번만 실행하는 변경 SQL
-- DB를 다시 만들면 이 파일을 다시 실행한다. 임시 데이터의 번호는 81003까지라 100001부터 시작한다.

-- 시퀀스
CREATE SEQUENCE seq_member START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_auth START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_service_notice START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_suggestion_reply START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_point_transaction START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_post START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_inquiry START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_chat_message START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_member_report START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_comment START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_business_application START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_business_manager START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_review START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_review_photo START WITH 100001 INCREMENT BY 1 NOCACHE;
-- 음식점 업체 소식 관리 (F-27-01). 2026-11-09 추가, 아직 공유 DB에 실행 전이면 담당자가 실행한다
CREATE SEQUENCE seq_restaurant_news START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_facility_view_log START WITH 100001 INCREMENT BY 1 NOCACHE;

-- UNIQUE 제약
ALTER TABLE tblMember ADD CONSTRAINT uq_login_id UNIQUE (login_id);
ALTER TABLE tblAuth ADD CONSTRAINT uq_auth_member_id UNIQUE (member_id);

-- 지금 쓰는 회원끼리는 닉네임이 겹치지 않게 한다. 탈퇴한 회원은 빼고, 대소문자는 구분하지 않는다
-- 이미 같은 닉네임이 있으면 실패하니 먼저 정리한다
CREATE UNIQUE INDEX uq_member_nickname ON tblMember (CASE WHEN withdrawn_flag = 'N' AND usable_flag = 'Y' THEN LOWER(nickname) END);

-- 임시 계정의 역할 번호 (2 음식점 업체, 3 주차장 업체, 4 서비스 관리자)
UPDATE tblAuth SET role_id = 3 WHERE member_id = 1001 AND role_id = 2;
UPDATE tblAuth SET role_id = 4 WHERE member_id = 81002 AND role_id = 3;
COMMIT;

-- 그룹톡 메시지는 300자 (F-12-02). 칸을 바이트가 아니라 글자 수로 센다
ALTER TABLE tblChatMessage MODIFY content VARCHAR2(300 CHAR);

-- 현장 제보 항목 (같은 코드가 이미 있으면 넣지 않는다)
MERGE INTO tblReportCategory target
USING (
	SELECT 100001 report_item_id, 'PARKING_STATUS' item_code, '주차 가능 여부' item_name FROM dual
	UNION ALL SELECT 100002, 'CROWD_LEVEL', '혼잡도' FROM dual
	UNION ALL SELECT 100003, 'WAIT_TIME', '대기 상황' FROM dual
	UNION ALL SELECT 100004, 'OTHER_INFO', '기타 현장 정보' FROM dual
) source
ON (target.item_code = source.item_code)
WHEN NOT MATCHED THEN
	INSERT (report_item_id, item_code, item_name)
	VALUES (source.report_item_id, source.item_code, source.item_name);
COMMIT;

-- 제보 포인트 정책 (이미 있으면 넣지 않는다. 지급량과 한도는 관리자의 포인트 설정에서 고칠 수 있다)
MERGE INTO tblPointRewardType target
USING (
	SELECT 100001 reward_type_id, 'REPORT' reward_type FROM dual
	UNION ALL SELECT 100002, 'REPORT_GPS' FROM dual
) source
ON (target.reward_type = source.reward_type)
WHEN NOT MATCHED THEN
	INSERT (reward_type_id, reward_type)
	VALUES (source.reward_type_id, source.reward_type);

MERGE INTO tblPointPolicy target
USING (
	SELECT 100001 policy_id, r.reward_type_id, 10 point_amount, 100 limit_amount, 'DAILY' limit_period
	FROM tblPointRewardType r WHERE r.reward_type = 'REPORT'
	UNION ALL
	SELECT 100002, r.reward_type_id, 5, 100, 'DAILY'
	FROM tblPointRewardType r WHERE r.reward_type = 'REPORT_GPS'
) source
ON (target.reward_type_id = source.reward_type_id)
WHEN NOT MATCHED THEN
	INSERT (policy_id, reward_type_id, point_amount, limit_amount, limit_period)
	VALUES (source.policy_id, source.reward_type_id, source.point_amount, source.limit_amount, source.limit_period);
COMMIT;
