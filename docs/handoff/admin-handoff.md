# 서비스 관리자 인수인계

작성일: 2026-11-02 (Asia/Seoul). 기존 CLAUDE.md와 이 문서는 원격 개인 브랜치 및 확인한 로컬 프로젝트에서 발견되지 않아 현재 코드/실행 증거로 새로 작성했다. 존재하지 않던 이전 문서를 읽었다고 가정하지 않는다.

## Git과 작업 폴더

- 저장소: https://github.com/yohan-02/hankki-parking (Private)
- 계정: DOHYEON0330. GCM 브라우저 로그인 및 Git fetch/Push 정상. 연결 플러그인의 기존 404는 로컬 Git/REST로 대체했다.
- 개인 브랜치: feature/admin-dohyun. 기준 origin/dev: 24b09bcd8983d615523ed9fd25eaf51b93fc08f4.
- Draft PR #1: https://github.com/yohan-02/hankki-parking/pull/1. 팀 승인 전 병합 금지.
- 실제 작업 트리: C:/Users/user/Documents/ChatGPT/spring_project/.codex-tmp/hankki-admin-worktree. 원본 C:/요구사항_spring/hankki-parking 및 처음 작업 폴더의 미커밋 자료는 보존한다.
- 이번 재개 시 fetch 후 원격 개인 head는 caab82e였고 로컬과 같았다. 최신 배포 커밋은 git log/원격 head/PR에서 확인한다. 별도 신규 저장소를 만들지 않는다.
- 새로 관찰한 origin/feature/main-member-yohan은 지도 Controller/메인 JSP 변경만 포함했다. 다른 담당자 브랜치를 임의 병합하거나 로그인 계약으로 해석하지 않았다.

## 구현과 계약

단일 Spring MVC DispatcherServlet, 기존 JSP resolver와 /resources, 패키지 계층을 유지한다. 관리자 URL은 /admin/dashboard, /admin/notices, /admin/community, /admin/suggestions, /admin/reviews, /admin/reviews/requests다. 조회/검색/필터/페이지/상세, 공지 CRUD/공개 상태, 게시글·댓글 숨김/복구, 건의 공식 답변 코드, 실제 대시보드 집계와 7일 가입 차트가 있다. 리뷰 처리/평점과 미확정 집계는 비활성/연동 대기다.

인증은 ConfiguredSessionIdentity와 AdminAuthorization을 통한다. ADMIN_SESSION_MEMBER_ID_ATTRIBUTE, ADMIN_SERVICE_ROLE_ID, ADMIN_SUGGESTION_TYPE는 합의된 값만 설정한다. 기본값이 없다. 공지/답변 ID 및 답변 정책도 ADMIN_NOTICE_ID_MODE, ADMIN_REPLY_ID_MODE, ADMIN_SUGGESTION_REPLY_MODE가 미확정이면 쓰기를 차단한다. RANDOM_LONG/SINGLE_ACTIVE는 명시적 선택안이며 운영 기본값이 아니다. 실제 tblAuth는 auth_id/member_id/role_id이며 문서 DDL의 role_code와 다르다.

공통 설정 변경의 기존 범위, 변수별 계약 및 동시성 설명은 ../admin-integration.md를 읽는다. 다른 담당자의 로그인·보안 골격·CSS를 바꾸지 않는다. 서버 권한/CSRF 검사를 우회해서 화면을 열지 않는다.

## UI 원본

C:/요구사항_spring/hankki-all.html은 최우선 PC 디자인 원본이며 변경 금지다. SHA256은 bf795aeae890a8f5b1da25fc1c3cc5497d3b71c4a3e141b056ac75c060083711. 관리자 JSP와 전용 CSS/JS로 이식했다. iframe/가상 로그인/고정 예시 통계를 운영 코드에 넣지 않는다. 모바일 전용 개발은 하지 않는다. 자산 변경 후 tools/Update-AdminAssetVersions.ps1을 실행하고 -Check로 검사한다.

## 실행 환경과 명령

