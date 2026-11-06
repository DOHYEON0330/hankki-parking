# 서비스 관리자 진행 기록

2026-11-02 (Asia/Seoul). 최신 팀 dev에서 생성한 개인 브랜치의 실제 구현/검증 기록이다.

## Git 및 목표

- 저장소: https://github.com/yohan-02/hankki-parking
- 작업 폴더: C:/Users/user/Documents/ChatGPT/spring_project/.codex-tmp/hankki-admin-worktree
- 브랜치: feature/admin-dohyun
- 기준 dev: 24b09bcd8983d615523ed9fd25eaf51b93fc08f4
- Git Credential Manager 2.9.1 브라우저 로그인 성공. 로컬 Git/REST 계정 DOHYEON0330 및 Push 권한 확인.
- GitHub 연결 플러그인은 여전히 404이므로 정상 로컬 Git 인증과 GitHub REST API를 사용한다. 토큰은 출력/저장하지 않는다.
- 기존 C:/요구사항_spring/hankki-parking 및 최초 작업 폴더의 미커밋 소스는 보존했다. 새로운 별도 저장소를 생성하지 않았고 동일 저장소의 작업 트리를 사용했다.
- Commit/Push 완료. dev 대상 Draft PR #1: https://github.com/yohan-02/hankki-parking/pull/1. 팀원 승인 전 병합 대기.

## 완료된 코드

1. 팀 단일 DispatcherServlet에 관리자 Controller/Service/Mapper와 트랜잭션 등록.
2. 관리자 공통 레이아웃, 메뉴·사용자 번호, 검색/필터/페이지/오류/빈 결과.
3. 대시보드 실제 집계(회원·업체 계정·시설·오늘 콘텐츠·운영 콘텐츠·공지·요청 대기).
4. 공지 목록/검색/상세/등록/수정/숨김·복구, 동시 수정 검사, 폼 재전송 방지.
5. 게시글/댓글/대댓글 조회·검색·숨김/복구 및 게시글별 연결 댓글.
6. 건의 목록/상세 분할, 공개·답변 상태·작성자 검색, 운영 요약, 공식 답변 코드.
7. 리뷰와 업체 요청 실제 조회/검색/상세·원문 비교·요약 지표. 변경 기능은 비활성.
8. 서버 세션·현재 DB 권한·CSRF 검사, 타인 원문 보존, 모든 SQL 바인딩.
9. 실제 DB와 다른 공지 테이블명 tblServiceNoticeDto 오류 수정. 실제 tblAuth.role_id 계약 사용.
10. Java/Maven/라이브러리 버전을 유지하고 공통 DB 접속 비밀값을 환경변수로 전환.

## 검증

- PASS: Java 11 Maven package, JUnit 28개, 실패/오류 0.
- PASS: H2 Oracle mode에서 실제 MyBatis SQL, 공지 CRUD, 콘텐츠 숨김/복구, 답변 저장, 필터·페이지·비공개 인가·권한 회수/차단/탈퇴, CSRF·서버 작성자, 동시 요청 및 실패 후 rollback.
- PASS: 실제 팀 Oracle 21, SELECT 25건 + 변경/잠금 SQL PARSE_ONLY 10건 = 35건. 공유 DB DML/DDL 미실행.
- PASS: Tomcat 9.0.122 실제 WAR 재기동, 진단 에이전트 없이 최초 /index 200(초기 준비 약 60초), 관리자 계약 미설정 503, 정적 자원 200, WEB-INF 직접 접근 404.
- PASS: 격리된 읽기 전용 fixture의 정상/빈 결과/400/404/POST 405 및 운영 회귀 포함 최종 HTTP 32건. 신규 디자인 CSS/로고 200 포함.
- PASS: Jasper JSP 클래스 27개 컴파일, JavaScript 구문, 자산 버전 참조 0건 불일치. 운영 WAR에 테스트 fixture/H2/spring-test/JUnit(4/Jupiter) 미포함.
- PASS: PC 브라우저에서 건의 분할·검색·페이지·댓글 연결·script 문자열 이스케이프, 문서 가로 넘침 없음, 콘솔 오류/경고 0.
- 사용자가 PC 우선을 지시한 뒤 모바일 작업은 추가하지 않았다. 기존 관리자 전용 반응형 코드는 유지했다. 팀 공통 CSS는 수정하지 않았다.

## 미확정 및 미완료

- BLOCKED: 실제 로그인 세션 속성명/타입, 서비스 관리자 role_id 의미 매핑, 건의 inquiry_type 코드. dev/cook 코드·요구사항 ZIP·DOCX·eXERD XML·DDL·DB 메타데이터/코드값 검색에서도 확정 근거 없음.
- BLOCKED: 실제 로그인 및 격리된 Oracle에서 관리자 CRUD 전체 흐름. 운영/공유 DB에는 테스트 데이터를 만들지 않는다.
- BLOCKED: 공지/답변 번호 생성 방식과 건의 최대 답변 수·수정·삭제 정책. RANDOM_LONG/SINGLE_ACTIVE는 명시적 선택안이며 기본값이 아님.
- BLOCKED: 리뷰 승인/반려 상태 코드, 일반 사용자 숨김·평점 통합. 관리자 원문 편집이나 임의 상태 저장 없음.
- BLOCKED: 추가 대시보드 차트/주차장·API·포인트 분석은 원본 패널 레이아웃 적용 후 실제 집계 계약 연동 대기. 미확정 수치는 표시하지 않음.
- 담당 분담은 기존 로컬 관리자 기록/메뉴를 근거로 5개 영역에 한정했다. 개인별 최종 분담은 팀 리뷰에서 확인 필요.

## 발생·해결한 문제

- 최초 Git 접근 실패/연결 도구 404 → GCM 정상 로그인 후 로컬 Git fetch 및 REST 권한 확인 성공. 연결 플러그인 404는 지속.
- 기본 환경 JAVA_HOME 21/PATH Java 11 불일치 → 빌드 프로세스 안에서만 JDK 11 지정.
- 이전 로컬 DB에는 관리자 테이블 없음 → 팀 dev의 실제 Oracle을 읽기 전용 조사하여 올바른 스키마 확인.
- DDL의 role_code와 실제 DB의 role_id 불일치 → 실제 메타데이터를 우선. 번호 기본값 없이 차단.
- tblServiceNoticeDto 잘못된 SQL 테이블명 → 실제 tblServiceNotice로 수정, H2 CRUD 및 Oracle SELECT/PARSE 회귀 검사.
- MyBatis OGNL 한 글자 문자열 비교 오류 → 문자열 비교로 수정, 실제 SQL 실행 재검증.
- 최초 Tomcat 짧은 연결 대기와 초기 JDBC/JSP 준비 지연 → 초기 연결 1개 준비·30초 연결 대기로 보완, 진단 코드 없이 재기동 후 /index 및 HTTP 회귀 성공. 추가 성능 최적화는 이번 범위 밖.
- 최종 WAR 재기동 직후 첫 HTTP 검사도 10초 요청 제한 초과 → 실패 기록. 준비 후 /index 200 및 HTTP 32건 재검증 PASS. 검사 스크립트가 실패한 경로/부분 결과도 남기도록 보완.

## 파일 및 재개 순서

- 상세 파일과 환경변수/설계 경계: admin-integration.md.
- 기계 판독 검증 요약: admin-validation.json. 원본 로그/화면은 Git 제외 target-admin/.
- 구현/캐시 수정 개인 브랜치 Commit·Push와 dev 대상 Draft PR 생성 완료. 최종 검증/팀 공유 기록을 추가 커밋한다. 원본 로그/화면은 target-admin/에 보존한다.
- 이후 인증·코드·번호/답변 정책과 일반 공개 조회 조건을 팀과 확정하고 어댑터를 연결한다. 격리된 Oracle에서 전체 변경 흐름을 검증한 뒤 리뷰/승인 후 병합한다.
- dev/main 직접 Push·팀원 브랜치 수정·강제 Push·자동 병합·공유 DB 변경을 하지 않는다.

## 최신 UI 지시 반영

