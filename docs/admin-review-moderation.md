# 서비스 관리자 리뷰 숨김·복구 및 업체 요청 처리

2026-11-04 추가: [실제 Oracle 쓰기 검증](admin-review-oracle-writes.md)26건·새 연결 검증행0, Maven test126개 PASS다. 아래 구현 당시73개/조회·구문/HTTP 수치는 이력이다. 서비스 소스/차단 계약은 그대로이며 memberId(Long)/role4 합의는 완료됐지만 실제 로그인/로그아웃·공개 소비자/업체 요청 상태·종류는 대기다. SQL_CHECK_* 표식은 운영 값이 아니다. 단독 Mapper/JDBC rollback을 실제 인증/Spring 서비스 Oracle 전체 흐름·동시성 검증으로 보고하지 않는다.

2026-11-03, feature/admin-dohyun. 시작 head e322534, origin/dev 1597ff1, PR #1 Open/Draft·미병합. 기존 세 가지 수정 확인과 병합 승인 보류는 유지한다. 애플리케이션 기준 `d87d4f22a9f88f69bcbe008e44f9a67e8478f083`. **구현 및 가능한 검증 완료, 실제 계약 연동은 차단 유지**다.

## 확인한 요구사항·DB와 구현 범위

- 요구분석서 F-26/1.9.9 및 기능명세서 F-26-01~05/F-30-02: 관리자는 원문을 수정하지 않는다. 숨김/해제, 업체 요청 승인(숨김)·반려, 처리 결과 저장, 이미 처리한 요청 재처리 금지, 목록·상세·평균 별점 반영을 확인했다.
- 실제 Oracle를 읽기 전용으로 확인했다. tblReview에는 hidden_flag/hidden_reason(500 BYTE)/hidden_at/updated_at/updated_by, tblReviewActionRequest에는 request_type(20 BYTE)/process_status(20 BYTE, 기본 PENDING)/result_note(1000 BYTE)/processed_at/updated_at/updated_by가 있다. tblBusinessManager의 facility_id/usable_flag로 현재 시설 연결을 검증한다.
- 두 테이블은 확인 시 비어 있었고 요청 종류·승인/반려 코드의 CHECK/주석/실제 값은 없었다. PENDING만 실제 DB 기본값으로 확인했다. 코드값을 추측하지 않는다.
- 전체 스키마에서 점수 컬럼은 tblReview.score이며 저장형 평균/리뷰 개수 컬럼과 관련 트리거는 발견되지 않았다. 공개 리뷰(usable_flag=Y, hidden_flag=N)의 COUNT/AVG를 동적으로 조회한다. 리뷰가 없으면 평균은 NULL이며 0점으로 만들지 않는다.
- 일반 사용자 리뷰·평점 소비 기능은 현재 dev에 연결돼 있지 않다. 새 publicVisibility SQL 조각을 공유하는 findVisible/visibleRating 쿼리를 제공하며, 실제 소비자의 목록·직접 상세·평점에 같은 조건이 적용됨을 확인하기 전 모든 상태 변경을 차단한다. 이 쿼리 제공을 실제 일반 사용자 화면 연동 완료로 보고하지 않는다.

## 구현과 보호

- POST `/admin/reviews/{id}/visibility`: 현재 관리자/CSRF·공개 조회 계약, 리뷰 행 잠금·revision·활성/현재 상태·사유(500 UTF-8 BYTE)를 확인한다. 숨김/해제 메타데이터와 서버 처리자를 갱신하며 원문·별점·포인트는 변경하지 않는다.
- POST `/admin/reviews/requests/{id}/decision`: 서버 API 동작 APPROVE/REJECT는 DB 코드가 아니다. 실제 저장 상태는 명시적 계약에서 가져온다. 요청→업체 연결→리뷰 순서로 잠그고 두 revision·대기/활성·허용 요청 종류·동일 시설을 검사한다.
- 승인 시 리뷰 숨김과 요청 결과를 같은 Spring 트랜잭션으로 저장한다. 반려는 요청 결과만 저장한다. 사유/처리 시각/updated_by를 기록하며 원문 편집·물리 삭제·자동 포인트 취소는 하지 않는다.
- 승인 사유는 숨김 사유에도 저장되므로 최대 500 BYTE, 반려 사유는 1000 BYTE다. 공백·NUL·잘못된 UTF-16·초과 길이를 거부한다. 같은 요청 재처리·stale·이미 숨긴 리뷰 승인·비활성/누락/다른 시설 연결은 409/404로 거부한다.
- 대상 연결이 깨졌거나 업체 관계가 중지된 요청은 반려도 자동 처리하지 않고 검토 대상으로 남긴다. 이 예외의 별도 정리 정책은 임의 확정하지 않는다.
- 관리자 JSP의 기존 레이아웃/CSS/JS·모달·Escape·중복 제출 잠금을 재사용했다. 준비 상태와 사유·최근 처리자/시각, 동적 공개 집계를 표시한다. 미리보기의 최종 제출은 계속 disabled/HTTP 405다.

