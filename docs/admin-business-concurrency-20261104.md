# Claude 중단 작업 인수 및 업체 승인 동시 처리 보완

2026-11-04 (Asia/Seoul). 실행 코드 기준 `b3df9958bccb4f83e079a066dd440fd9e7b5eabc`. 인수 시작 시 로컬과 원격 `feature/admin-dohyun`은 모두 `17a017a`였고 Claude의 소스 미커밋 작업은 없었다. 기존 `target/classes/config/mybatis-config.xml` 변경은 보존하고 커밋에서 제외했다. 기존 회원·채팅·UI 통합을 재작성하지 않았다.

## 수정한 문제

업체 권한 신청은 신청 행만 조건부 갱신하면 같은 시설에 대한 서로 다른 신청 두 개가 동시에 승인될 수 있었다. 시설 담당 관계에는 활성 시설 중복을 막는 UNIQUE가 없어 서비스에서 공통 행을 잠가야 한다. 다른 시설에 신청한 같은 회원도 동일한 역할 행을 두 번 만들 수 있었다.

`AdminBusinessService.approve/revoke`에서 **시설 → 신청 회원 → 신청** 순으로 기본 테이블을 잠근 뒤 신청·회원 상태·현재 담당 관계를 다시 조회한다. 최초 조회는 잠금 대상 식별에만 쓴다. 잠금 SELECT의 `flushCache=true`, `useCache=false`로 잠금 대기 전 MyBatis 조회 캐시가 재사용되지 않게 했다. 잠금은 `FOR UPDATE WAIT 5`이며 기존 트랜잭션 안에서 수행한다. 거절·예외 시 기존 전체 롤백과 Controller의 오류 처리를 따른다. 기존 역할 번호·승인/회수 정책은 변경하지 않았다.

변경 파일은 `AdminBusinessService.java`, `AdminBusinessMapper.java/xml`, `AdminBusinessConcurrencyIntegrationTest.java`, `tools/Check-AdminQueries.java`다. SQL 검사 도구가 실제 Mapper의 단일 Long/String/DTO 인자를 Map으로 넘겨 발생하던 Oracle 17004도 수정했다. `@Param`, 단일 DTO, `!selectKey` 계약을 실제 Mapper 메서드에서 읽는다. 검사 도구 수정은 운영 SQL이나 권한 기본값 변경이 아니다.

## 이번에 직접 실행한 검증

| 검증 | 결과와 범위 |
| --- | --- |
| 수정 전 재현 | H2 신규 6개 중 3개 실패로 서로 다른 신청의 경쟁 및 상태 재검증 문제 확인 |
| 수정 후 동시 처리 | H2 6개 PASS: 같은 시설/서로 다른 회원, 같은 회원/서로 다른 시설, 같은 신청 중복, 회수와 신규 승인, 실패 시 전체 롤백·잠금 해제, 대기 중 회원 차단 재확인 |
| Maven/Java 11 WAR | **PASS 147개**, 실패·오류·skip 0 (`mvnw.cmd -B -Padmin-validation package`) |
| Tomcat 9 JSP 컴파일 | **PASS 61개**, 오류 0 (`tools/Verify-AdminJsp.ps1`) |
| 실제 Oracle 조회·SQL 구문 | **PASS SELECT 137 / PARSE_ONLY 73 / FAIL 0**. 쓰기·잠금·NEXTVAL은 구문만 검사 |
| 시퀀스 메타데이터 | 기존 회원·역할·공지·답변·포인트·업체 신청·업체 담당 시퀀스 7개 존재 확인. 생성·수정·NEXTVAL 실행 안 함 |
| 실제 서버 | 8080 Tomcat 정상 시작, 빌드 WAR와 배포 WAR SHA256 일치, 로그인 화면 HTTP 200 |
| 정상 로그인과 6메뉴 | Chrome에서 기존 seed_staff로 정상 로그인 후 홈·콘텐츠·건의·공지·포인트 설정·포인트 관리의 실제 Oracle 조회/렌더링 확인 |
| 로그아웃 | 관리자 헤더 POST 로그아웃 후 /map 이동, 같은 브라우저에서 관리자 재접근 차단 확인 |
| 비로그인 HTTP | 담당 6개 관리자 URL 모두 401. 브라우저 5개 메뉴 이동 중 수집된 warn/error 0 |
| 실제 Oracle 동시 쓰기/commit | **NOT TESTED**. H2 경합 PASS와 Oracle PARSE를 Oracle 쓰기 성공으로 간주하지 않음 |
| 브라우저 관리자 업무 쓰기, 업체 계정 403, 회원 내 활동/리뷰 수정·삭제 | **NOT TESTED**. 기존 Claude의 별도 시험 기록과 구분 |
| GitHub CI, 다른 PC 전체 실행 | **NOT TESTED**. 로컬 검증을 CI/팀 승인으로 간주하지 않음 |