- 최우선 원본 C:/요구사항_spring/hankki-all.html을 직접 분석했다. 원본 SHA256은 admin-ui-reference.md에 기록했고 수정하지 않는다.
- 원본 158개 HTML/5개 계정 경로/17개 자산 분석. 가상 계정·iframe·hash 라우터·고정 데이터·data-demo 저장 동작은 운영 코드에서 제외.
- 232px 사이드바·60px 상단 바·Pretendard·파란 강조색·원본 SVG 로고·원본 카드/필터/표/탭/모달 적용.
- 실측 비교: 원본과 JSP의 사이드바 232, 상단 바 60, 건의 통계 카드 95.75, PC 분할 열 697/360px 일치(1365px 화면).
- 원본에 없는 기존 공지 기능은 유지하며 공통 스타일만 적용. 다른 담당자의 미연결 메뉴는 원본 위치에 비활성 표시.
- 대시보드 원본 패널 배치·신청 대기·설정된 미답변·음수 잔액·최근 7일 실제 가입 차트를 추가. 계약 없는 지표/차트는 임의 수치 없이 연동 대기.
- 최종 Maven 28개 테스트/오류 0, JSP 27개 컴파일, 실제 Oracle SELECT/PARSE_ONLY 35건, HTTP 32건 PASS.

## GitHub 체크포인트

- 구현 커밋 d72881abdec9ec0f3e89d48f4bfcba125a019cd1을 개인 브랜치에 Push 완료.
- Draft PR #1 생성 및 현재 채팅에 연결 완료: https://github.com/yohan-02/hankki-parking/pull/1
- base=dev, head=feature/admin-dohyun, draft=true. 자동 병합 없음.
- PC 최종 검사에서 오래된 JS 캐시 문제를 재현하고 자산 내용 해시 버전으로 수정. 모달/입력 제한/Escape/초점 복귀/저장 차단/건의 선택·공개 필터를 실제 브라우저에서 확인.
- 캐시 수정 커밋 45e701044ec4e4a5c8a242c50a8818f77b3858a0 Push 완료.
- 최종 브라우저: 모달 열림/닫힘/Escape/초점 복귀, 입력 500자 제한, 저장 비활성, 건의 행 GET 이동, 공개 필터의 비공개 원문 제거 확인. 콘솔 오류/경고 0.
- source/implemented의 1365px 실측: 232px 사이드바·60px 상단 바·95.75px 카드·697/360px 열·22px 제목·배경/활성색 일치. 가로 넘침 없음.
- 원본 HTML SHA256 최종 재확인: bf795aeae890a8f5b1da25fc1c3cc5497d3b71c4a3e141b056ac75c060083711, 변경 없음.
- 최종 검증/팀 공유문: admin-validation.json, admin-team-message.md. Push 후 PR 설명을 최종 결과로 갱신하며 Draft 상태를 유지한다.

## 다음 세션에서 이어갈 일

1. 이 작업 트리에서 git status와 origin/dev/feature 최신 상태를 확인한다. 기존 사용자 로컬 사본은 변경하지 않는다.
2. 팀이 확정한 세션/타입·role_id·건의 코드·번호 및 답변 정책으로 어댑터를 연결한다. 추측값/기본 관리자/권한 우회 금지.
3. 격리된 Oracle 환경에서 실제 로그인과 변경 전체 흐름을 검증한다. 현재 공유 DB 검증은 읽기/구문 검사까지만 완료했다.
4. 리뷰 처리/평점·일반 사용자 숨김 조회, 나머지 대시보드 집계를 담당자와 연동한다.
5. PR #1에서 팀원 리뷰/승인을 받은 후 병합을 검토한다. 자동 병합하지 않는다.

## 최신 자체 리뷰 및 재개 인수인계 (2026-11-02)

- 재개 시 git fetch origin 성공. origin/feature/admin-dohyun은 caab82e로 기존 로컬 기준과 같았으며 추가 원격 커밋은 없었다.
- 지정한 CLAUDE.md / docs/handoff/admin-handoff.md가 원격/확인한 로컬 프로젝트에 없어, 검증된 현재 상태로 새로 작성했다. 이전 문서가 있었다고 가정하지 않는다.
- PR 기준 109개 파일의 인증·서비스/SQL·MVC 설정·JSP/JS/CSS·테스트/도구/문서를 검토했다. 결과는 admin-self-review.md.
- Oracle AL32UTF8 BYTE 제약(공지 제목 200/게시글 사유 500)과 문자 수 검증 불일치를 수정했다. 수정 전 회귀 테스트 3개 실패를 확인했고, 수정 후 전체 33개 실패/오류 0.
- 인증/권한 오류에 불필요한 DB 연결 장애 경고가 나오던 문제를 수정했다. 실제 DB 예외만 연결 경고를 표시하며 차단 상태/오류 코드는 유지한다.
- 실제 운영 XML/root/servlet 및 기존 보안 필터의 격리 통합 테스트 추가: 서비스 단일 생성/트랜잭션 프록시, 기존 /index 정상, 미설정 관리자 503.
- Oracle 분기 검증 확장: SELECT 60 + PARSE_ONLY 12 = 72 PASS. DB 진단 변수명을 HANKKI_DB_*로 정리했다. 공유 DB DML/DDL 실행 없음.
- 최신 검증: Maven package/JUnit 33, JSP 27, HTTP 32 PASS; Tomcat 2개 시작 완료 및 SEVERE/ERROR/스레드 예외 0; 운영 WAR 테스트 전용 산출물 제외.
- Chrome 별도 개발 창에 실제 /index, 실제 관리자 차단 안내 및 읽기 전용 메뉴별 6화면을 총 8탭으로 표시했다. 관리자 미리보기 콘솔 경고/오류 없음. 실제 관리자 인증 성공으로 표시하지 않는다.
- VS Code 작업 폴더/권한 소스/탐색기/터미널 패널 표시. 제한 모드는 유지했다. STS3의 기존 C:/code/spring Workspace에 Hankki를 참조 Import했고 JavaSE-11/Maven Dependencies/Servers/Console 표시. 외부 Tomcat 로그/상태는 Show-AdminRuntime.ps1 콘솔에서 확인한다.
- Oracle SQL Developer 시작 페이지를 열었고 비밀번호 입력/계정 임의 변경은 하지 않았다. 실제 연결 검증은 기존 승인 설정의 JDBC 읽기 전용 검사다.
- IDE가 만든 추적 target 산출물은 소스 커밋에 포함하지 않는다. 신규 소스/테스트/검증 기록만 개인 브랜치에 Commit/Push하고 PR #1은 Draft를 유지한다.
- 미확정 세션/role_id/건의 코드/번호·답변 정책, 리뷰 처리/평점과 일부 집계는 차단/연동 대기다. 실제 Oracle 변경 E2E는 BLOCKED. dev 직접 Commit/Push/병합 없음.

## 최종 인수인계 검증 (2026-11-02)

