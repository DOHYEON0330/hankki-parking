# Draft PR #1 자체 코드 리뷰

2026-11-02, 검토 시작 head `caab82e453914718cd334b3fbace2ae1e91549f1`, base dev `24b09bcd8983d615523ed9fd25eaf51b93fc08f4`. 기준 PR의 109개 변경 파일을 대상으로 인증·인가/서비스·MyBatis SQL·DTO·JSP/JS/CSS·Spring XML·의존성·테스트/실행 도구·문서의 변경과 연결 관계를 검토했다. dev와 다른 담당자 브랜치는 변경/병합하지 않았다.

최초 리뷰 f42aa11·재개 5d76082·병합 전 문서 0206a7e는 이전 이력이다. 홈 집계 검증 시점은 **6074ac32779682f9a23e74994e7a17c5ca96c0fd**이며 최신 계정 메뉴 정리 기준은 **664a712ffb49d0bb8104c66bfc4aca99b8bda7e0**이며 최신 범위는 [admin-points.md](admin-points.md), 실행/미검증 경계는 [인수인계](handoff/admin-handoff.md)를 따른다. 결과는 이 PC의 검증이며 다른 PC에서 재실행한 결과가 아니다.

## 발견 및 수정

1. **P2 — Oracle BYTE 길이와 문자 수 검증 불일치.** 실제 팀 DB는 AL32UTF8이며 `tblServiceNotice.title`은 VARCHAR2(200 BYTE), `tblPost.hidden_reason`은 VARCHAR2(500 BYTE)다. 기존 검증은 각각 200/500글자를 허용해 한글·이모지가 Oracle 저장 제한을 초과할 수 있었다. 저장할 문자열의 유효 UTF-16 및 UTF-8 바이트 길이를 서버에서 검사하고 안내를 수정했다. 자동 절삭이나 DB 스키마 변경은 하지 않는다. 한글 67자 제목/167자 사유는 거부, 정확히 200/500바이트의 혼합 문자열은 허용한다.
2. **P2 — 인증 실패 화면의 잘못된 DB 장애 안내.** 모든 관리자 오류에서 dbConnected=false를 사용해 세션 계약 미설정/권한 거부도 DB 연결 오류처럼 표시했다. DB 접근 예외에만 별도 표시를 설정해 연결 경고를 표시하고, 인증·권한 오류는 실제 원인만 안내한다. 상태 코드와 접근 차단은 유지한다. 예외의 내부 접속 정보는 화면에 표시하지 않는다.
3. **검증 도구 보완.** DB 진단 도구의 이전 PARK_EAT_* 변수명을 실제 실행 설정과 같은 HANKKI_DB_*로 맞췄다. Oracle 검사에서 공지/콘텐츠/리뷰/건의 상태·공개 범위·숨김 해제 분기를 추가했고, 구문 검사에 DDL을 전달하지 못하도록 제한했다.

## 권한 및 무결성 검토

- 모든 관리자 업무 서비스에서 현재 회원 상태/정확한 단일 역할 행을 확인한다. 서버 세션의 합의된 양수 Long만 사용하며 요청의 actor/role 값은 인증에 사용하지 않는다.
- 15개 관리자 GET 경로를 무세션/일반 회원으로 각각 요청해 401/403과 업무 데이터 미반환을 확인했다. 기존 CSRF·권한 회수/차단/탈퇴·서버 작성자·동시 제출/충돌/rollback 검사를 유지했다.
- 실제 XML root/servlet 컨텍스트와 기존 Spring Security 필터를 격리된 테스트 DataSource로 로드했다. 서비스가 중복 생성되지 않고 트랜잭션 프록시가 적용되며, 기존 FacilityMapper와 /index 조회가 유지되는 것을 확인했다.
- 바인딩 검색, 고정 테이블 분기, 건의 종류 제한, 원문 이스케이프, 행 잠금과 revision 검사를 확인했다. 리뷰 변경 API나 일반 회원용 인증 우회를 추가하지 않았다.
- 테스트 Configuration은 admin-fixture 프로필에서만 사용한다. 운영 WAR에서 테스트 클래스/라이브러리가 제외되는 것을 검사한다.

## 검증 결과

