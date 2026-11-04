# 서비스 관리자 포인트 기능

2026-11-04 최신: [시퀀스 연결](admin-sequence-integration.md)을 완료했다. seq_point_transaction을 쓰는 SEQUENCE 모드를 명시적으로 선택한다. Maven126/JSP38/HTTP89·Oracle SELECT88/PARSE27·포인트 rollback12건과 실제 포인트 번호1개 발급 PASS다. 실제 로그인/취소 코드·공통 거래 규칙은 여전히 대기다. 아래 초기 구현 수치는 이력이다.

2026-11-03. 애플리케이션 기준 `bf9842d8e3354387a39a4bdc9797d00d04b3f96b` (취소 수정 fb14ecb + JSP 이동 bf9842d), 개인 브랜치 feature/admin-dohyun / dev 대상 Draft PR #1. 기존 b33be83의 기능을 이어서 수정했다. dev 변경·병합 없음.

## 근거와 실제 DB

- 요구분석서 (2).docx의 F-31/1.9.10, 한끼주차_기능명세서.docx의 F-31-01~04, DDL (1).sql, DDL/DML 정의서와 두 eXERD 내부 xml-content.xml을 읽었다. 기존 관리자/최신 dev에 포인트 업무 코드가 없어 신규 point 패키지로 추가했다.
- 최우선 원본 hankki-all.html에서 JSON blobs/routes를 읽어 `admin/point/setting.do`, `admin/point/list.do` 두 실제 화면을 확인했다. 원본은 변경하지 않았다. 232px 사이드바·60px 상단 바·정책 폼/현재 설정 2열·통계/필터/거래표·취소 모달을 기존 관리자 공통 CSS로 재사용했다. 데모 지급량/GPS 가산·가상 계정·iframe은 운영 코드에 넣지 않는다.
- 실제 Oracle 21을 읽기 전용으로 확인했다: `tblPointRewardType`, `tblPointPolicy`, `tblPointTransaction`, `tblMember.point_balance`. 해당 종류·정책·거래 테이블은 확인 시 비어 있었다. 실제 역할/거래 코드·기간 단위를 자료 예시만으로 확정하지 않았다.
- 실제 정책 컬럼: policy_id, reward_type_id, point_amount, limit_amount, limit_period, start_at, created_at/updated_at, usable_flag, created_by/updated_by. 지급 종류별 정책 UNIQUE, 지급량/한도 >= 0 제약이 있다.
- 실제 거래 컬럼: transaction_id, member_id, original_transaction_id, policy_id, transaction_type, point_amount, balance_after, source_type/source_id, reward_type, request_key, cancel_reason, processed_at, 상태/등록·수정 메타데이터. request_key 및 original_transaction_id 각각 UNIQUE다. 관련 트리거는 없었다. 스키마 변경·공유 데이터 생성 없음.
- 금액/잔액은 NUMBER(19,0)의 양수·음수 범위를 BigDecimal로 보존한다. 취소 후 잔액의 절댓값이 9999999999999999999를 초과하면 쓰기 전에 거부한다. Long이나 브라우저 Number로 금액을 변환하지 않는다. 취소 사유는 실제 VARCHAR2(500 BYTE)에 맞춰 유효 UTF-16/UTF-8 바이트를 검사한다.

## 구현 범위

