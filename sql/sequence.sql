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

-- UNIQUE 제약
ALTER TABLE tblMember ADD CONSTRAINT uq_login_id UNIQUE (login_id);
ALTER TABLE tblAuth ADD CONSTRAINT uq_auth_member_id UNIQUE (member_id);

-- 임시 계정의 역할 번호 (2 음식점 업체, 3 주차장 업체, 4 서비스 관리자)
UPDATE tblAuth SET role_id = 3 WHERE member_id = 1001 AND role_id = 2;
UPDATE tblAuth SET role_id = 4 WHERE member_id = 81002 AND role_id = 3;
COMMIT;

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
