# Hankki Parking 서비스 관리자 개발 지침

2026-11-11 최신: 요한 `10b1c0b`(`7d1a8ee`), 형준 `2dd3668`, 식당 업체 `a3b48d1`, 주차장 업체 `bca0a98`(업체 화면 전체, 대표 사진은 공유 DB 저장으로 맞춤) 병합, 헤더 내 주차장 버튼 `7fe6a2e`. Maven 309개, JS 39개, JSP 92개, HTTP 109건, Oracle SELECT190/PARSE144 PASS, 주차장 쿼리 18개 FAIL(문자열 id, 화면 동작은 확인). JSP 검사는 출력의 `오류 개수`까지 본다. 지도 영역 조회는 11-05에 넣었다. 지도는 영역별로 종류당 200곳까지만 읽는다. 쓰기 요청은 같은 출처만 통과한다. 롤백·잠금 수치는 `ce61ef1` 기준: 롤백 쓰기 31건, 잠금 6건 PASS. 공유 DB의 제보 정책과 300자 칼럼은 이미 적용되어 있어 SQL을 다시 실행하지 않는다. 현재 할 일은 [다음 작업](handoff/next-steps.md)을 먼저 읽는다.

2026-11-05 Commit·Push 인수 검증: 실행 코드 **b67d59d**. Claude가 사용량 제한에 멈추기 전 소스 Commit·Push는 이미 완료했으며 로컬과 실제 원격이 일치했다. 이번에 Java 11/Maven **166개**, JSP **62개**, HTTP **109건**, Oracle **SELECT147/PARSE87**, 변경 JS **4개** 구문 검사를 다시 통과했다. 추가 제품 소스·설정 변경이나 DB 쓰기·DDL·시퀀스 발급 없이 문서와 PR을 정리한다. PR #1 **Open/Draft**, dev 병합 보류를 유지한다.

[최신 검증·계약 설정 주의점](admin-commit-recovery-20261105.md)을 먼저 읽는다. 로컬 Restart의 명시적 활성 설정과 서버 코드의 기본 차단을 구분한다. 이 인수에서는 실행 설정·업무 코드·DB를 변경하지 않았다.

## 이전 단계 기록 (당시 기준)

아래 날짜별 결과와 미시험/미통합 설명은 과거 상태이며 최신 상태는 위 보고서를 따른다.

2026-11-05 최신: 코드 `c0f5381`. 요한 `aae7d62`, 익성 `43fdc02`, 형준 `49e2921`까지 병합. Maven 153개, JSP 62개, HTTP 109건, Oracle SELECT144/PARSE81, 쓰기 롤백 31건, 잠금 6건 PASS. 공유 DB에 커밋되는 쓰기는 NOT TESTED다. 현재 할 일은 [다음 작업](handoff/next-steps.md)을 먼저 읽는다. 2026-11-05 추가: 사용자 지시로 건의 답변, 리뷰 숨김, 업체 요청, 지급 취소 설정을 `tools/Restart-AdminServer.ps1`에서 켰다. 코드 기본값은 없다. 값의 근거와 팀 확인 대상은 next-steps에 있다. 아래는 이전 기록이다.

2026-11-04 인수 검증: 코드 `b3df995`, Claude 인수 기준 `17a017a`. 업체 승인·회수의 공통 행 잠금과 재조회로 동시 승인 오류를 수정했다. Maven **147개**, JSP **61개**, 실제 Oracle **SELECT137/PARSE73** PASS. 이번 Oracle DML·DDL·NEXTVAL은 없고 실제 Oracle 동시 쓰기는 NOT TESTED다. 8080 실제 서버에서 seed_staff 정상 로그인·담당 6메뉴 조회·헤더 POST 로그아웃·재접근 차단을 확인했다. 미확정 업무 계약 차단·Open/Draft·dev 병합 보류를 유지한다.

[최신 수정·검증·남은 작업](admin-business-concurrency-20261104.md)과 [현재 실행 방법](handoff/admin-handoff.md)을 먼저 읽는다. 현재 통합 코드에 로그인/로그아웃이 있으므로 예전 미통합 대기 설명으로 되돌리지 않는다. 실제 서버는 localhost:8080/hankki, 8096은 읽기 전용 H2다. DB 캐시는 저장소 밖 Windows DPAPI이며 다른 PC로 복사하지 않는다. 번호·제약조건·계정을 중복 변경하지 않는다.

