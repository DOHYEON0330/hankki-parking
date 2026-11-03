# 2026-11-03 관리자 작업 복구·팀 리뷰 반영

진행 상태: **코드·실행 검증, 문서 Commit/Push 및 PR 갱신·재리뷰 요청 완료**. 시작 기준은 feature/admin-dohyun / e24a5c4, 로컬·원격 일치/미커밋 없음. 기존 worktree와 원본 작업물은 보존했다. 최신 dev는 1597ff1이며 PR #1은 Open/Draft/미병합이다.

GitHub의 yohan-02 댓글에서 스캔 분리·트랜잭션·@Mapper·DB 환경변수 구조 승인과 세 가지 수정 요청을 직접 확인했다. 해당 댓글은 병합 승인이 아니다. 세션 키는 담당자 후속 통보 예정이므로 기존 인증 차단을 유지한다.

## 완료·진행 중

- 기존 포인트 기능은 b33be83/e24a5c4에서 이미 구현·Push됐음을 확인했다. 새로 재작성하지 않고 원지급 취소 정책과 파일 위치를 수정한다.
- 부족 잔액 취소를 거부하는 기존 정책을 새 회귀 21개로 검사해 실패 3/오류 3을 재현했다. 전액 취소·음수 동시 취소·rollback·새 계약·NUMBER(19) 범위 검사에 대한 기대 실패이며 기존 실행 성공으로 표시하지 않는다.
- 원지급 전액 취소 시 음수 허용으로 변경하고, 취소 전용 reverseGrantBalance에서 최소 잔액 조건만 제거했다. 행 잠금·기대 잔액·거래 합계·원지급 UNIQUE·idempotency·rollback은 유지했다. NUMBER(19) 저장 범위 초과는 거부한다. 수정 후 포인트 21개/실패·오류 0.
- 명시적 활성화 모드는 GRANT_REVERSAL이다. 기존 NON_NEGATIVE 모드는 더 이상 활성화하지 않는다. 실제 거래 코드/ID·인증 기본값은 추가하지 않았다. 임의 지급/차감·일반 사용 정책 변경 없음.
- head/footer의 실제 의존성을 전체 검색했다. 관리자 JSP만 사용하며 팀 메인은 inc/header.jsp만 포함한다. head/footer를 admin/inc로 이동하고 관리자 정적 include를 갱신했다. 최초 이동 직후 원본/대상 해시 일치를 확인했다. 팀 메인/공통 헤더·승인된 XML/Mapper 설정은 변경하지 않았다.
- root CLAUDE.md를 docs/CLAUDE.md로 내용 보존 이동했다. README·인수인계·시작 프롬프트·포인트 문서의 참조와 현재 정책을 갱신했다. 서비스 관리자 전용 Claude 개발 지침은 docs/CLAUDE.md에 있으므로 후속 개발 시작 시 해당 문서를 명시적으로 읽어야 합니다. 루트 관리자 지침을 다시 생성하지 않는다.

## 근거와 남은 검증

담당자는 F-30/F-30-03으로 인용했으며 이 PC 첨부 문서는 F-31/F-31-03으로 번호가 다르다. 양쪽 모두 원지급 전액 취소·부족분 음수 허용 내용이다. 원문 번호를 임의 변경하지 않고 같은 정책으로 대조했다.

실제 팀 리뷰: https://github.com/yohan-02/hankki-parking/pull/1#issuecomment-6572525310 . 담당자가 승인한 구조는 유지하며 이 댓글을 병합 승인으로 해석하지 않는다.

## 현재 코드 재검증 결과

| 항목 | 결과와 범위 |
| --- | --- |
| Java 11 / Maven 3.9.11 package | PASS: 전체 57개(기존 36+포인트 21), 실패/오류 0 |
| 음수 취소/중복/동시성/rollback | PASS: 격리 H2 + 실제 MyBatis/Spring 트랜잭션. 1,000/300 → -700, 같은 원지급 한 번만 취소, 다른 원지급 회원 잠금, SQL 이후 강제 오류 rollback |
| 관리자 권한/CSRF/기본 쓰기 차단 | PASS: 기존 통합/보안 회귀 포함. 실제 서비스의 미확정 세션 계약은 계속 503 |
| Jasper/공통 include 이동 | PASS: 38개 클래스, 이전 일반 inc/head/footer 참조 없음, 새 admin/inc만 최종 WAR에 포함 |
| 실제 Oracle | PASS: SELECT 82 + DBMS_SQL.PARSE 18 = 100. 잔액 NUMBER(19,0)/음수 금지 CHECK 없음 및 원지급/request_key UNIQUE 확인. DML/DDL 실행 없음 |
| Tomcat 9 / HTTP | PASS: 최신 WAR 8095 + H2 미리보기 8096, 56개 검사, 최신 로그 오류 0 |
| 운영 WAR 격리 | PASS: H2/JUnit/spring-test/테스트 fixture 없음. 증분 조립의 옛 JSP 생성 잔재 두 개만 경로/해시 확인 후 제거해 재포장 |
| Chrome PC 화면 | PASS: 포인트 메뉴/정책 선택·폼·회원/검색/음수 안내·취소 모달/Escape·비활성 저장. 기존 관리자 HTTP 회귀와 메인/CSS/JS 유지 |
| 실제 관리자 로그인 / 격리 Oracle 변경 E2E | BLOCKED: 미확정 세션 키/타입/role 및 거래 코드/번호·생산자 계약 |
| 새 PC/다른 OS/다른 담당자 전체 E2E | NOT TESTED. 현재 dev 메인/Facility 회귀는 전체 회원·식당·주차장 흐름 검증이 아님 |
| GitHub CI / 병합 후 검사 | NOT TESTED: CI 없음, 미병합 |

