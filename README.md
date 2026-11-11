# hankki-parking


2026-11-05 최신 Commit·Push 인수 검증: 실행 코드 **b67d59d**. Claude가 사용량 제한에 멈추기 전 소스 Commit·Push는 이미 완료했으며 로컬과 실제 원격이 일치했다. 이번에 Java 11/Maven **166개**, JSP **62개**, HTTP **109건**, Oracle **SELECT147/PARSE87**, 변경 JS **4개** 구문 검사를 다시 통과했다. 추가 제품 소스·설정 변경이나 DB 쓰기·DDL·시퀀스 발급 없이 문서와 PR을 정리한다. PR #1 **Open/Draft**, dev 병합 보류를 유지한다.

[최신 인수 검증](docs/admin-commit-recovery-20261105.md) · [실행/인수인계](docs/handoff/admin-handoff.md) · [다음 작업](docs/handoff/next-steps.md).

## 이전 단계 기록 (당시 기준)

아래 날짜별 결과와 미시험/미통합 설명은 과거 상태이며 최신 상태는 위 보고서를 따른다.

2026-11-04 최신 인수 검증: 코드 `b3df995`, Claude 인수 기준 `17a017a`. 업체 승인·회수의 공통 행 잠금과 재조회로 동시 승인 오류를 수정했다. Maven **147개**, JSP **61개**, 실제 Oracle **SELECT137/PARSE73** PASS. 이번 Oracle DML·DDL·NEXTVAL은 없고 실제 Oracle 동시 쓰기는 NOT TESTED다. 8080 실제 서버에서 seed_staff 정상 로그인·담당 6메뉴 조회·헤더 POST 로그아웃·재접근 차단을 확인했다. 미확정 업무 계약 차단·Open/Draft·dev 병합 보류를 유지한다.

[최신 인수 결과](docs/admin-business-concurrency-20261104.md) · [실행/다른 PC 설정](docs/handoff/admin-handoff.md) · [개발 지침](docs/CLAUDE.md).

## 이전 단계 기록

아래 수치·포트·미통합/로그아웃 비활성 설명은 당시 이력이며 현재 상태는 위 최신 검증을 따른다.

2026-11-04 [익성 브랜치 통합](docs/admin-ikseong-integration-20261104.md): `43fdc02`를 요한 기준 위에 병합하고 회원·업체·시설·데이터 메뉴를 연결했습니다. `/admin/**` 전체에 현재 역할 확인을 적용했습니다. Maven138개·JSP57·DB 제외 HTTP103건 PASS이며 Oracle과 실제 계정은 미검증입니다.

2026-11-04 [요한 브랜치 통합](docs/admin-yohan-integration-20261104.md): `b1ccf81`을 병합하고 헤더 로그아웃을 공통 처리에 연결했습니다. Maven131개·JSP49·DB 제외 HTTP87건 PASS이며 실제 계정 로그인과 Oracle 조회는 미검증입니다. 최종 통합 커밋 확인·Draft·dev 병합 보류를 유지합니다.

2026-11-04 [로그인 전 6메뉴 회귀](docs/admin-prelogin-regression-20261104.md): Maven126개·JSP38·HTTP89/헤더68·JS/자산 검사 PASS. 추가 오류가 재현되지 않아 운영 코드는 변경하지 않았습니다. 시험 아이디는 seed_staff로 확인됐고 최종 통합 커밋·실제 인증/로그아웃은 대기입니다. 비밀번호는 기록하지 않습니다. 미확정 업무 계약 차단·Draft·dev 병합 보류를 유지합니다.

로그인·로그아웃 계약을 원격96d8ed6에서 확인하고 [최종 통합 검증 절차](docs/handoff/admin-auth-integration-checklist.md)를 준비했습니다. 시험 아이디는 seed_staff로 확정됐고 최종 통합 커밋/실제 관리자 로그인·로그아웃 시험은 대기입니다. 이번 변경은 문서만이며 아래126개/Oracle26건은 직전 이력입니다. 헤더 로그아웃 비활성·미확정 업무 계약·Draft·dev 병합 보류를 유지합니다.

2026-11-04 최신: [리뷰·업체 요청 Oracle 쓰기 검증](docs/admin-review-oracle-writes.md)26건과 Maven test126개를 통과했습니다. test_admin_ 전용 행은 모두rollback·새 연결 잔존0이고 commit/DDL/시퀀스/권한 변경은 없습니다. 기존 [공지·건의 검증](docs/admin-notice-inquiry-oracle-writes.md)17건은 이전 이력입니다. 실제 로그인/로그아웃·리뷰 공개 소비자/요청 코드 등 미확정 계약은 차단하며 Open/Draft·팀 승인 전 dev 병합 보류를 유지합니다.

한끼주차 - Spring 프로젝트

## 서비스 관리자 개발

