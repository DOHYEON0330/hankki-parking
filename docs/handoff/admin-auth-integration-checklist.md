# 관리자 로그인·로그아웃 통합 검증 준비

2026-11-04 후속: `b1ccf81` 병합과 헤더 로그아웃 연결은 [요한 브랜치 통합 기록](../admin-yohan-integration-20261104.md)을 따른다. 아래 표의 실제 계정 로그인·Oracle 항목은 아직 남아 있고, 헤더 연결 항목은 코드 연결과 DB 없는 HTTP 확인까지 끝났다.

2026-11-04 (Asia/Seoul). 전달받은 계약과 원격 소스를 확인한 준비 문서다. **최종 통합 커밋 수신 대기이며 실제 로그인·로그아웃 시험을 완료한 결과가 아니다.** PR #1은 Open/Draft·미병합, dev 병합은 팀 승인 전 보류한다.

## 확인 근거와 현재 상태

- 담당자 브랜치: `feature/main-member-yohan`, 확인 커밋 `96d8ed615177c7ad711806d4a5cb47fe0f305133` ([변경 내용](https://github.com/yohan-02/hankki-parking/commit/96d8ed615177c7ad711806d4a5cb47fe0f305133)). 이 브랜치를 수정하거나 관리자 브랜치에 병합하지 않았다.
- 관리자 시작 head: `9e48fcff2d85a29ad91ff90111f20cb10ecc9a1b`. fetch 후 확인한 dev는 `fa103ca4f9fc993b9cce0d17a971e868cc014bb0`다. `git merge-base --is-ancestor` 결과 로그인 커밋은 관리자/dev 어느 쪽에도 포함되지 않았다.
- 담당자는 형준 담당자 코드와 통합한 뒤 시험할 예정이라고 전달했다. 남은 정보는 **최종 통합 브랜치·정확한 커밋·담당자의 시험 결과**다. 시험 아이디는 seed_staff로 사용자 확인 완료이며 다시 요청하지 않는다. 최종 통합 커밋은 아직 전달되지 않았고 예전96d8ed6을 최종 통합본이라고 가정하지 않는다.
- 로그인 담당자는 test_kim으로 로그인/로그아웃을 확인했다고 보고했다. seed_staff는 역할4/비밀번호 수정 완료를 보고했지만 직접 로그인 시험은 하지 않았다고 밝혔다. 이후 실제 관리자 로그인을 별도로 검증한다.
- 사용자가 정확한 시험 아이디를 **seed_staff**로 확인했다. 이전 하이픈/밑줄 혼용은 해결됐으며 변환하거나 기존 계정을 수정하지 않는다. 비밀번호·해시·세션 쿠키는 이 문서/PR/로그에 기록하지 않는다. 최종 통합본 배포 뒤 정상 로그인 폼에서 시험한다.
- 후속 회귀의 마지막 fetch에서 origin/feature/main-member-yohan은 `b1ccf816d6748c0eb45a2dd9ab05d236a704adfb`로 갱신됐다. 이 관측은 최종 통합본 통보/승인이 아니다. 계약 대조 기준96d8ed6과 새 원격 head를 구분하고 최종 대상 통보 뒤 변경 범위/충돌/인증을 다시 확인한다. 현재 관리자에 새 커밋을 병합하지 않았다.

## 받은 계약과 코드 대조

| 항목 | 전달 내용 / 96d8ed6에서 읽어 확인한 내용 |
| --- | --- |
| 회원번호 | `ADMIN_SESSION_MEMBER_ID_ATTRIBUTE=memberId`, 실제 Java Long. AuthDto.SESSION_MEMBER_ID와 MemberDto.memberId/Controller의 세션 저장을 확인 |
| 관리자 역할 | `ADMIN_SERVICE_ROLE_ID=4`. 화면용 AuthDto.role은 admin이며 실제 관리자 권한은 기존 AdminAuthorization이 DB에서 매 요청 확인 |
| 화면용 세션 | `auth`: id, nickname, role(member/food/park/admin), blocked. 관리자 권한 근거로 사용하지 않음 |
| 로그인 화면 | GET `/auth/login` |
| 로그인 처리 | POST `/auth/login`, 필드 `id`, `pw`, `back`. BCrypt 비교 후 탈퇴 거부, 세션 ID 변경, memberId/auth 저장. 차단 회원은 안내 화면으로 이동하며 관리자 권한을 주지 않음 |
| 공통 로그아웃 | `/auth/logout`, 전달된 허용 메서드는 GET·POST. Controller의 공통 핸들러는 메서드 제한 없는 RequestMapping이며 두 메서드를 처리할 수 있음 |
| 공통 CSRF | 담당자 계약은 토큰 없음. 확인한 security-context에서 Spring Security CSRF가 꺼져 있음. 최종 통합 커밋에서도 이 계약이 유지되는지 다시 확인 |
| 종료/이동 | AuthController.logout에서 `session.invalidate()` 후 `redirect:/map`. 최종 URL에는 실제 Context Path를 붙임 |
| DB 준비 | 담당자 통보: seq_member/seq_auth/seq_service_notice/seq_suggestion_reply/seq_point_transaction, tblMember.login_id의 UQ_LOGIN_ID, tblAuth.member_id의 UQ_AUTH_MEMBER_ID. 이번 준비 작업에서는 DB 접속/DDL/DML을 실행하지 않음 |

현재 읽은 로그아웃 코드의 명시적 처리는 세션 무효화다. Spring SecurityContext/remember-me/인증 쿠키를 따로 지우는 호출은 확인되지 않았다. 최종 통합본에서 사용하는 인증 상태와 세션 저장 방식을 확인한 뒤 재접근 차단으로 검증한다. 세션 무효화만 읽고 모든 인증 상태 정리를 시험했다고 기록하지 않는다.

**관리자 변경 API의 자체 CSRF는 유지한다.** AdminNoticeInterceptor는 `/admin/**`에 등록돼 있고 변경 요청의 `_csrf`를 검사한다. 공통 로그인/로그아웃에 토큰이 없다는 계약을 관리자 전체 CSRF 해제로 확대하지 않는다. 기존 revision·재전송·현재 DB 역할·업무 계약 차단도 유지한다.

## 최종 통합 커밋을 받으면 수행할 절차

### 1. Git과 통합 대상 확인

저장소 루트에서 다음 조회를 수행한다. 로컬 변경이 있으면 먼저 보존 방법을 정한다. 기존 tracked `target/classes/config/mybatis-config.xml` 변경을 삭제/덮어쓰기하거나 통합 커밋에 섞지 않는다. 필요하면 별도 작업 트리에서 검증하고 강제 reset/clean/Push를 사용하지 않는다.

```powershell
git status --short
git fetch origin
if ($LASTEXITCODE -ne 0) { throw 'Fetch failed.' }
git branch --show-current
$adminAuthIntegratedCommit = Read-Host '담당자가 확정한 최종 통합 커밋'
git cat-file -e "${adminAuthIntegratedCommit}^{commit}"
if ($LASTEXITCODE -ne 0) { throw 'Final integrated commit is not available locally.' }
git show --no-patch --format=fuller $adminAuthIntegratedCommit
git diff --stat "HEAD...${adminAuthIntegratedCommit}"
git merge-tree --write-tree HEAD $adminAuthIntegratedCommit
if ($LASTEXITCODE -ne 0) { throw 'Review integration conflicts before any merge.' }
```

위 명령은 작업 브랜치를 병합하지 않는다. 대상 브랜치·커밋과 변경 범위를 확정한 뒤 개인 브랜치에서 안전하게 통합하고 팀원 코드를 보존한다. dev에 직접 Commit/Push하지 않는다. 최종본이 squash/rebase됐다면96d8ed6의 조상 여부만으로 포함/미포함을 단정하지 말고 실제 인증 코드와 계약을 대조한다.

원격 AuthController/AuthDto/MemberService/MemberMapper와 관리자 root/servlet 스캔·트랜잭션·JSP resolver·URL 중복을 확인한다. 현재 관리자 Mapper 패턴은 `classpath*:mappers/**/*.xml`, 인터페이스 스캔은 `@Mapper`다. 담당자의 현재 `mappers/MemberMapper.xml`을 임의 이동/복제하지 않는다. 추후 `mappers/member/`로 옮길 때도 동일 namespace의 XML이 중복 로딩되지 않는지 검사한다. 담당자가 제공한 sequence.sql을 다시 실행하지 않는다.

### 2. 환경·빌드·서버

승인된 HANKKI_DB_URL/USERNAME/PASSWORD는 [전체 실행 인수인계](admin-handoff.md)의 안전한 환경변수 절차로 현재 프로세스에 준비한다. 아래 JDK/Tomcat 경로는 각 PC 설치 위치로 바꾼다. `.env` 자동 로드를 가정하지 않는다.

```powershell
$adminAuthJdkHome = 'C:\Program Files\Eclipse Adoptium\jdk-11.0.32.101-hotspot'
$adminAuthTomcatHome = 'C:\dev\apache-tomcat-9.0.122'
$env:JAVA_HOME = $adminAuthJdkHome
$env:Path = (Join-Path $adminAuthJdkHome 'bin') + ';' + $env:Path
$env:ADMIN_SESSION_MEMBER_ID_ATTRIBUTE = 'memberId'
$env:ADMIN_SERVICE_ROLE_ID = '4'
$env:ADMIN_NOTICE_ID_MODE = 'SEQUENCE'
$env:ADMIN_REPLY_ID_MODE = 'SEQUENCE'
$env:ADMIN_POINT_TRANSACTION_ID_MODE = 'SEQUENCE'
.\mvnw.cmd -Padmin-validation package
if ($LASTEXITCODE -ne 0) { throw 'Integrated build/tests failed.' }
# 서버/PID/포트와 기존 실행 창을 먼저 확인하고 필요한 배포 시점에만 실행:
.\tools\Start-AdminServer.ps1 -TomcatHome $adminAuthTomcatHome -NoBuild
```

이미 실행 중인8095는 새 환경변수/소스를 자동 반영하지 않는다. 코드/환경이 다르면 기존 인스턴스의 소유 PID·catalina.base를 확인하고 해당 서버만 필요한 시점에 재기동한다. Start-AdminServer.ps1은 중복 실행을 거부하고 `-Stop`은 해당 로컬 서버를 식별해 종료하는 별도 선택이다. 이번 준비 작업에서는 서버를 재기동/종료하지 않았다. 8096 미리보기나 다른 Java/IDE 프로세스는 건드리지 않는다.

SEQUENCE 설정은 합의된 기존 시퀀스를 선택할 뿐 생성하지 않는다. ADMIN_SUGGESTION_REPLY_MODE·ADMIN_REVIEW_*·포인트 원지급/취소/source 계약은 임의로 채우지 않는다. 인증 설정만으로 미확정 업무 쓰기가 활성화되면 실패다.

### 3. 실제 브라우저·HTTP 검증표

실제 서비스 기본 URL은 `http://127.0.0.1:8095/hankki`다. 실제 Context Path가 바뀌면 아래 모두 함께 바꾼다. 비밀번호는 정상 로그인 폼에서 입력하고 쿠키/세션 원문을 캡처·로그로 공유하지 않는다. 시퀀스/제약조건/기존 계정 변경 없이 우선 인증·조회·차단을 검증한다.

| 항목 | 실행과 통과 기준 | 준비 시점 결과 |
| --- | --- | --- |
| 로그인 화면 | `/auth/login?back=%2Fadmin%2Fdashboard` 렌더링·정상 POST 폼. 잘못된 비밀번호는 인증 실패·관리자 접근 불가 | BLOCKED:최종 통합본 대기·아이디 seed_staff 확정 |
| 정상 관리자 | 확인한 시험 아이디로 로그인→`/admin/dashboard`, 세션 memberId가 실제 Long·DB 현재 역할4. 세션 값/쿠키를 노출하지 않고 검사 | BLOCKED |
| 6개 메뉴 | `/admin/dashboard`, `/admin/community`, `/admin/suggestions`, `/admin/notices`, `/admin/points/settings`, `/admin/points` 조회·검색·페이지·CSS/JS·콘솔/서버 오류 | BLOCKED |
| 일반/업체 계정 | 정상 로그인 절차로 회원·업체 역할2/3의 관리자 접근403. 공유 계정 역할을 변경하거나 가상 세션을 만들지 않음. 승인된 계정이 없으면 BLOCKED | BLOCKED |
| 자체 CSRF | 관리자 변경 API에 유효한 로그인만 있고 `_csrf`가 없거나 틀리면403·DB 무변경. 업무 계약이 미정이면 올바른 CSRF라도 기존 차단 | BLOCKED |
| 로그아웃 계약 | 같은 인증 컨텍스트에서 공통 POST 로그아웃→`/hankki/map` 이동. 필요하면 별도 새 로그인으로 GET 계약도 확인 | BLOCKED |
| 헤더 연결 | 공통 처리 검증 후 관리자 헤더를 Context Path를 반영한 POST 폼에 연결. 실제 서비스만 활성화하고8096은 비활성 유지. 별도 로그아웃 API를 만들지 않음 | NOT TESTED:연결 미구현 |
| 종료 후 재접근 | 직접 관리자 URL/비공개 자료/이전 변경 폼·이전 세션 식별자로 재접근 시401·무변경. 뒤로가기/새로고침·Cache-Control:no-store·세션 만료도 확인 | BLOCKED |
| 플래시·쿠키 | 로그아웃 플래시 메시지로 새 익명 세션/JSESSIONID가 생길 수 있음. 쿠키 존재만으로 판정하지 않고 이전 인증과 memberId/auth·보호 자료 접근이 해제됐는지 검사 | BLOCKED |
| 일반 화면 회귀 | `/map`·로그인/가입·회원/업체 기존 화면과 Mapper 로딩·URL 중복·404/500/Console 오류 | BLOCKED |

헤더 연결 시 `tools/Verify-AdminHttp.ps1`과 관련 헤더 회귀도 함께 조정한다. **기존89건 도구는 실제 서비스의 인증 설정 미지정503·비활성 로그아웃을 기대한다.** memberId/role4를 설정한 통합 서버에 그대로 실행하면 기대값이 달라진다. 새 실제 인증 세션의 미로그인401/일반·업체403/관리자200·로그아웃 후401과 fixture의 비활성/변경405를 분리해 검증하고, 기존 도구의 실패를 무시하거나 서비스를503으로 되돌려 통과시키지 않는다.

## 기록과 협업

현재 이번 작업의 PASS는 전달 계약/원격 코드 대조·문서 링크/명령 구문 검사다. 실제 로그인·로그아웃·6메뉴·Oracle 서비스 쓰기를 새로 실행하지 않았다. 직전 Maven126·리뷰 Oracle26/잔존0은9e48fcf에 기록한 이력이며 이번 재실행 수치가 아니다.

최종 통합본 검증 때 실제 커밋·환경·수행 항목을 PASS/FAIL/BLOCKED/NOT TESTED로 기록한다. 미확정 업무 계약을 지키고 승인된 test_admin_ 데이터 외 공유 자료를 변경하지 않는다. 변경이 필요하면 feature/admin-dohyun에 Commit·Push하고 PR #1/인수인계를 갱신한다. 최종 통합 커밋 수신이나 로컬 PASS를 팀의 dev 병합 승인으로 해석하지 않으며, 별도 승인 전 Open/Draft·dev 병합 보류를 유지한다.