| 항목 | 결과 |
| --- | --- |
| 수정 전 길이 회귀 테스트 | 재현: 3개 실패, 오류 0. 로그는 Git 제외 target-admin/review-regression-before.log |
| 수정 후 Java 11 Maven package | PASS: JUnit 33개, 실패/오류 0 |
| 실제 Oracle SELECT / 변경·잠금 SQL PARSE_ONLY | PASS: 60 + 12 = 72건. 공유 DB DML/DDL 실행 없음 |
| Jasper | PASS: JSP 클래스 27개, 오류 0 |
| 실제 WAR 및 읽기 전용 fixture HTTP | PASS: 32건. /index 200, 미설정 관리자 503, fixture 변경 요청 405 |
| Tomcat 9 두 실행의 최신 로그 | 시작 완료 각각 1건, SEVERE/ERROR/스레드 예외 0건 |
| Chrome 관리자 메뉴별 화면 | JSP/CSS/JS 로딩 및 콘솔 경고/오류 없음. 인증 오류에서 거짓 DB 경고가 사라짐을 확인 |

기존 초기 준비 지연 때문에 재기동 직후 /index 검사의 10초 제한 실패를 기록했다. 준비 조회가 200을 반환한 후 전체 HTTP 검사를 재실행해 통과했다. 첫 기동 완료를 곧바로 Oracle/JSP 준비 완료로 간주하지 않는다.

## 남은 경계

실제 로그인 세션/role_id/건의 코드, 번호 생성과 답변 정책, 리뷰 승인/반려·평점, 일부 대시보드 집계는 기존과 같이 연동 대기다. 실제 로그인과 격리된 Oracle 변경 전체 흐름은 BLOCKED다. 조회/구문 검사 및 H2 테스트를 Oracle 변경 성공으로 표시하지 않는다. 기존 공통 DB 환경변수 전환은 팀 실행 설정 확인이 필요하다. 이번 리뷰에서 다른 담당자 로그인/메인/CSS 및 기존 공통 XML을 추가 변경하지 않았다.

## 개발 재개 후 추가 리뷰 (2026-11-02, 5d76082)

- 공지 생성 준비 상태와 답변 정책 표시가 실제 번호 생성 계약의 미설정을 반영하지 않던 문제를 수정했다. 조회가 허용돼도 미준비 신규 저장은 화면 비활성/서비스 503으로 유지한다. 요청의 준비 상태 값은 바인딩하지 않는다. 관리자 검사는 준비 여부보다 먼저 실행한다.
- 입력 오류 400 후에도 준비 상태와 제출 토큰을 유지한다. 신규 ID가 필요 없는 기존 공지 수정/숨김은 별도 권한·CSRF·revision 검사를 유지한다. 준비 상태 자체는 인증/권한을 부여하지 않는다.
- 실제 목록의 임의 생성 번호와 맞지 않는 고정 번호 1 미리보기 링크/잘못된 안내를 제거했다. HTTP 검사는 목록에서 번호를 읽어 상세·수정 화면을 확인한다. 운영 데이터나 번호/역할 값을 임의 확정하지 않는다.
- 최신 dev 1597ff1의 공통 헤더·메인 `/` 경로 등 6개 파일을 개인 브랜치 65a7c20으로 병합했고 원격 dev와 동일함을 확인했다. 팀원 파일 추가 편집 없음. dev 자체의 변경/Push/병합 없음.
- PASS: JUnit 36개, 실패/오류 0; Jasper 28개; Oracle SELECT 60 + PARSE_ONLY 12; HTTP 38건; 두 Tomcat 오류 로그 0. 운영 WAR에 H2/JUnit/spring-test/fixture 없음. 관리자 CSS/JS 내용 변경 없음, 자산 해시 검사 통과.
- Chrome에서 최신 팀 메인 헤더/로고와 공지 목록→상세→수정 및 등록 화면을 확인했다. 저장 비활성/콘솔 경고·오류 0. 나머지 관리자 메뉴는 전체 HTTP 검사로 확인했다. 원본 HTML 해시 일치/미변경.
- 실제 로그인/Oracle 변경 E2E와 다른 PC 검증은 계속 BLOCKED/NOT TESTED다. 미확정 세션·역할·건의 코드·번호/답변 정책 설정은 변경하지 않았다.

## dev 병합 전 최종 재검증 (2026-11-02)

사용자의 병합 준비·팀 승인 확인 요청으로 90be7d4의 현재 코드를 다시 검증했다. 전체 범위·증거·상태 구분은 [admin-premerge-verification.md](admin-premerge-verification.md)를 따른다. 이번 세션의 애플리케이션/설정 변경은 없다.