| 화면/동작 | 구현과 제한 |
| --- | --- |
| 포인트 설정 | `/admin/points/settings`. 실제 정책 목록/종류 선택, 지급량·한도·적립 정책 사용 상태 수정, 저장/취소, 입력 오류·빈 결과·최근 적용/수정자/수정 시각 표시 |
| 정책 저장 | `/admin/points/settings/{id}` POST. 기존 행만 수정. 서버 관리자/CSRF, 행 잠금·revision 검증, 0 이상 19자리 정수, 서버 수정자/DB 적용 시각. 기존 지급 종류·한도 기간 및 과거 거래 금액은 변경하지 않음 |
| 전체 거래 | `/admin/points`. 기간(종료일 포함)·원인·양수/음수/원거래 연결 취소·회원 아이디/닉네임/번호 검색, 페이지 이동, 실제 합계 카드, 원거래·사유·처리자·거래 후 잔액 |
| 회원별 잔액 | `/admin/points?tab=members`. 전체 회원/양수/0/음수 잔액 필터·회원 검색·페이지 이동·계정 상태·상세 링크. 탈퇴 자료를 삭제하거나 음수를 자동 보정하지 않음 |
| 회원 거래 | `/admin/points/members/{id}`. 경로의 회원만 조회, 현재 잔액/전체 거래 합계 대조, 필터·거래 기록·정합성 경고. 요청 memberId/actor로 대상이나 처리자를 바꾸지 못함 |
| 원지급 취소 | `/admin/points/transactions/{id}/cancel` POST. 아래 명시적 계약이 모두 있을 때만 실행되는 서비스/SQL 구현. 기본 상태 차단. 원지급 보존·연결 취소 거래 추가·관리자/사유/시각 기록·중복 재시도/동시성/잔액 부족/rollback 검증 |
| 임의 수동 지급/차감 | 요구사항에 관리자 자유 지급·차감 계약이 없어 제공하지 않음. `/admin/points/adjustments` POST도 현재 관리자 확인 후 503으로 차단 |
| 수정 이력/사용 정책 | 정책의 최근 수정 정보만 조회. 이전 값의 누적 이력, 최소·최대 사용 포인트, 사용 기능 활성화, GPS 가산, 한도 기간 변경은 저장 구조/계약이 없어 연동 대기로 표시 |

정책 테이블이 비어 있으면 임의 기본 정책이나 번호를 만들지 않는다. 지급 종류/기간 코드 및 정책 생성·번호 계약을 팀이 확정해 기존 정책을 준비한 후 설정 화면에서 수정할 수 있다. 서버의 자동 지급/상품권 교환 모듈은 이번 관리자 구현 범위에 포함되지 않는다. 해당 담당자는 사용 상태·start_at·한도 기간 의미를 합의하고 실제 정책 조회를 연결해야 한다.

기존 문서는 일반 정책 변경 전후 이력을 쌓지 않고 포인트 거래만 보존하는 기준이다. 새 요청에서 검토한 정책 이력은 현재 테이블에 없다. 이력이 필요하면 정책 담당자와 감사 이벤트의 식별자·정책 FK·전후 값·처리자·시각·중복 방지 키·보존 기준을 설계해 별도 승인된 변경안을 적용해야 한다. 이번에는 이력 테이블이나 숨은 로컬 로그를 만들지 않았다.

## 쓰기 계약과 음수 정책

**2026-11-03 팀 확인으로 원지급 전액 취소는 부족한 잔액도 음수를 허용한다.** 지급 1,000P·현재 300P라면 1,000P를 취소하고 잔액은 -700P가 된다. 이전 음수 방지 구현/안내는 폐기했다. 담당자는 F-30/F-30-03으로 인용했고 이 PC의 요구분석서/기능명세서는 F-31/F-31-03이다. 번호는 다르지만 전액 취소·음수 허용 내용이 같음을 확인했으며 원문을 변경하지 않았다. 이 허용은 원지급 취소 전용이며 일반 사용·임의 지급/차감 정책을 변경하지 않는다.

실제 Oracle의 tblMember.point_balance와 tblPointTransaction.balance_after는 NUMBER(19,0)이고 음수 금지 CHECK가 없다. 원지급/요청 키 UNIQUE는 유지한다. 공유 DB 스키마 변경 없이 기존 테이블을 사용한다. 사용자 승인된 공유 DB에서 test_admin_ 전용 행의 Mapper 쓰기/rollback12건을 완료했고, 실제 로그인/서비스 전체 흐름은 별도 검증이 필요하다.

관리자 인증 계약은 memberId(Long)·role_id4로 합의됐다. 실제 로그인/seed_staff 수정 완료 후 환경변수로 연결하며 하드코딩 기본값은 추가하지 않는다. 모든 포인트 업무 서비스는 AdminAuthorization을 재사용하며 권한 확인 전 회원/정책/거래를 반환하거나 변경하지 않는다. 브라우저 파라미터·fixture 세션으로 운영 권한을 부여하지 않는다.

원지급 취소의 아래 환경변수에는 **운영 기본값이 없다**. 팀이 코드/번호/정책을 확정한 후에만 지정한다. 테스트 값을 운영으로 복사하지 않는다.