- 시작 시 feature/admin-dohyun의 로컬/원격 head f42aa111799b247268ef6af10e17129ea6d70907 일치(0/0), 작업 트리 깨끗함. 필수 CLAUDE.md, docs/handoff/admin-handoff.md, docs/admin-self-review.md는 모두 원격 Git blob까지 일치했다.
- 애플리케이션·SQL·환경 설정·테스트·실행 도구는 f42aa11에서 변경하지 않았다. 기존 테스트 XML 33개/실패 0/오류 0 및 원격 검증 요약을 대조했다. 이번에는 애플리케이션 테스트나 다른 PC 테스트를 새로 실행했다고 표시하지 않는다.
- 다른 PC의 Git 인증/checkout, JDK 11 JAVA_HOME+PATH, Maven wrapper, Tomcat 9/Ant 경로, Oracle 환경변수와 읽기/구문 검사, 배포 Context/로그/포트/준비 확인 명령을 인수인계에 추가했다. PowerShell 예제 10개 구문 검사 PASS.
- 8095 실제 WAR/Oracle 서비스와 8096 H2 읽기 전용 fixture를 명확히 구분했다. 8096 PASS를 실제 인증/Oracle 쓰기 성공으로 해석하지 않는다. 미확정 인증·쓰기 정책 차단을 유지한다.
- 원본 hankki-all.html은 1,390,406바이트, SHA256 bf795aeae890a8f5b1da25fc1c3cc5497d3b71c4a3e141b056ac75c060083711, 변경 없음. Git 미포함. 현재 구현 빌드/실행에는 불필요하지만 원본 비교 UI 작업에는 필요하다. 파일 1개를 비공개 경로로 별도 전달하고 수신 해시를 확인하는 방법을 기록했다. 실제 업로드/전송/압축은 수행하지 않았다.
- Claude Code 시작 문구를 docs/handoff/claude-start-prompt.md에 작성했다. NOT TESTED(다른 PC/OS), BLOCKED(실제 관리자 로그인·격리된 Oracle 변경 E2E)를 기존 PASS와 분리했다.
- fetch한 origin/dev 24b09bcd8983d615523ed9fd25eaf51b93fc08f4와 기준 HEAD의 merge-tree 종료 코드 0, 텍스트 충돌 없음. 문서 Commit/Push 후 새 HEAD·필수 문서·Draft PR 상태와 충돌을 다시 확인한다.
- 문서 Commit/Push와 최종 전달 이후 이번 세션을 종료한다. 별도 요청 없는 새 기능 개발, dev 변경/병합, 개발 도구·서버 종료는 수행하지 않는다.
- 이번 서버 재확인 4건 PASS: 실제 /index GET 200, 미설정 관리자 GET 503, fixture 대시보드 GET 200, fixture 공지 POST 405. 기존 전체 HTTP 32건/단위·통합 33개를 이번에 새로 실행한 결과는 아니다. 최종 문서 head·원격 문서 blob·Draft/충돌 확인 결과는 PR #1의 최종 인수인계 검증 항목과 전달 메시지에서 확인한다.

## 사용자 요청으로 개발 재개 (2026-11-02, 5d76082)

- “내 작업 계속 진행하자” 지시로 이전 인수인계 종료 이후 개발을 재개했다. 시작 시 개인 브랜치 로컬/원격 cdc5c65 일치, 작업 트리 깨끗함. Git fetch/GCM/Private PR 접근 정상.
- 최신 origin/dev 1597ff176278e50097b5888f994bdcea6cca823a의 메인 `/`·공통 헤더·로고 등 6개 파일을 검토했다. 충돌 없이 개인 브랜치 65a7c20으로 병합했고 팀 파일 6개는 원격 dev와 동일하다. 공통 CSS/다른 팀원 소스 추가 편집, dev Commit/Push/병합 없음.
- 최신 dev에도 확정된 관리자 세션/role_id/건의 코드가 없어 차단 상태 유지. 번호 생성/답변 정책도 운영 설정을 변경하지 않았다.
- 공지/답변 생성기의 준비 상태를 UI와 서비스에 반영했다. 미설정 시 신규 공지 버튼 비활성, 답변 작성란 대신 대기 안내, 권한 검사 후 서비스 503. 준비 상태 요청값의 위조로 등록할 수 없다.
- 생성 계약이 없는 기존 공지 수정/숨김은 별도 인증·CSRF·revision 검사를 유지한다. 입력 오류 400 후 등록 준비 상태와 제출 토큰도 유지한다.
- 실제 브라우저에서 공지 목록의 고정 번호 1 예시 링크가 현재 임의 생성 번호와 어긋남을 발견했다. 잘못된 링크/안내 한 줄을 제거하고 실제 목록 번호로 상세/수정 HTTP 검증을 추가했다. 운영에 예시 데이터 추가 없음.
- Java 11 Maven package/JUnit 36개 PASS, 실패/오류 0. 이후 JSP 한 줄 제거만 테스트 생략 package로 재포장한 뒤 Jasper 28개와 전체 HTTP를 다시 검사했다. Java/테스트 코드는 36개 통과 후 변경 없음.
- 실제 Oracle SELECT 60 + PARSE_ONLY 12 = 72 PASS를 재실행했다. 공유 DML/DDL 없음. 운영 WAR H2/JUnit/spring-test/fixture 제외, 자산 해시 Check 0건.
- 두 자체 Tomcat만 PID/base 확인 후 최신 WAR/fixture로 재시작했다. 다른 서버/IDE는 유지. 준비 요청 /index 200 후 HTTP 38건 PASS, 최신 두 로그 오류 0.
- Chrome에서 최신 팀 메인 헤더/로고 로딩 및 공지 목록→실제 상세→수정, 신규 폼 저장 비활성, 콘솔 경고/오류 0을 확인했다. 나머지 메뉴는 HTTP 검사로 재확인. 캡처는 Git 제외 target-admin/screenshots/resumed-notice-list.png. 브라우저의 fullPage 캡처는 시간 초과했으나 기본 화면 캡처는 성공했다.
- 디자인 원본 SHA256 bf795aeae890a8f5b1da25fc1c3cc5497d3b71c4a3e141b056ac75c060083711 동일/미변경. 관리자 CSS/JS 및 모바일 기능 변경 없음.
- 애플리케이션 커밋 5d76082d1d7e1350f1457c9f0ea51f97245ec0e7. 인수인계/시작 프롬프트/통합/자체 리뷰/검증 JSON을 최신 범위로 갱신한다. 실제 관리자 로그인·격리 Oracle 변경 E2E는 BLOCKED, 새 PC/OS는 NOT TESTED다.

## dev 병합 준비·팀 승인 전 보류 (2026-11-02)

- 사용자 요청으로 최신 상태를 다시 확인했다. 시작 head 로컬/원격 90be7d4 일치/깨끗함, origin/dev 1597ff1 포함/텍스트 충돌 없음. f42aa11은 이전 커밋이다. 시작 PR 변경 116개(추가 109/수정 7/삭제 0). 이번에는 문서만 갱신한다.
- GitHub 연결 도구 404 FAIL 후 GCM DOHYEON0330 Git/REST 성공. PR #1 Open/Draft/mergeable/미병합, 리뷰·대화·인라인 댓글 각 0으로 팀 승인 없음. Check Runs/statuses도 0이며 CI PASS로 보고하지 않는다. rules API 403/protection API 404로 보호 규칙 전체는 미확인. 권한/규칙을 변경하거나 우회하지 않았다.
- Java 11 Maven package/JUnit 36개(실패/오류 0), JSP 28개, 실제 Oracle SELECT 60+PARSE_ONLY 12 및 메타데이터 31개 컬럼, HTTP 38건을 새로 실행해 PASS. 자체 8095는 최신 WAR로 재배포했고 8096은 기존 동일 애플리케이션 fixture를 재사용했다. 양쪽 PID/base/최신 로그 오류 0 확인. 공유 DML/DDL 없음.
- dev와 개인 브랜치의 Maven 의존성 트리를 비교했다. 버전 선택 생략 13건 동일/추가 차이 0. H2/JUnit/spring-test test scope 및 운영 WAR 제외. PowerShell의 따옴표 없는 -D 인자로 생긴 최초 .txt lifecycle 실패는 로그에 남기고 인자를 고쳐 재실행했다.
- PR 추가 줄의 비밀값 패턴/민감 파일·추적 target 산출물 검사 0건. 팀 메인/공통 자산 6개+기존 보안 XML은 dev와 동일. 기존 dev/과거 이력의 DB 접속값은 새 커밋에서 환경변수로 바뀌어도 폐기되지 않으므로 DB 담당자의 자격 증명 교체/사용처 갱신 확인 항목으로 기록했다. 실제 값/토큰 노출·교체·이력 재작성 없음.
- Chrome 관리자 6메뉴/메인에 콘솔 오류·경고/이미지 누락/가로 넘침 없음. 검색 0건→목록→상세, 숨김 모달/미리보기 확인 버튼 비활성/Escape 닫기/초점 복귀를 확인했다. 초기 브라우저 navigation 대기 없는 검사는 실패했으나 대기 후 실제 결과를 검증했다. 제품 소스를 불필요하게 변경하지 않았다.
- CLAUDE.md/인수인계/자체 리뷰/시작 프롬프트/검증 JSON/팀 공유 문구/README를 갱신하고 admin-premerge-verification.md에 전체 PASS/FAIL 이력/BLOCKED/NOT TESTED와 공통 설정 영향·병합 조건을 정리했다. raw 증거는 Git 제외 target-admin/premerge-*에 있다.
- 사용자 최종 지시대로 팀 승인 전 dev 병합 보류. 문서를 개인 브랜치 Commit/Push 후 PR #1 제목/본문을 현재 코드 기준으로 정리하고 저장소 소유자 yohan-02에게 PR 대화에서 리뷰를 요청한다. Draft/기존 브랜치 유지, dev Commit/Push·Ready·Merge 없음. 최종 head/리뷰 요청 링크는 PR와 최종 보고에서 확인한다.
- 미확정 세션/role_id/건의 코드/인증/쓰기 정책 차단 유지. 실제 로그인·격리 Oracle 변경 E2E는 BLOCKED, 다른 PC 및 현재 dev 메인/Facility 외 회원·식당·주차장 전체 E2E와 병합 후 검증은 NOT TESTED다. 실제 병합 확인 후에만 다음 담당자가 최신 origin/dev에서 합의한 자기 브랜치를 만든다.

