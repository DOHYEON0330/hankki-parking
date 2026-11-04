# 서비스 관리자 통합 안내

2026-11-04 후속: 시험 아이디는 seed_staff로 사용자 확인 완료다. [로그인 전 6메뉴 회귀](admin-prelogin-regression-20261104.md)에서 Maven126개·JSP38·HTTP89/헤더68·JS 구문/자산 검사를 재실행해 PASS했다. 추가 오류가 재현되지 않아 운영 소스는 변경하지 않았다. 최종 통합 커밋과 실제 인증/헤더 연결은 대기다. 비밀번호를 기록하지 않고 미확정 업무 계약·로그아웃 비활성·Open/Draft·dev 병합 보류를 유지한다. 아래 이전 단계의 수치/대기 사유는 해당 시점 기록이다.

2026-11-04 로그인/로그아웃 계약은 수신·원격96d8ed6 대조 완료다. [최종 통합 검증 준비](handoff/admin-auth-integration-checklist.md)를 따른다. memberId(Long)/role4, GET·POST /auth/logout·토큰 없음·세션 무효화·/map 계약을 받았으며 seed_staff 역할/암호 수정 완료는 담당자 통보다. 시험 아이디 seed_staff는 확정됐고 최종 통합본/실제 인증·헤더 연결은 대기다. 이번에는 문서만 갱신하며 서버/DB/로그아웃 비활성·관리자 자체 CSRF·미확정 업무 계약·Open/Draft·dev 병합 보류를 유지한다. 아래126/Oracle26 등은 직전 검증 이력이다.

2026-11-04 최신 추가 검증은 [리뷰·업체 요청 Oracle 쓰기](admin-review-oracle-writes.md)26건·Maven test126개 PASS다. 서비스 소스/시퀀스 연결은b405949 그대로다. test_admin_ 전용 행은 모두rollback·새 연결 잔존0이고 기존 계정/권한·포인트·DDL·시퀀스/제약조건을 변경하지 않았다. SQL_CHECK_*는 미커밋 검증 표식이며 운영 계약이 아니다. 공개 소비자/업체 요청 상태·종류·실제 로그인/로그아웃과 서비스 전체 흐름은 계속 대기다. 이전 공지/건의17건 및 포인트12/전체조회·JSP/HTTP 검증은 이번 미재실행 이력이다. Open/Draft·dev 병합 보류를 유지한다.

2026-11-02, `origin/dev`의 `24b09bcd8983d615523ed9fd25eaf51b93fc08f4`에서 만든 `feature/admin-dohyun` 작업이다. 기존 로컬 프로젝트를 덮어쓰지 않고 별도 Git 작업 트리에서 구현했다. PC 관리자 화면을 우선하며 모바일 전용 기능은 추가하지 않았다. 최우선 디자인은 사용자가 지정한 hankki-all.html이며, 상세 이식 기준은 admin-ui-reference.md에 기록했다.

사용자의 개발 재개 요청 후 최신 dev `1597ff176278e50097b5888f994bdcea6cca823a`를 개인 브랜치에서 통합했다(65a7c20). 팀원이 추가한 메인 `/`·공통 헤더/CSS/로고 등 6개 파일은 그대로 유지한다. 이후 사용자 요청으로 포인트 기능을 추가했으며 현재 애플리케이션 기준은 b40594945390eeaef1880272f02ef8b9ff6d1d40이며 계정 팝업 정리는664a712에서 반영했으며 현재 관리자 표시·비활성 로그아웃만 유지한다. 이후 origin/dev fa103ca4f9fc993b9cce0d17a971e868cc014bb0의 단일 MyBatis 설정 변경을 개인 브랜치37638f8에 추가 통합했다. XML 서식 충돌은 팀 dev 파일 그대로 채택했으며 기존 mapUnderscoreToCamelCase=true 값도 유지했다. 최신 범위/쓰기 계약은 [admin-points.md](admin-points.md)를 따른다.

