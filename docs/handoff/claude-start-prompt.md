# Claude Code 시작 프롬프트

2026-11-05 최신 Commit·Push 인수 검증: 실행 코드 **b67d59d**. Claude가 사용량 제한에 멈추기 전 소스 Commit·Push는 이미 완료했으며 로컬과 실제 원격이 일치했다. 이번에 Java 11/Maven **166개**, JSP **62개**, HTTP **109건**, Oracle **SELECT147/PARSE87**, 변경 JS **4개** 구문 검사를 다시 통과했다. 추가 제품 소스·설정 변경이나 DB 쓰기·DDL·시퀀스 발급 없이 문서와 PR을 정리한다. PR #1 **Open/Draft**, dev 병합 보류를 유지한다.

```text
feature/admin-dohyun의 최신 원격과 로컬 변경을 확인하고 docs/CLAUDE.md, docs/admin-commit-recovery-20261105.md, docs/handoff/admin-handoff.md, docs/handoff/next-steps.md를 먼저 읽으세요. 코드 b67d59d의 화면 안 안내·확인창과 기존 통합 기능을 보존하세요. 이번 166테스트/JSP62/HTTP109/Oracle SELECT147·PARSE87과 과거 실제 쓰기 기록을 구분하세요. 기존 로컬 Restart에 팀 확인 대기값이 명시된 사실을 숨기거나 이를 공용 기본값으로 확정하지 마세요. 승인 없이 dev나 다른 팀원 브랜치를 병합하지 말고 PR #1 Draft를 유지하세요.
```

## 이전 단계 기록 (당시 기준)

아래 날짜별 결과와 미시험/미통합 설명은 과거 상태이며 최신 상태는 위 보고서를 따른다.

2026-11-04 최신 인수 검증: 코드 `b3df995`, Claude 인수 기준 `17a017a`. 업체 승인·회수의 공통 행 잠금과 재조회로 동시 승인 오류를 수정했다. Maven **147개**, JSP **61개**, 실제 Oracle **SELECT137/PARSE73** PASS. 이번 Oracle DML·DDL·NEXTVAL은 없고 실제 Oracle 동시 쓰기는 NOT TESTED다. 8080 실제 서버에서 seed_staff 정상 로그인·담당 6메뉴 조회·헤더 POST 로그아웃·재접근 차단을 확인했다. 미확정 업무 계약 차단·Open/Draft·dev 병합 보류를 유지한다.

```text
현재 원격 feature/admin-dohyun에서 이어받으세요. docs/CLAUDE.md, docs/handoff/admin-handoff.md, docs/admin-business-concurrency-20261104.md, docs/admin-self-review.md를 읽고 실제 Git 상태를 확인하세요. 기준 코드 b3df995의 업체 승인·회수 시설→회원→신청 잠금과 6개 경합 테스트를 보존하세요. 기존 통합 UI·로그인·8080 실행을 재작성하지 마세요. H2 147개/JSP61/Oracle SELECT137·PARSE73과 실제 Oracle 쓰기 미검증을 구분하세요. 확정된 업무만 후속 검증하고 미확정 계약은 차단하세요. 개인 브랜치에서 검증·Commit·Push하며 PR #1 Draft와 dev 병합 보류를 유지하세요. 다른 팀원 최신 변경은 비교만 하고 승인 없이 추가 병합하지 마세요.
```

## 이전 단계 기록

아래 수치·포트·미통합/로그아웃 비활성 설명은 당시 이력이며 현재 상태는 위 최신 검증을 따른다.

2026-11-04 최신 [로그인 전 6메뉴 회귀](../admin-prelogin-regression-20261104.md)를 먼저 읽는다. 소스a981100에서126개/JSP38/HTTP89·헤더68/JS·자산 PASS를 재확인했고 추가 제품 오류가 재현되지 않아 운영 소스는 변경하지 않았다. 아이디 seed_staff는 사용자 확인 완료로 다시 묻지 않는다. 비밀번호는 기록하지 않고 최종 통합 브랜치/커밋·배포 후 실제 인증을 검증한다. 이전 Oracle 쓰기 이력과 이번 실행을 구분하고 미확정 업무 계약 차단·비활성 로그아웃·Draft·dev 병합 보류를 유지한다.