| 환경변수 | 팀이 확인할 계약 |
| --- | --- |
| ADMIN_POINT_CANCELLATION_MODE | 명시적 GRANT_REVERSAL 모드 선택. 미설정/다른 값/이전 NON_NEGATIVE면 차단. 음수 허용 정책은 확정됐지만 실제 코드·번호·인증은 여전히 미확정 |
| ADMIN_POINT_REWARD_TRANSACTION_TYPE | 취소 가능한 원지급의 실제 transaction_type |
| ADMIN_POINT_CANCEL_TRANSACTION_TYPE | 취소 거래의 실제 transaction_type. 원지급 종류와 달라야 함. DML 예시의 CANCEL을 기본값으로 사용하지 않음 |
| ADMIN_POINT_CANCEL_SOURCE_TYPE | 취소 원인의 실제 source_type. 이 어댑터의 source_id는 원지급 거래 ID임을 팀과 합의 |
| ADMIN_POINT_TRANSACTION_ID_MODE | 합의된 SEQUENCE 모드는 기존 seq_point_transaction.NEXTVAL을 사용한다. 기본값 없음. RANDOM_LONG은 이전 명시적 선택/테스트 호환용이다. 번호만 준비돼도 거래/원인 코드 미확정이면 취소는 차단된다. |

코드는 앞뒤 공백 없는 1~30 UTF-8 바이트의 설정값만 허용한다. 이 값들은 서버 설정이며 요청에서 바인딩하지 않는다. 명시적 모드·모든 코드·번호 생성기가 갖춰져도 실제 관리자 권한과 CSRF/revision 검사를 별도로 통과해야 한다.

취소 처리 순서:

1. 현재 관리자 권한과 사유·쓰기 계약 확인 → 원지급 `FOR UPDATE WAIT 5` → revision/양수/원지급 종류/사용 상태 확인.
2. 연결된 취소가 있으면 동일 사유의 재시도는 기존 거래 ID를 반환하고 차감하지 않는다. 다른 사유이면 409. 원지급 행을 변경/삭제하지 않는다.
3. 회원 행을 같은 방식으로 잠그고 전체 거래 합계=현재 잔액을 확인한다. 불일치는 409이며 잔액 부족 자체는 거부하지 않는다. 전액 취소 후 NUMBER(19) 범위를 초과하면 409.
4. 연결 취소 거래를 삽입한 뒤 취소 전용 reverseGrantBalance의 기대 잔액 조건 UPDATE로 원지급 전액을 차감한다. 최소 잔액 조건은 없다. 동일 Spring @Transactional에 참여하며 하나라도 실패하면 둘 다 rollback한다. 등록자/회원/금액은 서버와 원지급에서 결정한다.
5. request_key는 `admin:point:cancel:{원지급ID}`, source_id는 원지급 ID다. 팀의 다른 생산자와 이 키 공간·회원 잠금/잔액 갱신 규칙을 공유해야 한다. DB의 UNIQUE 원지급/request_key도 중복 취소를 방지한다. ID 충돌은 최대 3회 재시도한다.

조회·정합성 확인은 거래의 사용 상태와 관계없이 기록을 보존해 합산한다. 다른 포인트 생산자가 비활성 거래를 회계에서 제외하는 계약을 사용한다면 배포 전에 합산 기준을 함께 확정해야 한다. 정합성이 다른 기존 잔액을 임의 보정하지 않는다.

## 주요 파일과 실행

- Controller: `src/main/java/com/hankki/app/admin/controller/AdminPointController.java`
- Service/계약: `src/main/java/com/hankki/app/point/service/PointService.java`, `PointCancellationContract.java`
- 데이터 계층: `point/mapper/PointMapper.java`, `src/main/resources/mappers/point/PointMapper.xml`. 별도 DAO/스키마/공통 XML 변경 없음.
- 모델: `point/model/`의 정책/폼/조회조건/회원/거래/집계 DTO.
- JSP: `src/main/webapp/WEB-INF/views/admin/point/{settings,list,member}.jsp`와 inc. 기존 admin.js의 제출 확인·중복 클릭 잠금·모달·Escape·초점 복귀를 재사용한다.
- CSS: `src/main/webapp/resources/css/admin/point-management.css`는 `.sa-points` 범위만 적용. 기존 팀 CSS와 콘텐츠/건의/공지/리뷰 업무 코드는 유지했다. 관리자 공통 head/footer만 `WEB-INF/views/admin/inc/`로 이동해 관리자 include를 갱신했다. 팀 메인의 `inc/header.jsp`는 유지했다.
- 테스트: `AdminPointIntegrationTest.java`, `PointFixtureData.java` 및 기존 fixture/schema 확장. TEST_* 코드/ID/메모리 데이터는 테스트 소스 전용이며 WAR 제외.