## 포인트 설정·관리 추가 (2026-11-02, b33be83)

- 사용자 요청으로 0206a7e에서 재개. fetch/로컬·원격 일치/깨끗함, 최신 dev 1597ff1, PR #1 Open/Draft/미병합을 확인했다. 기존 브랜치를 유지했다.
- 요구분석서·기능명세 F-31-01~04, DDL/DML, eXERD 내부 XML, 원본 HTML의 포인트 설정/관리 2화면, 실제 Oracle 3테이블·회원 잔액·제약을 확인했다. 실제 종류/정책/거래는 비어 있었다. 일반 ZIP 파서/Windows ? 파일명 추출 실패는 읽기 전용 파서를 고쳐 해결했다. 원본 수정 없음.
- PointController/Service/Mapper/DTO/JSP/CSS, 정책 선택·기존 행 지급량/한도/사용 상태 수정·최근 적용/수정 정보, 회원/잔액·거래 조회·검색·필터·페이지·회원 정합성 화면을 구현했다. 사이드바 두 메뉴/포인트 헤더/대시보드 링크 연결. 기존 콘텐츠/건의/공지/리뷰 업무 파일·팀 공통 CSS/DB XML 유지.
- 취소는 ADMIN_POINT_* 5개 명시적 계약이 있어야 실행된다. 원지급·회원 행 잠금, revision/중복 취소/잔액·거래 합계, 연결 취소 INSERT와 기대 잔액 조건 UPDATE의 단일 트랜잭션, 서버 처리자/사유/시각을 구현했다. 자유 지급/차감은 차단한다. 최신 음수 방지 지시가 예전 음수 허용 취소 명세보다 우선함을 기록했다.
- 기존 36+포인트 15=51개 테스트 PASS, 실패/오류 0. 정책/입력/CSRF/바인딩·19자리 금액·검색/기간/스코프·인증/권한 회수·미설정 차단·취소 재시도/동시성·잔액 부족·실제 SQL 이후 rollback 검증. Java 11 package PASS. 이후 CSS/자산 URL만 재포장했다.
- Jasper 38 PASS, 실제 Oracle SELECT 82+PARSE_ONLY 18=100 PASS(포인트 28 포함), HTTP 56 PASS(포인트 18 포함), 두 Tomcat 로그 오류 0. 공유 DML/DDL 없음. 운영 WAR 테스트/H2/JUnit/fixture 제외, 자산 해시 불일치 0.
- Chrome 정책 1/2 선택·원인 검색·회원 잔액/거래 합계·취소 모달/Escape/읽기 전용 저장 비활성 확인. 최종 sidebar232/topbar60/가로 넘침 없음/콘솔 오류 없음. target-admin/screenshots/point-settings.png, point-management.png에 저장했고 서버/도구를 유지했다.
- 코드 커밋 b33be83c3c9e5f9983fe8a0dfe846ffa1da3972f. admin-points.md 및 CLAUDE/인수인계/리뷰/검증 JSON/팀 문구를 갱신한다. 이전 0206a7e 병합 전 기록은 이력으로 구분한다. 실제 로그인·격리 Oracle 변경·미정 사용/정책 이력은 BLOCKED/NOT TESTED다. 팀 승인 전 dev 병합 보류, Draft PR #1을 갱신한다.

## 중단 상태 복구·확정 팀 리뷰 반영 (2026-11-03)

- 기존 worktree/feature/admin-dohyun을 보존해 e24a5c4 로컬/원격 일치·미커밋 없음에서 재개했다. PR #1 Open/Draft/미병합, origin/dev 1597ff1 포함을 확인했다. 원본/다른 checkout/worktree 삭제·재작성·강제 변경 없음.
- GitHub yohan-02 실제 댓글 #issuecomment-6572525310의 세 요청을 확인했다. 스캔 분리/트랜잭션/@Mapper/DB 환경변수 승인은 보존하며 dev 병합 승인은 아니다. 로그인 세션 키는 담당자 추후 통보 예정으로 차단 유지.
- 이전 b33be83 포인트 기능을 재작성하지 않았다. 원지급 전액 취소만 음수 허용으로 수정(fb14ecb). 부족한 300P에서 지급 1,000P 취소 → -700P. 일반 사용·임의 지급/차감으로 확대하지 않는다. GRANT_REVERSAL 명시 모드이며 코드/ID/인증 미설정은 차단한다.
- 기존 정책에 새 회귀 21개 실행 시 실패3/오류3을 재현한 뒤 수정 후 21개 및 전체57개 실패/오류0으로 통과했다. 기존 51개/음수 거부 기록은 과거 이력이며 현재 지침이 아니다.
- 관리자 전용 head/footer를 admin/inc로 100% 이동(bf9842d)하고 모든 관리자 참조를 갱신했다. 팀 메인/header/CSS 및 승인 XML 유지. 루트 CLAUDE를 docs/CLAUDE.md로 내용 보존 이동해 현재 참조를 수정했다. 후속 Claude는 해당 문서를 명시적으로 읽어야 하며 자동 적용/루트 지침 재생성을 가정하지 않는다.
- 현재 코드 Java11 Maven package57/Jasper38/실제Oracle82SELECT+18PARSE/HTTP56 PASS. 잔액 NUMBER19·음수 금지 CHECK 없음/UNIQUE 확인. 공유 DML/DDL 없음. 증분 WAR의 이전 JSP 생성 잔재2개만 검증 후 제거해 최종 WAR 재포장. fixture/H2/JUnit 등 운영 제외.
- 자체8095/8096만 PID/base 검사 후 새 코드로 재배포했고 시작/로그오류0 확인. 첫 index10초 준비 실패는 준비조회200 후 HTTP56 재실행 PASS. Windows PowerShell5 UTF8파싱 실패는 문서 기준 PowerShell7 실행으로 해결.
- Chrome 정책 선택/설정폼/회원/검색/음수 안내·취소 모달/Escape/비활성 저장을 확인했다. 디자인 원본 해시 동일, 소스 CSS/JS/모바일 변경 없음. 상세 증거/경계는 admin-recovery-20261103.md와 admin-validation.json.
- BLOCKED: 실제 관리자 로그인/미확정 코드·번호/격리 Oracle 변경 E2E. NOT TESTED: 새 PC/OS, 타 담당자 전체 E2E, GitHub CI·병합 후 테스트. dev 직접 Commit/Push/Ready/Merge 없음.
- 코드 fb14ecb/bf9842d 및 문서 이동 ca3acd9 Commit/Push 완료. 로컬/원격 head 일치와 필수 문서5개 GitHub blob 일치 확인. PR #1 제목/본문 갱신·담당자 재리뷰 요청 완료(#issuecomment-6591827906). 마지막 완료 체크포인트 문서 커밋은 PR head에서 확인한다. 작업 트리/원격/PR를 최종 재확인 후 종료하며 다음은 담당자 리뷰/실제 계약 연결이다. 팀 승인 전 dev 병합 보류. 자동 재실행 환경을 가정하지 않는다.

