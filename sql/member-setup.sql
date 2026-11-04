/*
 * 회원가입 초기 설정
 * 개인 로컬 개발 DB에 적용하세요. 팀 공용 HANKKI@192.168.10.51에는 실행하지 마세요.
 * 회원 번호 시퀀스, 중복 방지 제약조건, 약관 동의 시각 컬럼을 준비합니다.
 */
DECLARE
    sequence_count NUMBER;
    next_member_id NUMBER;
    constraint_count NUMBER;
    column_count NUMBER;
BEGIN
    SELECT COUNT(*) INTO sequence_count
    FROM user_sequences
    WHERE sequence_name = 'SEQMEMBER';

    IF sequence_count = 0 THEN
        SELECT NVL(MAX(member_id), 0) + 1 INTO next_member_id FROM tblMember;
        EXECUTE IMMEDIATE 'CREATE SEQUENCE seqMember START WITH ' || next_member_id
            || ' INCREMENT BY 1 NOCACHE NOCYCLE';
    END IF;

    SELECT COUNT(*) INTO constraint_count
    FROM user_constraints
    WHERE constraint_name = 'UQ_MEMBER_LOGIN_ID'
      AND table_name = 'TBLMEMBER';

    IF constraint_count = 0 THEN
        EXECUTE IMMEDIATE 'ALTER TABLE tblMember ADD CONSTRAINT uq_member_login_id UNIQUE (login_id)';
    END IF;

    SELECT COUNT(*) INTO constraint_count
    FROM user_constraints
    WHERE constraint_name = 'UQ_MEMBER_EMAIL'
      AND table_name = 'TBLMEMBER';

    IF constraint_count = 0 THEN
        EXECUTE IMMEDIATE 'ALTER TABLE tblMember ADD CONSTRAINT uq_member_email UNIQUE (email)';
    END IF;

    SELECT COUNT(*) INTO column_count
    FROM user_tab_columns
    WHERE table_name = 'TBLMEMBER'
      AND column_name = 'TERMS_AGREED_AT';

    IF column_count = 0 THEN
        EXECUTE IMMEDIATE 'ALTER TABLE tblMember ADD (terms_agreed_at DATE)';
    END IF;

    SELECT COUNT(*) INTO column_count
    FROM user_tab_columns
    WHERE table_name = 'TBLMEMBER'
      AND column_name = 'PRIVACY_AGREED_AT';

    IF column_count = 0 THEN
        EXECUTE IMMEDIATE 'ALTER TABLE tblMember ADD (privacy_agreed_at DATE)';
    END IF;
END;
/

COMMIT;