## 구현 범위

| 영역 | 구현 | 연동 경계 |
| --- | --- | --- |
| 공통 | 헤더·계정 메뉴·사이드바·활성 메뉴·서비스 화면 링크, 검색·페이지 이동·확인창·오류·빈 결과 | 기존 로그인 화면·회원/업체/시설/포인트 담당 기능은 수정하지 않음 |
| 대시보드 | 회원·업체 계정·시설·오늘 콘텐츠, 노출 콘텐츠·사용 공지·업체 리뷰 요청 대기 집계 | 기본 집계·가입 차트 외 승인/회수 시각 기록·접수 분포·금액 부호별 변동·API 원본 연결 추가. 주차 부분 만료/GPS·인정/자동지급 분류·수집/정제 작업 상태는 연동 대기 |
| 공지 | 목록·검색·상태 필터·상세·등록·수정·숨김/복구 | 번호 생성 계약 필요. 같은 등록 폼 재전송은 같은 결과로 이동 |
| 커뮤니티 | 게시글·댓글·대댓글 목록/상세·검색·상태 필터·숨김/복구, 게시글별 연결 댓글 | 타인 원문·별점 편집 및 물리 삭제 없음. 일반 사용자 조회의 숨김 조건은 해당 담당자와 통합 필요 |
| 건의 | 공개 범위·답변 상태·제목/내용/작성자 검색, 목록과 상세/답변 분할 화면, 미답변/월별/답변 시간 집계, 공식 답변 등록 코드 | 건의 코드·번호 생성·답변 등록 정책 미설정 시 쓰기 차단 |
| 리뷰 | 실제 리뷰·업체 요청 목록/상세·검색·페이지 처리, 원문 비교, 운영 요약 | 숨김/복구·승인/반려 API/트랜잭션과 동적 공개 집계 구현. 실제 상태 코드·공개 소비자 계약 미확정 시 쓰기 차단. 원문 수정 없음 |
| 포인트 | 정책 선택·기존 정책 수정/사용 상태·회원 잔액/거래 조회·검색/필터/페이지·명시적 계약이 필요한 원지급 취소 | 기본 취소 차단, 부족 잔액 전액 취소 시 음수/중복/동시성/rollback 검증. 미정 사용 정책·정책 누적 이력·임의 수동 지급/차감은 미지원 |

요구분석서 F-26/F-28/F-29/F-30, 기능명세서, 화면설계서 32~33·44~47쪽, 실제 팀 dev 코드를 대조했다. 최신 지시에 따라 원본 HTML의 크기·폰트·색상·프레임·건의 분할·콘텐츠 탭·게시글 댓글·확인 모달을 우선 반영했다. 모든 차트와 미구현 통계를 완료했다고 표시하지 않는다.

## 실제 DB 계약과 인증

팀 dev 설정의 Oracle 21에 **읽기 전용** 접속해 메타데이터와 SQL을 확인했다. 실제 `tblAuth`는 `auth_id`, `member_id`, `role_id`를 사용한다. 첨부 DDL/ERD의 `role_code` 구조와 다르므로 실제 DB를 우선했다. 운영 스키마를 변경하거나 테이블·데이터를 생성/삭제하지 않았다.

팀 dev/cook 소스, 로컬 요구사항 폴더와 ZIP, DOCX, eXERD 내부 XML, DDL, DB 컬럼 설명을 검색했다. 관리자 회원번호를 저장하는 세션 계약, 관리자 역할 번호의 의미 매핑, 건의 종류 코드의 확정값은 발견하지 못했다. DB의 건의 데이터도 없어 종류 값을 확인할 수 없었다. 별도의 개인 개발 사본에 있는 임의 인증·코드값은 팀 계약으로 채택하지 않았다.

