/*
 * 건의게시판 시연 데이터
 * 개인 로컬 개발 DB 전용. 팀 공용 DB에는 실행하지 마세요.
 * DDL.sql과 seed.sql을 먼저 실행한 뒤 실행하세요.
 * 시연 ID: tblInquiry 9971001~9971005, tblSuggestionReply 9972001
 */
SET DEFINE OFF;

MERGE INTO tblInquiry target
USING (
    SELECT 9971001 inquiry_id, 9900001 member_id, 'SERVICE' inquiry_type,
           '그룹톡 알림을 받을 수 있으면 좋겠어요' title,
           TO_CLOB('자주 가는 식당 그룹톡에 새 소식이 올라오면 알림을 받고 싶어요.') content,
           'Y' public_flag, SYSDATE - 14 created_at FROM dual
    UNION ALL
    SELECT 9971002, 9900002, 'INFO',
           '주차장 운영시간을 상세 화면에서 바로 보고 싶어요',
           TO_CLOB('주차장마다 운영시간 정보를 찾기 어려워요. 상세 화면에서 운영시간과 휴무 정보를 함께 확인할 수 있으면 좋겠습니다.'),
           'Y', SYSDATE - 7 FROM dual
    UNION ALL
    SELECT 9971003, 9900003, 'ERROR',
           '지도에서 주차장 필터가 초기화됩니다',
           TO_CLOB('맛집과 주차장을 번갈아 선택하면 이전에 적용한 주차장 필터가 사라지는 경우가 있습니다.'),
           'Y', SYSDATE - 3 FROM dual
    UNION ALL
    SELECT 9971004, 9900001, 'SERVICE',
           '맛집과 가까운 주차장을 함께 추천해 주세요',
           TO_CLOB('식당 상세 화면에서 가까운 주차장을 거리순으로 확인하고 길찾기를 할 수 있으면 편리할 것 같습니다.'),
           'Y', SYSDATE - 1 FROM dual
    UNION ALL
    SELECT 9971005, 9900002, 'OTHER',
           '회원정보 수정 중 오류가 발생합니다',
           TO_CLOB('연락처를 수정하고 저장하면 오류가 나타납니다. 확인 부탁드립니다.'),
           'N', SYSDATE - 2 FROM dual
) source
ON (target.inquiry_id = source.inquiry_id)
WHEN NOT MATCHED THEN
    INSERT (inquiry_id, member_id, inquiry_type, title, content, public_flag, created_at, usable_flag)
    VALUES (source.inquiry_id, source.member_id, source.inquiry_type, source.title,
            source.content, source.public_flag, source.created_at, 'Y');

MERGE INTO tblSuggestionReply target
USING (
    SELECT 9972001 reply_id, 9971001 inquiry_id,
           (SELECT MIN(member_id) FROM tblMember WHERE login_id = 'demo01') admin_member_id,
           TO_CLOB('추가 기능으로 검토하고 있어요. 적용 일정이 정해지면 공지하겠습니다.') content,
           SYSDATE - 13 created_at
    FROM dual
) source
ON (target.reply_id = source.reply_id)
WHEN NOT MATCHED THEN
    INSERT (reply_id, inquiry_id, admin_member_id, content, created_at, usable_flag)
    VALUES (source.reply_id, source.inquiry_id, source.admin_member_id,
            source.content, source.created_at, 'Y');

COMMIT;
