# 서비스 관리자 인수인계

2026-11-05 최신 Commit·Push 인수 검증: 실행 코드 **b67d59d**. Claude가 사용량 제한에 멈추기 전 소스 Commit·Push는 이미 완료했으며 로컬과 실제 원격이 일치했다. 이번에 Java 11/Maven **166개**, JSP **62개**, HTTP **109건**, Oracle **SELECT147/PARSE87**, 변경 JS **4개** 구문 검사를 다시 통과했다. 추가 제품 소스·설정 변경이나 DB 쓰기·DDL·시퀀스 발급 없이 문서와 PR을 정리한다. PR #1 **Open/Draft**, dev 병합 보류를 유지한다.

[이번 검증과 미재실행 경계](../admin-commit-recovery-20261105.md), [다음 작업](next-steps.md)을 읽는다. 실제 주소는 localhost:8080/hankki, 8096은 H2 읽기 전용이다. 기존 Restart는 일부 팀 확인 대기 정책을 명시적으로 활성화하므로 신규 PC에서 확정값으로 복사하지 않는다. 서버 코드 기본 차단과 로컬 실행 설정을 구분한다. 아래 실행 방법의 Java/Maven/Tomcat·DPAPI·원본 디자인 전달 절차는 유지한다.

## 이전 단계 기록 (당시 기준)

아래 날짜별 결과와 미시험/미통합 설명은 과거 상태이며 최신 상태는 위 보고서를 따른다.

2026-11-04 최신 인수 검증: 코드 `b3df995`, Claude 인수 기준 `17a017a`. 업체 승인·회수의 공통 행 잠금과 재조회로 동시 승인 오류를 수정했다. Maven **147개**, JSP **61개**, 실제 Oracle **SELECT137/PARSE73** PASS. 이번 Oracle DML·DDL·NEXTVAL은 없고 실제 Oracle 동시 쓰기는 NOT TESTED다. 8080 실제 서버에서 seed_staff 정상 로그인·담당 6메뉴 조회·헤더 POST 로그아웃·재접근 차단을 확인했다. 미확정 업무 계약 차단·Open/Draft·dev 병합 보류를 유지한다.

[이번 변경과 테스트 범위](../admin-business-concurrency-20261104.md). 실제 Oracle 쓰기/동시성·브라우저 업무 쓰기와 현재 조회/구문·H2 PASS를 구분한다. 확정된 세션 memberId(Long)·역할4·건의종류 SERVICE·공통 로그아웃은 연결됐고 업무별 미확정 정책은 계속 차단한다.

## 현재 PC와 다른 PC 실행

Spring Legacy MVC / Java 11 / Maven Wrapper(현재 3.9.11) / JSP / MyBatis / Oracle / Tomcat 9 구조를 유지한다. 이 PC는 Temurin 11.0.32.1, Tomcat 9.0.122이며 아래 경로는 다른 PC의 설치 경로로 바꾼다.

```powershell
# 깨끗한 체크아웃에서 실행한다. 미커밋 작업이 있으면 먼저 보존한다.
git fetch origin
git switch feature/admin-dohyun
git pull --ff-only origin feature/admin-dohyun
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-11.0.32.101-hotspot'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
.\mvnw.cmd -B -Padmin-validation package
.\tools\Verify-AdminJsp.ps1 -TomcatHome 'C:\dev\apache-tomcat-9.0.122'

# 이 PC는 기존 DPAPI 캐시 사용. 다른 PC 첫 실행은 URL/계정/암호를 비공개 입력한다.
. .\tools\AdminDbConfig.ps1
Set-AdminDbEnvironment
$env:ADMIN_SESSION_MEMBER_ID_ATTRIBUTE = 'memberId'
$env:ADMIN_SERVICE_ROLE_ID = '4'
$env:ADMIN_SUGGESTION_TYPE = 'SERVICE'
$env:ADMIN_NOTICE_ID_MODE = 'SEQUENCE'
$env:ADMIN_REPLY_ID_MODE = 'SEQUENCE'
$env:ADMIN_POINT_TRANSACTION_ID_MODE = 'SEQUENCE'
.\tools\Start-AdminServer.ps1 -Port 8080 -NoBuild -TomcatHome 'C:\dev\apache-tomcat-9.0.122'
Remove-Item Env:HANKKI_DB_PASSWORD -ErrorAction SilentlyContinue
```

실행 중인 동일 서버나 다른 8080 서버가 있으면 중복 실행하지 않는다. 교체할 때만 소유 PID/catalina.base 확인 후 `Start-AdminServer.ps1 -Stop`을 사용한다. 위 Start 명령은 이미 실행 중이면 의도적으로 거절한다. 접속 비밀번호·세션·토큰을 출력/커밋하지 않는다. `%LOCALAPPDATA%\Hankki\admin-db.clixml`은 이 PC 사용자 전용 DPAPI 저장이며 다른 PC에서 재사용할 수 없다. `Restart-AdminServer.ps1`은 기존 빌드/확장 WAR 정리와 접속 캐시 갱신을 포함하므로 진행 중 파일과 실행 인스턴스를 확인한 뒤 사용한다.

실제 로그인: `http://localhost:8080/hankki/auth/login`, 관리자 홈: `http://localhost:8080/hankki/admin/dashboard`. 8095는 이전 포트, 8096 `/admin-fixture/admin/dashboard`는 H2 읽기 전용이다. 카카오 지도 등록 origin은 localhost:8080 기준이다. 다른 PC의 DB 네트워크·서비스 이름·계정은 DB 담당자에게 안전한 경로로 받고, 시퀀스/UNIQUE를 중복 생성하지 않는다.

디자인 원본 `C:\요구사항_spring\hankki-all.html`은 Git 미포함이다. 현재 JSP 실행에는 필요 없지만 원본과 추가 시각 비교할 때는 팀 비공개 파일 전달이 필요하다. SHA256 `bf795aeae890a8f5b1da25fc1c3cc5497d3b71c4a3e141b056ac75c060083711`로 동일 파일을 확인하고 원본은 수정/삭제하지 않는다.

## 이전 단계 기록

아래 수치·포트·미통합/로그아웃 비활성 설명은 당시 이력이며 현재 상태는 위 최신 검증을 따른다.

2026-11-04 최신 [로그인 전 6메뉴 회귀](../admin-prelogin-regression-20261104.md)는 소스a981100에서 Maven126개/실패·오류·skip0·JSP38·HTTP89/헤더68·JS/자산 검사를 다시 통과했다. 추가 오류는 재현되지 않았고 운영 소스/서버/DB 정책은 변경하지 않았다. 시험 아이디는 seed_staff로 확인 완료이며 비밀번호는 기록하지 않는다. 실제 인증은 최종 통합 커밋·배포 대기다. 이전 Oracle26/17/12건은 이번 미재실행 이력이다. 미확정 업무 계약 차단·비활성 로그아웃·Open/Draft·dev 병합 보류를 유지한다.

최종 갱신: 2026-11-04 (Asia/Seoul). 기존 CLAUDE.md와 이 문서는 원격 개인 브랜치 및 확인한 로컬 프로젝트에서 발견되지 않아 현재 코드/실행 증거로 새로 작성했다. 존재하지 않던 이전 문서를 읽었다고 가정하지 않는다.

현재 서비스 소스는 **b40594945390eeaef1880272f02ef8b9ff6d1d40**, 직전 Oracle 검증 도구는 **0422ab2070c03978724145508029fb4b8186db62**다. 최신 문서 갱신은 로그인 담당자의96d8ed6 계약 수신과 [최종 통합 검증 준비](admin-auth-integration-checklist.md)다. 이번에는 문서만 수정하며 Maven/Oracle/HTTP/실제 인증을 재실행하지 않았다. 직전9e48fcf에 기록한 Maven126개·리뷰 Oracle26건/검증행0과 이전 공지/건의17·포인트12·JSP38/HTTP89·전체 Oracle 조회/시퀀스 발급은 이력이다. 현재 관리자/dev에 로그인 코드를 병합하지 않았고 헤더 로그아웃·미확정 업무 계약 차단·Open/Draft·dev 병합 보류를 유지한다.

**현재 병합 상태: 팀 승인 전 보류, PR #1 Open/Draft, 미병합.** [이전 병합 전 검증 기록](../admin-premerge-verification.md)은 90be7d4의 36개 테스트 시점 이력이며, 이후 포인트 코드/테스트가 추가됐다. 최신 검증 요약은 admin-validation.json과 admin-points.md를 따른다. 로컬 PASS를 팀 승인이나 GitHub CI 성공으로 간주하지 않는다. 공통 설정 영향·기존 DB 자격 증명 이력·보호 규칙 확인 필요사항도 유지한다.

## 로그인·로그아웃 계약 수신 (2026-11-04)

feature/main-member-yohan의 `96d8ed615177c7ad711806d4a5cb47fe0f305133`를 읽어 세션 memberId(Long)/auth(id/nickname/role/blocked), 역할4, GET /auth/login·POST /auth/login(id,pw,back), GET/POST /auth/logout·공통 CSRF 토큰 없음·세션 무효화·/map 이동을 확인했다. 담당자는 seed_staff 역할/비밀번호 수정 완료와 test_kim 시험을 보고했지만 seed_staff 시험은 직접 하지 않았다고 밝혔다. 비밀번호는 기록하지 않는다.

최종 통합본은 형준 담당자와 합친 뒤 전달할 예정이며 현재 관리자/dev에는 로그인 커밋이 포함되지 않았다. 시험 아이디는 seed_staff로 사용자 확인 완료이며 최종 브랜치/커밋과 배포만 기다린다. 로그인 구현 자체가 없다는 과거 설명은 해당 시점의 이력이며 현재 대기 사유는 **최종 통합·배포·실제 관리자 인증 검증**이다.

