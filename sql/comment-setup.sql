/*
 * 커뮤니티 댓글 번호 시퀀스
 * DDL.sql에 seqComment가 없는 기존 로컬 DB에서 한 번 실행합니다.
 */
DECLARE
    sequence_count NUMBER;
    next_comment_id NUMBER;
BEGIN
    SELECT COUNT(*) INTO sequence_count
    FROM user_sequences
    WHERE sequence_name = 'SEQCOMMENT';

    IF sequence_count = 0 THEN
        SELECT NVL(MAX(comment_id), 9999999) + 1 INTO next_comment_id
        FROM tblComment;
        EXECUTE IMMEDIATE 'CREATE SEQUENCE seqComment START WITH '
            || TO_CHAR(next_comment_id, 'FM99999999999999999990')
            || ' INCREMENT BY 1 NOCACHE NOCYCLE';
    END IF;
END;
/

COMMIT;