## 팀원 확인 내용 문서 반영 (2026-11-03)

- 시작 시 feature/admin-dohyun 로컬/원격 10467ea 일치·미커밋 없음. fetch 후 origin/dev 1597ff1이며 다른 팀원 브랜치는 병합하지 않았다.
- PR #1의 yohan-02 실제 후속 댓글 #issuecomment-6592085590 확인: 검토 head10467ea의 세 수정 완료·미확정 계약 차단·Oracle 검증 경계에 동의. 추가 코드 수정 요청 없음. **병합 승인은 아니며 Open/Draft·dev 병합 보류 유지.**
- 팀원은 코드/문서만 읽었고 테스트를 직접 돌리지 않았다. 기존 57/JSP38/Oracle100/HTTP56은 개발자 실행 보고이며 팀원 독립 재실행이나 이번 문서 반영의 새 PASS가 아니다. 실제 로그인·격리 Oracle 쓰기 E2E는 계속 BLOCKED다.
- 세션 키/타입은 로그인 담당자의 후속 통보, 관리자 역할·건의/포인트 코드·공지/답변/포인트 번호는 팀 확정 후 설정한다. 코드/환경변수/DB 및 인증 차단 변경 없음.
- 인수인계·docs/CLAUDE.md·자체 리뷰·복구/검증 기록·시작 문구 등 문서7개에 실제 확인 댓글과 위 구분을 기록했다. 문서 링크 오류0/JSON 해석/문서만 변경된 범위를 확인했으며 애플리케이션과 인증·DB 설정은 10467ea와 동일하다. 이번 문서 커밋의 원격 반영 결과와 PR 설명·Open/Draft·미병합 상태는 PR head/최종 전달 결과로 확인한다. 다음은 실제 계약 통보 또는 새 리뷰이며 자동 재실행을 가정하지 않는다.

## 리뷰 숨김·복구와 업체 요청 승인·반려 (2026-11-03)

- e322534 로컬/원격 일치·깨끗함에서 재개. origin/dev1597ff1 포함, PR1 Open/Draft·미병합 확인. ZIP 작업은 재개하지 않았다.
- F-26-01~05/F-30-02·DML·실제 Oracle 컬럼/기본값/제약/트리거를 대조했다. 요청 종류/승인·반려 값은 미확정, 저장형 평점 없음. 공개 소비자 계약 확인 전 기본 차단을 유지한다.
- 코드 d87d4f22a9f88f69bcbe008e44f9a67e8478f083 커밋: 상태 변경/요청 처리 API·Service/Mapper/모델/JSP모달/공개 COUNT·AVG·직접조회 쿼리, 사유BYTE검사/서버처리자, 요청→업체관계→리뷰 잠금·두 revision/시설일치·중복차단/단일트랜잭션 구현. 포인트/원문/점수 불변.
- 신규16/전체73 테스트0실패·오류 PASS. Jasper38, 실제Oracle84SELECT+24PARSE108, HTTP62·최신2Tomcat로그오류0, WAR 테스트산출물 제외/자산Check0. 초기 Oracle 도구 Java인자 파싱 실패는 인용해 재실행했다. 공유 DML/DDL 없음.
- Chrome 숨김/승인/반려 모달·비활성 제출·BYTE안내·Escape/초점복귀·원문이스케이프·콘솔오류0/가로넘침없음. Git 제외 증거 target-admin/review-moderation-*.log/png. 원본HTML 해시동일, CSS/JS/공통XML·다른 업무 불변.
- ADMIN_REVIEW_PUBLIC_READ_MODE/REQUEST_APPROVED_STATUS/REQUEST_REJECTED_STATUS/REQUEST_TYPES는 운영 기본값 없음. 세션/role 등 기존 차단 유지. 실제 로그인·일반 소비자/격리Oracle쓰기E2E BLOCKED. 팀원10467ea 확인은 새 코드 승인 아님. Draft/dev보류 유지.
- 인수인계/지침/리뷰/검증JSON/시작문구/README 갱신. 코드·문서를 개인 브랜치 Push 후 PR설명과 원격 head·필수문서 blob·미병합 상태를 확인한다. 최종 문서커밋은 PR head로 확인하며 다음은 실제 계약/새 리뷰다.

## 서비스 관리자 홈 집계 연결 (2026-11-03)

- 2b3380c 로컬/원격 일치·깨끗함에서 재개, origin/dev1597ff1·PR1 Open/Draft/미병합 확인. 요구사항F39·실제Oracle 7테이블 컬럼/제약/코드·수집이력 부재를 읽기전용 대조했다.
- 코드 6074ac32779682f9a23e74994e7a17c5ca96c0fd 커밋: 승인/회수 시각 기록6개월/6주, 오늘공개채팅·전체제보/28일168셀, 금액부호별 포인트 변동·원거래연결음수, API원본연결 시설 등록 집계. 같은 DB기준시각·미래제외, GET월/주·표·전용CSS. 기존원본/공통설정/타업무·인증/쓰기 차단 유지.
- 의미미확정인 주차부분만료·GPS/인정/종류별집계·수집/정제작업·자동지급/한도는 대기. 새 지표를 고유계정/혼잡도성공/수집실행으로 표시하지 않는다.
- 최초진단의 process_status 오류는 analysis_status로 수정. 최초미리보기H2 TIMESTAMP-UNKNOWN/HTTP500은 테스트날짜 바인딩+기동회귀로 수정. 전체88(신규15)0실패·오류/package PASS; Jasper38/Oracle88SELECT+24PARSE112/HTTP68 PASS. 첫실패 로그 보존, 최신로그0. 공유 DML/DDL 없음.
- 8095는 최종WAR와 모든파일해시 일치로재사용,8096만재기동. Chrome월/주·표·새로고침기간유지·168셀·대기/원본연결 표시·넘침없음/콘솔0. 증거 target-admin/dashboard-*.log/png. 원본해시동일, WAR테스트제외·자산Check0.
- 새홈집계 문서와 지침/인수인계/리뷰/검증JSON/시작문구/README 갱신. 개인브랜치 코드·문서Push/PR설명갱신 후 원격head/문서blob/Draft미병합을 확인한다. 최종문서커밋은 PRhead를 기준으로 확인한다. 다음은 실제계약/팀리뷰이며 dev직접변경·Ready·Merge는 하지 않는다.

## 2026-11-03 — 담당 6개 메뉴 전체 리뷰와 회귀

- 시작9b7b035, 코드 6a1c6c5fa40a47df22daa36d8633c8d4cacff8e8. 전체 요청 범위의 권한/SQL·트랜잭션/DTO·revision/JSP·메뉴 연결 검토 후 오류 복귀 문맥·유니코드 검증 두 문제를 재현·수정했다. 기존 기능·원지급 음수 취소·관리자inc/docs지침 이동 유지.
- RED 신규7중4실패 → GREEN 전체95/실패오류0; JSP38, Oracle88SELECT+24PARSE(공유DML/DDL없음), HTTP86 PASS. 새WAR로 자체8095/8096만 재배포했고 다른 서버/IDE는 중지하지 않았다. 최신실행로그오류0/Chrome6메뉴·모달/오류복귀·저장차단 확인. CI·새PC·타담당자전체E2E·실제Oracle쓰기는 PASS로 보고하지 않는다.
- 상세 docs/admin-six-menu-review.md, 최신기계기록 docs/admin-validation.json. 메뉴별남은기능·15개설정키·DB쓰기/공개소비 정책을 인수인계에 연결했다. 원본·공통CSS/JS/XML·의존성·다른팀업무 변경 없음. GitHub 연결플러그인404는 기존GCM REST로 대체했고 비밀값은 출력/저장하지 않았다.
- PR #1 Open/Draft·미병합, dev승인없음·병합보류. 개인브랜치만 Commit/Push하며 이번 요청 이후 새기능은 임의시작하지 않는다.