2026-11-04 로그인/로그아웃 계약은96d8ed6에서 읽어 확인했다. [최종 통합 검증 체크리스트](admin-auth-integration-checklist.md)를 먼저 읽는다. memberId(Long)/role4·GET/POST /auth/logout·토큰없음·세션무효화·/map 이동과 seed_staff 역할/비밀번호 수정 완료 통보를 기록했다. 현재 관리자/dev에는 로그인 코드를 병합하지 않았고 시험 아이디는 seed_staff로 사용자 확인됐고 최종 통합본을 기다린다. 실제 인증/헤더 연결은 아직 검증하지 않았으며 이번 문서 수정으로 아래126개/Oracle26건을 재실행하지 않았다. 관리자 자체 CSRF·미확정 업무 계약·Draft·dev 병합 보류를 유지한다.

2026-11-04 최신 추가 검증은 [리뷰·업체 요청 Oracle 쓰기](../admin-review-oracle-writes.md)이며 도구0422ab2에서 실제 ReviewMapper/JDBC rollback26건·새 연결 검증행0과 Maven test126개를 확인했다. 실제 서비스 소스b405949·memberId(Long)/role4·기존 시퀀스3개 합의는 유지한다. SQL_CHECK_*는 미커밋 검증 전용이며 운영 값으로 복사하지 않는다. 실제 로그인/로그아웃·공개 소비자/업체 요청 코드 등 미확정 계약 차단·Draft·dev 병합 보류를 유지한다. 이전 공지/건의17·포인트12·JSP/HTTP/조회 전체 검증은 이력이며 이번 미재실행이다. 실제 인증/Spring 서비스 Oracle 전체 흐름·commit/다중 세션 경합은 미검증이다.

현재 PR #1은 팀 승인 전 Draft/미병합이다. 아래 문구는 이 상태와 실제 병합 후 상태를 구분해 사용한다. 최신 커밋은 전달 메시지 또는 git rev-parse origin/feature/admin-dohyun으로 확인한다. 애플리케이션 검증 기준은 b40594945390eeaef1880272f02ef8b9ff6d1d40이며 이후 문서 커밋이 추가될 수 있다. origin/dev fa103ca까지 개인 브랜치37638f8에 통합했다. MyBatis XML의 서식 충돌은 팀 dev 파일 그대로 보존해 해결했다. 최신 UI 준비는 ../admin-logout-integration.md이며 이전 보강 검증은 ../admin-session-lifecycle.md이며 이전 전체메뉴/번호생성기 검증은 ../admin-generated-id-safety.md와 ../admin-six-menu-review.md, 팀원의 10467ea 확인과 병합 보류는 admin-handoff.md를 읽는다. ../admin-recovery-20261103.md와 ../admin-premerge-verification.md는 이전 단계 이력이다.

