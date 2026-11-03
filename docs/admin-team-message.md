# 팀 공유용 문구

아래 문구는 단톡방 전달용이며 외부 메신저로 전송하지 않았습니다.

---

서비스 관리자 PR #1의 요청하신 세 가지를 반영했습니다.
1. 원지급 취소는 잔액 부족 시 전액 취소해 음수를 허용합니다(1,000P 지급/현재 300P → -700P). 일반 사용·임의 지급/차감 정책은 변경하지 않았습니다. 원거래 보존·중복/동시 취소·잔액/이력 트랜잭션과 rollback을 유지했습니다.
2. 관리자 전용 head/footer를 WEB-INF/views/admin/inc/로 옮기고 관리자 include를 갱신했습니다. 팀 메인의 inc/header.jsp·공통 CSS는 유지했습니다.
3. 루트 CLAUDE.md를 docs/CLAUDE.md로 내용 보존 이동하고 참조를 갱신했습니다. 서비스 관리자 전용 Claude 개발 지침은 docs/CLAUDE.md에 있으므로 후속 개발 시작 시 해당 문서를 명시적으로 읽어야 합니다.

승인해 주신 스캔 분리·트랜잭션·@Mapper·DB 환경변수 구조는 유지했습니다. 코드 커밋은 취소 fb14ecb, JSP 이동 bf9842d입니다. 최신 문서 포함 커밋은 PR head에서 확인할 수 있습니다.

Java 11 Maven 테스트 57개, JSP 38개, 실제 Oracle SELECT 82/구문 검사 18건, HTTP 56건 PASS입니다. 공유 Oracle DML/DDL은 실행하지 않았습니다. 부족 잔액·중복/동시 취소·SQL 후 실패 rollback은 격리 H2 테스트이며 실제 Oracle 쓰기 E2E 성공을 의미하지 않습니다.

로그인 세션 키/실제 타입·관리자 role_id와 거래 코드/번호·생산자 계약은 미확정 차단을 유지합니다. 세션 키는 로그인 담당자 구현 후 연결하겠습니다. 실제 정책 테이블은 확인 시 비어 있었으며 가상 정책/관리자 권한을 넣지 않았습니다. 8095는 실제 WAR/Oracle와 인증 차단, 8096은 H2 읽기 전용 미리보기입니다.

개인 브랜치 feature/admin-dohyun / dev 대상 Draft PR #1을 유지합니다. 팀의 현재 head 명시적 병합 승인이 없어 dev 병합은 보류했습니다. GitHub Checks 0건은 CI PASS가 아닙니다. 세 가지 수정과 미확정 계약·Oracle 쓰기 검증 경계를 다시 리뷰해 주세요.

PR: https://github.com/yohan-02/hankki-parking/pull/1
인수인계: docs/handoff/admin-handoff.md
후속 시작 프롬프트: docs/handoff/claude-start-prompt.md
최신 검증: docs/admin-recovery-20261103.md / docs/admin-validation.json

다음 담당자는 PR이 실제 병합되기 전에는 dev에 관리자 코드가 있다고 가정하지 마세요. 병합 완료 확인 후 최신 origin/dev에서 팀과 합의한 자기 브랜치를 만들어 기존 기능을 이어서 개발하면 됩니다.
