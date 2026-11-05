/*
 * 한끼주차 그룹톡 초기 설정
 * 개인 로컬 개발 DB에서 한 번만 실행하세요.
 * 팀 공용 HANKKI@192.168.10.51 DB에는 실행하지 마세요.
 */
DECLARE
    sequence_count NUMBER;
BEGIN
    SELECT COUNT(*) INTO sequence_count
    FROM user_sequences
    WHERE sequence_name = 'SEQCHATMESSAGE';

    IF sequence_count = 0 THEN
        EXECUTE IMMEDIATE 'CREATE SEQUENCE seqChatMessage START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE';
    END IF;

    SELECT COUNT(*) INTO sequence_count
    FROM user_sequences
    WHERE sequence_name = 'SEQMEMBERREPORT';

    IF sequence_count = 0 THEN
        EXECUTE IMMEDIATE 'CREATE SEQUENCE seqMemberReport START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE';
    END IF;
END;
/

MERGE INTO tblReportCategory target
USING (
    SELECT 9990101 report_item_id, 'PARKING_STATUS' item_code, '주차 가능 여부' item_name FROM dual
    UNION ALL SELECT 9990102, 'CROWD_LEVEL', '혼잡도' FROM dual
    UNION ALL SELECT 9990103, 'WAIT_TIME', '대기 상황' FROM dual
    UNION ALL SELECT 9990104, 'OTHER_INFO', '기타 현장 정보' FROM dual
) source
ON (target.item_code = source.item_code)
WHEN NOT MATCHED THEN
    INSERT (report_item_id, item_code, item_name)
    VALUES (source.report_item_id, source.item_code, source.item_name);

COMMIT;
