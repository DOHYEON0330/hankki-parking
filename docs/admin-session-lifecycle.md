# 관리자 세션 만료 처리·비공개 건의 회귀

2026-11-03 (Asia/Seoul). 시작 `79edc8fb4353c4e011001fee69aad0eb20e26594`, 애플리케이션 `e4977bcc7a405196f928cb480b35c11d13e90df8`. 문서 포함 최종 head는 원격 개인 브랜치/PR #1에서 확인한다. [전체 메뉴 리뷰](admin-six-menu-review.md), [번호 생성기 검증](admin-generated-id-safety.md), [실행/인수인계](handoff/admin-handoff.md)를 함께 읽는다.

## 수정한 오류

관리자 회원번호를 읽은 뒤 세션이 만료되면 CSRF 조회/저장과 공지 등록 제출 토큰 처리에서 NullPointerException/IllegalStateException이 발생해 500으로 끝날 수 있었다. 관리자 전용 AdminSessionAccess가 **세션 getAttribute/setAttribute에서 발생한 만료만** 401로 처리한다. null 세션도 401로 거부하며 대체 세션이나 관리자 계정을 생성하지 않는다.

ConfiguredSessionIdentity의 실제 세션 접근, AdminNoticeInterceptor의 CSRF 처리, AdminSubmissionTokens의 토큰 저장소 접근에 적용했다. 요청의 관리자 번호·CSRF 모델 속성은 가드 통과 후 지정한다. 만료를 감지한 요청은 Controller 전에 차단한다. 미정 세션 키의503, 엄격한 서버 Long/현재 역할 검사, CSRF403, 토큰 actor/30분 유효기간/재전송/동시 제출 직렬화는 유지한다.

사업 처리 콜백의 IllegalStateException을 세션 만료로 바꾸지 않는다. 세션 API만 예외를 변환하므로 업무 실패/트랜잭션 rollback의 의미를 보존한다. 이 변경은 이미 인증을 통과해 실행 중인 DB 업무를 동시 로그아웃과 원자적으로 취소한다는 보장이 아니다. 그 흐름과 실제 팀 로그인 모듈은 미연동이며 후속 통합 검증이 필요하다.

관리자 전용 security 패키지/검증 도구만 변경했다. 다른 담당자의 로그인 코드, 공통 보안 XML, 역할 값/세션 키·타입, SQL/DB 스키마/JSP/CSS/JS·의존성은 변경하지 않았다.

## 비공개 건의에 대한 확인

서비스 관리자는 작성자가 다른 회원이어도 공개/비공개 건의와 공식 답변을 조회할 수 있다. public_flag=N은 일반 공개 범위이며 관리자를 숨기는 조건이 아니다. 관리자 전용 URL의 일반 회원 접근은 작성 회원이라도403이고, 해당 회원 자신의 일반 서비스 화면은 별도 담당 영역이다.

사용자가 지정한 `/admin/suggestions?selectedId=1&q=&status=ALL&publicFlag=ALL&page=1`에 대해 다음을 확인했다.

- 격리 H2의 실제 Controller/Service/Mapper에서 관리자1이 회원2의 비공개 본문과 공식 답변을200으로 읽는다. 일반 회원/관리자 역할 회수 후에는403이며 본문/답변 모델이 없다.
- 8096 읽기 전용 미리보기는200이며 오른쪽 상세에 제목 ‘비공개 건의’와 본문 ‘비공개 원문’이 표시된다. **‘비공개 원문’은 숨김 안내가 아니라 예시 데이터의 본문**이다. 잠금 표시는 일반 공개 범위다. 답변 등록은 미리보기이므로 비활성이다.
- 8095 실제 서비스는 같은 URL도 인증 계약 미설정503을 유지한다. 이 차단을 비공개 건의 열람 거부로 해석하지 않는다. 실제 로그인/회원 데이터로 열람 성공을 검증한 결과는 아니다.

공개 범위/권한 정책을 바꾸거나 우회하지 않았으며 기존 동작을 회귀 테스트에 명시했다.

## 재현·회귀 결과

새 테스트 최초 준비 중 DTO에 없는 getter를 사용해 테스트 컴파일이 실패했다. DTO와 실제 SQL을 대조해 테스트를 수정하고 별도 로그로 보존했다. 아래 RED 수치는 그 준비 오류를 제외한 제품 코드 실행 결과다.

수정 전 새10개에서 **5실패·2오류**, 수정 후10개/전체113개 PASS다. 시간 지연으로 운에 의존하지 않고 세션 속성 접근 경계에서 만료를 발생시키는 테스트다.

| 항목 | 결과·범위 |
| --- | --- |
| 식별자/CSRF/제출 토큰의 만료 | PASS: 식별자 읽기 중 만료, 식별 후 세션 소멸, CSRF 읽기/쓰기 중 만료, 없는/만료한 제출 세션을401로 거부 |
| 6메뉴 조회·변경 | PASS: 9개 조회 경로와 변경11URL이 만료 시401. 비공개 모델/등록 폼 노출 없음, 공지/답변/콘텐츠/요청/포인트 정책·잔액/원장 무변경 |
| 기존 제출 보호 | PASS: 업무 IllegalStateException 원인 보존·실패 후 재시도, 동시 같은 토큰은 한 번 실행/같은 결과. 기존 권한·CSRF·코드/번호 차단 회귀 유지 |
| 비공개 건의 | PASS: 다른 회원의 비공개 본문·공식 답변 관리자 열람, 일반 회원·역할 회수403, 사용자 URL fixture200/실제 미설정503 |
| Java11/Maven package | PASS: 전체113(이전103+새10), 실패/오류/skip0 |
| Jasper / Oracle | PASS: JSP38/오류0, 실제 Oracle SELECT88+PARSE_ONLY24=112. 공유 DML/DDL 없음. SQL/스키마 변경 없음 |
| Tomcat9/HTTP/배포 | PASS: 새 WAR로 자체8095/8096 재기동, HTTP88(이전86+사용자 URL2), 오류0. 최신 서버 로그 오류0, 배포 WAR=빌드 해시 |
| UI/다른 팀 영향 | PASS: 사용자 URL Chrome에서 비공개 원문·답변 비활성·가로 넘침 없음·수집 warn/error0. 원본HTML SHA256 동일, 자산Check0, dev 메인·공통자산6개 동일, WAR 테스트/H2/JUnit/spring-test/fixture 제외 |
| 실제 팀 로그인·Oracle 변경 전체 흐름 | BLOCKED: 미확정 계약·승인된 격리 Oracle 필요. Mock 세션/H2·조회/구문 검사를 실제 로그인/Oracle 쓰기 성공으로 보지 않음 |
| 타 담당자 전체E2E/새PC/GitHub CI·병합후빌드 | NOT TESTED. PR미병합/명시적 팀승인 없음 |

로컬 증거는 Git 제외 target-admin/session-test-compile-failure.log, session-red.log, session-green.log, session-build.log, session-jsp.log, session-oracle.log, session-http.log, surefire-reports/, session-private-suggestion.png에 있다. Clone에 자동 포함되지 않는다.

## 다음 연결 조건

현재 세션 키/실제 타입·role_id·건의/리뷰/거래 코드·번호/답변·공개 소비/쓰기 정책 차단을 유지한다. 팀 계약 확정 후 실제 로그인·동시 로그아웃/만료·역할 회수와 격리 Oracle 쓰기를 함께 검증한다. 이번401 처리를 위해 계약 없는 로그인을 추가하지 않는다. PR #1 Open/Draft와 dev 병합 보류를 유지하며 병합 승인을 추정하지 않는다.