- 최신 dev 1597ff1이 개인 브랜치에 포함되고 merge-tree 충돌이 없음을 확인했다. 현재 dev의 메인/공통 자산 및 보안 XML 7개는 동일하며 다른 팀원 feature 브랜치는 병합하지 않았다.
- Maven/JUnit 36개, JSP 28개, 실제 Oracle SELECT/PARSE 72건 및 메타데이터 31개 컬럼, HTTP 38건을 실제로 재실행해 통과했다. 기존 dev 대비 Maven 버전 선택 생략 13건도 동일하다. 운영 WAR 테스트 전용 산출물 없음.
- 관리자 PC 6메뉴·메인, 검색·상세·모달·Escape·초점 복귀와 읽기 전용 확인 버튼 비활성, 콘솔 오류/경고 0을 확인했다. 기존 일반 회원/식당/주차장 전체 E2E는 현재 dev의 메인/Facility 회귀와 구분해 NOT TESTED다.
- PR 추가 줄의 비밀값 패턴 검사 0건. 기존 dev/과거 Git 이력의 DB 접속값은 별도 기존 위험이며 환경변수 전환만으로 폐기되지 않는다. DB 담당자에게 자격 증명 교체/사용처 갱신 확인을 요청한다. 실제 값 출력·복사·교체·Git 이력 재작성 없음.
- GitHub 리뷰 승인/댓글은 시작 시 0, Check Runs/statuses 0이다. rules API 403/protection API 404로 유효 보호 규칙 전체는 미확인이다. 로컬 테스트 성공이나 mergeable=true를 팀 승인/CI 성공으로 취급하지 않는다.
- 팀원 명시적 승인이 없어 PR Open/Draft 유지·병합 보류다. 저장소 소유자에게 PR 대화로 리뷰를 요청하고 문서 변경만 개인 브랜치에 Commit/Push한다. dev 변경/Ready 전환/Merge 및 병합 후 테스트는 수행하지 않는다.

## 포인트 기능 추가 리뷰 (2026-11-02, b33be83)

- F-31-01~04/ERD/DDL/DML과 실제 Oracle 3개 포인트 테이블·잔액·UNIQUE/제약/트리거를 대조했다. 빈 종류·정책·거래에 임의 코드/초기값을 넣지 않았다. 없는 사용 정책/GPS 가산/정책 누적 이력을 구현한 것처럼 표시하지 않는다.
- 정책 수정은 관리자/CSRF/허용 필드·행 잠금/revision을 검사한다. 지급 종류·기간/이전 거래는 보존하고 시각·수정자는 서버에서 기록한다. BigDecimal로 실제 NUMBER(19)를 보존한다.
- 취소는 ADMIN_POINT_* 5개 계약이 모두 있을 때만 허용한다. 현재 권한과 원지급 종류/상태/revision, 기존 취소, 회원 잔액/거래 합계를 확인한다. 취소 거래와 잔액을 같은 트랜잭션에 반영하며 중복/동시 요청·원자적 UPDATE·DB UNIQUE·rollback을 검증했다.
- 기존 음수 허용 취소 명세와 최신 사용자 음수 방지 지시의 차이를 기록하고 신규 음수를 거부한다. 기존 음수와 탈퇴 자료는 보존한다. 임의 지급/차감은 서버에서 차단한다.
- PASS: 전체 51개(기존 36+포인트 15), 실패/오류 0; JSP 38; Oracle SELECT 82+PARSE_ONLY 18=100; HTTP 56; Tomcat 오류 0. 정책 입력/서버 처리자·19자리 잔액·검색/기간/회원 스코프·중복/동시 취소·실제 SQL 이후 rollback 포함.
- 기존 콘텐츠/건의/공지/리뷰 업무 파일·팀 공통 CSS/DB XML은 변경하지 않았다. 사이드바/포인트 헤더/대시보드 링크와 테스트·검증 도구를 확장했다. 브라우저 설정·검색·회원 정합성·읽기 전용 모달/콘솔을 확인했고 운영 WAR 테스트/fixture는 제외했다.
- 실제 로그인·격리 Oracle 쓰기 E2E는 BLOCKED다. 생산자·코드/기간·번호·request_key 공간·합산 기준은 팀 계약이 필요하다. Draft PR과 승인 전 dev 병합 보류를 유지한다.

## 팀 리뷰 반영 재검증 (2026-11-03)