`ConfiguredSessionIdentity`만 실제 로그인 세션에 맞게 연결하면 된다. 현재는 지정한 서버 세션의 **양수 Long 회원번호**만 허용한다. 요청 파라미터나 역할 문자열로 로그인하지 않는다. 실제 로그인 모듈이 Principal/CustomUser를 사용하면 이 어댑터를 교체한다. 기본 관리자·가짜 로그인·권한 우회는 없다.

모든 서비스 요청은 현재 DB의 사용·차단·탈퇴 상태 및 역할을 다시 확인한다. 단일 역할 요구에 따라 역할 행이 정확히 하나일 때만 허용한다. 모든 관리자 변경 요청에 세션 CSRF를 검사한다. `security-context.xml`의 기존 로그인 골격은 변경하지 않았다. 현재 팀 기본 Spring Security 사용자만으로 관리자 회원번호 계약이 성립하지 않는다.

| 환경변수 | 의미 | 기본 상태 |
| --- | --- | --- |
| `HANKKI_DB_URL` | Oracle JDBC URL | 로컬 XEPDB1 주소 |
| `HANKKI_DB_USERNAME`, `HANKKI_DB_PASSWORD` | 로컬 실행 계정 설정 | 빈 값. 저장소에 실제 값 없음 |
| `ADMIN_SESSION_MEMBER_ID_ATTRIBUTE` | 합의된 memberId(Java Long) 세션 속성 | 코드 기본값 없음. 실제 로그인 연결 전/미설정 시503 |
| `ADMIN_SERVICE_ROLE_ID` | 합의된 서비스 관리자 역할4 | 코드 기본값 없음. 실제 계정의 현재 DB 역할도 별도 검사 |
| `ADMIN_SUGGESTION_TYPE` | 실제 건의 `inquiry_type` | 미설정 시 건의 기능 503 |
| `ADMIN_NOTICE_ID_MODE` | SEQUENCE:seq_service_notice 사용 | 기본값 없음. 미설정 시 신규 등록 차단 |
| `ADMIN_REPLY_ID_MODE` | SEQUENCE:seq_suggestion_reply 사용 | 기본값 없음. 답변 정책/종류/권한도 별도 확인 |
| `ADMIN_SUGGESTION_REPLY_MODE` | 공식 답변 등록 정책 | 미설정 시 등록 차단 |

`RANDOM_LONG`은 팀이 선택할 수 있는 번호 생성 **제안**이며 기본값이 아니다. 기존 팀 생성기가 확정되면 `NoticeIdGenerator`를 교체한다. `SINGLE_ACTIVE`도 건의당 활성 답변 하나를 등록하는 **명시적 선택안**이다. 최대 답변 수/수정/삭제 정책이 미확정인 ERD를 임의 확정하지 않도록 기본적으로 쓰기를 막는다. 테스트에서 사용하는 9001/9002 등은 메모리 DB 전용 값으로 운영 설정에 사용하지 않는다.

번호 생성 설정은 `NoticeIdGenerator.isConfigured()`를 통해 화면에 반영한다. 운영 환경변수 어댑터는 정확한 명시적 모드일 때만 준비 상태가 된다. 신규 공지의 버튼과 건의 답변 작성란은 미준비 시 차단하고, 서비스도 권한 검사 후 SQL 쓰기 전에 거부한다. 직접 제공하는 팀 생성기 어댑터는 준비된 것으로 취급하므로 지연 설정형 어댑터는 readiness를 재정의해야 한다. 공지 수정/숨김은 신규 번호 생성 여부와 분리한다. 어떤 준비 상태도 권한/CSRF/revision 검사를 대체하지 않는다.

## 무결성과 변경 처리