개인 브랜치의 관리자 구현/환경/연동 경계는 [통합 안내](docs/admin-integration.md), [HTML 디자인 이식](docs/admin-ui-reference.md), [진행 기록](docs/codex-admin-progress.md)을 참고합니다.
Java 11에서 `mvnw -Padmin-validation package`로 검증합니다. 로그인·역할·건의 코드 미설정 상태는 접근을 차단합니다. 팀 리뷰 전 dev 병합은 하지 않습니다.

작업을 이어갈 때는 [개발 지침](docs/CLAUDE.md), [관리자 인수인계](docs/handoff/admin-handoff.md), [자체 코드 리뷰](docs/admin-self-review.md)를 먼저 읽습니다. 서비스 관리자 전용 Claude 개발 지침은 docs/CLAUDE.md에 있으므로 후속 개발 시작 시 해당 문서를 명시적으로 읽어야 합니다.

현재 PR #1은 팀 승인 전 Draft/미병합입니다. [이전 병합 전 검증 기록](docs/admin-premerge-verification.md)의 승인/후속 브랜치 절차를 유지하며, 현재 코드의 검증·미확정 계약은 아래 [전체 리뷰](docs/admin-six-menu-review.md)를 따릅니다.

포인트 설정·관리, 원지급 전액 취소의 음수 잔액 허용, 미확정 쓰기 계약 및 포인트 수정 시점의 57개 테스트/HTTP 56건은 [포인트 기능 인수인계](docs/admin-points.md)를 참고합니다. 팀 리뷰의 세 가지 수정과 당시 검증은 [복구 기록](docs/admin-recovery-20261103.md)에 있습니다.

리뷰 숨김·복구 및 업체 요청 승인·반려의 조건부 구현과 미확정 계약은 [리뷰 관리](docs/admin-review-moderation.md)를 읽습니다. 최신 UI 변경 검증은 테스트113개/JSP38개/HTTP89건입니다. 계정 메뉴를 정리한664a712에서 Maven113개/JSP38개/HTTP89건과 Chrome6메뉴를 다시 통과했습니다. SQL 미변경으로 Oracle은 이번 미재실행이며, 직전37638f8의 SELECT88·구문24 PASS와 구분합니다. 공유 Oracle의 DML/DDL은 실행하지 않았습니다. 6개 메뉴 전체 자체 리뷰·수정 사항과 남은 기능/팀 결정 계약은 [전체 리뷰](docs/admin-six-menu-review.md)를 읽습니다. 실제 로그인·공개 화면·Oracle 쓰기 연동은 별도 대기 상태입니다.

관리자 홈의 월/주 승인·회수 시각 기록, 제보 접수 히트맵, 채팅·포인트 변동·API 원본 연결 집계와 대기 지표는 [홈 집계 인수인계](docs/admin-dashboard-metrics.md)를 참고합니다.

공지·건의 답변 번호의 양수 검증/충돌 재시도 보강과 해당 단계의 103개 테스트는 [번호 생성기 연결 검증](docs/admin-generated-id-safety.md)을 참고합니다. 운영 번호 방식과 미확정 인증/쓰기 정책을 활성화한 변경은 아닙니다.

최신 [세션 만료·비공개 건의 검증](docs/admin-session-lifecycle.md)은 관리자 세션 만료의500을401로 처리하고 비공개 건의 관리자 열람을 확인합니다. 해당 세션 검증 시점은 전체113개/HTTP88이며 실제 로그인·쓰기 계약 차단과 Draft·병합보류를 유지합니다.

관리자 헤더의 **관리자 버튼을 누르면 열리는 계정 드롭다운**을 원본 시안 형태로 구현했습니다. 관리자 표시와 로그아웃만 남기고 일반 회원용5항목은 제거했습니다. 로그아웃은 공통 계약 확정 전 비활성입니다. 실제 로그아웃은 공통 계약 확정 후 연결하며 [로그아웃 인수인계](docs/admin-logout-integration.md)를 따릅니다.


## 이 브랜치를 받기 전에

`feature/main-member-yohan`을 받기 전에 [PR #2](https://github.com/yohan-02/hankki-parking/pull/2)의 "이 브랜치를 받을 때 볼 것"을 먼저 읽어 주세요. 바뀐 규칙, 합칠 때 충돌하는 파일, 고쳐야 할 테스트가 적혀 있습니다.

## 현장 제보 규칙

- 시설 150m 안에서 보낸 제보에는 GPS 인증 표시를 답니다. 밖이거나 위치를 받지 못하면 표시 없이 제보로 처리합니다. 둘 다 혼잡도 집계에 들어갑니다.
- 같은 회원이 같은 시설의 같은 항목을 10분 안에 다시 제보하면 메시지는 채팅에 남고, 그 항목만 제보로 인정하지 않습니다.
- 혼잡도는 최근 20분의 인정 제보를 회원별 최신 하나만 세어 계산합니다.
- 주차장의 업체 현황과 회원 제보는 섞지 않고 나눠서 보여 줍니다.
- 포인트는 인정 제보에 지급하고, GPS 인증 제보에는 추가로 지급합니다. 지급량은 tblPointPolicy의 값을 따르고, 정책이 없으면 지급하지 않습니다.