실행 방법은 [인수인계](handoff/admin-handoff.md)의 Java 11 JAVA_HOME/PATH, Maven wrapper, Tomcat 9, 승인된 Oracle HANKKI_DB_* 설정을 따른다. 별도 스택/포트/로그인 우회는 없다.

| URL | 현재 상태 |
| --- | --- |
| http://127.0.0.1:8095/hankki/admin/points/settings 및 /admin/points | 실제 WAR/Oracle 경로. 미확정 인증으로 503 |
| http://127.0.0.1:8096/admin-fixture/admin/points/settings | H2 읽기 전용 정책 폼. 저장 비활성 |
| http://127.0.0.1:8096/admin-fixture/admin/points | H2 읽기 전용 거래/회원 조회·필터·모달 |
| http://127.0.0.1:8096/admin-fixture/admin/points/members/2 | 테스트 회원 잔액/거래 합계. 실제 회원 자료 아님 |

## 검증과 남은 작업

- PASS: Java 11 Maven package/JUnit **57개**(기존 36+포인트 21), 실패/오류 0. 정책 저장·입력/CSRF·서버 수정자·검색/회원 스코프·권한 차단·잔액 충분/0/부족 음수 취소·없는 지급/사용 거래 거부·중복/동시 취소·NUMBER(19) 범위·거래 합계·실제 SQL 이후 rollback 포함.
- PASS: Jasper **38개**, 실제 Oracle **82 SELECT + 18 PARSE_ONLY = 100건**(포인트 28건 포함). 실제 DML/DDL 실행 없음.
- PASS: HTTP **56건**(기존 38+포인트 18), 두 Tomcat 최신 로그 오류 0, 운영 WAR의 테스트/H2/JUnit/fixture 제외, 자산 해시 검사 0건.
- PASS: Chrome 정책 선택/폼 표시/미리보기 저장 비활성, 원인 검색, 회원 내역/잔액 일치, 취소 모달/Escape/버튼 비활성. 사이드바 232px·상단 바 60px, 가로 넘침·콘솔 오류/경고 없음. 원본 HTML 미변경.
- 2026-11-03 현재 Java/SQL/JSP를 전체 57개 테스트와 package/Jasper로 검증했다. 이동 전 JSP가 Maven 증분 WAR 조립 폴더에 남은 것을 발견해 해당 생성 파일 두 개만 확인 후 제거하고 재포장했다. 최종 WAR에는 admin/inc/head.jsp·footer.jsp만 있고 이전 공통 위치나 테스트 산출물은 없다.
- 분석 도구의 Windows 파일명 `?` 저장 및 eXERD 일반 ZIP 읽기는 실패 후 읽기 전용 파서를 고쳐 원본 추출에 성공했다. 제품 코드 테스트 실패로 표시하지 않는다.
- BLOCKED: 실제 관리자 로그인, 운영 정책 데이터 준비, 실제 코드/번호/쓰기 정책과 지급 생산자 계약, 격리 Oracle에서 정책 저장/취소·동시성·rollback E2E. H2 PASS와 Oracle PARSE PASS로 대체하지 않는다.
- NOT TESTED: 다른 PC/OS, 실제 자동 지급/교환 생산자, 미정 최소/최대 사용·정책 누적 이력, 다른 팀원 전체 E2E, dev 병합 후 검증.

서비스 관리자 전용 Claude 개발 지침은 docs/CLAUDE.md에 있으므로 후속 개발 시작 시 해당 문서를 명시적으로 읽어야 합니다. 승인되지 않은 코드/권한을 넣거나 공유 Oracle에 테스트 데이터를 만들지 않는다. PR #1은 Draft를 유지하며 팀 승인 전 dev 병합은 보류한다.
