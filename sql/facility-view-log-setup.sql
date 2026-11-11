-- 기존 DB에 시설 조회 집계를 연결할 때 한 번 실행합니다.
-- 이미 쌓인 로그 ID 다음 번호로 시퀀스를 시작해 기존 키와 겹치지 않게 합니다.
DECLARE
	starting_id NUMBER;
BEGIN
	SELECT NVL(MAX(facility_view_log_id), 0) + 1
	INTO starting_id
	FROM tblFacilityViewLogs;

	EXECUTE IMMEDIATE 'CREATE SEQUENCE seq_facility_view_log START WITH ' || starting_id || ' INCREMENT BY 1 NOCACHE';
END;
/