## 미확정 계약 — 모두 운영 기본값 없음

| 환경변수 | 팀 확인 내용 |
| --- | --- |
| ADMIN_REVIEW_PUBLIC_READ_MODE | VISIBLE_ONLY_DYNAMIC은 명시적 연동 선택안이다. 일반 화면의 목록·직접 상세·집계가 활성·비숨김 조건을 공유하고 저장형 평균이 없음을 소비 담당자와 확인한 뒤 설정한다. 미설정이면 직접 숨김/복구도 503 |
| ADMIN_REVIEW_REQUEST_APPROVED_STATUS | 실제 승인 처리 상태, 최대 20 UTF-8 BYTE |
| ADMIN_REVIEW_REQUEST_REJECTED_STATUS | 실제 반려 처리 상태. 승인·PENDING과 달라야 함 |
| ADMIN_REVIEW_REQUEST_TYPES | 실제 처리 가능한 요청 종류를 쉼표로 구분. 각 코드 20 BYTE, 빈 항목/중복/주변 공백 금지. 수정·삭제 요청도 원문 수정 대신 승인 숨김/반려만 수행 |

TEST_TYPE/TEST_DELETE/TEST_APPROVED/TEST_REJECTED는 src/test 전용이며 운영 코드 기본값이 아니다. 기존 세션 키/타입·관리자 role_id 미확정 차단도 그대로 유지한다. 새 환경변수를 넣는 것만으로 로그인 권한이 생기지 않는다.

## 주요 파일과 검증 체크포인트

- Service/계약: review/service/ReviewService.java, ReviewModerationContract.java
- Mapper/모델: review/mapper/ReviewMapper.java, mappers/review/ReviewMapper.xml, review/model/ReviewDto.java·ReviewActionRequestDto.java·ReviewRating.java·ReviewRequestOwner.java
- Controller: admin/controller/AdminContentController.java, AdminReviewActionRequestController.java
- JSP: WEB-INF/views/admin/content/review-view.jsp, admin/review-action/view.jsp
- 테스트: AdminReviewModerationIntegrationTest.java, 기본 fixture 설정 확장. 실제 MyBatis/Spring 트랜잭션+격리 H2 Oracle mode다.
- 검증 도구: Check-AdminQueries.java의 새 리뷰 SQL 바인딩/잠금 구문 검사. SELECT·DML 구문 검사만 하며 공유 Oracle 쓰기/DDL은 하지 않는다.

신규 16개 PASS: 숨김/복구·공개 상세/평균·0건 NULL, 승인/반려·서버 처리자·원문/점수/포인트 보존, 기본 차단·잘못된 계약, 입력 BYTE·상태·stale·미존재, 현재 권한/탈퇴/차단/회수, 다른 시설·관계 중지/누락, 같은 요청/같은 리뷰/직접 숨김과 요청의 동시 처리, SQL 이후 강제 실패 rollback, MVC CSRF/바인딩.

현재 코드로 Java11 Maven package/전체73(기존57+신규16), Jasper38, 실제 Oracle84SELECT+24PARSE=108, 새 배포/HTTP62를 실행해 PASS했다. 두 Tomcat 최신 로그 오류0, 운영 WAR 테스트 산출물 제외·자산 Check0, Chrome 모달/사유/비활성 제출/Escape·초점 복귀/콘솔 오류0/가로 넘침 없음도 확인했다. 실제 로그인·일반 화면 연동과 격리 Oracle 쓰기 E2E는 BLOCKED이며 H2 PASS/Oracle 구문 검사로 대체하지 않는다. 코드 이후 문서만 갱신했다. 원본 디자인 해시 일치/미변경, 팀 CSS/JS/공통 XML·다른 업무 코드 불변이다. 증거는 Git 제외 target-admin/review-moderation-{focused,build,jsp,oracle,http}.log와 review-moderation-hide.png/approval.png에 있다. 후속 담당자는 docs/CLAUDE.md와 docs/handoff/admin-handoff.md를 명시적으로 읽는다.