- GitHub yohan-02의 실제 댓글과 첨부 명세를 대조했다. 승인된 스캔/트랜잭션/@Mapper/DB 환경변수 구성을 유지했다. 로그인 세션 키는 미확정이며 기존 권한 차단을 유지했다.
- 부족 잔액 원지급 전액 취소를 음수 허용으로 수정(fb14ecb). 원지급/회원 잠금·revision·합계 일치·UNIQUE·재시도·단일 트랜잭션·처리자 검사는 유지했다. 일반 사용/임의 지급·차감은 확대하지 않았다. NUMBER(19) 범위도 검사한다.
- 새 회귀 21개로 기존 정책 실패 3/오류 3을 먼저 재현(RED)하고 수정 후 21개 PASS. 전체 57개 실패/오류 0, Maven package/Java 11 PASS. 동시 같은 원지급은 한 번만 취소해 -700, 서로 다른 원지급도 잔액 손실 없이 -110, 실제 SQL 후 강제 실패는 잔액 300/기존 이력으로 rollback한다.
- 관리자 head/footer 100% 이동(bf9842d) 및 모든 관리자 include 갱신. 팀 메인/공통 header/CSS/승인 XML 불변. JSP 38개 및 전체 관리자 HTTP 렌더링 PASS. 증분 WAR의 옛 JSP 두 개 잔재는 생성 경로/해시 확인 후 제거해 재포장했다. 최종 WAR 테스트/H2/JUnit/fixture 및 옛 공통 JSP 없음.
- 실제 Oracle SELECT 82/PARSE_ONLY 18 PASS; 잔액 NUMBER(19,0)·음수 금지 CHECK 없음/원지급 및 request_key UNIQUE 확인. 공유 DML/DDL 없음. 이것은 실제 취소 E2E 성공이 아니다.
- 두 자체 Tomcat 시작, HTTP 56 PASS, 최신 로그 오류 0. 첫 /index 10초 제한 실패는 준비 조회 200 후 56건 재실행 PASS. Windows PowerShell 5의 UTF-8 스크립트 파싱 실패는 문서 기준 PowerShell 7로 실행해 해결했다.
- Chrome 설정/회원/검색/취소 모달·음수 안내·Escape/초점 복귀·비활성 저장과 기존 화면을 확인했다. 원본 HTML 해시 동일, 기존 디자인/CSS/JS 내용 변경 없음.
- 서비스 관리자 전용 Claude 개발 지침은 docs/CLAUDE.md에 있으므로 후속 개발 시작 시 해당 문서를 명시적으로 읽어야 합니다. 루트 지침을 다시 만들지 않는다. 상세 [복구 기록](admin-recovery-20261103.md), [포인트](admin-points.md).
- BLOCKED: 실제 로그인/미확정 코드·번호/격리 Oracle 변경 E2E. NOT TESTED: 새 PC, 다른 담당자 전체 회원·식당·주차장 E2E, GitHub CI(Checks 없음), 병합 후 빌드. 팀 승인 전 PR Draft/병합 보류.

## 팀원의 수정 확인과 검증 경계 동의 (2026-11-03)