## 2026-11-03 — 번호 생성기 연결 경계 보강

- 사용자 이어서 작업 요청. fetch후9f8a9b2일치/깨끗함, PR1Open/Draft·새댓글/리뷰없음·dev1597ff1동일. 미확정계약이 없어진 것으로 간주하지 않았다.
- 코드 b5c746a505f7234312aadd69648c148192610f2c: 공지·답변양수ID검증/답변PK최대3회시도, 부모잠금·동일트랜잭션유지. 새8개RED4실패/1오류→GREEN전체103/실패오류0. 원본/공통/다른업무/UI/SQL/스키마/운영설정은 보존했다.
- Java11package/JSP38/Oracle88SELECT+24PARSE112/HTTP86 PASS. 번호메타데이터2조회별도, 공유쓰기없음. 자체8095/8096새WAR기동·로그오류0·WAR동일/테스트제외·Chrome공지/건의읽기전용확인. 실제Oracle쓰기·로그인E2E는BLOCKED다.
- docs/admin-generated-id-safety.md 및 인수인계·검증JSON 갱신. PR1Draft·dev병합보류 유지. 현재값이 없는 역할/건의·리뷰·거래코드/번호·답변·쓰기정책을 자동활성화하지 않는다.

## 2026-11-03 — 세션 만료 처리와 비공개 건의 확인

- 사용자6메뉴독립수정계속요청. 시작79edc8f/원격일치·깨끗함·새팀리뷰/확정계약없음. 코드 e4977bcc7a405196f928cb480b35c11d13e90df8: 세션API만료401/가드통과후요청속성·제출토큰보호 유지. 사용자 비공개조회 질문은 실제URL/코드/브라우저로 관리자열람가능 확인 후 회귀에 추가했다.
- 테스트준비컴파일오류1별도보존후 RED10중5실패/2오류→전체113PASS. JSP38·Oracle88SELECT/24PARSE·HTTP88/실패오류0, 자체8095/8096재배포·로그오류0·WAR동일/테스트제외, Chrome비공개원문표시/답변비활성 확인. 공유쓰기·팀로그인/공통·SQL/UI수정없음.
- docs/admin-session-lifecycle.md/검증JSON·인수인계/PR갱신. 실제세션/역할·업무코드·번호·쓰기 계약차단·Draft·dev병합보류 유지. 새기능이나운영권한을 임의활성화하지 않았다.

## 2026-11-03 — 관리자 헤더 로그아웃 준비

- 시작1b03b25/원격일치·깨끗함·PR Open/Draft. 코드 929e59ca46d9eba66e6ab9b1b05729c9dac8a444: 공통헤더로그아웃·연동대기버튼 native disabled/typebutton/aria설명, URL/폼/핸들러없음. 실제공통로그아웃계약미확정으로 인증해제/임시API는구현하지않았다.
- Java11package/113·JSP38·HTTP88(헤더68) PASS. PC6메뉴 비활성·겹침/넘침없음/콘솔0. 자체서버새WAR기동·최신로그0·배포동일·원본/팀공통/CSS/JS/Java업무/SQL보존. Oracle미재실행을직전e4977bc의112PASS와구분했다.
- docs/admin-logout-integration.md와 인수인계·검증JSON갱신. 실제공통URL/메서드/CSRF·세션/SecurityContext·쿠키/이동정보확정후 연결·검증필요. 계약차단·Draft·dev병합보류 유지.

## 2026-11-03 — 사용자 첨부 형식의 계정 드롭다운

- 시작b571213/개인원격동일·깨끗함. 사용자요청을계정팝업형식으로정정해 원본JSON의menu/main.css를읽고 원본보존적용. 코드 92463da1dc685b607d13962c47ff31ab80a7c107. 트리거활성·5항목/로그아웃미연결차단/별도서비스화면보기유지.
- 새CSS관리자scope/admin.js disclosure·16JSP자산참조·검증도구만변경,113/JSP38/Node구문/HTTP89(헤더68)PASS. Chrome6메뉴220px팝업·열닫기/키보드/바깥클릭/Tab/새로고침·콘솔0. 새WAR자체서버/로그0·배포동일·원본/팀공통보존.
- docs/admin-logout-integration.md를최종구조/미정계약으로갱신. Oracle은이번미재실행이며실제계정/로그아웃·인증·쓰기BLOCKED·Draft·dev병합보류 유지. 새회원URL/인증값을추측하거나타담당기능을수정하지않았다.

## 최신 dev 설정 통합 재검증 (2026-11-03, 37638f8)

- 최종 fetch에서 origin/dev가1597ff1에서 **fa103ca4f9fc993b9cce0d17a971e868cc014bb0**로 갱신됨을 확인했다. 변경 파일은 src/main/resources/config/mybatis-config.xml 한 개이며 팀원이 mapUnderscoreToCamelCase=true를 추가했다. 개인 브랜치에는 같은 값이 이미 있어 XML 서식만 충돌했다.
- 개인 브랜치에서 dev를 통합한 **37638f86b6124aaa6435dec7c0327997f4cd9d1e**에서 해당 파일을 origin/dev와 동일한 Git blob으로 보존했다. 설정은 한 번만 true로 존재한다. 다른 팀원의 코드를 덮어쓰거나 dev에 관리자 기능을 병합한 작업이 아니다.
- 이 통합 결과에서 Java11 Maven package **113개/실패·오류·skip0**, 공유 Oracle **SELECT88+PARSE_ONLY24**, 자체 Tomcat9의 **HTTP89건/헤더68검증**, 배포WAR=빌드해시·최신 오류로그0을 다시 확인했다. HTTP 검증을 감싼 셸의 남은 LASTEXITCODE를 실패로 오독한 기록은 실제 요청 실패와 구분했다. 개별89건 모두PASS/FAIL0임을 로그에서 재확인했다.
- UI 소스는92463da와 같으므로 해당 코드에서 실행한 Jasper38/Node 구문/Chrome6메뉴·키보드/기존 리뷰 모달 검증 결과를 유지한다. 원본 HTML·팀 메인/공통자산6개 및 최신 MyBatis 파일은 보존했다.
- 실제 관리자 로그인·공통 로그아웃·회원 메뉴 이동과 격리 Oracle 쓰기 E2E는 **BLOCKED**다. 공유 DML/DDL은 실행하지 않았다. 다른 팀원의 전체 사용자 흐름·새 PC·GitHub CI·병합 후 검증은 **NOT TESTED**다. 최신 dev 변경과 관리자6메뉴 영향 검토를 전체 서비스 E2E 완료로 확대 해석하지 않는다.
- 계약 미확정 항목은 서버 접근 차단/계정 항목 disabled를 유지한다. PR #1 Open/Draft·팀 승인 전 dev 병합 보류다. 문서 포함 최종 개인 브랜치 head는 원격/PR에서 확인한다.

## 관리자 계정 메뉴 범위 정리 (2026-11-03, 664a712)

- 사용자 요청으로 관리자 계정 팝업에서 내 정보·내 활동·내 포인트·업체 신청·회원탈퇴를 제거했다. 관리자 표시·로그아웃만 유지하며 제거 항목을 연동 대기로 재추가하지 않는다. 실제 회원 모듈/사이드바 메뉴는 변경하지 않았다. 로그아웃은 공통 계약 확정 전 native disabled이고 URL/폼/임시API가 없다.
- 코드 `664a712ffb49d0bb8104c66bfc4aca99b8bda7e0`. 관리자header/CSS·head의 CSS 캐시 버전만 수정하고 중복 구분선을 제거했다. HTTP 도구는 관리자HTML68응답에서 계정 동작이 비활성 로그아웃1개뿐인지 검사한다. JS/Java/SQL·인증/공통 설정은 변경하지 않았다.
- 새 Maven113/실패·오류·skip0, Jasper38/오류0, HTTP89/FAIL0, Chrome6메뉴·클릭/Enter/Escape초점복귀/외부클릭/Tab/새로고침·가로넘침없음·콘솔warn/error0 PASS. 새WAR배포동일·Tomcat오류0·자산Check0·팀7파일/원본HTML 동일. 증거는 Git제외 target-admin/admin-account-cleanup-*와 admin-account-minimal.png다.
- Oracle은 이번 SQL미변경으로 미재실행(NOT TESTED)이며 직전37638f8의88SELECT/24PARSE PASS는 이력이다. 실제 로그인/로그아웃·격리 Oracle 쓰기는BLOCKED, 새PC/CI/다른 담당자 전체E2E는NOT TESTED다. 미확정 계약 차단·Open/Draft·팀 승인 전 dev 병합 보류를 유지한다.

