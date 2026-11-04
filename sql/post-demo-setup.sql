/*
 * 커뮤니티 화면 확인용 예시 게시글
 * 개인 로컬 개발 DB에서만 실행하세요. 팀 공용 DB에는 실행하지 마세요.
 * demo01~demo03 계정이 없어도 member_id는 NULL로 저장됩니다.
 */
MERGE INTO tblPost target
USING (
    SELECT 9980001 post_id,
           (SELECT MAX(member_id) FROM tblMember WHERE LOWER(login_id) = 'demo01') member_id,
           'QUESTION' post_type,
           '주말에 성수동 갈 예정인데 주차하기 괜찮은 곳 있을까요?' title,
           TO_CLOB('성수역 근처 맛집에 방문하려고 합니다. 주말에도 이용하기 편한 주차장 추천 부탁드려요.') content,
           28 view_count, SYSDATE - 1 created_at
    FROM dual
    UNION ALL
    SELECT 9980002,
           (SELECT MAX(member_id) FROM tblMember WHERE LOWER(login_id) = 'demo03'),
           'QUESTION',
           '뚝섬 공영주차장에 큰 차도 주차할 수 있나요?',
           TO_CLOB('차량이 조금 큰 편이라 주차 공간이 넉넉한지 궁금합니다. 최근 이용해 보신 분 계실까요?'),
           16, SYSDATE - 0.5
    FROM dual
    UNION ALL
    SELECT 9980003,
           (SELECT MAX(member_id) FROM tblMember WHERE LOWER(login_id) = 'demo02'),
           'SHARE',
           '성수동에서 반려견과 함께 갈 수 있는 식당 공유해요',
           TO_CLOB('야외 좌석이 있고 주변에 주차장도 있어서 편하게 다녀왔어요. 방문 전에 전화로 확인해 보세요.'),
           51, SYSDATE - 0.2
    FROM dual
) source
ON (target.post_id = source.post_id)
WHEN NOT MATCHED THEN
    INSERT (post_id, member_id, post_type, title, content, hidden_flag,
            view_count, created_at, usable_flag)
    VALUES (source.post_id, source.member_id, source.post_type, source.title,
            source.content, 'N', source.view_count, source.created_at, 'Y');

COMMIT;