이번 인수 작업에서 공유 Oracle의 DML·DDL·commit·계정·제약조건·시퀀스를 변경하지 않았다. 로그인/로그아웃은 기존 정상 인증 경로를 사용했고 세션이나 관리자 권한을 주입하지 않았다. Claude가 이전 `9bcc08f`/`1aff3bf` 단계에서 기록한 Oracle 롤백 쓰기 30건은 과거 증거이며 이번에 재실행하지 않았다.

로그는 Git 제외 `target-admin/recovery-business-package-20261104.log`, `recovery-business-jsp-20261104.log`, `recovery-business-oracle-20261104.log`, `business-concurrency-red-20261104.log`, `business-concurrency-green-20261104.log`, `recovery-sequences-20261104.log`에 있다. Clone에는 생성 로그가 포함되지 않는다.

## 현재 실행과 계약

- 실제 서비스: `http://localhost:8080/hankki/auth/login`, 관리자 홈 `/hankki/admin/dashboard`. 예전 8095는 과거 실행 포트다. 카카오 등록 origin과 쿠키를 위해 localhost:8080을 일관되게 사용한다.
- 8096 `/admin-fixture/admin/dashboard`는 H2 시험 데이터 읽기 전용 미리보기다. 실제 Oracle 쓰기나 로그인 검증 화면이 아니다.
- 세션 `memberId(Long)`, 서비스 관리자 역할 4. 표시용 `auth`를 권한 근거로 쓰지 않는다. 환경변수 미설정이면 서버 차단을 유지한다.
- 공통 로그아웃 POST `/auth/logout`, 세션 무효화 후 `/map`. 공통 CSRF 비활성 계약과 별개로 관리자 업무 POST의 `_csrf` 검증은 유지한다.
- 건의 종류 `SERVICE`는 현재 통합된 `UserInquiryService.INQUIRY_TYPE`과 맞춘 명시적 설정이다. 예전 문서의 건의 종류 미확정 기록은 과거 이력이다.
- 공지/답변/포인트 거래는 합의된 SEQUENCE 모드와 기존 이름을 사용한다. `seq_business_application`, `seq_business_manager`도 현재 DB에 존재하며 이전 미존재 추정은 철회한다.
- 아직 합의되지 않은 답변 정책, 리뷰 공개 소비 조건/요청 처리 코드, 포인트 원지급·취소·source 코드 및 모든 원장 생산자의 잠금 규칙은 차단을 유지한다. 샘플 DB 값이나 H2 fixture 값을 운영 설정으로 복사하지 않는다.

## 다음 작업

1. 이 수정의 Oracle 다중 연결 동시 승인·회수·실패 롤백을 별도 승인된 시험에서 검증한다. 시퀀스는 롤백해도 복구되지 않는 점을 사전에 공유한다.
2. 확정된 업무부터 Controller/Service를 거친 실제 관리자 쓰기와 업체 계정 접근 차단, 회원 내 활동 화면을 검증한다. 미확정 계약을 임의로 활성화하지 않는다.
3. 형준 원격 브랜치가 인수 중 `60e2f11`까지 진행된 사실만 확인했다. 기존 통합분 이후 추가 변경은 별도 비교·팀 확인 후 다룬다. 이번에 다른 팀원 브랜치를 추가 병합하거나 수정하지 않았다.
4. PR #1은 Open/Draft, base dev, 팀 승인 전 병합 보류다. origin/dev `fa103ca`와의 merge-tree 검사는 충돌 없이 완료했으며 실제 병합은 수행하지 않았다.

## Oracle 잠금 대기 시험

`tools/Check-AdminLockWait.ps1`로 실제 Oracle 연결 두 개에서 `lockFacility`, `lockApplicant`, `lockApplication`을 실행했다. 세 잠금 모두 두 번째 연결이 약 5초 기다린 뒤 ORA-30006으로 실패했고, 첫 연결이 풀리면 대기 중인 요청이 이어서 잠금을 얻었다. 데이터 변경과 시퀀스 소비는 없다.

이 시험은 잠금의 동작만 확인한다. 임시 데이터를 커밋해야 하는 Oracle의 동시 승인 전체 흐름은 NOT TESTED다.

## 화면 승인 시험

2026-11-04 8080과 재훈 DB에서 `seed_staff`로 시설 90002의 `test_apply2` 신청을 관리자 화면에서 승인했다. 신청 `APPROVED`, 처리자 기록, 업체 계정 목록과 업체 상세, 시설 담당 업체 연결을 화면에서 확인했다. 이 승인은 시험 데이터에 남아 있다.