- MyBatis 바인딩과 고정된 SQL 분기로 검색·상태·대상을 처리한다. 사용자 입력을 테이블명/컬럼명으로 치환하지 않는다.
- 콘텐츠 원문은 `c:out`으로 표시한다. 게시글·댓글 숨김은 원문을 수정하지 않는다.
- 변경 시 행 잠금(`FOR UPDATE WAIT 5`)과 내용/상태/수정자 등을 포함한 지문을 확인한다. DATE의 초 단위 정밀도만으로 동시 변경을 판단하지 않는다.
- 댓글에 없는 `hidden_reason` 컬럼을 만들거나 사용하지 않는다. 등록자와 작성자도 임의로 같은 의미라고 해석하지 않는다.
- 공식 답변은 건의 행을 잠그고 활성 답변을 재확인한다. 선택한 SINGLE_ACTIVE 정책에서 동시/반복 등록은 409로 거부한다. 원문의 공개 범위를 바꾸지 않는다.
- 수정자·등록자는 서버의 관리자 번호로 결정한다. 처리자 요청값을 바인딩하지 않는다.
- 별도 일반 변경 이력 테이블은 만들지 않는다. 기존 수정자·시각·숨김 사유 컬럼을 사용한다.

## 공통 설정 변경과 영향

팀의 단일 DispatcherServlet, `/WEB-INF/views/` JSP resolver, `/resources/**`, 기존 `/index` 및 최신 dev의 `/`를 유지한다. 별도 관리자 서블릿을 추가하지 않는다.

`root-context.xml`에 비밀번호를 저장하는 기존 설정을 환경변수로 전환했다. 실행 담당자는 기존 승인된 접속 정보를 로컬 환경에 설정해야 한다. 드라이버는 직접 Oracle JDBC를 사용한다. Java/Spring 및 기존 의존성 버전은 변경하지 않았다. H2는 테스트 범위로만 추가했고, 기존 JUnit 4도 테스트 범위로 제한했다. 초기 연결을 백그라운드에서 준비하고, 연결 대기를 30초로 두어 로컬 기동 직후 짧은 대기 제한으로 조회가 실패하는 문제를 보완했다.

Mapper는 `@Mapper` 인터페이스만 스캔하며 하위 Mapper XML을 읽는다. 기존 `FacilityMapper`에는 이 등록용 annotation 한 줄만 추가했다. Service·트랜잭션은 root, Controller·Advice·관리자 인터셉터는 servlet에 등록하여 중복 생성을 피한다. 공통 회원/업체 화면, 기존 보안 설정, 팀의 공통 CSS는 변경하지 않았다. 신규 CSS는 관리자 페이지에서만 로드한다.

## 실행과 검증

