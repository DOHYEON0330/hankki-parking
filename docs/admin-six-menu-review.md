# 서비스 관리자 6개 메뉴 자체 리뷰·회귀 검증

최신 번호 생성 연결은 [시퀀스 검증](admin-sequence-integration.md)을 따른다. b405949에서 전체126개/JSP38/HTTP89·Oracle SELECT88/PARSE27을 통과했다. 아래 날짜별 이전 전체 메뉴 검증 수치는 이력이다.

2026-11-04 갱신: 세션 memberId(Long)·관리자 역할4는 합의 완료다. 신규 회귀5개와 Oracle Mapper 쓰기12건은 [최신 계약·검증](admin-auth-point-verification.md)을 따른다. 이 문서의 전체 메뉴95개 시점 실행 수치는 이전 이력이다.

후속 번호 생성기 보강과 최신103개 테스트는 [연결 검증](admin-generated-id-safety.md)을 따른다. 아래95개/6a1c6c5 결과는 전체메뉴 검토 시점의 이력이다.

2026-11-03 (Asia/Seoul). 검토 시작 head `9b7b035d4cfb41a50de50afd1a541ad9dfb96646`, 수정·검증 애플리케이션 `6a1c6c5fa40a47df22daa36d8633c8d4cacff8e8`. 문서 포함 최종 커밋은 PR head에서 확인한다. 통합한 dev는 `1597ff176278e50097b5888f994bdcea6cca823a`다.

**PR #1은 Open/Draft·미병합이며 dev 병합은 팀 승인 전 보류한다.** 기존 yohan-02의 10467ea 확인은 코드·문서 검토이며 독립 테스트 실행이나 병합 승인이 아니다. 새 APPROVED 리뷰/병합 승인은 확인되지 않았다.

## 검토 범위와 수정

각 메뉴의 Controller → 서비스 권한/검증/트랜잭션 → MyBatis SQL → DTO/revision → JSP/CSS/JS → 메뉴/오류 복귀를 검토했다. 인증·CSRF, 바인딩 허용 필드, SQL 바인딩, 원문 이스케이프, 잠금 순서·중복·rollback, 미확정 계약의 기본 차단을 포함한다.

| 발견 사항 | 수정과 검증 |
| --- | --- |
| 다른 메뉴의 오류도 공지사항 메뉴가 활성화되고 공지 목록으로 안내됨 | Advice가 요청 경로를 고정 목적지 목록과 대조해 원래 메뉴/복귀 링크를 지정한다. 홈·콘텐츠(리뷰/게시글/업체 요청)·건의·공지·포인트 설정·관리의 입력/인증 오류를 검증했다. returnUrl/Referer를 목적지로 사용하지 않는다. DB 오류의 비밀 상세 비노출도 유지했다. |
| 건의 답변과 일부 검색어가 짝이 없는 UTF-16 surrogate를 허용함. 공지 검색은 NUL 검사도 없었음 | 기존 OracleVarchar의 문자 검사를 재사용 가능한 isValidText로 분리해 답변·공통/공지 검색에서 JDBC 이전에 거부한다. 기존 VARCHAR BYTE 한도는 유지한다. 정상 보조 평면 문자(밥 이모지) 5,000자의 답변 왕복 저장도 H2에서 확인했다. 실제 Oracle의 잘못된 문자 저장/대체 동작을 시험한 것은 아니다. |

새 AdminSixMenuRegressionTest 7개를 수정 전 실행해 4개 실패/0오류를 재현했다. 수정 후 새 7개와 XML 문맥 2개를 통과했고, 최종 전체 95개가 통과했다. 보호 검증은 **모든 변경 URL 11개**에 대해 세션 없음/CSRF 없음/일반 회원/화면을 연 후 관리자 역할 회수를 검사하고 공지·답변·콘텐츠 상태·요청 결과·정책·거래가 변경되지 않았음을 확인한다.

## 메뉴별 결과와 남은 기능