[yohan-02 확인 댓글](https://github.com/yohan-02/hankki-parking/pull/1#issuecomment-6592085590)의 검토 대상은 `10467eaedfa45505e7f6fa566008922e56b02fe3`다. 코드·문서를 읽어 음수 전액 취소/일반 사용·임의 지급·차감 유지, admin/inc 이동·옛 참조 제거, docs/CLAUDE.md 이동을 확인했다. 추가 코드 수정 요청은 없다.

팀원은 테스트를 직접 실행하지 않고 기존 개발 보고 수치로 확인했다. 팀원의 독립 재실행 PASS 또는 GitHub APPROVED 리뷰로 기록하지 않는다. 이번 반영은 문서 변경이며 기존 테스트 결과를 새 실행 결과로 보고하지 않는다.

미확정 세션 키/타입·관리자 역할·건의/포인트 코드·공지/답변/포인트 번호 생성 방식은 팀 확정 전 차단하는 데 동의했다. 공유 Oracle 조회·구문 검사 및 H2 테스트는 실제 Oracle 쓰기 성공이 아니며 계약 확정 후 격리 Oracle E2E가 필요하다는 경계도 확인했다. **병합 승인은 아니므로 Open/Draft·dev 병합 보류를 유지한다.**

## 리뷰 숨김·복구/업체 요청 처리 검증 (2026-11-03, d87d4f2)

- F-26-01~05/F-30-02와 실제 Oracle를 대조했다. 상태 코드·요청 종류는 실제 데이터/제약에 없어 추측하지 않고 명시적 계약으로 차단한다. 공개 소비자도 아직 미연동이다.
- 리뷰·요청 revision/현재 권한/CSRF, 요청→업체 관계→리뷰 잠금과 시설 일치, 중복/비활성/미존재 차단을 적용했다. 승인 숨김+처리 결과는 단일 트랜잭션, 반려는 요청만 변경한다. 원문/점수/포인트를 보존한다.
- 실제 hidden_reason500 BYTE/result_note1000 BYTE를 적용했다. 승인 사유는 양쪽에 저장하므로500 BYTE다. 처리자는 서버 updated_by, 처리 시각은 SYSDATE다. 별도 컬럼/스키마를 만들지 않는다.
- 신규16 포함 전체73개 실패/오류0 PASS, Java11 package/Jasper38 PASS. 기본/불완전 계약, 권한 회수·차단·탈퇴, 원문/점수 보존, 동시 같은 요청/같은 리뷰/직접 숨김 경쟁, SQL 이후 강제 오류의 양쪽 rollback을 검증했다.
- 실제 Oracle84 SELECT+24 PARSE_ONLY=108 PASS. 최초 Java 인자의 PowerShell 파싱 오류는 인자를 인용해 재실행했다. 공유 DML/DDL 없음. 운영 WAR 테스트/H2/JUnit/fixture 제외, 자산 Check0.
- 최신 두 자체 Tomcat/HTTP62 PASS·로그 오류0. Chrome 리뷰 상세의 공개 집계/숨김 모달, 업체 승인/반려 모달·바이트 안내·Escape/초점 복귀·비활성 제출/이스케이프 원문/콘솔 오류0 확인. 가로 넘침 없음. 팀 CSS/JS/로그인/공통 XML·다른 업무 코드 불변.
- BLOCKED: 실제 로그인·일반 소비자 목록/직접 상세/평점 연결·격리 Oracle 쓰기 E2E. NOT TESTED: 새 PC/다른 팀원 전체 E2E/GitHub CI·병합 후 빌드. PR Open/Draft·dev 병합 보류. 자세한 계약·소스·다음 순서는 [리뷰 관리](admin-review-moderation.md)를 따른다.

## 서비스 관리자 홈 기록 집계 검증 (2026-11-03, 6074ac3)

- F-39-01·원본과 실제 Oracle를 대조했다. 신규 지표는 저장된 승인/회수 시각·원본 전송/제보 시각·처리 금액 부호·API 원본 연결에 한정한다. 고유 계정·인정/GPS·자동 지급/수집 성공으로 추정하지 않는다.
- 원본시각/오늘·28일/미래 제외, 월별/ISO월요일 시작6기간, 빈 결과와 미확정 대기, BigDecimal 합계, 현재 사용/공개 조건과 원본키/등록일·수정일 구분을 검증했다. 모든 조회는 기존 관리자 권한 검사 후 실행한다. SQL바인딩/허용 기간 고정·위치/비공개 원문 미반환, 기존 쓰기 차단 유지.
- 전체88(기존73+신규15)·Java11 package PASS, JSP38, 실제Oracle88SELECT+24PARSE112, HTTP68 PASS. 0실패·오류. 브라우저 월/주·표·새로고침 기간유지·168셀·전용CSS/가로넘침 없음·콘솔오류0 확인.
- 최초 메타데이터 도구의 잘못된 process_status는 실제 analysis_status 확인 후 고쳤다. 첫 미리보기 기동의 H2 TIMESTAMP-UNKNOWN 오류는 테스트 데이터 날짜 Timestamp 바인딩으로 고치고 기동 회귀를 추가했다. 첫HTTP500/실패로그는 보존하며 최종68건 PASS·최신로그오류0과 구분한다. 제품 OracleSQL은 해당 오류를 포함하지 않는다.
- 수정 뒤 실제8095와 최종 WAR의 모든 파일 내용을 해시 대조해 차이0을 확인하고 정상 서버를 재사용했다. 8096 fixture만 재기동했다. 운영 WAR 테스트자료/H2/JUnit 제외, 자산Check0·원본HTML해시 동일. 공유 DML/DDL·공통XML·다른 업무/CSS/JS 변경 없음.
- 주차 방식별 만료·GPS/인정·수집/정제·업무별 포인트 등 미확정 지표는 BLOCKED. 실제 관리자 로그인/타 담당자 전체E2E·새PC·GitHubCI/병합후 검증을 완료로 표시하지 않는다. PR Open/Draft·dev병합 보류. 자세한 근거와 범위는 [홈 집계](admin-dashboard-metrics.md).

## 담당 6개 메뉴 전체 자체 리뷰·회귀 (2026-11-03, 6a1c6c5)

- 홈/콘텐츠/건의/공지/포인트 설정/포인트 관리의 Controller·Service·Mapper/SQL·DTO/revision·JSP/CSS/JS와 인증/CSRF/트랜잭션/바인딩/원문 이스케이프를 검토했다. 상세 메뉴별 결과·미완료·팀 계약은 [전체 리뷰](admin-six-menu-review.md)를 따른다.
- 오류가 모두 공지 메뉴/목록으로 복귀하는 문제, 건의 답변·일부 검색의 잘못된 UTF-16/NUL 검증 누락을 수정했다. 새7개에서4실패/0오류를 먼저 재현한 뒤 수정했다. 허용 복귀 경로는 서버의 고정 목록이며 외부 returnUrl/Referer를 신뢰하지 않는다.
- 전체95개 테스트 실패/오류/skip0·Java11 package PASS. 기존 공지/게시글·댓글/건의/리뷰/포인트/홈의 변경·중복·경합·rollback 회귀를 재실행했다. 모든 변경11URL의 비로그인/CSRF누락/일반회원/페이지를 연 뒤 역할회수 차단을 확인했다. 정상 보조평면문자5000자 답변 왕복은 H2에서 검증했다.
- Jasper38/Oracle88SELECT+24PARSE112/HTTP86 PASS. 공유 DML/DDL 없음. 두 자체 Tomcat 최신 오류0·배포WAR와 빌드WAR 해시 일치·WAR테스트자료 제외·자산Check0·원본HTML해시 동일. 팀dev 메인/공통자산6개 동일, 이번 공유XML·의존성·다른 업무/CSS/JS 변경 없음.
- Chrome6메뉴·정책선택·미리보기 저장차단·취소모달/음수안내/Escape/초점복귀·잘못된날짜 오류의 포인트목록복귀/활성메뉴·가로넘침없음·수집warn/error0 확인. 오래된 탭 제어 지연은 같은 Chrome의 새 검증 탭으로 복구했다.
- git merge-tree 충돌없음. 실제 로그인/격리Oracle쓰기/미확정 정책은 BLOCKED, 새PC/타담당자전체E2E/CI·병합후검증은 NOT TESTED. 팀확정전 차단·Open/Draft·dev병합보류 유지. 현재 결과를 과거 팀원의 독립 테스트 또는 병합 승인으로 기록하지 않는다.

## 공지·건의 답변 번호 생성기 후속 검증 (2026-11-03, b5c746a)

- 생성기가0/음수여도 공지/답변INSERT를 시도하고 답변PK충돌을 즉시 실패하던 경계를 보강했다. 기존 포인트처럼 양수 검사 후 저장하며 답변은 부모잠금·revision·활성답변확인·같은트랜잭션 안에서 최대3회 시도한다. 운영 생성기 방식/코드/인증은 임의확정하지 않았다.
- 새8개에서4실패/1오류를 먼저 재현하고 수정후8개/전체103개 실패·오류·skip0 PASS. 실제MyBatis와 현재SpringTransactionInterceptor/H2로 잘못된번호·PK충돌후성공·3회소진·기존행보존·중복/권한/준비차단·삽입후강제오류rollback을 검증했다. 테스트를 운영WAR에 포함하지 않는다.
- Oracle메타데이터2조회로 공지/답변ID가NUMBER(19,0)/PK임을 확인했다. Mapper88SELECT+24PARSE112/JSP38/HTTP86 PASS. 공유DML/DDL없음, 자체두Tomcat최신오류0·배포WAR해시일치, CSS자산Check0·원본HTML해시동일·팀공통6파일동일. 코드3파일/테스트1파일 외 업무/UI·SQL·의존성·공통설정 변경없음.
- Chrome공지목록/등록·건의분할/등록버튼비활성·가로넘침없음·수집warn/error0. 현재조회/구문/H2를 실제Oracle충돌/쓰기/로그인E2E성공으로 표시하지 않는다. 실제Oracle쓰기BLOCKED, 다른PC/전체타업무/CI·병합후검증NOT TESTED. 상세 [번호 생성기 연결 검증](admin-generated-id-safety.md).

## 관리자 세션 만료·비공개 건의 회귀 (2026-11-03, e4977bc)

- 세션식별 후 소멸/속성읽기·쓰기 중 만료가NullPointer/IllegalState로500을 일으키는 문제를 재현했다. AdminSessionAccess가 세션API접근만401로 변환하고 관리자번호/CSRF요청속성은 가드성공후 지정한다. 업무 콜백 IllegalState는 그대로 전파하고 실패후재시도/동시같은토큰1회처리를 보존했다.
- 테스트준비DTO없는getter 컴파일오류는 테스트를 고쳐 별도로그보존. 그후 제품RED신규10중5실패/2오류→GREEN전체113/실패오류skip0. 6메뉴9조회/11변경URL의 만료401/모델비노출/DB무변경, 다른회원 비공개건의·공식답변 관리자200/일반회원·역할회수403을 확인했다.
- Java11package/JSP38/Oracle88SELECT+24PARSE112/HTTP88 PASS. 공유DML/DDL없음. 새WAR두자체Tomcat·최신로그오류0·배포WAR동일·테스트/H2/JUnit제외·원본HTML동일·자산Check0·팀공통6파일동일. 팀로그인/공통XML·SQL·JSP/CSS/JS·의존성 변경없음.
- 사용자가 지정한selectedId URL은 fixture에서 비공개원문이표시된다. ‘비공개 원문’은실제차단메시지가아닌테스트본문이다. Chrome원문/답변등록비활성/가로넘침없음·수집warn/error0. 운영인증미정503/실제쓰기BLOCKED·타업무전체/새PC/CI·병합후NOT TESTED를 유지한다. 상세 [세션 검증](admin-session-lifecycle.md).

## 관리자 헤더 로그아웃 UI 준비 (2026-11-03, 929e59c)

- header.jsp에 native disabled/type=button·aria설명·미정안내를 가진 로그아웃버튼추가. 기존CSS재사용, 동작URL/폼/핸들러·임시API/환경변수 없음. 팀로그인·Java업무/SQL/공통설정/CSS/JS·다른업무 보존.
- 기존113개/실패오류skip0·JSP38·HTTP88 PASS. HTTP관리자HTML68응답에서 비활성/설명/동작미연결검증. 새WAR자체두Tomcat·로그오류0·배포WAR동일·테스트제외·자산Check0·원본HTML동일·팀공통6파일동일. Chrome1920px의6메뉴 겹침/가로넘침/수집warn/error0 확인.
- SQL미변경으로Oracle은이번미재실행(NOT TESTED); e4977bc의88SELECT/24PARSE PASS는이력으로구분. 실제공통로그아웃·로그인/Oracle쓰기BLOCKED, CI/새PC/타업무전체·병합후NOT TESTED. 계약확정전URL추측/버튼활성화하지않는다. [로그아웃 연동조건](admin-logout-integration.md).

## 원본 계정 드롭다운 형태 적용 (2026-11-03, 92463da)

- 첨부이미지와원본main.css/user-menu를읽어 관리자트리거·관아바타/화살표·220px팝업·프로필구분선·5계정항목/로그아웃을같은순서로구성했다. 트리거aria-expanded/controls·hidden disclosure, 클릭/Enter/Escape초점/외부클릭/Tab/pageshow접기를검증했다. 5항목/로그아웃은native disabled·URL/폼/임시API없음유지.
- 관리자에한정한admin-account.css추가, admin.js접기동작·공통head/header·16JSP자산해시참조변경. 공통/다른팀원CSS·JS·Java업무/SQL·인증값보존. 113/실패오류skip0·JSP38·Node구문·HTTP89/헤더68PASS, 새WAR두서버최신로그0/배포동일·테스트제외·원본해시동일·자산Check0·팀6파일동일.
- Chrome6메뉴에서220px/내부화면범위·모든미연결항목차단·가로넘침없음·수집warn/error0 확인. 영역지정캡처지연은일반화면캡처로복구. SQL미변경/Oracle이번미재실행, 실제계정/로그아웃·로그인/쓰기BLOCKED·CI/새PC/타업무전체·병합후NOT TESTED. [최종UI/계약](admin-logout-integration.md).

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