```text
Hankki Parking의 기존 Spring Legacy MVC 관리자 개발을 이어받으세요.
저장소: https://github.com/yohan-02/hankki-parking
기존 개인 브랜치: feature/admin-dohyun / dev 대상 Draft PR #1

2026-11-03 팀원은 10467ea의 세 가지 수정을 코드·문서로 확인하고 미확정 계약 차단과
Oracle 검증 경계에 동의했습니다. 팀원이 테스트를 직접 실행한 것은 아니며 병합 승인도 아닙니다.
별도의 명시적 팀 승인 전까지 Open/Draft·dev 병합 보류를 유지하세요.

먼저 git status와 인증을 확인해 기존 로컬 작업을 보존하고 git fetch origin을 실행하세요.
먼저 PR #1의 실제 Merged 상태와 최신 dev 포함 여부를 확인하세요. 아직 미병합이면
개인 브랜치의 최신 상태로 검토하며 dev에 관리자 기능이 있다고 가정하지 마세요.
작업 트리가 깨끗할 때 원격 최신 상태를 안전하게 반영하세요. 강제 덮어쓰기는 금지합니다.
실제 병합 완료 후에는 팀과 합의한 자신의 브랜치를 최신 origin/dev에서 만드세요.
예시 이름 feature/admin-claude는 합의용이며 기존 담당 브랜치를 삭제/강제 변경하지 마세요.
docs/CLAUDE.md, docs/handoff/admin-handoff.md, docs/admin-self-review.md, docs/admin-six-menu-review.md, docs/admin-generated-id-safety.md, docs/admin-session-lifecycle.md, docs/admin-logout-integration.md,
docs/admin-points.md, docs/admin-review-moderation.md, docs/admin-dashboard-metrics.md, docs/admin-premerge-verification.md(이전 이력), docs/admin-integration.md와 docs/admin-validation.json을
읽고 실제 코드/원격 head와 대조하세요. GitHub Checks 0건을 CI PASS로 표시하지 마세요.

Java 11, Spring MVC/MyBatis/JSP, Tomcat 9, Oracle와 기존 디자인/URL을 유지하세요.
다른 PC의 JDK PATH/설치 경로/Oracle 환경변수는 인수인계의 단계별 명령으로 확인하세요.
8095는 실제 WAR/Oracle 서비스이며 미확정 인증은 차단됩니다.
8096은 H2 테스트 데이터의 읽기 전용 미리보기이며 실제 로그인/Oracle 쓰기 검증이 아닙니다.
세션 memberId(Java Long)/역할4와 로그인·로그아웃 계약을 받았습니다. 96d8ed6은 최종 통합본이 아니며 현재 관리자/dev에는 포함되지 않았습니다. 확인된 seed_staff와 최종 통합 커밋을 기준으로 admin-auth-integration-checklist.md대로 실제 인증을 검증하세요. auth는 표시용이며 관리자 자체 CSRF는 유지합니다. 비밀번호/쿠키를 기록하거나 환경변수 기본값/수동 세션을 추가하지 마세요. 시퀀스 연결은 완료됐고 미확정 업무 코드/답변·취소·공개 소비 정책은 계속 차단합니다. 담당자의 DB 시퀀스/UNIQUE/계정 변경을 중복 실행하지 마세요.
직전 검증은 Maven test126개·리뷰 Oracle Mapper/JDBC rollback26건/검증행0이며 이번 문서 갱신에서는 재실행하지 않았습니다. 실제 서비스 소스b405949 그대로이고 공지/건의17·포인트12·JSP38/HTTP89·전체 Oracle 조회/번호 발급은 이전 이력입니다. 실제 인증/Oracle 서비스 전체 흐름·commit/다중 세션 경합은 대기이며 미확정 계약을 활성화하지 마세요.
최신 dev의 메인/공통 헤더는 그대로 유지하며 /와 /index 모두 보존했습니다.
번호 생성기는 SEQUENCE 모드로 합의된 기존 Oracle 시퀀스3개를 사용하도록 연결됐습니다. 설정 미지정·답변/취소 등 업무 계약 미확정이면 기존 서버/UI 차단을 유지하세요. 시퀀스/제약조건을 중복 생성·초기화하지 마세요.
신규 번호가 불필요한 기존 공지 수정/숨김의 권한·CSRF·revision 검사는 그대로 유지하세요.
다른 PC에서 다시 확인하기 전에는 새 PC 검증 완료로 표시하지 마세요. 실제 Oracle 변경 E2E는 미검증입니다.

PC 디자인 원본 hankki-all.html은 Git에 없으며 별도 전달과 SHA256 확인이 필요합니다.
원본이 없어도 현재 구현의 빌드·실행은 가능하지만 원본 비교 UI 변경은 자료 확보 후 진행하세요.
포인트 설정/관리와 명시적 계약이 필요한 원지급 취소가 추가됐습니다.
ADMIN_POINT_* 5개 계약은 기본 미설정이며 테스트 값을 운영에 복사하지 마세요.
2026-11-03 확정 리뷰에 따라 원지급 전액 취소는 잔액 부족 시 음수를 허용합니다.
GRANT_REVERSAL 모드이며 일반 사용/임의 지급·차감으로 확대하지 마세요.
관리자 전용 head/footer는 WEB-INF/views/admin/inc/에 있습니다.
승인된 스캔 분리·트랜잭션·@Mapper·DB 환경변수 구성을 유지하세요.
서비스 관리자 전용 Claude 개발 지침은 docs/CLAUDE.md에 있으므로 후속 개발 시작 시 해당 문서를 명시적으로 읽어야 합니다.
루트 관리자 CLAUDE.md를 다시 만들거나 자동 적용을 가정하지 마세요.
임의 수동 지급/차감, 미정 사용 정책/정책 이력을 추가하지 마세요.
기존 구현을 재작성하지 말고 실제 계약이 확인된 미완료 기능부터, 요청받은 범위만 이어서 작업하세요.
리뷰 숨김/복구·업체 요청 승인/반려의 조건부 API/SQL은 구현됐습니다.
새 ADMIN_REVIEW_* 4개 계약과 실제 공개 목록/직접 상세/평점 소비 계약 확인 전 쓰기를 차단하세요.
TEST_* 값은 운영에 복사하지 말고 격리 Oracle에서 실제 로그인/쓰기 E2E를 검증하세요.
홈의 추가 집계는 승인/회수 시각 기록·채팅/제보 접수·금액 부호별 변동·API 원본 연결 사실입니다.
고유 계정 역사·혼잡도 인정/GPS·자동 지급·수집 성공으로 해석하지 마세요.
주차 부분 만료/업무 분류/수집·정제 이력은 계약 대기를 유지하세요.
다른 팀원 기능/공통 설정을 임의 변경하지 말고 테스트·인수인계를 갱신한 뒤 개인 브랜치에 Commit/Push하세요.
현재 PR #1은 팀 승인 전 Draft를 유지하고 dev 직접 Commit/Push/병합은 하지 마세요.
승인·필수 Checks/보호 규칙·Merge 방식 확인 없이 Ready 전환/병합하지 마세요.
병합 후 추가 변경도 자신의 브랜치/새 PR/팀 리뷰로 진행하세요.
이번 요청이 인수인계 검증뿐이면 검증·문서 반영 후 결과를 보고하고 새 개발은 시작하지 마세요.
```