[통합 체크리스트](admin-auth-integration-checklist.md)에 Git 비교/충돌 검사, 환경변수·Maven/Tomcat·실제 URL, 6개 메뉴·권한/자체 CSRF·로그아웃/캐시·이전 인증 재접근 검사와 Mapper 경로 중복 주의를 정리했다. 기존 Verify-AdminHttp.ps1은 인증 미설정503을 기대하므로 설정된 통합 서버의401/403/200 시험과 분리한다. 실제 헤더 연결은 공통 처리 검증 후 진행하며 이번에는 계속 disabled다. DB 시퀀스·제약·계정/팀원 소스·기존 서버는 변경하지 않았다.

## 팀원 확인 결과 (2026-11-03, 검토 head 10467ea)

[yohan-02의 PR 확인 댓글](https://github.com/yohan-02/hankki-parking/pull/1#issuecomment-6592085590)을 GitHub에서 직접 확인했다. 팀원은 `10467eaedfa45505e7f6fa566008922e56b02fe3`의 코드와 문서를 읽고 아래 세 가지 수정을 확인했다.

1. 원지급 취소는 잔액이 부족해도 전액 취소해 음수를 허용한다. 일반 사용·임의 지급·차감 정책은 유지한다.
2. 관리자 head.jsp·footer.jsp는 admin/inc/로 이동했으며 이전 경로 참조가 없다.
3. 루트 CLAUDE.md는 docs/로 이동했다. 후속 개발자는 docs/CLAUDE.md를 명시적으로 읽는다.

팀원은 테스트를 직접 실행하지 않았으며 테스트 수치는 개발자가 보고한 결과로 확인했다. 기존 57개/JSP 38/Oracle SELECT 82·PARSE 18/HTTP 56 결과의 실행 주체·범위를 바꾸지 않는다. 이번 확인 반영은 문서만 변경하며 Maven·H2·Oracle·실행 테스트를 새로 수행한 결과가 아니다.

미확정 계약의 차단 상태 유지에 동의했다. 세션 키와 실제 타입은 로그인 담당자가 구현 후 통보한다. 관리자 role_id, 건의 inquiry_type, 포인트 거래 코드, 공지·답변·포인트 거래 번호 생성 방식은 팀이 정한 값만 사용한다. 합의되지 않은 값이나 fixture 계약을 운영에 넣지 않는다.

공유 Oracle에서는 조회·구문 검사만 했으며 H2 PASS를 실제 Oracle 쓰기 성공으로 보지 않는다는 경계에도 동의했다. 실제 로그인과 쓰기 전체 흐름은 계약 확정 후 승인된 격리 Oracle에서 검증한다.

**이 확인은 병합 승인이 아니다.** PR #1 Open/Draft와 dev 병합 보류를 유지한다. 추가 코드 수정 요청은 없으며 새 기능이나 인증 설정을 변경하지 않는다. 병합은 별도의 명시적 팀 승인·필수 검사/보호 규칙 확인 후 GitHub PR 절차로만 진행한다.

## Git과 작업 폴더

- 저장소: https://github.com/yohan-02/hankki-parking (Private)
- 계정: DOHYEON0330. GCM 브라우저 로그인 및 Git fetch/Push 정상. 연결 플러그인의 기존 404는 로컬 Git/REST로 대체했다.
- 개인 브랜치: feature/admin-dohyun. 최초 분기 기준은 24b09bc이며 현재 통합한 origin/dev는 **fa103ca4f9fc993b9cce0d17a971e868cc014bb0**다. 이전1597ff1 통합65a7c20 이후, 개인 브랜치의37638f8에서 최신 dev를 추가 통합했다. dev 자체에는 Commit/Push하지 않았다. 단일 MyBatis XML 서식 충돌은 팀 dev 파일을 바이트 그대로 채택해 해결했으며 mapUnderscoreToCamelCase=true를 유지한다.
- Draft PR #1: https://github.com/yohan-02/hankki-parking/pull/1. 팀 승인 전 병합 금지.
- 실제 작업 트리: C:/Users/user/Documents/ChatGPT/spring_project/.codex-tmp/hankki-admin-worktree. 원본 C:/요구사항_spring/hankki-parking 및 처음 작업 폴더의 미커밋 자료는 보존한다.
- 2026-11-03 복구 시 fetch 후 원격 개인 head는 e24a5c4였고 로컬과 같았으며 미커밋 변경은 없었다. 이전 cdc5c65/f42aa11은 과거 기록이다. 최신 문서 포함 커밋은 git log/원격 head/PR에서 확인한다. 별도 신규 저장소를 만들지 않는다.
- 최종 인수인계 검증 시작 시 로컬/원격 개인 head는 모두 f42aa111799b247268ef6af10e17129ea6d70907, 앞섬/뒤처짐은 0/0, 작업 트리는 깨끗했다. CLAUDE.md, 이 문서, docs/admin-self-review.md의 로컬/원격 Git blob도 각각 일치했다. 문서 보완 후 최신 문서 커밋은 원격 브랜치/PR head로 확인한다.
- 이전 리뷰에서 다른 담당자 브랜치의 지도 변경을 참고했으나 그 원격 브랜치도 계속 갱신된다. 과거 관찰을 현재 전체 기능/로그인 계약의 확정 근거로 사용하지 않는다. 이번 인수인계에서는 다른 담당자 브랜치를 병합하지 않고 현재 개인 브랜치와 origin/dev를 검사한다.

## 구현과 계약

단일 Spring MVC DispatcherServlet, 기존 JSP resolver와 /resources, 패키지 계층을 유지한다. 관리자 URL은 /admin/dashboard, /admin/notices, /admin/community, /admin/suggestions, /admin/reviews, /admin/reviews/requests다. 조회/검색/필터/페이지/상세, 공지 CRUD/공개 상태, 게시글·댓글 숨김/복구, 건의 공식 답변 코드, 실제 대시보드 집계와 7일 가입 차트가 있다. 리뷰 처리 API/SQL과 동적 공개 평점 조회는 구현했으나 실제 코드·공개 소비자 계약 미확정으로 변경 실행은 차단한다. 미확정 집계는 연동 대기다.

인증은 ConfiguredSessionIdentity와 AdminAuthorization을 통한다. 합의된 설정은 ADMIN_SESSION_MEMBER_ID_ATTRIBUTE=memberId(Java Long), ADMIN_SERVICE_ROLE_ID=4다. 실제 로그인/임시 관리자 수정 완료 후 환경변수로 연결하며 기본값·수동 세션을 추가하지 않는다. ADMIN_SUGGESTION_TYPE는 여전히 미확정이다. 공지/답변 ID 및 답변 정책도 ADMIN_NOTICE_ID_MODE, ADMIN_REPLY_ID_MODE, ADMIN_SUGGESTION_REPLY_MODE가 미확정이면 쓰기를 차단한다. 번호 생성은 합의된 기존 시퀀스를 쓰는 SEQUENCE 모드를 지원하며 기본값은 없다. RANDOM_LONG은 이전 선택/테스트 호환용이고 SINGLE_ACTIVE 답변 정책은 여전히 팀 확정 전 차단한다. 실제 tblAuth는 auth_id/member_id/role_id이며 문서 DDL의 role_code와 다르다.

공통 설정 변경의 기존 범위, 변수별 계약 및 동시성 설명은 ../admin-integration.md를 읽는다. 다른 담당자의 로그인·보안 골격·CSS를 바꾸지 않는다. 서버 권한/CSRF 검사를 우회해서 화면을 열지 않는다.

5d76082에서는 번호 생성 계약이 없는 신규 공지의 저장 버튼과 답변 작성란을 비활성/대기 상태로 표시한다. 서비스도 현재 관리자 권한 확인 후 준비 여부를 검사해 수동 요청을 거부한다. 공지 입력 오류 재표시 시 준비 상태와 재전송 토큰은 유지한다. 기존 공지 수정/숨김은 새 번호가 필요하지 않아 생성 계약과 분리하며, 기존 권한·CSRF·revision 검사를 그대로 적용한다. `NoticeIdGenerator`에 직접 공급하는 팀 어댑터는 구성 완료로 간주하지만, 운영의 환경변수 어댑터는 정확한 명시적 계약이 없으면 차단한다. readiness 표시값은 권한을 부여하지 않으며 요청에서 바인딩하지 않는다.

미리보기 공지 목록에 남아 있던 고정 번호 1의 예시 링크와 잘못된 안내를 제거했다. 실제 목록의 공지 링크로 상세와 수정을 열며 fixture의 모든 변경 요청은 계속 405다. 운영 코드에 예시 공지나 인증 우회를 추가하지 않았다.

## 주요 코드 위치

| 영역 | 주요 파일/위치 (저장소 상대 경로) |
| --- | --- |
| 공통 MVC | `src/main/webapp/WEB-INF/web.xml`, `WEB-INF/spring/root-context.xml`, `WEB-INF/spring/appServlet/servlet-context.xml`, 기존 `security-context.xml` |
| 관리자 설정/권한 | `src/main/java/com/hankki/app/admin/config/AdminModuleConfiguration.java`, `admin/security/AdminAuthorization.java`, `ConfiguredSessionIdentity.java`, `AdminNoticeInterceptor.java`, `AdminSubmissionTokens.java` |
| 대시보드 | `admin/controller/AdminWorkspaceController.java`, `admin/service/AdminDashboardService.java`, `admin/mapper/AdminDashboardMapper.java`, `src/main/resources/mappers/admin/AdminDashboardMapper.xml` |
| 공지 | `admin/controller/AdminServiceNoticeController.java`, `servicenotice/service/ServiceNoticeService.java`, `ConfiguredNoticeIdGenerator.java`, `servicenotice/mapper/ServiceNoticeMapper.java`, `mappers/servicenotice/ServiceNoticeMapper.xml` |
| 커뮤니티 | `admin/controller/AdminCommunityController.java`, `post/service/PostService.java`, `post/mapper/PostMapper.java`, `mappers/post/PostMapper.xml` |
| 건의 | `admin/controller/AdminInquiryController.java`, `inquiry/service/InquiryService.java`, `inquiry/mapper/InquiryMapper.java`, `mappers/inquiry/InquiryMapper.xml` |
| 리뷰/업체 요청 | `admin/controller/AdminContentController.java`, `AdminReviewActionRequestController.java`, `review/service/ReviewService.java`, `review/mapper/ReviewMapper.java`, `mappers/review/ReviewMapper.xml` |
| 포인트 | `admin/controller/AdminPointController.java`, `point/service/PointService.java`, `PointCancellationContract.java`, `point/mapper/PointMapper.java`, `mappers/point/PointMapper.xml`, `WEB-INF/views/admin/point/`, `resources/css/admin/point-management.css` |
| JSP/정적 자산 | `src/main/webapp/WEB-INF/views/admin/`의 dashboard, servicenotice, content, inquiry, review-action 및 inc; `resources/css/admin/admin-reference.css`, `admin.css`, `review-management.css`; `resources/js/admin/admin.js` |
| 기존 메인 | `src/main/java/com/hankki/app/map/MapController.java`, `facility/service/FacilityService.java`, `facility/mapper/FacilityMapper.java`, 기존 `src/main/resources/mappers/facility.xml`, `WEB-INF/views/map/index.jsp`, `WEB-INF/views/inc/header.jsp` |
| 검증 | `src/test/java/com/hankki/app/admin/`, `src/test/java/com/hankki/app/servicenotice/`, `src/test/resources/admin-schema.sql`, `tools/Verify-AdminHttp.ps1`, `Verify-AdminJsp.ps1`, `Check-AdminQueries.java` |

위 Java 축약 경로는 `src/main/java/com/hankki/app/` 아래, Mapper XML 축약 경로는 `src/main/resources/` 아래, WEB-INF 및 CSS/JS 축약 경로는 `src/main/webapp/` 아래다. 이 프로젝트는 별도 DAO 구현 클래스를 만들지 않고 MyBatis Mapper 인터페이스/XML이 데이터 접근 계층 역할을 한다. 업무 서비스/트랜잭션·공유 권한/인터셉터 Bean은 root 컨텍스트, Controller/Advice와 관리자 인터셉터의 URL 등록은 servlet 컨텍스트다.

## UI 원본

C:/요구사항_spring/hankki-all.html은 최우선 PC 디자인 원본이며 변경 금지다. SHA256은 bf795aeae890a8f5b1da25fc1c3cc5497d3b71c4a3e141b056ac75c060083711. 관리자 JSP와 전용 CSS/JS로 이식했다. iframe/가상 로그인/고정 예시 통계를 운영 코드에 넣지 않는다. 모바일 전용 개발은 하지 않는다. 자산 변경 후 tools/Update-AdminAssetVersions.ps1을 실행하고 -Check로 검사한다.

**다른 PC에서의 필요 여부:** Git에 이식된 JSP/CSS/JS/로고만으로 빌드·테스트·서비스 실행이 가능하다. 원본 HTML을 런타임에 읽거나 iframe으로 불러오지 않는다. 소스의 원본 파일명 언급은 CSS 출처 주석뿐이다. 다만 디자인을 추가 수정하거나 원본과 시각 비교하려면 원본 HTML도 전달받아야 한다. Pretendard는 CDN으로 읽으므로 폰트 온라인 접근 여부에 따라 시각 비교에 차이가 있을 수 있다.

원본 HTML은 **원격 Git에 포함돼 있지 않다**. 현재 파일 크기는 1,390,406바이트이며 위 SHA256과 일치한다. 저장소 Clone만으로 원본 자료가 전달되지 않는다. 이번 검증에서 원본을 Git/외부 서비스에 업로드하지 않았다.

전달 절차:

1. 자료 보유자가 원본 파일 한 개를 복사하거나 ZIP으로 묶어 팀의 승인된 비공개 파일 공유 경로로 전달한다. 원본을 이동/수정/삭제하지 않는다. 문서 본문에 붙여넣고 다시 저장하면 바이트가 달라질 수 있으므로 파일로 전달한다.
2. 수신자는 예를 들어 C:/요구사항_spring/hankki-all.html에 풀거나 별도 자료 폴더에 둔다. 파일을 공개 호스팅하거나 프로젝트의 webapp/resources에 넣지 않는다. 저장소의 인증 정보·.git·target-admin·IDE Workspace·개인 Maven 설정을 자료 ZIP에 포함하지 않는다.
3. 수신 후 다음 해시를 확인한다. 다르면 원본을 변경해 맞추지 말고 보유자에게 같은 원본을 요청한다.

```powershell
$hankkiDesignFile = 'C:\요구사항_spring\hankki-all.html' # 수신한 실제 절대 경로
$hankkiDesignHash = 'bf795aeae890a8f5b1da25fc1c3cc5497d3b71c4a3e141b056ac75c060083711'
if ((Get-FileHash -LiteralPath $hankkiDesignFile -Algorithm SHA256).Hash.ToLowerInvariant() -ne $hankkiDesignHash) {
    throw '디자인 원본이 검증한 파일과 다릅니다.'
}
```

보유자가 ZIP을 만들 때는 기존 전달 폴더에 아래처럼 파일 한 개만 복사해 압축할 수 있다. 기존 ZIP을 덮어쓰는 -Force는 사용하지 않는다. 실제 전달/공유 권한은 자료 보유자가 관리한다.

```powershell
Compress-Archive -LiteralPath 'C:\요구사항_spring\hankki-all.html' -DestinationPath 'C:\handoff\hankki-admin-design.zip'
```

Python 3가 설치돼 있다면 선택적으로 `python tools/Serve-AdminReference.py --file "C:\요구사항_spring\hankki-all.html" --port 8097`을 실행하고 http://127.0.0.1:8097/reference.html에서 원본을 비교한다. 다른 자료 경로라면 --file 값만 바꾼다. 8097 원본 비교 서버도 실제 서비스/로그인이 아니다. Python과 원본 파일은 Maven 빌드·8095/8096 실행의 필수 조건이 아니다.

## 실행 환경과 명령

Java 11.0.32.1 / Maven wrapper 3.9.11 / Spring MVC 5.3.39 / Tomcat 9.0.122 / Oracle 21. JAVA_HOME 21인 시스템 설정은 그대로 두고 빌드 프로세스에서만 JDK 11을 사용한다.

### 다른 PC의 준비물

아래는 **Windows + PowerShell 7** 기준 절차다. Windows용 Start/Verify 스크립트는 Get-CimInstance/Get-NetTCPConnection/Start-Process와 Windows 경로를 사용한다. WSL/macOS/Linux에서 같은 스크립트가 동작한다고 검증하지 않았다. 다른 OS의 Maven 명령은 `./mvnw -Padmin-validation package`이지만 해당 PC의 실행/배포 검증은 별도로 해야 한다.

| 준비물 | 필요한 범위 |
| --- | --- |
| Git + 본인 GitHub 계정의 Private 저장소 읽기/Push 권한 | Clone/fetch 및 개인 브랜치 협업. 다른 사람의 토큰/계정을 복사하지 않음 |
| JDK 11 (java와 javac 포함) | 빌드·테스트·두 Tomcat 실행. JAVA_HOME과 PATH가 같은 JDK여야 함 |
| PowerShell 7 | 아래 Windows 실행/검증 스크립트 |
| Tomcat 9 | javax.servlet 기반 프로젝트. 검증 버전 9.0.122. 기존 프로젝트를 Tomcat 10/Jakarta로 바꾸지 않음 |
| Maven wrapper와 의존성 다운로드 경로 | 별도 전역 Maven은 필수 아님. 최초 Maven 3.9.11/의존성 다운로드를 위한 인터넷·조직 프록시 설정 필요 |
| Oracle 접속 경로·계정·현재 스키마 계약 | 8095의 실제 DB 업무. Maven/H2 테스트와 8096에는 불필요 |
| Apache Ant의 lib/ant.jar와 lib/ant-launcher.jar | 선택적 전체 Jasper 사전 컴파일. STS3 번들의 Ant 경로도 가능 |
| VS Code/STS3/Chrome/SQL Developer | 개발/화면 확인 도구. CLI 빌드의 필수 프로그램은 아님 |

본 PC의 C:/dev, C:/Users/user, JDK/STS 경로를 다른 PC에 그대로 가정하지 않는다. Git Clone으로 .settings, target-admin, 테스트 classpath 파일, 로그·스크린샷과 실행 PID가 전달되지 않는다. 새 PC에서는 로컬 경로와 산출물을 다시 만든다. 기존 실행 파일/Workspace/런타임 폴더 전체를 복제하지 않는다.

### 1. Git checkout

아직 저장소가 없는 PC에서만, 사용할 상위 폴더에서 실행한다. 계정 권한이 없다면 정상 Git Credential Manager/팀 접근 권한을 먼저 확보한다. 비밀번호·토큰을 채팅/명령줄/URL에 넣지 않는다.

```powershell
git clone https://github.com/yohan-02/hankki-parking.git
Set-Location hankki-parking
git fetch origin
git switch --track origin/feature/admin-dohyun
git status --short
git rev-parse HEAD origin/feature/admin-dohyun
```

기존 저장소가 있다면 그 폴더에서 아래 절차로 확인한다. 로컬 수정이나 브랜치 분기가 있으면 보존·검토하고 중단하며 reset/clean/강제 Push/자동 stash로 숨기지 않는다. dev에는 체크아웃해 작업하지 않는다.

```powershell
if (git status --porcelain) { throw '기존 변경을 먼저 보존하고 검토하세요.' }
git fetch origin
git switch feature/admin-dohyun
git merge --ff-only origin/feature/admin-dohyun
git status --short
git rev-parse HEAD origin/feature/admin-dohyun
```

기존 저장소에 개인 로컬 브랜치가 아직 없다면 switch 한 줄만 `git switch --track origin/feature/admin-dohyun`으로 바꾼다. ff-only 실패를 강제 덮어쓰기로 해결하지 않는다. docs/CLAUDE.md, 이 문서, docs/admin-self-review.md를 읽고 현재 코드·원격 head를 확인한다.

### 2. JDK 경로와 DB 없는 빌드

예시 경로는 **각 PC의 실제 설치 경로로 바꾼다**. 두 서버 실행 스크립트와 Jasper는 JAVA_HOME만이 아니라 PATH의 java를 선택하므로 둘을 같이 맞춘다. 시스템 전역 설정은 바꿀 필요가 없다.

```powershell
$hankkiJdkHome = 'C:\Program Files\Eclipse Adoptium\jdk-11.0.32.101-hotspot'
$hankkiTomcatHome = 'C:\dev\apache-tomcat-9.0.122'
$env:JAVA_HOME = $hankkiJdkHome
$env:Path = (Join-Path $hankkiJdkHome 'bin') + ';' + $env:Path
java -version
javac -version
.\mvnw.cmd -v
.\mvnw.cmd -Padmin-validation package
if ($LASTEXITCODE -ne 0) { throw '빌드/테스트 실패. 로그를 확인하세요.' }
```

현재 코드의 예상 JUnit 결과는 113개, 실패/오류 0이다. H2 격리 테스트이며 Oracle 계정/원본 HTML이 없어도 실행한다. Maven profile은 반드시 admin-validation을 사용한다. 결과 WAR는 target-admin/app-1.0.0-SNAPSHOT.war, 테스트 보고서는 target-admin/surefire-reports다. 기본 target은 팀 저장소가 추적하는 파일이 있으므로 업로드하지 않는다. 실행 중인 서버와 로그도 target-admin 아래에 있으므로 해당 폴더를 clean/삭제하지 않는다.

### 3. 읽기 전용 관리자 미리보기만 실행 (Oracle 불필요)

위 JDK/PATH 설정이 된 PowerShell에서 실행한다. 이 단계에 실제 Oracle/관리자 환경변수를 추가할 필요가 없다.

```powershell
.\tools\Start-AdminUiPreview.ps1 -TomcatHome $hankkiTomcatHome
```

http://127.0.0.1:8096/admin-fixture/admin/dashboard와 메뉴 링크로 확인한다. 스크립트는 test-compile/테스트 의존성 classpath를 만들고 테스트 소스의 H2 fixture servlet을 별도 Tomcat에 올린다. 등록/변경 버튼은 비활성이며 POST/PUT/DELETE는 405다. 서버가 이미 있으면 재사용하고 다시 실행하지 않는다. JavaScript 모달 열기·취소와 GET 검색/페이지 이동은 확인할 수 있다.

### 4. 실제 Oracle 설정 및 읽기/구문 검사

HANKKI_DB_URL / HANKKI_DB_USERNAME / HANKKI_DB_PASSWORD는 승인된 로컬 실행 환경에만 설정한다. 비밀번호를 채팅·로그·Git에 넣지 않는다. Oracle 도구 Check-AdminDatabase.java / Check-AdminQueries.java도 같은 변수명을 사용한다. 공유 DB에는 SELECT 및 DBMS_SQL.PARSE만 수행했으며 테스트 데이터를 만들지 않았다. 실제 Oracle 문자셋 AL32UTF8, 공지 제목 200 BYTE/게시글 사유 500 BYTE를 확인해 서버 바이트 길이 검증에 반영했다.

DB 담당자에게 현재 서버/포트/서비스명, 스키마 계정과 승인된 접속 권한을 받는다. 내부망 서버라면 해당 PC에서 승인된 네트워크 경로에 접근할 수 있어야 한다. localhost는 접속하는 자기 PC이므로 다른 PC의 Oracle을 자동 가리키지 않는다. 현재 DB와 첨부 DDL의 역할 컬럼이 달라, 임의로 DDL/테스트 데이터/시퀀스/관리자를 생성하면 안 된다.

실제 서버를 실행할 **같은 PowerShell 프로세스**에서 설정한다. URL 형식은 jdbc:oracle:thin:@서버:포트/서비스명이다. 값은 팀에서 확인한 것을 입력하고 예시 호스트·계정이나 과거 Git 비밀번호를 사용하지 않는다.

```powershell
$env:HANKKI_DB_URL = Read-Host '승인된 Oracle JDBC URL'
$env:HANKKI_DB_USERNAME = Read-Host '승인된 Oracle 계정'
$hankkiDbSecret = Read-Host 'Oracle 비밀번호' -AsSecureString
try {
    $env:HANKKI_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $hankkiDbSecret).Password
} finally {
    Remove-Variable hankkiDbSecret
}
```

이 값은 현재 셸/새 Java 자식이 사용하는 실행 환경이다. `.env`를 만들기만 해서는 Spring Legacy 설정이 읽지 않는다. 이미 실행 중인 IDE/서버에도 새 값이 자동 전파되지 않는다. 환경변수 전체 출력·비밀번호 하드코딩·비밀번호가 담긴 IDE launch 파일 커밋은 하지 않는다. 작업 셸 사용이 끝나면 `Remove-Item Env:HANKKI_DB_PASSWORD -ErrorAction SilentlyContinue`로 셸의 비밀번호 값을 제거할 수 있다(기동한 서버 프로세스의 값은 별도).

선택적 DB 검사 명령이다. 저장소 루트, 앞 단계 JDK/PATH, 승인된 HANKKI_DB_* 설정이 필요하다. 결과는 SELECT와 SQL 구문 검사이며 변경 성공 검사가 아니다.

```powershell
.\mvnw.cmd -q -Padmin-validation test-compile org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath '-Dmdep.outputFile=target-admin/test-classpath.txt' '-DincludeScope=test'
if ($LASTEXITCODE -ne 0) { throw '검사용 classpath 준비 실패' }
$hankkiOracleClasses = Join-Path (Get-Location) 'target-admin\oracle-checks'
New-Item -ItemType Directory -Path $hankkiOracleClasses -Force | Out-Null
$hankkiCheckCp = 'target-admin\classes;' + (Get-Content target-admin/test-classpath.txt -Raw).Trim()
& "$env:JAVA_HOME\bin\javac.exe" -encoding UTF-8 -cp $hankkiCheckCp -d $hankkiOracleClasses tools/Check-AdminDatabase.java tools/Check-AdminQueries.java
if ($LASTEXITCODE -ne 0) { throw 'DB 검사 도구 컴파일 실패' }
& "$env:JAVA_HOME\bin\java.exe" -cp "$hankkiCheckCp;$hankkiOracleClasses" CheckAdminDatabase
if ($LASTEXITCODE -ne 0) { throw 'DB 접속/메타데이터 검사 실패' }
& "$env:JAVA_HOME\bin\java.exe" -cp "$hankkiCheckCp;$hankkiOracleClasses" CheckAdminQueries
if ($LASTEXITCODE -ne 0) { throw 'DB SQL 검사 실패' }
```

첫 도구의 CONNECTED는 기본 접속과 일부 메타데이터 조회다. 그 출력만으로 관리자 전체 스키마가 검증됐다고 판단하지 않는다. 두 번째 도구의 현재 기준 결과는 SELECT 88건/PARSE_ONLY 24건이다. 테이블·컬럼·문자셋/길이·DBMS_SQL 권한 등이 다르면 오류 코드를 DB 담당자와 확인한다. 이 문서에는 DB 권한 부여/DDL/DML 명령이 없으며 공유 DB에서 변경 전체 흐름을 시험하지 않는다.

### 5. 실제 WAR 서비스 실행과 Tomcat 설정

앞 단계에서 빌드한 WAR와 승인된 Oracle 환경변수를 사용한다. 관리자 인증·정책 변수는 미확정이면 설정하지 않는다.

```powershell
.\tools\Start-AdminServer.ps1 -TomcatHome $hankkiTomcatHome -NoBuild
```

| 설정 | 8095 실제 서비스 | 8096 미리보기 |
| --- | --- | --- |
| CATALINA_HOME | 지정한 Tomcat 9 설치 폴더 | 같은 설치 폴더 가능 |
| CATALINA_BASE | 저장소/target-admin/tomcat | 저장소/target-admin/fixture-tomcat |
| 배포물/Context | webapps/hankki.war, /hankki | 별도 webapps/admin-fixture, /admin-fixture |
| 바인딩 | 127.0.0.1:8095 | 127.0.0.1:8096 |
| Spring/DB | 실제 web.xml/root/servlet/security와 Oracle | 테스트 fixture servlet + 격리된 H2 |
| 로그/PID | 해당 base의 logs/stdout.log, stderr.log, server.pid | 해당 base의 같은 파일명 |

스크립트가 설치 폴더를 바꾸지 않고 전용 base의 conf/server.xml, context.xml, web.xml과 배포물을 구성한다. 기존 서버가 정상 실행 중이면 재사용한다. `-NoBuild`는 WAR가 이미 필요하다. 생략하면 스크립트가 Maven package를 실행한다. 다른 프로젝트 서버/사용 중인 포트를 임의 종료하지 않는다. 변경 배포가 꼭 필요할 때만 해당 프로젝트의 Start 스크립트에 `-Stop`을 주어 기록된 PID와 catalina.base가 맞는 서버를 중지한 뒤 다시 실행한다.

원본 Windows web.xml에는 C:/code/spring/temp multipart 임시 경로가 있다. 관리자 현재 기능은 파일 업로드를 사용하지 않는다. 다른 담당자의 업로드를 실행할 경우 해당 경로/권한을 확인하며 공통 web.xml을 임의 수정하지 않는다. STS에서 같은 WAR를 중복 기동하지 않는다. 다른 OS의 수동 Tomcat 배포는 이 Windows 스크립트의 base/Context/루프백 설정과 별도로 검증해야 한다.

Tomcat 시작 로그가 나와도 Oracle/JSP가 바로 준비됐다고 단정하지 않는다. 이 PC에서 첫 준비에 약 60초가 걸린 사례가 있다. 실제 `/hankki/index`의 DB 조회 200을 확인한다. Oracle이 미설정/접속 불가라면 서버 프로세스만 떠 있어도 해당 조회는 실패할 수 있다.

### 6. 렌더링·HTTP·로그 검증

전체 JSP 사전 컴파일은 선택 사항이다. 이 PC의 Ant 자동 발견은 특정 STS 경로를 사용하므로 다른 PC에서는 실제 Ant 폴더를 명시한다. 폴더 아래 lib/ant.jar와 lib/ant-launcher.jar가 필요하다.

```powershell
$hankkiAntHome = 'C:\tools\apache-ant' # 실제 Ant 또는 STS 번들 Ant 폴더로 변경
.\tools\Verify-AdminJsp.ps1 -TomcatHome $hankkiTomcatHome -AntHome $hankkiAntHome
.\tools\Update-AdminAssetVersions.ps1 -Check
# 두 서버가 이미 떠 있고 Oracle 조회가 준비된 상태에서:
(Invoke-WebRequest 'http://127.0.0.1:8095/hankki/index' -TimeoutSec 60).StatusCode
.\tools\Verify-AdminHttp.ps1
.\tools\Show-AdminRuntime.ps1 -Follow
```

HTTP 검사기는 **현재 인증 계약 미설정 상태**를 기준으로89건을 검사한다. 기존88건에 관리자 계정 전용CSS1건을 추가하고 관리자HTML68응답의 트리거/초기닫힘/미연결항목차단을 검사한다. 실제 관리자는 503, 테스트 fixture의 변경 요청은 405가 기대값이다. 향후 정상 인증을 연동하면 기대 상태도 팀 계약에 맞춰 검토해야 하며, 검사 통과를 위해 인증을 다시 끄거나 우회하지 않는다. 사용자 요청으로 포트를 바꿨다면 Start의 -Port와 HTTP 검사의 -ApplicationUrl/-FixtureUrl을 함께 지정하고 URL도 맞춘다.

JSP는 Tomcat의 실제 요청 시에도 컴파일된다. Jasper 검사 실패/미설치는 별도로 기록하며 성공이라고 표시하지 않는다. Show-AdminRuntime은 현재 Git/JDK/마지막 Maven 결과와 민감 접속 줄을 숨긴 로그를 표시한다. 그 창의 Ctrl+C는 로그 보기만 중지한다. 다른 PC의 브라우저 콘솔·오류 로그·CSS/JS 로딩·메뉴/필터/모달도 별도 확인한다.

## 실제 접속 URL과 GUI 상태

**8095와 8096은 인증·데이터·저장 경로가 서로 다르다.** 8096이 정상 표시돼도 실제 Oracle/관리자 로그인/쓰기가 동작한다는 뜻이 아니다. fixture의 테스트 회원번호·role_id·세션 키를 8095 설정에 복사하지 않는다. 테스트 fixture 디렉터리를 실제 서비스로 배포하지 않는다.

| URL | 확인한 상태 |
| --- | --- |
| http://127.0.0.1:8095/hankki/ 및 /hankki/index | 실제 WAR/Oracle 조회 200. 최신 dev의 공통 헤더/로고 표시. DB 시각은 모델에 남지만 팀 JSP에서 화면 표시는 제거됨 |
| http://127.0.0.1:8095/hankki/admin/dashboard | 실제 서버, 세션 계약 미설정 안내 503. 권한 우회 없음 |
| http://127.0.0.1:8096/admin-fixture/admin/dashboard | 격리된 H2 테스트 데이터의 읽기 전용 JSP 미리보기 200 |
| 위 fixture 경로의 /admin/reviews, /admin/community, /admin/suggestions, /admin/notices, /admin/reviews/requests | 메뉴별 화면 200. 저장/상태 변경 요청 405 |
| http://127.0.0.1:8095/hankki/admin/points 및 /hankki/admin/points/settings | 실제 WAR 포인트 경로. 인증 계약 미설정으로 503 |
| http://127.0.0.1:8096/admin-fixture/admin/points 및 /admin-fixture/admin/points/settings | 테스트 전용 포인트 조회/설정/취소 모달. 저장·취소 비활성/변경 HTTP 405 |

Chrome의 별도 개발 창에 8개 관련 탭을 모으고 대시보드를 표시했다. 기존 개인 탭은 유지했다. VS Code는 작업 트리와 AdminAuthorization.java/파일 탐색기/터미널 패널을 표시했으며 제한 모드를 유지했다. IDE 신뢰 승인은 자동 변경하지 않았다. Git 브랜치는 CLI로 확인했다.

기존 STS3는 C:/code/spring Workspace에 동일 작업 트리를 Hankki 프로젝트로 참조 Import했다(복사하지 않음). JavaSE-11/Maven Dependencies, Package Explorer/Servers/Console 뷰를 표시했다. 기존 app [hankki-parking main]은 다른 사본이므로 여기서 개발하지 않는다. 외부 Tomcat은 PowerShell 실행이며 STS Console에 연결된 프로세스는 없다. STS의 기존 VMware 서버를 시작해 중복 실행하지 않는다. 실제 로그는 별도 Show-AdminRuntime 콘솔을 사용한다. IDE가 생성한 target/ 추적 산출물은 소스 커밋에 포함하지 않는다.

Oracle SQL Developer를 시작 페이지로 열었다. GUI에서 임의 계정 전환/비밀번호 입력은 하지 않았다. 팀 DB 연결 검증은 승인된 설정을 사용한 JDBC 읽기 전용 검사로 완료했다. 실행한 개발 도구와 두 서버는 작업 종료 후 유지한다.

## 최신 검증과 리뷰

**2026-11-03 현재 UI 검증은113개 테스트/JSP38/HTTP89 PASS다.** 계정 드롭다운/전용CSS·JS구문/PC6메뉴 동작을 확인했다. 헤더68건 검증을 추가했고 실제로그아웃은 미정 계약으로 차단한다. Oracle112 PASS는 e4977bc 시점 이력이며 이번SQL변경이없어 미재실행했다. 자세한 내용은 [로그아웃 UI](../admin-logout-integration.md)를 따른다. 세션 만료/비공개 건의 새10개와 사용자 URL HTTP2개를 추가했고 기존103개도 재실행했다. 최신 범위는 [세션 검증](../admin-session-lifecycle.md)을 따른다. 아래103개는 번호생성기 보강 시점 이력이다. 번호 생성기 보강8개를 추가했고 기존95개도 재실행했다. 상세는 [번호 생성기 연결 검증](../admin-generated-id-safety.md)을 따른다. 전체 메뉴 회귀 7개와 HTTP18개를 추가했다. 상세는 [전체 리뷰](../admin-six-menu-review.md)를 따른다. 홈15개 테스트와 HTTP6개 추가 시점의 88/112/68은 이전 이력이다. 이전 리뷰의73/108/62는 해당 단계 이력이다. 리뷰 관리 16개와 변경 경로 HTTP 6개를 추가했다. 이전 57/100/56은 포인트 수정 시점 이력이다. 상세는 admin-recovery-20261103.md와 admin-points.md를 따른다. 아래 5d76082 및 33/36/51개 결과는 각 과거 시점 이력이다. 이번에는 부족 잔액 전액 취소·동시 취소·실제 SQL 이후 rollback을 재검증했다. 새 WAR에 이전 일반 inc/head.jsp·footer.jsp가 남지 않은 것도 확인했다.

검증 요약은 Git의 [../admin-validation.json](../admin-validation.json)에도 있다. 이 PC의 원본 테스트 XML·HTTP/Oracle 로그·스크린샷은 **Git 제외 target-admin**에만 있다. 새 PC에서는 자동 전달되지 않으며 해당 PC에서 명령을 재실행하고 새 결과를 기록해야 한다.

### 이전 재개 시점의 검증 이력 (5d76082)

아래 36/72/38/28개는 현재 95/112/86/38개 이전의 실행 기록이다. 당시 개발 재개에서는 Maven package/JUnit 36개를 새로 실행했다. 이후 JSP의 예시 링크 한 줄 제거에 한해 테스트 생략 package로 WAR를 다시 만들고 Jasper 및 두 서버의 HTTP/브라우저 검증을 다시 수행했다. 당시 Java/테스트 코드는 36개 통과 후 변경하지 않았다. 현재 전체 리뷰에서는 테스트 생략 없이 95개를 실행했다.

이전 인수인계 세션의 4건 재확인과 구분해, 이번에는 전체 HTTP 38건과 Oracle SELECT/PARSE 72건을 재실행했다. 신규 회귀는 미설정 번호 생성/답변 정책의 모델 상태·수동 POST 차단·미변경 행, 기존 공지 수정/숨김 유지, 입력 오류 후 등록 준비 상태 및 토큰 유지, 실제 XML의 `/`와 `/index` 보존이다.

- PASS: Maven package / JUnit 36개, 실패/오류 0; 실제 XML 컨텍스트+기존 보안 필터와 / 및 /index 회귀 포함.
- PASS: 실제 Oracle SELECT 60건 + 변경/잠금 SQL 구문 검사 12건 = 72건. DML/DDL 실행 없음.
- PASS: Jasper JSP 클래스 28개, HTTP 38건, 테스트 전용 WAR 산출물 제외. 이번 Chrome에서는 최신 메인 로고/헤더, 공지 목록→상세→수정 및 등록 버튼 비활성, 콘솔 경고/오류 없음을 확인했다. 나머지 메뉴는 HTTP 전체 검사로 재확인했다.
- PASS: 최신 두 Tomcat 로그의 시작 완료 및 SEVERE/ERROR/스레드 예외 0건.
- 수정: Oracle BYTE 길이 불일치, 인증 오류의 거짓 DB 경고, 진단 변수명과 SQL 분기 검증 보완. 상세는 ../admin-self-review.md.
- 실패 이력: 수정 전 길이 검증 회귀 3건 실패를 재현했고 수정 후 통과. 재기동 직후 10초 HTTP 제한 실패는 준비 후 /index 200 및 전체 검사 통과로 확인했다.
- BLOCKED: 실제 관리자 로그인과 격리된 Oracle 변경 전체 흐름. 현재 PASS를 운영 인증/Oracle CRUD 성공으로 확대 해석하지 않는다.
- NOT TESTED: 다른 PC/다른 OS의 설치·실행, 그 PC의 Oracle 연결·데이터 변경. 위 명령은 현재 스크립트·설정에 맞춰 정리한 절차이며 새 PC에서 이미 실행한 결과가 아니다.

| 미완료 항목 | 현재 차단과 다음 조건 |
| --- | --- |
| 관리자 로그인 세션 키/실제 타입, ADMIN_SERVICE_ROLE_ID | 미설정 기본 상태에서 관리자 경로 503. 합의된 서버 세션 양수 Long 어댑터/현재 회원·역할 검사 유지. 실제 타입이 다르면 로그인 담당자와 어댑터 계약 검토 |
| ADMIN_SUGGESTION_TYPE | 미설정 시 건의 조회/답변 503. 추측 코드 사용 금지 |
| 공지 ID 생성 ADMIN_NOTICE_ID_MODE | 신규 공지 등록 503. 기존 자료 수정/숨김은 별도의 인증·CSRF·revision 검사 필요. 번호 생성기 미설정이 모든 기존 공지 작업의 차단을 뜻하지는 않음 |
| 답변 ID/ADMIN_SUGGESTION_REPLY_MODE | 답변 등록 503. RANDOM_LONG/SINGLE_ACTIVE는 팀이 명시적으로 선택할 제안이며 기본값 아님 |
| 리뷰 승인/반려·숨김/평점 | 처리 API/SQL·모달·공개 집계 구현, ADMIN_REVIEW_* 4개 계약과 실제 일반 화면·격리 Oracle 연동 전 쓰기 차단. 상세 admin-review-moderation.md |
| 일반 사용자 숨김 조회·추가 대시보드 집계 | 담당자 연동 대기. 원문/근거 없는 수치 생성 금지 |
| Oracle 변경 E2E | 격리된 Oracle와 실제 로그인 계약 확정 후 별도 검증. H2 CRUD/Oracle PARSE PASS로 대체할 수 없음 |
| 포인트 정책/취소 | 기존 정책 수정과 원지급 취소의 서비스·SQL·검증 구현. 실제 정책/종류 데이터는 확인 시 비어 있음. 취소는 ADMIN_POINT_* 5개 계약 미설정 시 차단. 한도 기간 변경·최소/최대 사용·정책 누적 이력·수동 지급/차감은 연동 대기/미지원 |

## 최종 Git 인수인계 확인

**이 절의 f42aa11/24b09bc/문서만 검증 기록은 이전 최종 인수인계 시점의 이력이다.** 이후 사용자 요청으로 개발을 재개했고 현재 코드 기준과 통합한 dev는 이 문서 맨 위를 따른다. 1597ff1의 메인/공통 자산 6개는 원격 dev와 바이트가 같은 상태로 유지했다. 최신 dev에서도 인증 세션/역할/건의 코드의 확정 정의를 찾지 못해 기존 차단을 유지한다.

2026-11-02 시작 시 확인: 개인 브랜치/원격 f42aa11 일치, 필수 3문서 원격 존재 및 blob 일치. 기준 origin/dev는 24b09bcd8983d615523ed9fd25eaf51b93fc08f4다. 최종 문서 Commit/Push 후 다시 fetch하여 원격 개인 head, 필수 파일 내용과 PR head/Draft 상태를 확인한다. 최종 커밋 해시는 이 문서 자체에 순환 기록하지 않고 PR/`git rev-parse HEAD`와 최종 전달 메시지로 제공한다.

충돌 점검 명령은 `git merge-tree --write-tree HEAD origin/dev`다. 종료 코드 0은 **현재 두 커밋의 Git 텍스트 병합 충돌이 없다는 의미**이며, 실제 병합·기능 통합 승인·미확정 계약 완료를 뜻하지 않는다. dev에는 merge/commit/push하지 않는다. 최종 확인 기록은 docs/codex-admin-progress.md에도 남긴다.

이번 문서 검증 중 fetch한 origin/dev는 위 24b09bc였고 기준 코드와의 merge-tree 종료 코드는 0으로 충돌이 없었다. 문서 Commit 후 새 HEAD에서도 다시 점검하고 최종 전달 결과에 기록한다. 인수인계 PowerShell 예제 10개는 실행하지 않고 PowerShell Parser로 구문 검사를 통과했다. 다른 PC 설치/Oracle 접속 성공을 그 구문 검사로 보증하지 않는다.

## 다음 우선순위

1. fetch 및 Git status로 기존 변경을 보존하고 이 기록과 실제 소스/PR head를 대조한다. docs/CLAUDE.md를 명시적으로 읽는다.
2. 로그인 담당자가 확정한 세션 키/실제 타입, 관리자 역할 번호, 건의 종류 코드로 어댑터를 연결한다. 미확정 중에는 차단을 유지한다.
3. 공지/답변/거래 번호·건의/리뷰/포인트 코드·답변 정책과 공개 리뷰 소비 계약을 확정한다. 격리된 Oracle에서 실제 로그인·등록·수정·숨김·답변·리뷰 승인/반려·포인트 정책 저장/음수 취소·경합/rollback을 검증한다.
4. 홈 미정 집계·정책 이력/사용 정책·일반 사용자 숨김 조회는 담당자와 근거를 확인하고 별도 요청된 범위만 연결한다. 공통 설정/다른 팀원 기능을 임의 수정하지 않는다. 상세 순서는 [전체 리뷰](../admin-six-menu-review.md)를 따른다.
5. 개인 브랜치 Commit/Push 및 Draft PR 검토를 계속한다. 팀원 리뷰·명시적 승인 전 dev에 병합하지 않는다.

위 항목 중 실제 팀 계약이 필요한 항목은 계속 BLOCKED다. 이번 재개에서 독립적으로 가능한 저장 준비 상태와 실제 링크·최신 dev 회귀를 보완했다. 다음 담당자가 사용할 복사 가능한 시작 문구는 [claude-start-prompt.md](claude-start-prompt.md)에 있다. 팀 계약 확정 없이 코드값/권한을 임의 부여하지 않는다.

## 팀 승인과 후속 개발 브랜치

현재 dev에는 이 관리자 PR이 아직 병합되지 않았다. 기존 dev에 구현이 포함돼 있다고 가정해 후속 개발을 시작하지 않는다. 미병합 중 읽기/실행 검토는 `feature/admin-dohyun`에서 할 수 있지만, 기존 담당 브랜치를 강제 변경하거나 승인 없이 dev에 직접 Push하지 않는다.

다른 팀원의 현재 PR head에 대한 명시적 승인, 보호 규칙/필수 Checks, 팀 Merge 방식, 위 미완료 계약과 공통 DB/스캔 설정의 영향 공유를 확인한 후에만 PR #1을 Ready로 전환하고 GitHub PR을 통해 병합한다. 이번 세션에서는 Ready/Merge를 실행하지 않는다. 병합 후에는 PR Merged 상태·merge commit/최신 dev 포함 여부·해당 dev의 빌드/필수 회귀를 별도로 검증해야 한다. 현재 그 결과는 NOT TESTED이며 병합 해시는 없다.

실제 병합을 확인한 다음 담당자는 깨끗한 자기 checkout에서 최신 dev로 **팀과 합의한 자기 브랜치**를 만든다. 아래 이름은 협의용 예시이며 이번 작업에서 생성하지 않았다.

```powershell
git fetch origin
git switch -c feature/admin-claude origin/dev
git status --short --branch
```

기존 feature/admin-dohyun은 삭제하거나 강제 변경하지 않는다. 인수인계의 환경 설정 후 package/JSP/HTTP 검증을 새 PC에서 재실행한다. 병합 후 문서를 추가 수정할 경우에도 별도 브랜치/새 PR/팀 승인을 사용한다. 다음 우선순위는 로그인 담당자의 실제 계약 연결 → 공지/답변 쓰기 정책 및 격리 Oracle E2E → 리뷰 처리/일반 사용자 숨김 조회·집계 계약 순이다.

## 포인트 후속 연동

최신 포인트 기능은 [admin-points.md](../admin-points.md)의 실제 DB·요구사항·코드/번호/취소 모드 표를 따른다. 기존 정책이 비어 있으면 생성하지 않고 지급 종류/기간/번호 계약을 팀이 준비해야 한다. 현재 설정 폼은 기존 정책의 지급량·한도·사용 상태만 변경한다. 거래 생성기는 운영 기본값이 없으며 GRANT_REVERSAL/실제 원지급·취소 종류·취소 source_type/번호 어댑터가 모두 확인돼야 원지급 취소를 활성화할 수 있다. 실제 로그인/격리 Oracle 쓰기 검증 전 완료로 보고하지 않는다.

## 2026-11-03 팀 리뷰 반영과 이어받기

서비스 관리자 전용 Claude 개발 지침은 docs/CLAUDE.md에 있으므로 후속 개발 시작 시 해당 문서를 명시적으로 읽어야 합니다. 자동 적용을 가정하지 않으며 루트에 관리자 지침을 다시 만들지 않는다. 기존 루트 문서 내용은 docs/CLAUDE.md에 보존했다.

- 관리자 전용 head/footer는 `src/main/webapp/WEB-INF/views/admin/inc/`로 이동했다. 관리자 정적/동적 include를 전체 검색해 경로를 갱신했다. 다른 담당자의 `inc/header.jsp`, 메인과 공통 CSS는 변경하지 않았다. 이동 직후 파일 해시와 Git 100% rename을 확인했다.
- 담당자가 승인한 스캔 분리·트랜잭션·@Mapper·DB 환경변수 구조는 유지한다. 세션 키는 로그인 담당자 구현 후 통보 예정으로 권한 차단을 유지한다. 해당 구조 승인은 dev 병합 승인이 아니다.
- 원지급 1,000P/현재 300P의 전액 취소 결과는 -700P다. 원거래 보존·연결 취소·중복/동시 요청·잔액/이력 원자성은 유지한다. 일반 사용/수동 지급·차감에는 음수 허용을 확대하지 않는다. 실제 Oracle 잔액 컬럼에 음수 금지 CHECK가 없어 스키마 변경은 필요하지 않았다.
- 담당자는 F-30/F-30-03, 첨부 원문은 F-31/F-31-03으로 같은 취소 정책을 인용한다. 번호 차이는 원문을 보존해 기록했다.
- 현황/환경/실행 명령은 위 절차를 그대로 사용한다. PowerShell 7을 사용한다. 이번 Windows PowerShell 5 호출은 UTF-8 한글 스크립트 파싱에 실패했고, PowerShell 7에서 정상 실행했다. 첫 HTTP /index 10초 제한은 준비 조회(60초) 후 전체 56건 PASS로 재확인했다.
- 남은 우선순위: 실제 로그인 키/타입/role → 포인트 거래 코드·번호·생산자 잠금/합산 계약 및 정책 데이터 → 승인된 격리 Oracle 정책 저장/음수 취소·중복·동시성·rollback E2E. 미정 사용 정책/이력/자유 지급은 확정 전 차단한다.
- 해당 단계 애플리케이션 d87d4f22a9f88f69bcbe008e44f9a67e8478f083(현재 최신은 문서 상단/전체 리뷰 참고); 최종 문서 커밋은 PR head/`git rev-parse HEAD`로 확인한다. PR #1 Open/Draft·미병합을 유지한다.

## 리뷰 숨김·복구와 업체 요청 후속 연동

코드 d87d4f22a9f88f69bcbe008e44f9a67e8478f083에서 조건부 처리 구현·격리 H2 검증을 완료했다. POST `/admin/reviews/{id}/visibility`와 `/admin/reviews/requests/{id}/decision`은 현재 관리자/CSRF·명시 계약·행 잠금/revision을 검증한다. 승인은 숨김과 결과를 같은 트랜잭션으로, 반려는 결과만 저장한다. 다른 시설/누락/중지 관계·이미 처리한 요청을 거부하며 원문·별점·포인트는 보존한다.

실제 DB의 승인/반려·요청 종류 코드는 확인되지 않았다. `ADMIN_REVIEW_PUBLIC_READ_MODE`, `ADMIN_REVIEW_REQUEST_APPROVED_STATUS`, `ADMIN_REVIEW_REQUEST_REJECTED_STATUS`, `ADMIN_REVIEW_REQUEST_TYPES`에는 운영 기본값이 없다. VISIBLE_ONLY_DYNAMIC도 소비 담당자가 공개 목록/직접 상세/평점을 같은 활성·비숨김 조건으로 조회함을 확인한 뒤 선택할 연동 방식이다. 단순 UI 버튼 활성화를 위해 설정하지 않는다. findVisible/visibleRating 쿼리를 제공했으며 일반 화면을 임의 수정하거나 실제 연동 완료로 보고하지 않았다.

실행 명령과 포트/DB 설정은 기존 절차를 따른다. 전체73/Jasper38/실제Oracle84SELECT+24PARSE/HTTP62 및 Chrome 모달·Escape/비활성 제출·콘솔 오류0을 확인했다. 실제 로그인·일반 화면·격리 Oracle 쓰기 E2E는 BLOCKED다. 상세 계약/소스/시험은 [리뷰 관리 문서](../admin-review-moderation.md)를 명시적으로 읽는다. 이전 10467ea의 팀원 확인은 이번 새 코드의 리뷰/병합 승인이 아니다.

## 서비스 관리자 홈 집계 후속 연동

코드 6074ac32779682f9a23e74994e7a17c5ca96c0fd에서 현재 사용 중인 신청의 승인/회수 시각 기록(6개월/월요일 시작6주), 오늘 공개 그룹톡 메시지·전체 제보 접수/28일×168셀 분포, 오늘 금액 부호별 포인트 합계·원거래 연결 음수 건수, API 원본 연결 시설 수/최근·오늘 시설 등록을 연결했다. 주/월 전환과 표 보기는 GET/native details로 제공한다. 각 지표는 DB에서 읽은 기준 시각을 공유하고 미래 기록을 제외한다.

이 지표는 고유 계정 승인 역사, 인정 혼잡도/GPS 비율, 리뷰/제보별 자동 지급, 실제 API 수집 성공/실패와 다르다. 의미가 확정되지 않은 지표와 주차 방식별 부분 만료는 대기 상태를 유지한다. 집계 의미·사용 상태/일자 범위·실제 컬럼 근거는 [홈 집계](../admin-dashboard-metrics.md)를 명시적으로 읽는다.

새 테스트15개 포함 전체88 PASS, Jasper38, 실제Oracle88SELECT+24PARSE=112, HTTP68 PASS. 미리보기 H2 데이터 준비의 날짜 연산 오류로 첫500을 기록했으며 Timestamp 바인딩과 기동 회귀를 추가해 해결했다. 이후 fixture만 재기동했고 실제8095 WAR의 모든 파일 내용이 최종 WAR와 같음을 해시 대조해 정상 서버를 재사용했다. 최신 두 로그 오류0, CSS자산Check0, 운영 WAR 테스트 산출물 제외. 일반 로그인·다른 담당자 전체E2E·격리Oracle쓰기는 여전히 미검증/차단이다.

## 6개 메뉴 전체 자체 리뷰 후 이어받기

코드 6a1c6c5fa40a47df22daa36d8633c8d4cacff8e8에서 오류 화면의 메뉴/복귀 경로와 잘못된 유니코드 답변·검색어 검증을 수정했다. Controller/권한·CSRF·트랜잭션/SQL·JSP/CSS/JS를 전체 검토했으며 메뉴별 완료 범위·남은 기능·팀 결정 계약은 [전체 리뷰](../admin-six-menu-review.md)의 표를 따른다. 다른 업무/공통 XML·CSS·JS·의존성·실제 DB는 변경하지 않았다.

수정 전 신규 7개 중 4개 실패를 재현하고 수정 후 전체95/오류0·JSP38·Oracle SELECT88/PARSE24·HTTP86을 재실행했다. 11개 변경 URL 모두의 세션 없음/CSRF 없음/일반 회원/역할 회수 차단을 확인했다. 배포 WAR 해시 일치·두 자체 Tomcat 최신 오류0·Chrome 6메뉴/모달/설정 선택/입력 오류 복귀를 확인했다. 8095는 실제 Oracle WAR(미정 인증503), 8096은 격리 H2 읽기 전용 fixture(변경405)이며 이 경계를 유지한다.

남은 순서는 실제 세션 키/타입·role_id → 건의/리뷰/거래 코드·번호 생성·답변/공개 소비 정책 → 승인된 격리 Oracle의 실제 로그인/쓰기·중복·동시성·rollback E2E다. 홈 미정 집계/정책 누적 이력·사용 정책/타 담당자 일반 조회는 별도 계약·요청 후 연결한다. H2/SELECT/PARSE 통과는 실제 Oracle 쓰기 PASS가 아니다. 새 PC·다른 담당자 전체 E2E·GitHub CI·병합 후 검증은 NOT TESTED다. 팀 승인 전 PR #1 Open/Draft·dev 병합 보류를 유지한다.

## 공지·건의 답변 번호 생성기 보강 후 이어받기

코드 b5c746a505f7234312aadd69648c148192610f2c에서 공지/답변의 0·음수 생성 번호 INSERT를503으로 차단하고 답변 PK충돌을 같은 부모잠금/트랜잭션에서 최대3회 시도하도록 수정했다. 운영 모드/생성 알고리즘을 정하거나 다른 업무·SQL/JSP/CSS/JS/공통 설정을 변경하지 않았다. 상세는 [번호 생성기 연결 검증](../admin-generated-id-safety.md)을 따른다.

격리H2의 실제MyBatis/Spring트랜잭션으로 신규8개/전체103개 PASS, JSP38·Oracle88SELECT/24PARSE·HTTP86을 재검증했다. 실제Oracle에서 두번호 NUMBER(19,0)/PK를 메타데이터 조회만으로 확인했다. 실제Oracle 충돌/INSERT/rollback 성공을 이 결과로 대체하지 않는다. 후속 생성기는 양수long 반환/중복 충돌 계약을 합의하고 격리Oracle에서 재검증한다. 미확정세션/역할·업무코드/번호·답변정책 차단과 PR Open/Draft·dev병합보류는 유지한다.

## 세션 만료·비공개 건의 후속 연결

코드 e4977bcc7a405196f928cb480b35c11d13e90df8는 관리자 세션 속성 접근 중 만료/소멸을401로 거부한다. 회원번호·CSRF모델은 가드 통과후 지정하며 공지 제출토큰 저장소에도 적용한다. 업무 콜백 예외는 만료로 바꾸지 않고 기존 재전송/동시제출·권한·CSRF를 유지한다. 팀 로그인 모듈/실제 키·타입은 바꾸지 않았다. 자세한 경계/검증은 [세션 검증](../admin-session-lifecycle.md)을 따른다.

서비스 관리자는 다른 회원의 비공개 건의 본문/공식답변을 조회할 수 있다. 관리자 URL의 일반회원/역할회수는403이다. 8096의 ‘비공개 원문’은 테스트본문이고 잠금은 일반공개범위 표시다. 8096답변등록은 읽기전용으로 비활성, 8095는 계약미정503을 유지한다. 일반회원 자신의 일반서비스 화면을 구현한 결과는 아니다.

새10개/전체113·JSP38·Oracle88SELECT/24PARSE·HTTP88 PASS. 실제로그인/Oracle쓰기E2E는BLOCKED이며 세션만료Mock검증/H2/조회·구문 검사를 운영성공으로 확대하지 않는다. 원본/팀공통·다른업무·SQL/JSP/CSS/JS·의존성 보존. PR Open/Draft·dev병합보류 유지.

## 관리자 헤더 로그아웃 연결 준비

코드 929e59ca46d9eba66e6ab9b1b05729c9dac8a444에서 공통 헤더에 ‘로그아웃 · 연동 대기’를 추가했다. disabled/type=button·설명 연결을 사용하며 동작URL/폼/클릭핸들러나 임시API는 없다. 실제세션삭제/인증해제/이동은 수행하지 않는다. 서비스화면보기와 기존레이아웃/권한·미정계약차단을 유지했다. 로그인 담당자의 실제URL/HTTP메서드/CSRF·세션/SecurityContext/쿠키정리·이동계약을 받은뒤 공통처리에 연결한다. 상세 [로그아웃 인수인계](../admin-logout-integration.md).

이번113개/JSP38/HTTP88 PASS이며 관리자HTML68응답의 비활성·동작미연결과 PC6메뉴 헤더를 확인했다. SQL/스키마/Java업무코드변경이없어Oracle검사는 미재실행했고 이전88SELECT/24PARSE와 구분한다. 실제로그아웃·로그인/쓰기E2E는BLOCKED다. 버튼표시가 기능완료/병합승인은 아니며 Open/Draft·dev병합보류를 유지한다.

## 관리자 계정 드롭다운 최종 형태

92463da1dc685b607d13962c47ff31ab80a7c107에서 사용자 첨부 이미지/원본main.css의 계정팝업 구조로 구현했다. 활성 관리자트리거·아바타/화살표·220px흰색카드·역할표시·내정보/활동/포인트/업체신청/회원탈퇴/하단로그아웃이다. 실제 사용자이름 조회/가상로그인은추가하지않았다. 팝업은클릭/Enter로열고 Escape/외부클릭/Tab이탈/새로고침으로닫는다. 서비스화면보기는유지한다.

계정5항목/로그아웃은 실제담당URL·공통인증계약전 native disabled이며 동작URL/임시API가없다. [계정 메뉴 계약](../admin-logout-integration.md)을 받은뒤에만 실제처리에 연결한다. 현재113/JSP38/HTTP89·헤더68·Node구문·Chrome6메뉴PASS. 관리자전용새CSS/admin.js·16JSP캐시참조외업무/공통코드는보존했다. Oracle미재실행/실제인증·계정·쓰기BLOCKED·Open/Draft·dev병합보류 유지.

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
- commit·DDL·시퀀스소비·기존임시계정수정 없음. 회원/로그인 담당자의 시퀀스·UNIQUE·임시계정변경과 중복 실행하지 않는다. 실제로그인/공통로그아웃·Oracle서비스전체흐름 BLOCKED, Oraclecommit/다중세션경합·CI/다른PC NOT TESTED. 기존JSP38/HTTP89/Oracle조회112는이력이다. [재현/계약/증거](../admin-auth-point-verification.md).

## 2026-11-04 — 합의된 관리자 시퀀스3개 연결 완료

- 구현 `b40594945390eeaef1880272f02ef8b9ff6d1d40`. seq_service_notice/seq_suggestion_reply/seq_point_transaction을 각 Mapper의 정적 NEXTVAL과 공통 SequenceNoticeIdGenerator로 연결했다. 환경변수 모드 SEQUENCE를 명시하며 실패 시 임의 번호로 대체하지 않는다. 기본 인증/번호 설정·DDL·제약/계정 변경은 없다.
- 신규8개 H2 서비스 회귀를 추가해 전체126/실패·오류·skip0 PASS. 각기 다른 시퀀스 사용/서버actor, 재전송 추가소비없음, PK충돌재시도, 실패후행/잔액rollback과시퀀스비복구, 미확정답변/취소정책차단을 확인했다. 기존 공지 테스트Stub의 새 Mapper 메서드 누락으로 첫 compile 실패 후 보완했으며 최종 전체 package PASS다.
- Oracle SELECT88/PARSE27 PASS. NEXTVAL은 읽기 전용 도구에서 PARSE_ONLY로 처리한다. 실제 Oracle에서 포인트1개·공지1개·답변1개의 양수/미사용 번호를 발급해 총3개 소비했다. 테이블 행 생성/commit·시퀀스 생성/초기화·제약 변경은 없다. 별도 포인트 rollback-only12건/최종검증행0도 확인했다.
- JSP38/HTTP89·헤더68 PASS. 첫 cold-start 요청60초 지연은 준비후재요청200/전체PASS로 확인했다. 최신WAR배포동일/오류로그0·팀7파일/원본HTML/자산Check보존·테스트/이전생성기클래스WAR제외. 이전 생성기 .class만 확인해 제거 후 재포장한 단계는skipTests였고126PASS는 그 전 전체테스트실행결과다.
- seed_staff 역할4는반영됐으나 BCrypt/실제로그인·공통로그아웃은대기다. 업무코드/답변·공개소비·취소정책의미확정차단·Open/Draft·dev병합보류유지. Oracle실서비스전체흐름/commit·다중세션경합/새PC/CI는미검증. [설정/재현/증거](../admin-sequence-integration.md).

## 2026-11-04 — 공지·건의 Oracle rollback 쓰기 검증

- 도구 `9a44dd3e92dfb000bacfa1da015e382148c09fa7`. 서비스/Mapper/JSP/인증/정책 기본값은변경없음, 서비스 소스b405949 유지. 기존 tracked target/classes/config/mybatis-config.xml 로컬 변경은보존·Commit제외한다.
- 실제 Oracle PK/FK/컬럼과 활성트리거없음을 확인하고 test_admin_ 전용 비활성/차단 회원·공지·건의·답변만 생성했다. 새 도구는 --rollback-only 미지정 시접속전종료2, 한JDBC트랜잭션·finally명시적rollback·새연결검증행0을 확인한다. auth/기존계정·시퀀스·제약조건은건드리지않았다.
- Oracle17건 PASS:공지CLOB/audit/검색·수정·revision409·201BYTE제목12899·숨김/복구·미존재0행·원복, 비공개건의필터/종류범위·답변CLOB/audit/상태·reply PK00001·외래키02291·공지와답변다중Mapper rollback·타연결미노출·최종행0. 예상제약오류는정상검증이며 최종FAIL0이다.
- Maven test126/실패·오류·skip0 재실행PASS. Oracle17은별도항목이며JUnit수에합산하지않는다. 기존JSP38/HTTP89/전체Oracle조회88·PARSE27/포인트12/시퀀스번호3소비는b405949이력으로이번미재실행. 새번호소비0·commit/DDL/권한수정0·기존서버재시작없음.
- Mapper저장/필터와JDBC rollback 범위이며실제인증·Spring서비스Oracle전체흐름·다중세션동시성/commit은미검증이다. SINGLE_ACTIVE/답변추가·수정·삭제정책을확정하거나활성화하지않았다. 실제로그인/공통로그아웃·미확정계약차단·Open/Draft·dev병합보류유지. [재현/범위/증거](../admin-notice-inquiry-oracle-writes.md).

## 최신 리뷰·업체 요청 Oracle 검증과 다음 작업 (2026-11-04)

- 재현 명령·26개 결과·Oracle/H2/실제 인증 경계는 [리뷰 Oracle 보고서](../admin-review-oracle-writes.md)를 따른다. Maven test126개에 Oracle26개를 합산하지 않는다. 리뷰 H2/MockMvc16개는 권한·CSRF·기본 차단·시설 불일치·중복·경합·서비스 rollback을 포함하지만 실제 Oracle 동시성 시험은 아니다.
- 운영 코드/설정은 변경하지 않고 tools/Check-AdminReviewWrites.java와 문서만 추가/수정했다. 실제 로그인·Spring 서비스 전체 흐름은 BLOCKED, Oracle commit/다중 세션 경합·실제 공개 소비자/다른PC/CI는 NOT TESTED다. 기존 서버는 재시작/종료하지 않았다.
- 8095 /hankki는 실제 Oracle 서비스이며 인증/업무 계약을 충족해야 쓸 수 있다. 8096 /admin-fixture는 H2 읽기 전용으로 계속 변경405다. 이번 Oracle SQL 검증이 실제 관리자 로그인이나 미리보기 쓰기 활성화를 뜻하지 않는다.
- memberId(Long)/role4·시퀀스3개 합의는 유지한다. 로그인 담당자가 BCrypt/실제 로그인·공통 로그아웃 URL/메서드/CSRF/인증 종료/이동 경로를 알리면 먼저 정상 인증을 검증한다. 수동 세션/임시 관리자 없이 연결한다.
- 리뷰 소비 담당자와 목록/직접 상세/동적 COUNT·AVG의 활성·비숨김 조건을 확인하고 ADMIN_REVIEW_PUBLIC_READ_MODE를 정한다. 업체 요청 담당자와 실제 승인/반려 상태 및 요청 종류를 정한 뒤 나머지 ADMIN_REVIEW_REQUEST_*를 설정한다. 운영 기본값·추측 코드·SQL_CHECK_* 복사는 금지한다.
- 서비스는 현재 권한/CSRF·요청/리뷰 revision·현재 업체 시설 연결·활성/대기 상태를 계속 검증한다. Oracle Mapper 단독 호출이 이 업무 검사를 모두 수행한다고 가정하지 않는다. 계약 합의 후 승인된 환경에서 실제 인증·공개 소비자·동시 요청까지 검증한다.
- DB 시퀀스·제약조건 변경은 담당자가 수행한다. 기존 tracked target/classes/config/mybatis-config.xml 로컬 변경은 보존·Commit 제외한다. PR #1은 Open/Draft·미병합이며 팀 승인 전 dev를 직접 Commit/Push하거나 Ready/Merge하지 않는다.