Java 11.0.32.1 / Maven wrapper 3.9.11 / Spring MVC 5.3.39 / Tomcat 9.0.122 / Oracle 21. JAVA_HOME 21인 시스템 설정은 그대로 두고 빌드 프로세스에서만 JDK 11을 사용한다.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-11.0.32.101-hotspot'
.\mvnw.cmd -Padmin-validation package
.\tools\Verify-AdminJsp.ps1
.\tools\Start-AdminServer.ps1 -NoBuild
.\tools\Start-AdminUiPreview.ps1
.\tools\Verify-AdminHttp.ps1
.\tools\Show-AdminRuntime.ps1 -Follow
```

HANKKI_DB_URL / HANKKI_DB_USERNAME / HANKKI_DB_PASSWORD는 승인된 로컬 실행 환경에만 설정한다. 비밀번호를 채팅·로그·Git에 넣지 않는다. Oracle 도구 Check-AdminDatabase.java / Check-AdminQueries.java도 같은 변수명을 사용한다. 공유 DB에는 SELECT 및 DBMS_SQL.PARSE만 수행했으며 테스트 데이터를 만들지 않았다. 실제 Oracle 문자셋 AL32UTF8, 공지 제목 200 BYTE/게시글 사유 500 BYTE를 확인해 서버 바이트 길이 검증에 반영했다.

## 실제 접속 URL과 GUI 상태

| URL | 확인한 상태 |
| --- | --- |
| http://127.0.0.1:8095/hankki/index | 실제 WAR/Oracle 조회 200. 팀 메인 페이지는 현재 초기 안내와 DB 시각 표시 |
| http://127.0.0.1:8095/hankki/admin/dashboard | 실제 서버, 세션 계약 미설정 안내 503. 권한 우회 없음 |
| http://127.0.0.1:8096/admin-fixture/admin/dashboard | 격리된 H2 테스트 데이터의 읽기 전용 JSP 미리보기 200 |
| 위 fixture 경로의 /admin/reviews, /admin/community, /admin/suggestions, /admin/notices, /admin/reviews/requests | 메뉴별 화면 200. 저장/상태 변경 요청 405 |

Chrome의 별도 개발 창에 8개 관련 탭을 모으고 대시보드를 표시했다. 기존 개인 탭은 유지했다. VS Code는 작업 트리와 AdminAuthorization.java/파일 탐색기/터미널 패널을 표시했으며 제한 모드를 유지했다. IDE 신뢰 승인은 자동 변경하지 않았다. Git 브랜치는 CLI로 확인했다.

기존 STS3는 C:/code/spring Workspace에 동일 작업 트리를 Hankki 프로젝트로 참조 Import했다(복사하지 않음). JavaSE-11/Maven Dependencies, Package Explorer/Servers/Console 뷰를 표시했다. 기존 app [hankki-parking main]은 다른 사본이므로 여기서 개발하지 않는다. 외부 Tomcat은 PowerShell 실행이며 STS Console에 연결된 프로세스는 없다. STS의 기존 VMware 서버를 시작해 중복 실행하지 않는다. 실제 로그는 별도 Show-AdminRuntime 콘솔을 사용한다. IDE가 생성한 target/ 추적 산출물은 소스 커밋에 포함하지 않는다.

Oracle SQL Developer를 시작 페이지로 열었다. GUI에서 임의 계정 전환/비밀번호 입력은 하지 않았다. 팀 DB 연결 검증은 승인된 설정을 사용한 JDBC 읽기 전용 검사로 완료했다. 실행한 개발 도구와 두 서버는 작업 종료 후 유지한다.

## 최신 검증과 리뷰

- PASS: Maven package / JUnit 33개, 실패/오류 0; 실제 XML 컨텍스트+기존 보안 필터와 /index 회귀 포함.
- PASS: 실제 Oracle SELECT 60건 + 변경/잠금 SQL 구문 검사 12건 = 72건. DML/DDL 실행 없음.
- PASS: Jasper JSP 클래스 27개, HTTP 32건, 테스트 전용 WAR 산출물 제외, Chrome 메뉴별 콘솔 경고/오류 없음.
- PASS: 최신 두 Tomcat 로그의 시작 완료 및 SEVERE/ERROR/스레드 예외 0건.
- 수정: Oracle BYTE 길이 불일치, 인증 오류의 거짓 DB 경고, 진단 변수명과 SQL 분기 검증 보완. 상세는 ../admin-self-review.md.
- 실패 이력: 수정 전 길이 검증 회귀 3건 실패를 재현했고 수정 후 통과. 재기동 직후 10초 HTTP 제한 실패는 준비 후 /index 200 및 전체 검사 통과로 확인했다.
- BLOCKED: 실제 관리자 로그인과 격리된 Oracle 변경 전체 흐름. 현재 PASS를 운영 인증/Oracle CRUD 성공으로 확대 해석하지 않는다.

## 다음 우선순위

1. fetch 및 Git status로 기존 변경을 보존하고 이 기록과 실제 소스/PR head를 대조한다. CLAUDE.md도 읽는다.
2. 로그인 담당자가 확정한 세션 키/실제 타입, 관리자 역할 번호, 건의 종류 코드로 어댑터를 연결한다. 미확정 중에는 차단을 유지한다.
3. 공지/답변 번호 및 답변 정책을 확정하고 격리된 Oracle에서 로그인·등록·수정·숨김·답변 전체 흐름을 검증한다.
4. 담당자와 리뷰 상태/평점·일반 사용자 숨김 조회 및 대시보드 집계를 연동한다. 공통 설정/다른 팀원 기능을 임의 수정하지 않는다.
5. 개인 브랜치 Commit/Push 및 Draft PR 검토를 계속한다. 팀원 리뷰·명시적 승인 전 dev에 병합하지 않는다.