## 2026-11-04 — 합의된 인증 계약과 로그인 전 포인트 검증

- 시작 c8f89bc, origin/dev fa103ca 유지. 기존 tracked target/classes/config/mybatis-config.xml 로컬 변경은 보존·Commit 제외한다. 검증 코드 `6803041fee3221a19450e7666260dc207cf53639`이며 서비스/JSP/JS/Mapper 변경은 없다.
- memberId(Long), 화면용auth, 역할1(일반회원 권한행 없음)/2(음식점)/3(주차장)/4(서비스관리자) 합의 완료를 기록했다. 세션/역할 하드코딩 기본값과 가상 관리자 없이 실제 로그인·seed_staff 수정·공통 로그아웃 완료를 기다린다. 역할2/3을 사용한 관리자 하드코딩은 없다.
- 실제 Controller/Service/Mapper·격리 H2/MockMvc의 신규5개 회귀: Long+role4 정책조회/CSRF저장·서버actor, 잘못된타입/auth표시값 거부, 역할2/3/과거테스트역할 거부, 역할회수 후 열린폼403·무변경, 환경변수없음503. 전체 Maven118/실패·오류·skip0 PASS.
- 사용자 승인된 공유 Oracle에서 기존 PointMapper로 실제 INSERT/UPDATE12검증 PASS. 정책수정/audit/종류·기간보존, 19자리금액·음수정책제약, 잔액/원장, 전액취소-700P/원거래·audit보존, 원거래/request_key UNIQUE, 기대잔액불일치UPDATE0, 실제DML후rollback, 타연결미노출·최종검증행0을 확인했다. --rollback-only 미지정은접속전종료2. 전용test_admin_ 행은비활성/차단회원이며권한행은생성하지않았다.
- commit·DDL·시퀀스소비·기존임시계정수정 없음. 회원/로그인 담당자의 시퀀스·UNIQUE·임시계정변경과 중복 실행하지 않는다. 실제로그인/공통로그아웃·Oracle서비스전체흐름 BLOCKED, Oraclecommit/다중세션경합·CI/다른PC NOT TESTED. 기존JSP38/HTTP89/Oracle조회112는이력이다. [재현/계약/증거](admin-auth-point-verification.md).

## 2026-11-04 — 합의된 관리자 시퀀스3개 연결 완료

- 구현 `b40594945390eeaef1880272f02ef8b9ff6d1d40`. seq_service_notice/seq_suggestion_reply/seq_point_transaction을 각 Mapper의 정적 NEXTVAL과 공통 SequenceNoticeIdGenerator로 연결했다. 환경변수 모드 SEQUENCE를 명시하며 실패 시 임의 번호로 대체하지 않는다. 기본 인증/번호 설정·DDL·제약/계정 변경은 없다.
- 신규8개 H2 서비스 회귀를 추가해 전체126/실패·오류·skip0 PASS. 각기 다른 시퀀스 사용/서버actor, 재전송 추가소비없음, PK충돌재시도, 실패후행/잔액rollback과시퀀스비복구, 미확정답변/취소정책차단을 확인했다. 기존 공지 테스트Stub의 새 Mapper 메서드 누락으로 첫 compile 실패 후 보완했으며 최종 전체 package PASS다.
- Oracle SELECT88/PARSE27 PASS. NEXTVAL은 읽기 전용 도구에서 PARSE_ONLY로 처리한다. 실제 Oracle에서 포인트1개·공지1개·답변1개의 양수/미사용 번호를 발급해 총3개 소비했다. 테이블 행 생성/commit·시퀀스 생성/초기화·제약 변경은 없다. 별도 포인트 rollback-only12건/최종검증행0도 확인했다.
- JSP38/HTTP89·헤더68 PASS. 첫 cold-start 요청60초 지연은 준비후재요청200/전체PASS로 확인했다. 최신WAR배포동일/오류로그0·팀7파일/원본HTML/자산Check보존·테스트/이전생성기클래스WAR제외. 이전 생성기 .class만 확인해 제거 후 재포장한 단계는skipTests였고126PASS는 그 전 전체테스트실행결과다.
- seed_staff 역할4는반영됐으나 BCrypt/실제로그인·공통로그아웃은대기다. 업무코드/답변·공개소비·취소정책의미확정차단·Open/Draft·dev병합보류유지. Oracle실서비스전체흐름/commit·다중세션경합/새PC/CI는미검증. [설정/재현/증거](admin-sequence-integration.md).

## 2026-11-04 — 공지·건의 Oracle rollback 쓰기 검증

- 도구 `9a44dd3e92dfb000bacfa1da015e382148c09fa7`. 서비스/Mapper/JSP/인증/정책 기본값은변경없음, 서비스 소스b405949 유지. 기존 tracked target/classes/config/mybatis-config.xml 로컬 변경은보존·Commit제외한다.
- 실제 Oracle PK/FK/컬럼과 활성트리거없음을 확인하고 test_admin_ 전용 비활성/차단 회원·공지·건의·답변만 생성했다. 새 도구는 --rollback-only 미지정 시접속전종료2, 한JDBC트랜잭션·finally명시적rollback·새연결검증행0을 확인한다. auth/기존계정·시퀀스·제약조건은건드리지않았다.
- Oracle17건 PASS:공지CLOB/audit/검색·수정·revision409·201BYTE제목12899·숨김/복구·미존재0행·원복, 비공개건의필터/종류범위·답변CLOB/audit/상태·reply PK00001·외래키02291·공지와답변다중Mapper rollback·타연결미노출·최종행0. 예상제약오류는정상검증이며 최종FAIL0이다.
- Maven test126/실패·오류·skip0 재실행PASS. Oracle17은별도항목이며JUnit수에합산하지않는다. 기존JSP38/HTTP89/전체Oracle조회88·PARSE27/포인트12/시퀀스번호3소비는b405949이력으로이번미재실행. 새번호소비0·commit/DDL/권한수정0·기존서버재시작없음.
- Mapper저장/필터와JDBC rollback 범위이며실제인증·Spring서비스Oracle전체흐름·다중세션동시성/commit은미검증이다. SINGLE_ACTIVE/답변추가·수정·삭제정책을확정하거나활성화하지않았다. 실제로그인/공통로그아웃·미확정계약차단·Open/Draft·dev병합보류유지. [재현/범위/증거](admin-notice-inquiry-oracle-writes.md).

## 2026-11-04 — 리뷰·업체 요청 Oracle rollback 쓰기 검증

