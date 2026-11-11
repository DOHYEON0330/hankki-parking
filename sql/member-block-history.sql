-- 회원 차단 · 해제 이력 (F-04-01): 해제 사유와 처리 시각을 남긴다
-- 초안이다. 실행하기 전에 팀 DB 담당자와 표 이름 · 칸 · 번호 시작값을 확인하고, 공용 DB에는 한 번만 실행한다.
-- 이력은 지우거나 고치지 않으므로 updated_at · usable_flag는 두지 않았다.
CREATE TABLE tblMemberBlockHistory (
    history_id NUMBER(19) NOT NULL PRIMARY KEY, /* 이력 번호 */
    member_id NUMBER(19) NOT NULL, /* 대상 회원 */
    action_type VARCHAR2(20) NOT NULL, /* BLOCK 또는 UNBLOCK */
    reason VARCHAR2(500) NOT NULL, /* 차단 · 해제 사유 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 처리 시각 */
    created_by NUMBER(19), /* 처리한 서비스 관리자 */

    CONSTRAINT fk_mbh_member_id FOREIGN KEY ( member_id ) REFERENCES tblMember ( member_id ),
    CONSTRAINT ck_mbh_action_type CHECK (action_type IN ('BLOCK', 'UNBLOCK'))
);

CREATE INDEX ix_mbh_member ON tblMemberBlockHistory (member_id, created_at);

CREATE SEQUENCE seq_member_block_history START WITH 100001 INCREMENT BY 1 NOCACHE;

-- 표를 만들 때 이미 차단 중인 회원의 차단 기록을 한 줄씩 옮겨 둔다
INSERT INTO tblMemberBlockHistory (history_id, member_id, action_type, reason, created_at, created_by)
SELECT seq_member_block_history.NEXTVAL, member_id, 'BLOCK', block_reason, NVL(blocked_at, SYSDATE), updated_by
  FROM tblMember
 WHERE blocked_flag = 'Y'
   AND block_reason IS NOT NULL;

COMMIT;