첫 HTTP /index 10초 제한 실패는 60초 준비 조회에서 200 확인 후 전체 56개 재실행 PASS로 해결했다. Windows PowerShell 5에서 UTF-8 한글 스크립트 파싱 실패를 기록했고 문서 기준 PowerShell 7에서 실행했다. 소스 오류나 Oracle 변경 성공으로 표시하지 않는다.

## Git·소스 보존·다음 작업

- 취소 수정 커밋 `fb14ecb`, JSP 이동 커밋 `bf9842d8e3354387a39a4bdc9797d00d04b3f96b`. 전체 검증 코드는 두 커밋에 해당하며 이후 문서만 수정했다.
- fetch 후 origin/dev `1597ff176278e50097b5888f994bdcea6cca823a` 포함/merge-tree 종료 0. 다른 팀원 feature 브랜치 병합 없음.
- 팀 main/Map·Facility·inc/header.jsp·공통 CSS·승인 XML은 복구 시작 e24a5c4와 동일하다. 디자인 원본 SHA256 bf795aeae890a8f5b1da25fc1c3cc5497d3b71c4a3e141b056ac75c060083711 일치, 수정/이동/업로드 없음.
- 증거는 Git 제외 `target-admin/recovery-*.log`, `http-results.json`, `surefire-reports/`, `recovery-point-reversal.png`다. 새 PC에 Clone되지 않으며 해당 PC에서 재실행해야 한다.
- 포인트 설정/회원·거래 조회 및 조건부 정책 저장/원지급 취소는 이미 구현돼 있다. 임의 지급/차감·미정 사용 정책·누적 정책 이력은 구현했다고 표시하지 않는다. 실제 정책이 빈 DB에 가상 기본값을 만들지 않는다.
- 로그인 담당자 계약 → 포인트 거래 코드/번호·생산자 규칙/정책 데이터 → 승인된 격리 Oracle E2E 순으로 후속 작업한다. 실행 방법은 docs/handoff/admin-handoff.md, 시작 문구는 docs/handoff/claude-start-prompt.md를 읽는다.
- 코드와 문서 `ca3acd946113d84ceb831f51f422116972aaa7bd` Push 후 원격 head 일치와 docs/CLAUDE.md·handoff·self-review·points·이 문서의 GitHub blob 일치를 확인했다. PR #1 제목/본문을 갱신하고 [담당자 재리뷰를 요청했다](https://github.com/yohan-02/hankki-parking/pull/1#issuecomment-6591827906). 마지막 문서 체크포인트의 커밋은 PR head와 최종 전달 메시지로 확인한다. GitHub Check Runs/statuses는 0이다.
- dev 직접 Commit/Push·Ready·Merge는 하지 않았다. 병합 커밋은 없다. 작업 종료 후 서버/개발 도구를 유지한다. 다음 세션은 실제 계약이 확보된 작업 또는 후속 리뷰부터 이어가며 사용량 제한 후 자동 재실행을 가정하지 않는다.

## 후속 팀원 확인 (검토 head 10467ea)

2026-11-03 [yohan-02의 후속 댓글](https://github.com/yohan-02/hankki-parking/pull/1#issuecomment-6592085590)을 실제 GitHub에서 확인했다. 세 가지 수정은 코드·문서 검토로 확인됐으며 추가 코드 수정 요청은 없다. 팀원은 테스트를 직접 실행하지 않고 기존 보고 결과로 확인했다. 이번 문서 반영에서 테스트 수치를 새 PASS로 갱신하지 않는다.

미확정 계약 차단, 로그인 담당자의 세션 키/타입 후속 통보, 나머지 역할·업무 코드·번호 계약의 팀 확정 후 설정에 동의했다. 공유 Oracle SELECT/PARSE 및 H2 결과와 실제 Oracle 쓰기 E2E를 구분하는 데 동의했으며 실제 로그인·쓰기 검증은 계약 확정 후 격리 Oracle에서 수행한다.

**병합 승인은 명시적으로 유보됐다.** PR #1 Open/Draft·dev 병합 보류를 유지하고 Ready 전환/직접 dev Push/Merge하지 않는다. 이번에는 확인 내용과 인수인계 문서만 개인 브랜치에 반영한다.
