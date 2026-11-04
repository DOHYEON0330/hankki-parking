-- 공유 DB에 한 번만 실행하는 변경 SQL
-- DB를 다시 만들면 이 파일을 다시 실행한다. 임시 데이터의 번호는 81003까지라 100001부터 시작한다.

-- 시퀀스
CREATE SEQUENCE seq_member START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_auth START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_service_notice START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_suggestion_reply START WITH 100001 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_point_transaction START WITH 100001 INCREMENT BY 1 NOCACHE;

-- UNIQUE 제약
ALTER TABLE tblMember ADD CONSTRAINT uq_member_login_id UNIQUE (login_id);
ALTER TABLE tblAuth ADD CONSTRAINT uq_auth_member_id UNIQUE (member_id);

-- 임시 계정의 역할 번호 (2 음식점 업체, 3 주차장 업체, 4 서비스 관리자)
UPDATE tblAuth SET role_id = 3 WHERE member_id = 1001 AND role_id = 2;
UPDATE tblAuth SET role_id = 4 WHERE member_id = 81002 AND role_id = 3;
COMMIT;