| 담당 메뉴 | 검토·재검증한 현재 구현 | 남은 기능/연동 조건 |
| --- | --- | --- |
| 서비스 관리자 홈 | 기본 현황/7일 가입, 6개월·월요일 시작 6주 승인/회수 시각 기록, 공개 메시지/전체 제보 접수·28일 분포, 금액 부호별 포인트, API 원본 연결 시설 기록 | 주차 방식·개별 면의 부분 만료, GPS/인정·혼잡도 분류, 업무별 자동 지급/한도 초과 건수, 수집·정제 작업 이력. 저장된 사실을 업무 의미나 성공 이력으로 추정하지 않는다. |
| 콘텐츠 관리 | 게시글/댓글·대댓글 조회/검색/필터/페이지/숨김·복구, 리뷰 조회/공개 평균, 조건부 리뷰 숨김·복구 및 업체 승인·반려의 잠금/revision/동시성/rollback | 리뷰 공개 목록·직접 상세·평점 소비 계약과 실제 요청 종류/처리 코드가 필요하다. 다른 담당자의 일반 게시글/댓글 숨김 조회 조건도 통합 시 검증한다. 잘못 연결되거나 비활성인 업체 요청의 반려 정책은 임의 확대하지 않는다. 원문/별점/포인트를 자동 수정하지 않는다. |
| 건의 관리 | 공개/비공개·미답변/답변 필터, 분할 목록/상세, 집계, 조건부 공식 답변 등록·중복/경합 차단 | 실제 건의 코드/답변 번호 생성기/공식 답변 정책. SINGLE_ACTIVE는 팀의 명시적 선택 전 기본 차단이다. 답변 수정·삭제/추가 답변 수·일반 회원 소비 연결은 미확정이다. |
| 공지사항 관리 | 검색/사용 상태/페이지/상세/등록·수정·숨김/복구, 등록 폼 재전송 재사용, revision/서버 처리자/바이트 검증 | 새 공지 번호 생성 계약과 실제 로그인, 일반 화면의 사용 공지 소비 연동 확인. 기존 공지 수정/숨김은 신규 번호 계약과 분리하되 권한 검사는 유지한다. |
| 포인트 설정 | 기존 정책 선택/조회, 지급량·한도·사용 상태 수정, 기간/종류/기존 이력 보존, 최근 수정자·적용 시각, 입력/충돌 처리 | 최초 정책 데이터와 기간·지급 엔진 소비 계약, 정책의 이전 값 누적 이력, GPS 가산, 최소·최대 사용량/사용 활성 정책. 없는 테이블/정책을 만들지 않는다. |
| 포인트 관리 | 회원 잔액/거래 검색·필터·기간·페이지, 잔액/원장 대조, 원지급 전액 취소의 연결 이력/중복/동시성/rollback/NUMBER(19) 검사 | 실제 거래/원인 코드·거래 번호와 모든 원장 생산자의 잠금/트랜잭션 합의, 격리 Oracle E2E. 팀이 확인한 부족 잔액 전액 취소의 음수 허용은 유지한다. 일반 사용/임의 지급·차감까지 확대하지 않는다. |

## 팀이 확정할 계약과 현재 차단

| 계약/설정 | 확인할 내용과 현재 경계 |
| --- | --- |
| ADMIN_SESSION_MEMBER_ID_ATTRIBUTE | memberId(Java Long)로 합의 완료. 실제 로그인 구현/세션 발급은 대기다. 환경변수 미설정503·다른 타입401을 유지한다. auth는 화면용이고 권한 근거가 아니다. |
| ADMIN_SERVICE_ROLE_ID | 서비스 관리자4로 합의 완료. seed_staff 수정/실제 로그인은 대기다. 미설정503, 다른 역할/회수·사용중지·차단·탈퇴403을 유지한다. |
| ADMIN_SUGGESTION_TYPE | 실제 건의 inquiry_type. 없으면 건의 조회/쓰기 모두 차단한다. 문의 전체를 임의로 노출하지 않는다. |
| ADMIN_NOTICE_ID_MODE / ADMIN_REPLY_ID_MODE / ADMIN_POINT_TRANSACTION_ID_MODE | SEQUENCE로 합의된 seq_service_notice/seq_suggestion_reply/seq_point_transaction을 사용한다. 생성기 연결/실제 번호 발급 검증 완료. 기본값/DDL 변경은 없고 각 업무 정책/권한은 별도 차단한다. |
| ADMIN_SUGGESTION_REPLY_MODE | SINGLE_ACTIVE 선택 여부와 공식 답변 추가·수정·삭제 정책. 번호 준비와 함께 확인 후 등록을 허용한다. |
| ADMIN_REVIEW_PUBLIC_READ_MODE | VISIBLE_ONLY_DYNAMIC 선택 전 일반 목록·직접 상세·COUNT/AVG가 usable=Y/hidden=N 조건을 공유하는지 실제 담당자와 확인한다. 미설정이면 리뷰 상태 변경 차단. |
| ADMIN_REVIEW_REQUEST_TYPES / ADMIN_REVIEW_REQUEST_APPROVED_STATUS / ADMIN_REVIEW_REQUEST_REJECTED_STATUS | 업체 요청 종류와 승인/반려 저장 코드. 실제 DB에서 확인한 PENDING 외 값을 추정하지 않는다. 불완전/충돌 설정이면 처리 차단. |
| ADMIN_POINT_CANCELLATION_MODE / ADMIN_POINT_REWARD_TRANSACTION_TYPE / ADMIN_POINT_CANCEL_TRANSACTION_TYPE / ADMIN_POINT_CANCEL_SOURCE_TYPE | 전액 취소 GRANT_REVERSAL과 원지급/취소/원인 코드. 모든 거래 생산자의 회원 행 잠금·잔액/전체 원장 합계·원거래/request_key 중복 제약을 함께 확인한다. 미설정이면 취소 차단. |
| DB 쓰기·추가 업무 정책 | 사용자 승인된 공유 DB의 test_admin_ 전용 데이터로 Mapper 쓰기/rollback12건 완료. DDL·시퀀스·제약·기존 계정 변경은 담당자가 실행한다. 실제 로그인/서비스 전체 흐름·Oracle commit/다중 세션 경합은 별도 대기다. |