Java 11 / Maven wrapper 3.9.11 / Spring MVC 5.3.39 / Tomcat 9.0.122 / Oracle 21을 사용했다. 시스템 JAVA_HOME은 변경하지 않았다.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-11.0.32.101-hotspot'
.\mvnw.cmd -Padmin-validation package
.\tools\Verify-AdminJsp.ps1 -TomcatHome 'C:\dev\apache-tomcat-9.0.122'
.\tools\Start-AdminServer.ps1 -NoBuild
```

팀 dev는 `target/` 산출물을 추적하고 있다. 이를 삭제하거나 커밋하지 않도록 `admin-validation` 프로필에서만 `target-admin/`을 사용한다. 기본 빌드 경로는 유지한다. 이번 최초 기본 빌드가 갱신한 세 개 클래스만 원래 dev 버전으로 복원했다. 원본 사본의 미커밋 변경은 보존했다.

`Start-AdminUiPreview.ps1`는 **테스트 소스 전용** 메모리 DB·읽기 전용 렌더링 서버를 루프백 8096에 띄운다. 운영 WAR와 로그인은 사용하지 않으며, POST/PUT/DELETE를 405로 거부한다. 저장 버튼도 비활성이다. 실제 운영 로그인 성공을 의미하지 않는다. `-Stop`은 기록한 PID와 catalina.base가 일치하는 해당 서버만 중지한다.

`Check-AdminQueries.java`는 환경변수로 구성한 Oracle에서 SELECT를 실행하고 변경 SQL은 `DBMS_SQL.PARSE`로 **구문만** 검사한다. INSERT/UPDATE/DELETE/DDL은 실행하지 않는다. 결과에 인증 정보나 실제 회원/비공개 원문을 출력하지 않는다.

| 검증 | 결과 |
| --- | --- |
| Java 11 Maven package, JUnit 단위/통합 | PASS. 상세 건수는 진행 기록/최종 보고 참고 |
| H2 Oracle mode에서 실제 Mapper SQL·CRUD·권한·CSRF·동시 제출·변경 충돌·실패 후 트랜잭션 rollback | PASS. Oracle 변경 실행 증거는 아님 |
| 실제 Oracle 조회/변경 SQL 구문 | PASS. 공유 DB의 변경 실행은 미수행 |
| 실제 Tomcat 운영 WAR 기동·설정 미완료 접근 차단·기존 지도 조회 | 검증 결과는 진행 기록 참고 |
| Jasper 전체 JSP 컴파일, JS 구문, WAR 테스트 라이브러리/fixture 제외 | PASS |
| PC 브라우저 메뉴·검색·페이지·원문 텍스트·건의 분할 화면 | 검증 결과는 진행 기록 참고 |
| 운영 로그인 및 실제 Oracle 등록/수정/숨김/답변 전체 흐름 | BLOCKED: 인증·코드·번호/답변 정책 계약 및 격리된 Oracle 테스트 환경 필요 |
| 리뷰 승인/반려·일반 공개 평점 반영 | BLOCKED: 처리 코드와 일반 사용자 조회 계약 필요 |
| 설계서의 나머지 대시보드 차트/분석 | BLOCKED: 원본 패널 배치 적용, 미확정 집계 연동 대기. 근거가 없는 수치·이력은 생성하지 않음 |

Draft PR에서 공통 설정, 실제 역할 테이블 차이, 로그인 어댑터, 답변 정책, 리뷰 상태/평점 연동을 검토한다. 팀원 리뷰와 승인이 끝나기 전에는 dev에 병합하지 않는다.

현재 UI 검증은 Maven113개/Jasper38개/HTTP89건 PASS다. 최신 dev 설정 통합37638f8에서 Maven113개·Oracle SELECT88/PARSE24·Tomcat/HTTP89건을 다시 통과했다. 공유 DML/DDL은 실행하지 않았다. Jasper38/Node/Chrome 계정 메뉴 결과는 동일한 UI 코드92463da의 검증이다. 최신 메뉴별 검토·수정·남은 계약은 [전체 리뷰](admin-six-menu-review.md)를 따른다. 상세는 admin-review-moderation.md와 admin-validation.json을 따른다. 포인트 결과와 H2/실제 Oracle 쓰기 차이는 admin-points.md를 따른다. 이번에는 최신 메인 공통 자산과 실제 fixture 공지 번호의 상세·수정을 포함한다. 최초 UI 검증에서는 원본과 JSP의 1365px PC 화면 주요 크기/색상 및 모달·필터를 비교했다. 이번 변경은 관리자 CSS/JS를 바꾸지 않았고 Chrome에서 공지 동선/저장 비활성 및 팀 메인 헤더/로고를 확인했다. 고정 예시 번호 링크는 제거했다. 상세 근거와 미완료 항목은 admin-validation.json을 참고한다.

Draft PR: https://github.com/yohan-02/hankki-parking/pull/1. 팀 공유용 문구는 admin-team-message.md에 작성했다. 외부 메신저로 전송하지 않았다.

90be7d4에서 병합 전 전체 검증을 다시 수행한 결과와 팀 승인 전 보류 조건은 [admin-premerge-verification.md](admin-premerge-verification.md)를 따른다. 로컬 테스트 통과와 GitHub CI/실제 로그인·Oracle 쓰기/다른 팀원 전체 E2E 성공을 구분한다. 현재 PR은 미병합이며 후속 담당자의 origin/dev 기반 브랜치는 실제 병합 확인 후 생성한다.

포인트 추가 후 기존 콘텐츠·건의·공지·리뷰 업무 코드와 팀 공통 CSS/DB XML은 유지했다. point 전용 패키지/Mapper/JSP/CSS와 기존 메뉴·포인트 링크, 테스트/검증 도구만 확장했다. 원지급 전액 취소의 음수 허용은 2026-11-03 팀 리뷰로 확정됐다. GRANT_REVERSAL을 사용하며 실제 ADMIN_POINT_* 코드/번호·인증이 미확정이면 기본 차단이다. 관리자 head/footer는 WEB-INF/views/admin/inc/에 있고 기존 공통 header.jsp는 보존했다. 서비스 관리자 전용 Claude 개발 지침은 docs/CLAUDE.md에 있으므로 후속 개발 시작 시 해당 문서를 명시적으로 읽어야 합니다.

리뷰 후속 구현은 [admin-review-moderation.md](admin-review-moderation.md)를 따른다. ADMIN_REVIEW_* 4개 계약은 기본 미설정이며 이전 로그인/업무 코드 차단을 유지한다. Oracle에 저장형 평점 컬럼이 없어 활성·비숨김 COUNT/AVG 쿼리를 제공했으며 실제 공개 화면 적용은 담당자와 확인해야 한다.

관리자 홈 집계의 정확한 의미/날짜·범위는 [admin-dashboard-metrics.md](admin-dashboard-metrics.md)를 따른다. source_type 의미를 임의 생성하지 않고 실제 DB 제약의 API 원본 연결만 분류한다. 기존 공유 CSS/JS는 유지하고 dashboard-metrics.css를 해당 페이지에서만 읽는다. 사용자 본문·정밀 위치·비공개 원문을 통계에 반환하지 않는다.

6개 메뉴 전체 리뷰에서 오류의 원래 메뉴/목록 복귀와 잘못된 유니코드 답변·검색어 검증을 수정했다. 인증·거래/요청/건의 코드·번호/쓰기 정책의 기본 차단과 팀 승인 전 Draft·병합 보류는 유지한다. 실제 로그인/격리 Oracle 쓰기·다른 담당자 전체 E2E는 로컬 회귀와 구분한다.

최신 후속 보강은 [번호 생성기 연결 검증](admin-generated-id-safety.md)을 따른다. 공지·답변의 양수 번호 반환 검사와 답변 PK충돌 최대3회 시도만 추가했다. 기존 권한·답변 부모잠금·원문·트랜잭션과 미정 계약 기본차단을 유지한다. Oracle 생성 방식/스키마/운영 설정 변경은 없다.

최신 [세션 만료·비공개 건의](admin-session-lifecycle.md)를 따른다. 관리자 세션 접근의 만료500을401로 거부하며 새로그인/세션/키·타입을 만들지 않는다. 관리자는 공개여부와 무관하게 건의/공식답변을 조회하고 관리자URL 일반회원·역할회수는403이다. 실제로그인·Oracle쓰기 미검증/차단은 그대로다.

관리자 헤더의 비활성 로그아웃 UI와 실제공통처리 연결조건은 [로그아웃 인수인계](admin-logout-integration.md)를 따른다. 버튼표시/안내만 준비했고 URL/폼/이벤트·Controller·인증해제는 추가하지 않았다. 계약과 실제로그아웃E2E가확정되기전 차단/Draft/병합보류를 유지한다.

현재 계정UI는 관리자 트리거→220px 계정 드롭다운이며 [계정 메뉴](admin-logout-integration.md)를 따른다. 관리자 표시·로그아웃만 유지하며 일반 회원5항목은 사용자 요청으로 제거했다. 로그아웃만 공통 계약 전 비활성이다. 이번664a712에서113개/JSP38/HTTP89·Chrome6메뉴를 재검증했고 Oracle SQL은 미변경으로 미재실행했다. 직전37638f8의112건PASS는 이력이다. 회원/로그아웃 URL은 추정하지 않았다.