- 시작 head015717a, 검증 도구 `0422ab2070c03978724145508029fb4b8186db62`, 실제 서비스 소스b405949 유지. 기존 tracked target/classes/config/mybatis-config.xml 변경은 보존·Commit 제외한다. Controller/Service/Mapper/JSP/CSS/JS·공통 설정·인증/정책 기본값은 변경하지 않았다.
- 실제 Oracle 컬럼/PK/UNIQUE/FK/CHECK와 활성 트리거 없음을 확인했다. test_admin_ 전용 비활성/차단 회원4·시설2·업체 연결1·리뷰4·요청5를 한 JDBC 트랜잭션에 만들고 finally rollback·새 연결 검증행0을 확인했다. 기존 임시 계정·tblAuth·포인트 원장·시퀀스/제약조건·DDL/commit 변경은 없다. 인수 없이는 접속 전 종료2다.
- Oracle26건 PASS: CLOB/작성자·검색/필터, 비활성/다른 시설 평점 제외, 숨김/복구·공개 직접 상세/평점·원문/audit·500BYTE와501오류·revision409, 빈 집계 AVG NULL, 비활성/미존재0행, 요청/업체 단일 테이블 잠금·대기 검색, 승인 리뷰/요청 동시 변경·반려 리뷰 보존·중복/비활성/기처리시각 거부, 1000BYTE/1002오류·처리 필터·PK00001/FK02291·공통 rollback·잔액/권한 무변경·타연결미노출·최종행0. 예상 제약 오류는 정상 검증이며 최종FAIL0이다.
- Maven test126/실패·오류·skip0 재실행PASS. 리뷰 서비스/MockMvc16개를 포함하며 Oracle26건은 JUnit 수에 합산하지 않는다. 기존 공지/건의17·포인트12·JSP38/HTTP89·Oracle SELECT88/PARSE27·시퀀스3개 발급은 이력으로 이번 미재실행이다. 서비스 소스가 같아 서버를 재시작/종료하지 않았다.
- SQL_CHECK_APPROVED/SQL_CHECK_REJECTED·test_admin_ 종류는 미커밋 검증용이며 운영 계약/환경변수에 넣지 않았다. 실제 관리자 인증·Spring 서비스 Oracle 전체 쓰기 흐름은 BLOCKED, Oracle commit/다중 세션 경합·실제 공개 소비자/다른PC/CI는 NOT TESTED다. 미확정 공개 소비자/업체 요청 상태·종류 차단·Open/Draft·팀 승인 전 dev 병합 보류를 유지한다. [재현/범위/증거](admin-review-oracle-writes.md).

## 2026-11-04 — 로그인·로그아웃 계약 수신과 최종 통합 검증 준비

- 시작 head `9e48fcff2d85a29ad91ff90111f20cb10ecc9a1b`, origin/dev fa103ca, 로그인 담당자 커밋 `96d8ed615177c7ad711806d4a5cb47fe0f305133`를 fetch/읽기로 확인했다. 로그인 커밋은 현재 관리자/dev에 포함되지 않았고 담당자의 최종 통합본을 기다린다. 팀원 브랜치 병합·운영 소스/헤더/서버/DB 변경은 하지 않았다.
- memberId(Long)/화면용auth/역할4, GET /auth/login·POST /auth/login(id,pw,back), GET/POST /auth/logout·공통 토큰 없음·세션 무효화·/map 이동을 기록했다. seed_staff 역할/비밀번호 수정 완료와 test_kim 시험은 담당자 보고이고 seed_staff 직접 시험은 미실행이다. 정확한 아이디(seed_staff/seed-staff)는 확인 대기이며 비밀번호/해시/쿠키를 기록하지 않는다.
- [통합 검증 체크리스트](handoff/admin-auth-integration-checklist.md)에 최종 브랜치/커밋·안전한 Git 비교/충돌 확인, 환경변수/Maven/Tomcat/URL, Mapper 경로, 6메뉴·실제 권한/자체 CSRF·로그아웃/재접근·플래시 새 익명 세션 검사를 준비했다. 기존89건 도구의503 기대값과 실제 인증401/403/200을 분리하고 헤더 연결/회귀는 공통 처리 검증 뒤 수행한다.
- 이번 PASS는 원격 계약/코드 대조와 문서 정적 검증이다. Maven126/리뷰 Oracle26·잔존0은 직전9e48fcf 기록이며 이번 미재실행이다. 실제 관리자 로그인·헤더 로그아웃·통합6메뉴/Oracle 쓰기 흐름은 BLOCKED/NOT TESTED로 유지한다. 기존 tracked target/classes/config/mybatis-config.xml은 보존·Commit 제외한다.
- DB 시퀀스/제약/기존 계정 중복 변경 없이 관리자 자체 CSRF·미확정 업무 계약 차단·비활성 로그아웃·PR #1 Open/Draft·팀 승인 전 dev 병합 보류를 유지한다.

## 2026-11-04 — 계정 아이디 확인 및 로그인 전 6메뉴 회귀

- 검증 시작 소스 `a9811002c862591bfef785fd3c862650b91010b0`, 서비스 소스b405949 그대로다. 사용자가 정확한 시험 아이디 seed_staff를 확인했고 비밀번호/해시/쿠키는 기록하지 않았다. 최종 통합 커밋은 대기이며 로그인 브랜치를 병합하거나 실제 계정으로 시험하지 않았다.
- 기존126개를 Maven test로 재실행해 실패·오류·skip0, Jasper38개/오류0, 기존Tomcat HTTP89건/실패0·헤더68, Node구문·자산버전0 PASS. 조회/입력 오류/권한·CSRF/세션·revision·중복·트랜잭션 회귀와 관련 Controller/Service/폼·JS를 검토했다. 추가 오류가 재현되지 않아 운영/팀 공통 소스는 변경하지 않았다.
- 팀 보호7파일·원본HTML해시·기존 tracked target/classes/config/mybatis-config.xml 변경을 보존했다. 기존 서버는 재시작/종료하지 않았고 Oracle 검증 도구/DDL/DML/시퀀스·제약/계정 변경은 실행하지 않았다. 이전 Oracle 리뷰26/공지17/포인트12·전체조회/번호발급은 이번 미재실행 이력이다.
- 실제 인증/로그아웃·통합6메뉴는BLOCKED, 브라우저 조작/Console·Oracle 전체쓰기/다중세션/commit·다른PC/CI/병합후검증은NOT TESTED다. 미확정 업무 계약·비활성 로그아웃·8096읽기전용·PR #1 Open/Draft·팀승인전dev병합보류를 유지한다. [재현/범위/증거](admin-prelogin-regression-20261104.md).

## 2026-11-04 Claude 중단 작업 인수: b3df995

2026-11-04 최신 인수 검증: 코드 `b3df995`, Claude 인수 기준 `17a017a`. 업체 승인·회수의 공통 행 잠금과 재조회로 동시 승인 오류를 수정했다. Maven **147개**, JSP **61개**, 실제 Oracle **SELECT137/PARSE73** PASS. 이번 Oracle DML·DDL·NEXTVAL은 없고 실제 Oracle 동시 쓰기는 NOT TESTED다. 8080 실제 서버에서 seed_staff 정상 로그인·담당 6메뉴 조회·헤더 POST 로그아웃·재접근 차단을 확인했다. 미확정 업무 계약 차단·Open/Draft·dev 병합 보류를 유지한다.

시설/회원/신청 공통 행 잠금 및 MyBatis 캐시 재조회로 P1 동시 승인 문제를 수정했고, 실제 Mapper 메서드 인자 타입으로 SQL 검사 도구의 17004 오탐을 해결했다. 수정 전 H2 신규 6개 중 3개 실패, 수정 후 6개 전부 PASS다. 기존 생성 파일 변경과 원본 디자인을 보존했다. [변경 파일·6개 테스트·Oracle 경계·후속 우선순위](admin-business-concurrency-20261104.md)를 따른다. 다른 팀원 브랜치나 dev는 수정/추가 병합하지 않았다.

## 2026-11-05 Claude Commit·Push 작업 인수

2026-11-05 최신 Commit·Push 인수 검증: 실행 코드 **b67d59d**. Claude가 사용량 제한에 멈추기 전 소스 Commit·Push는 이미 완료했으며 로컬과 실제 원격이 일치했다. 이번에 Java 11/Maven **166개**, JSP **62개**, HTTP **109건**, Oracle **SELECT147/PARSE87**, 변경 JS **4개** 구문 검사를 다시 통과했다. 추가 제품 소스·설정 변경이나 DB 쓰기·DDL·시퀀스 발급 없이 문서와 PR을 정리한다. PR #1 **Open/Draft**, dev 병합 보류를 유지한다.

새 제품 오류는 이번 검증에서 재현되지 않아 기존 사용자 UI 변경을 보존했고 문서만 보완한다. 생성 파일 변경과 기존 서버·공유 시험 데이터를 보존했다. [직접 재실행한 테스트/과거 Claude 실행/로컬 활성 정책의 구분](admin-commit-recovery-20261105.md)을 따른다.
