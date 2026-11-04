-- 이미 tblPost와 tblInquiry가 생성된 로컬 DB에 한 번 실행합니다.
-- 기존 데이터가 있으면 MAX(id)+1부터 시작해 번호 충돌을 막습니다.
-- HANKKI@192.168.10.51 팀 DB에는 실행하지 마세요.

DECLARE
    v_start NUMBER;
BEGIN
    SELECT NVL(MAX(post_id), 0) + 1 INTO v_start FROM tblPost;
    EXECUTE IMMEDIATE 'CREATE SEQUENCE seqPost START WITH '
        || TO_CHAR(v_start, 'FM99999999999999999990')
        || ' INCREMENT BY 1 NOCACHE NOCYCLE';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -955 THEN RAISE; END IF;
END;
/

DECLARE
    v_start NUMBER;
BEGIN
    SELECT NVL(MAX(inquiry_id), 0) + 1 INTO v_start FROM tblInquiry;
    EXECUTE IMMEDIATE 'CREATE SEQUENCE seqInquiry START WITH '
        || TO_CHAR(v_start, 'FM99999999999999999990')
        || ' INCREMENT BY 1 NOCACHE NOCYCLE';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -955 THEN RAISE; END IF;
END;
/
