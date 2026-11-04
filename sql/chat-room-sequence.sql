-- 시설에 그룹톡 방을 처음 만들 때 사용할 방 번호 시퀀스.
-- 앱 실행 전 한 번만 적용한다. 공유 DB에는 DB 담당자의 확인 없이 실행하지 않는다.
DECLARE
    v_count NUMBER;
    v_start NUMBER;
BEGIN
    SELECT COUNT(*)
      INTO v_count
      FROM user_sequences
     WHERE sequence_name = 'SEQ_CHAT_ROOM';

    IF v_count = 0 THEN
        SELECT NVL(MAX(room_id), 0) + 1
          INTO v_start
          FROM tblChatRoom;

        EXECUTE IMMEDIATE
            'CREATE SEQUENCE seq_chat_room START WITH ' || TO_CHAR(v_start) ||
            ' INCREMENT BY 1 NOCACHE NOCYCLE';
    END IF;
END;
/