## 이전 단계 기록

아래 수치·포트·미통합/로그아웃 비활성 설명은 당시 이력이며 현재 상태는 위 최신 검증을 따른다.

2026-11-04 최신: [익성 브랜치 통합](admin-ikseong-integration-20261104.md) 기준으로 43fdc02를 병합했다. AdminNoticeInterceptor가 /admin/** 전체의 현재 역할을 확인하므로 새 관리자 화면도 _csrf와 역할 검사를 따른다. 세션·권한 기본값 금지와 Draft·dev 병합 보류는 유지한다. Maven138·JSP57·DB 제외 HTTP103 PASS, Oracle·실제 계정은 NOT TESTED다.

2026-11-04 최신: [요한 브랜치 통합](admin-yohan-integration-20261104.md) 기준으로 b1ccf81을 사용자 지시로 병합했고, 공통 처리 검증 후 헤더 로그아웃을 POST /auth/logout에 연결했다(8096 미리보기는 비활성). 아래의 로그아웃 비활성·미병합 기록은 이전 이력이다. 세션·권한 기본값 금지, 관리자 CSRF, 미확정 업무 계약 차단, Draft·dev 병합 보류, 최종 통합 커밋 재확인은 유지한다. Maven131·JSP49·DB 제외 HTTP87 PASS, 실제 계정 로그인·Oracle은 NOT TESTED다.

2026-11-04 후속: 시험 아이디는 seed_staff로 사용자 확인 완료다. [로그인 전 6메뉴 회귀](admin-prelogin-regression-20261104.md)에서 Maven126개·JSP38·HTTP89/헤더68·JS 구문/자산 검사를 재실행해 PASS했다. 추가 오류가 재현되지 않아 운영 소스는 변경하지 않았다. 최종 통합 커밋과 실제 인증/헤더 연결은 대기다. 비밀번호를 기록하지 않고 미확정 업무 계약·로그아웃 비활성·Open/Draft·dev 병합 보류를 유지한다. 아래 이전 단계의 수치/대기 사유는 해당 시점 기록이다.

2026-11-04 로그인·로그아웃 계약 수신: feature/main-member-yohan의96d8ed6에서 memberId(Long)/auth 발급·세션 무효화·/map 이동을 읽어 확인했다. 로그인 담당자는 seed_staff 역할4/암호화 완료를 통보했지만 시험 아이디 seed_staff는 확정됐고 최종 통합 커밋은 대기다. [최종 통합 검증 절차](handoff/admin-auth-integration-checklist.md)를 먼저 읽는다. 현재 관리자/dev에 로그인 커밋을 병합하지 않았고 로그아웃은 계속 비활성이다. 이번에는 문서만 변경했으며 아래126개/Oracle26건은 직전 검증 이력이다. 미확정 업무 계약 차단·Open/Draft·dev 병합 보류를 유지한다.

2026-11-04 최신 추가 검증은 [리뷰·업체 요청 Oracle 쓰기](admin-review-oracle-writes.md), 도구0422ab2이다. 실제 서비스 소스/시퀀스 연결은b405949 그대로다. Oracle ReviewMapper/JDBC rollback26건·새 연결 검증행0과 Maven test126개 PASS다. 이전 공지/건의17·포인트12·JSP38/HTTP89·Oracle SELECT88/PARSE27·시퀀스각1개 발급은 이력이며 이번 미재실행이다. 실제 로그인/로그아웃·미확정 업무 정책 차단과 Draft·dev 병합 보류를 유지한다.

2026-11-02 기준 원격 개인 브랜치와 로컬 프로젝트에서 기존 CLAUDE.md를 찾지 못해, 사용자 지시와 검증된 현재 코드를 기준으로 작성했다. 이전 개발자가 작성한 문서라고 간주하지 않는다.

- 먼저 `docs/handoff/admin-handoff.md`, `docs/admin-self-review.md`, `docs/admin-integration.md`를 읽고 실제 Git 상태와 비교한다. 기존 구현을 처음부터 재작성하지 않는다.
- 이전 병합 전 검증 이력은 `docs/admin-premerge-verification.md`를 읽는다. 해당 검증 시작 head는 90be7d4이며 f42aa11도 이전 커밋이다. 최신 수치는 이 문서 마지막의 전체 메뉴 리뷰를 따른다. 로컬 PASS와 GitHub CI/실제 로그인/Oracle 쓰기 성공을 구분한다.
- 이후 추가한 포인트 기능의 최신 기준은 `docs/admin-points.md`와 admin-validation.json이다. 코드 bf9842d(취소 fb14ecb + JSP 이동), 테스트 57/JSP 38/Oracle SELECT·PARSE 100/HTTP 56을 2026-11-03 재검증했다. 이전 병합 전 검증 기록의 수치는 그 시점의 이력이다.
- 2026-11-03 팀 확인에 따라 원지급 전액 취소는 부족한 잔액도 음수로 허용한다. 취소 전용 GRANT_REVERSAL 모드만 사용하고 일반 사용/임의 차감까지 음수 허용을 확장하지 않는다. 기존 NON_NEGATIVE 지침은 폐기한다. 실제 거래 코드/번호/인증의 미확정 차단은 유지한다.
- 다른 PC의 설치·실행·Oracle 설정·디자인 자료 전달 방법은 인수인계 문서의 재현 절차를 따른다. 실행 스크립트는 Windows용이며 JDK 11의 JAVA_HOME과 PATH를 함께 맞춘다. `.env`는 자동 로드되지 않는다.
- 8095는 실제 WAR/Oracle 서비스이며 미확정 인증은 차단한다. 8096은 테스트 전용 H2 읽기 전용 미리보기다. 미리보기 성공을 실제 로그인/Oracle 쓰기 검증으로 해석하지 않는다.
- Java 11, Spring Legacy MVC 5.3.39, MyBatis, JSP/JSTL, Oracle, Tomcat 9, Maven wrapper를 유지한다.
- 작업 브랜치는 `feature/admin-dohyun`, PR은 dev 대상 Draft #1이다. dev 직접 Commit/Push, 강제 Push, 팀 승인 없는 병합은 하지 않는다.
- 사용자 최신 지시로 dev 병합은 팀 승인 전 보류한다. PR 리뷰·대화에서 다른 팀원의 현재 head 명시적 승인을 확인하고 필수 Checks/보호 규칙·팀 Merge 방식을 확인하기 전 Ready 전환/자동 병합을 하지 않는다. 기술적인 mergeable=true는 승인이 아니다.
- 다음 팀원은 PR이 실제 Merged됐고 최신 origin/dev에 포함된 것을 확인한 뒤 팀과 합의한 자기 브랜치를 origin/dev에서 만든다. 미병합 중에는 dev에 관리자 구현이 있다고 가정하지 않는다. 기존 개인 브랜치를 삭제/강제 변경하지 않는다.
- 로컬 수정은 보존한다. `git fetch origin` 후 원격 변경을 검토하고, 로컬 변경이 정리된 상태에서만 최신 원격을 반영한다.
- 관리자 Controller/Service/Mapper/JSP와 기존 URL을 유지한다. 다른 담당자 기능·공통 설정은 필요한 근거와 영향 검증 없이 변경하지 않는다.
- PC UI 최우선 원본은 `C:/요구사항_spring/hankki-all.html`이다. 원본을 수정/삭제하지 않고, iframe·가상 계정·고정 데모 데이터를 운영 코드에 넣지 않는다. 모바일 전용 기능은 우선순위에서 제외한다.
- 합의된 인증 계약은 memberId(Java Long)와 서비스 관리자 role_id=4다. auth는 화면 표시용이며 권한 근거로 사용하지 않는다. 로그인 구현·seed_staff BCrypt/역할4 완료 통보와 공통 로그아웃 GET/POST /auth/logout·토큰없음·세션무효화·/map 계약을 받았다. 시험 아이디 seed_staff는 확정됐고 최종 통합 커밋/실제 관리자 인증 검증은 대기다. 건의/리뷰/포인트 등 미확정 업무 정책과 관리자 자체 CSRF는 유지한다. 세션·권한 기본값/가상 관리자를 추가하거나 계약 수신만으로 헤더 로그아웃을 활성화하지 않는다.
- DB 비밀번호·토큰은 출력/커밋하지 않는다. 실행은 HANKKI_DB_* 환경변수를 사용한다. 사용자 승인으로 공유 DB의 test_admin_ 전용 임시 데이터를 사용한 쓰기 검증이 가능하다. 검증 범위·정리를 기록하고 기존 임시 계정은 보존한다. seq_member/seq_auth·login_id/tblAuth.member_id UNIQUE·임시 계정 암호/역할 변경은 회원/로그인 담당자가 실행하므로 중복 실행하지 않는다.
- 빌드는 `mvnw -Padmin-validation package`를 사용한다. 팀 dev가 추적하는 target 산출물은 업로드하지 않는다. 테스트 fixture/H2/JUnit은 운영 WAR에 포함하지 않는다.
- 변경에 맞는 테스트·JSP/SQL/실행 검증을 하고 PASS/FAIL/BLOCKED를 구분해 인수인계 문서를 갱신한 후 개인 브랜치 Commit/Push와 Draft PR 설명을 갱신한다.
- 최종 인수인계 검증만 요청된 세션에서는 문서 확인·필요한 문서 수정·Commit/Push 후 종료한다. 새 기능 개발은 별도 요청을 받은 뒤 시작한다. 다음 개발 세션의 시작 문구는 `docs/handoff/claude-start-prompt.md`에 있다.

- 이 문서는 팀 요청으로 루트에서 docs/CLAUDE.md로 이동했다. 서비스 관리자 전용 Claude 개발 지침은 docs/CLAUDE.md에 있으므로 후속 개발 시작 시 해당 문서를 명시적으로 읽어야 합니다. 자동 적용을 가정하거나 루트 관리자 지침을 다시 생성하지 않는다.
- 2026-11-03 복구/리뷰 검증은 docs/admin-recovery-20261103.md를 읽는다. admin/inc/head.jsp와 footer.jsp를 사용하며 승인된 스캔/트랜잭션/@Mapper/DB 환경변수 구조를 유지한다.
- 2026-11-03 yohan-02가 PR 댓글 https://github.com/yohan-02/hankki-parking/pull/1#issuecomment-6592085590 에서 10467ea의 세 가지 수정을 코드·문서로 확인했다. 팀원은 테스트를 직접 실행하지 않았고 기존 보고 수치로 확인했다. 미확정 계약의 차단과 Oracle 조회/구문 검사·H2/실제 쓰기 검증의 구분에 동의했지만 **병합 승인은 명시적으로 보류**했다. Open/Draft 및 dev 병합 보류를 유지하며, 세션 키/타입은 로그인 담당자의 통보 후 연결한다. 별도의 팀 승인 전 Ready/Merge하지 않는다.

- 이전 리뷰 숨김·복구/업체 요청 승인·반려 코드는 d87d4f22a9f88f69bcbe008e44f9a67e8478f083이며 docs/admin-review-moderation.md를 읽는다. 전체 테스트 73/JSP38/Oracle SELECT84·PARSE24/HTTP62 PASS. 이전 57개는 포인트 수정 시점 이력이다. 새 ADMIN_REVIEW_* 4개 계약은 운영 기본값이 없으며 공개 목록·직접 상세·동적 평점 소비 계약 확인 전 모든 리뷰 상태 변경을 차단한다. TEST_*는 운영 값이 아니다. 실제 로그인/격리 Oracle 쓰기 E2E·일반 화면 연동은 여전히 BLOCKED다.

- 최신 서비스 관리자 홈 집계는 6074ac32779682f9a23e74994e7a17c5ca96c0fd와 docs/admin-dashboard-metrics.md를 읽는다. 전체88/JSP38/Oracle SELECT88·PARSE24/HTTP68 PASS. 승인·회수 시각 기록/공개 채팅·전체 제보 접수/금액 부호별 변동/API 원본 연결 사실만 집계한다. 이를 고유 계정 이력·혼잡도 인정·자동 지급·수집 성공으로 바꾸어 설명하지 않는다. 주차 부분 만료·GPS·업무 분류·수집/정제 이력은 계약 대기다. 원본/공통 설정·다른 담당자 코드와 미확정 인증/쓰기 차단을 유지한다.

- 최신 전체 메뉴 리뷰·회귀 기준은 6a1c6c5fa40a47df22daa36d8633c8d4cacff8e8와 docs/admin-six-menu-review.md다. 전체95/JSP38/Oracle SELECT88·PARSE24/HTTP86 PASS이며 앞의88/68 등은 이전 단계 이력이다. 오류 화면의 원래 메뉴/고정 복귀 링크와 잘못된 유니코드 답변·검색어 거부를 보존한다. 11개 변경 URL의 세션/CSRF/현재 역할 차단을 유지한다. 실제 로그인·격리 Oracle 쓰기는 BLOCKED이며 일반 사용자 전체 E2E/새 PC/GitHub CI·병합 후 검증은 NOT TESTED다. 남은 기능과 팀 확정 계약은 전체 리뷰 표를 먼저 읽고 별도 요청된 범위만 이어서 개발한다.

- 최신 후속 검증은 b5c746a505f7234312aadd69648c148192610f2c와 docs/admin-generated-id-safety.md다. 공지/답변의 0·음수 발급 번호를503으로 차단하고 답변 PK충돌을 부모잠금/같은트랜잭션에서 최대3회 시도한다. 전체103/JSP38/Oracle SELECT88·PARSE24/HTTP86 PASS이며 앞의95개는 전체메뉴 검토 시점 이력이다. 새번호 알고리즘·시퀀스·운영모드를 추가하지 않았고 인증/번호·쓰기 정책 차단과 Open/Draft·dev병합보류는 그대로다. 실제Oracle쓰기 E2E는 계약 확정 후 격리환경에서 검증한다.

- 최신 보강은 e4977bcc7a405196f928cb480b35c11d13e90df8와 docs/admin-session-lifecycle.md다. 관리자 전용 세션 API 접근 중 만료를401로 처리하고 대체 세션/인증을 만들지 않는다. 업무 콜백의 IllegalStateException을401로 바꾸지 않는다. 6메뉴9조회/11변경URL의 만료 차단과 비공개 건의 관리자 열람/일반회원403을 확인했다. 전체113/JSP38/Oracle SELECT88·PARSE24/HTTP88 PASS이며103개는 이전 번호생성기 검증 이력이다. 실제로그인/Oracle쓰기BLOCKED와 미확정계약/Draft·dev병합보류를 유지한다.

- 최신 UI 준비는 929e59ca46d9eba66e6ab9b1b05729c9dac8a444와 docs/admin-logout-integration.md다. 공통 헤더에 native disabled/type=button 로그아웃·연동대기를 표시한다. URL/폼/클릭 핸들러·임시 로그아웃 API·활성화 설정은 없다. 계약 확정 후 공통 처리에 연결하고 실제 인증 종료/재접근 차단을 검증한다. 기존113/JSP38/HTTP88(헤더68) PASS, PC6메뉴/겹침없음 확인. SQL미변경으로Oracle은 이번미재실행(이전e4977bc의88SELECT/24PARSE PASS). 실제로그아웃/로그인·쓰기BLOCKED·Draft/dev병합보류를 유지한다.

- 최신 계정 UI는 92463da1dc685b607d13962c47ff31ab80a7c107와 docs/admin-logout-integration.md다. 관리자버튼(활성 disclosure)으로220px 계정팝업을 열고 내정보/활동/포인트/업체신청/탈퇴/로그아웃을 표시한다. 항목5개/로그아웃은 native disabled·동작미연결을 유지한다. 새CSS는관리자에만한정, admin.js접기동작/16JSP자산버전만변경. 113/JSP38/HTTP89(헤더68)/Node구문/PC6메뉴PASS. Oracle이번미재실행·실제계정/로그아웃·로그인/쓰기BLOCKED·Draft/dev병합보류 유지.

## 최신 dev 설정 통합 재검증

현재 애플리케이션 검증 기준은 37638f86b6124aaa6435dec7c0327997f4cd9d1e다. origin/dev fa103ca4f9fc993b9cce0d17a971e868cc014bb0의 MyBatis 설정을 개인 브랜치에서 통합했고 서식 충돌은 팀 파일 그대로 채택했다. mapUnderscoreToCamelCase=true는 중복 없이 유지한다. 이 결과에서113개 테스트·Oracle SELECT88/PARSE24·HTTP89건을 다시 통과했다. 이전 UI 단계의 Oracle 미재실행 기록은 그 단계 이력이며 이번 재검증과 구분한다. 계정 UI 코드는92463da 그대로이고 회원5항목/로그아웃은 계약 확정 전 disabled다. 공유 DML/DDL·실제 인증/Oracle 쓰기 E2E는 수행하지 않았고 Draft/미확정 차단/dev 병합 보류를 유지한다. 다른 담당자의 전체 E2E까지 완료했다고 보고하지 않는다.

## 현재 관리자 계정 메뉴

최신664a712의 계정 팝업은 관리자 표시·로그아웃만 유지한다. 사용자 요청으로 내 정보/내 활동/내 포인트/업체 신청/회원탈퇴는 제거했으며 관리자 연동 대기 항목으로 재추가하지 않는다. 앞선92463da/37638f8 기록의 회원5항목은 이전 UI 이력이다. 로그아웃만 공통 계약 확정 전disabled/동작미연결이다. 113개/JSP38/HTTP89·Chrome6메뉴를 다시 검증했다. SQL미변경으로 Oracle은 이번미재실행이고 직전37638f8의88SELECT/24PARSE PASS와 구분한다. 상세는 docs/admin-logout-integration.md와 검증JSON을 읽는다. 미확정 계약 차단·Open/Draft·dev병합보류를 유지한다.

시퀀스 이름은 seq_service_notice/seq_suggestion_reply/seq_point_transaction으로 합의 완료이며 코드와 DB에서 확인했다. ADMIN_NOTICE_ID_MODE/ADMIN_REPLY_ID_MODE/ADMIN_POINT_TRANSACTION_ID_MODE=SEQUENCE를 명시적으로 설정한다. 기본값/임의 번호 fallback은 추가하지 않는다. 실제 번호 검증으로각1개가 소비됐고 rollback으로 되돌리지 않는다. 시퀀스 생성·초기화/제약조건 변경은 담당자에게 맡긴다. 답변 정책·취소 코드가 미확정이면 번호가 준비돼도 해당 변경 기능은 차단한다.

공지·건의 검증은 tools/Check-AdminNoticeInquiryWrites.java --rollback-only로 재현한다. test_admin_ 전용 비활성/차단 회원·공지·건의·답변을 한 JDBC 트랜잭션에 만들고 finally rollback 및 새 연결 잔존0을 확인한다. tblAuth·기존 계정·시퀀스·제약조건을 변경하지 않는다. Mapper의 저장/필터·PK/FK 검증을 실제 관리자 인증 또는 공식 답변 개수 정책의 확정으로 간주하지 않는다. 서비스/Controller Oracle 전체 흐름은 실제 로그인과 계약 확정 후 별도 검증한다.

리뷰 Oracle 재현은 tools/Check-AdminReviewWrites.java --rollback-only를 사용한다. SQL_CHECK_APPROVED/SQL_CHECK_REJECTED와 test_admin_ 종류는 미커밋 전용 표식이며 운영 ADMIN_REVIEW_*에 넣지 않는다. 비활성/차단 회원·시설·업체 연결·리뷰·요청만 생성하고 finally rollback·새 연결 잔존0을 확인한다. tblAuth·기존 계정·포인트·시퀀스·제약조건은 변경하지 않는다. 권한/현재 업체 관계·공개 소비자 계약은 기존 서비스 차단을 유지하며 이 검증을 실제 로그인/Spring 서비스 Oracle E2E·다중 세션 동시성 성공으로 보고하지 않는다.