6개 메뉴 전체 자체 리뷰의 최신 기준은 ../admin-six-menu-review.md다. 오류 메뉴 복귀와 유니코드 검증 수정/전체95개 회귀를 보존한다. 실제 세션·권한·코드·번호/공개 소비 계약과 격리 Oracle 쓰기를 먼저 확인하며, 미정 계약/읽기 전용 미리보기/Draft/병합 보류를 해제하지 않는다.

번호 생성기 후속 연결에서는 ../admin-generated-id-safety.md를 읽는다. 공지/답변의 0·음수 번호 차단과 부모 잠금/같은 트랜잭션의 최대3회 답변 PK 재시도를 보존한다. 운영 번호 방식은 여전히 팀 확정이 필요하며, H2 회귀를 실제 Oracle 쓰기 성공으로 보지 않는다.

세션 후속 연결은 ../admin-session-lifecycle.md를 읽는다. 세션API만 만료401로 처리하고 업무예외/트랜잭션 의미를 보존한다. 관리자는 비공개 건의도 조회한다. 실제 로그인·동시로그아웃/만료/역할회수와 격리Oracle쓰기를 팀 계약 확정 후 재검증한다. 미리보기 읽기전용·Draft·dev병합보류를 해제하지 않는다.

로그아웃 UI는 ../admin-logout-integration.md를 읽는다. 현재버튼은disabled/type=button이며 URL/폼/이벤트·임시API가 없다. 실제공통로그아웃계약 확정전 활성화하지 않고, 연결후 세션·SecurityContext인증종료/재접근차단을 검증한다. 미리보기읽기전용·Draft·dev병합보류 유지.

최신 헤더는 docs/admin-logout-integration.md의 관리자 표시·로그아웃만 있는 계정 드롭다운이다. 사용자 요청으로 일반 회원용 내 정보/내 활동/내 포인트/업체 신청/회원탈퇴는 제거했다. 이를 미연동 항목으로 간주해 재추가하지 않는다. 트리거는 활성/팝업 기본hidden, 로그아웃은 공통 계약 전disabled다. 이번664a712에서113개/JSP38/HTTP89·Chrome6메뉴를 재검증했고 Oracle은 SQL미변경으로 미재실행했다. 직전37638f8의 조회/구문112PASS는 이력이다. 관리자 범위 CSS/JS disclosure·자산 캐시 참조와 Draft/dev병합보류를 유지한다.