TEST_* 및 테스트 역할 9001/9002는 격리 메모리 DB 전용이다. 표의 연동 키를 추가로 기본 설정하거나 운영 값을 추측하지 않았다. 홈의 미정 통계는 대기 표시를 유지한다.

## 최종 검증 결과

| 검증 | 결과 | 정확한 범위 |
| --- | --- | --- |
| Java 11 / Maven wrapper 3.9.11 package | PASS | 전체 JUnit 95, 실패/오류/skip 0. 기존 88+신규 7. 실제 서비스/Mapper·트랜잭션을 격리 H2 Oracle mode에서 실행. |
| 기존 기능·권한·원자성 회귀 | PASS | 공지 CRUD/재전송, 콘텐츠·공식 답변·리뷰 처리, 포인트 설정·음수 취소/동시성·SQL 후 실패 rollback, 홈 집계와 XML 문맥/기존 보안 필터. |
| Jasper | PASS | JSP 38개 컴파일, 오류 0. |
| 실제 공유 Oracle | PASS | SELECT 88 + PARSE_ONLY 24 =112. 잠금 SQL과 변경 SQL은 DBMS_SQL.PARSE만 수행. 공유 DML/DDL 실행 없음. |
| 두 자체 Tomcat / HTTP | PASS | 현재 빌드 재배포/기동. HTTP 86: 기존 68+메뉴별 오류 8+업체 요청 인증 1+다른 변경 URL 인증 9. 실제 서비스 미설정 503, fixture 쓰기 405는 기대값. 최신 오류 로그 0. |
| Chrome 데스크톱 | PASS | 6개 사이드바 이동/활성 메뉴·가로 넘침 없음, 공지 등록/건의 답변/정책 저장 비활성, 정책 선택 조회, 포인트 취소 모달·음수 안내·Escape/초점 복귀, 잘못된 날짜 오류에서 포인트 목록 복귀. 수집된 warn/error 0. |
| 팀 코드·자산/배포 | PASS | 최신 dev의 메인 Controller/JSP·공통 header/CSS/로고/favicon 6개 내용 동일. 이번 공통 XML/보안/Mapper/의존성/CSS/JS 변경 없음. 원본 HTML SHA256 동일. 자산 버전 검사 0. 운영 WAR 테스트/H2/JUnit/fixture·옛 inc/head/footer 없음. 실제 배포 WAR와 빌드 WAR 해시 동일. |
| origin/dev 충돌 | PASS | git merge-tree --write-tree의 충돌 없음. dev는 변경/병합하지 않음. |
| 실제 로그인 및 Oracle 변경 전체 흐름 | BLOCKED | 미확정 계약·쓰기 정책·승인된 격리 Oracle 필요. H2 PASS를 이 항목의 PASS로 보고하지 않음. |
| 일반 사용자/다른 담당자 전체 E2E, 새 PC | NOT TESTED | 현재 팀 메인/지도 문맥·정적 자산 확인을 회원/식당/주차장 전체 업무 검증으로 확대하지 않음. |
| GitHub CI / 병합 후 dev 빌드 | NOT TESTED | 시작 head의 check-runs/statuses 0. 로컬 PASS는 CI 또는 팀 승인과 다름. 미병합이므로 병합 후 검증·병합 해시 없음. |

실행 명령·Oracle 환경변수·Tomcat 설정·다른 PC 준비는 [인수인계](handoff/admin-handoff.md)를 따른다. 이 검증에서 원본 HTML/공유 DB/다른 저장소·브랜치를 변경하지 않았다.

로컬 증거는 Git 제외 target-admin/의 six-menu-red.log(수정 전 실패), six-menu-green.log, six-menu-build.log, six-menu-jsp.log, six-menu-oracle.log, six-menu-http.log, http-results.json, surefire-reports/, six-menu-error.png에 있다. Clone에 이 파일들이 포함된다고 가정하지 않는다. 공개 자료/민감 정보는 새로 커밋하지 않는다.

## 다음 작업 순서

1. 로그인 담당자의 실제 세션 키/타입·role_id를 받고 어댑터/차단·회수 회귀를 연결한다.
2. 건의/거래/요청 코드·공지/답변/거래 번호·답변 정책과 공개 리뷰 소비 계약을 업무 담당자와 확정한다. 문서의 선택안을 실제 합의로 간주하지 않는다.
3. 승인된 격리 Oracle에서 정책 저장·공지·답변·리뷰 처리·음수 전액 취소의 성공/중복/경합/rollback을 실제 로그인과 함께 검증한다. 다른 원장 생산자와의 경합도 포함한다.
4. 홈의 미정 지표·일반 사용자 조회/평점·정책 이력/사용 정책은 근거가 확보되고 별도 요청된 범위만 구현한다. 팀 리뷰·필수 검사와 별도 병합 승인 후에만 PR 병합 절차를 진행한다.
