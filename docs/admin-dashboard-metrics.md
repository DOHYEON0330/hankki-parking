# 서비스 관리자 홈 집계 연결

2026-11-03, feature/admin-dohyun. 시작 head2b3380c/원격 일치·미커밋 없음, origin/dev1597ff1. PR #1 Open/Draft·미병합과 모든 미확정 인증/쓰기 계약 차단을 유지한다. 애플리케이션 기준 `6074ac32779682f9a23e74994e7a17c5ca96c0fd`, **신규15개/전체88개 및 가능한 검증 완료**다.

## 확인 근거와 구현 범위

요구분석서 F-39 및 기능명세서 F-39-01은 기간별 운영 지표와 정밀 위치·비공개 원문 비노출을 명시한다. F-24-02는 주차 현황의 방식별/개별 자리별 확인 시각과 부분 만료를 구분한다. 원본 hankki-all.html과 기존 dashboard.jsp의 패널 구조를 재사용했다. 실제 Oracle 컬럼·제약·현재 분류 값과 수집 이력 테이블 유무를 읽기 전용으로 확인했다.

| 연결 지표 | 정확한 의미·범위 |
| --- | --- |
| 업체 승인·회수 추이 | tblBusinessApplication의 사용 중인 신청 행에 기록된 approved_at/revoked_at 건수. 현재 포함6개월 또는 월요일 시작6주. 같은 신청의 두 시각은 각각 집계하며 빈 기간은0. 고유 계정 수/종류별 신규 승인 수/반복 전환 이력을 복원한 누적 사건 수가 아님 |
| 오늘 공개 그룹톡 메시지 | tblChatMessage.sent_at 기준. 메시지 사용Y·숨김N, 방/시설 사용Y. 종류 코드를 추측하지 않음 |
| 오늘 접수 제보·요일/시간 분포 | tblMemberReport.reported_at 기준. 제보/시설 사용Y, 전체 항목·인정/GPS 상태를 분류하지 않는 접수 건수. 오늘 포함28일×월~일×0~23시. 인정 건수나 현재 혼잡도로 표시하지 않음 |
| 포인트 변동 | 처리 시각(processed_at)과 금액 부호 기준 오늘 양수/음수 합계, 원거래 연결 음수 행 건수. BigDecimal 유지. 기존 회계 합산 기준처럼 사용 상태와 관계없이 거래 기록 보존. 자동 지급/업무별 취소 코드를 추측하지 않음 |
| API 원본 연결 | 실제 CK_FACILITY_API_SOURCE_TYPE이 정의한 RESTAURANT_API/PARKING_API와 원본키가 연결된 사용Y 시설 수·오늘 등록 수·최근 시설 created_at. 수정일을 수집 시각으로 쓰지 않음. 실제 수집 실행/성공·실패/배치 신규 건수는 아님 |
| 최근7일 가입 | 기존 조회를 유지하며 같은 기준 시각을 전달하고 미래 기록을 제외. 사용Y·탈퇴N 회원 기준 |

한 번 읽은 DB SYSDATE를 새 지표·가입·기간 필터에 공통 전달한다. 오늘 시작·28일 시작은 DB DATE의 달력 기준이며 기준 시각보다 미래인 기록을 제외한다. 주별 묶음은 Java ISO 월요일을 사용해 NLS 요일 설정에 의존하지 않는다. 서로 다른 SELECT가 모두 같은 SCN의 스냅샷이라고 보증하지 않는다.

## 미확정으로 남긴 항목

- 주차장 유효/만료/미입력·오래된 현황: 자리별 부분 만료와 입력 방식 코드·최신 행 선택 계약이 미확정이다. 단순 MAX(checked_at)로 주차장 전체를 유효 처리하지 않는다.
- GPS 통과율, 형식/자유 제보와 인정/추출 비율, 혼잡도 전용 히트맵: 실제 코드·분모·판정 규칙이 미확정이다. 새 히트맵은 명확히 전체 제보 **접수** 분포로 표시한다.
- API 수집 상태/신규 배치 결과, 데이터 정제 확인 대상: 실제 실행·검증 이력 테이블/계약이 없어 대기한다. 시설의 최근 등록을 수집 성공으로 표시하지 않는다.
- 리뷰/제보별 자동 포인트·한도 초과·업무별 취소: 코드·생산자/미지급 기록이 미확정이다. 새 패널은 금액 부호와 원거래 연결 사실만 보여 준다.
- 업체 종류별 고유 계정 승인/회수의 완전한 역사: 종류/처리 코드·전환 이력이 미확정이다. 새 그래프는 현재 사용 중인 신청 행에 남은 시각 기록만 집계한다.

미확정 지표는0으로 바꾸지 않고 대기 안내를 유지한다. 실제 조회가 가능한 집계의 빈 결과만0으로 표시한다. 새 관리자 역할·코드·기본 환경변수·DB 스키마나 공유 데이터를 생성하지 않았다.

## 소스와 검증 체크포인트

- AdminDashboardService/Mapper/XML, AdminWorkspaceController, admin/model의 DashboardMetrics/View·BusinessPeriod·ReportHour·ApiSourceSummary.
- WEB-INF/views/admin/dashboard.jsp와 페이지 전용 dashboard-metrics.css. 기존 공통 CSS/JS/다른 담당자 화면은 변경하지 않는다. 월별/주별은 GET 서버 조회, 표 보기는 native details로 제공한다.
- AdminDashboardIntegrationTest 신규15개: 빈 결과/6기간·168셀/2원본, 원본 시각·미래/날짜 경계·현재 공개 조건, 제보 상태 비추정, BigDecimal19자리 초과 합계·부호/비활성 거래 포함, 원본키/등록·수정 시각, 승인·회수 날짜/월요일/빈 기간, 가입·권한·무변경·MVC 범위 확인.
- 테스트 H2에는 실제 존재하는4개 테이블 구조만 추가했다. DashboardFixtureData는 src/test 전용이며 읽기 전용8096의 예시만 준비한다. 운영 WAR/Oracle로 배포·삽입하지 않는다.
- 최초 읽기 전용 진단에서 채팅 컬럼을 process_status로 요청해 ORA-00904를 기록했다. 실제 analysis_status를 확인해 진단을 고쳐 재실행했다. 제품 SQL로 잘못된 컬럼을 도입하지 않았다. 공유 DML/DDL은 실행하지 않았다.

전체88개 실패/오류0·Java11 Maven package, JSP38, 실제 Oracle SELECT88+PARSE24=112, HTTP68 PASS. 신규15개에는 브라우저 fixture 기동 회귀도 포함한다. 월/주 전환·표 보기·새로고침 기간 유지·168셀·원본연결/대기 표시·CSS범위·가로 넘침 없음/콘솔 오류0을 Chrome에서 확인했다. 실제 관리자 로그인·미확정 지표/다른 담당자 전체 E2E는 완료로 보고하지 않는다. 첫 미리보기 기동은 H2의 TIMESTAMP-UNKNOWN 날짜 연산으로500을 반환했다. 테스트 데이터 날짜를 Timestamp로 바인딩하고 기동 회귀를 추가해 전체88개 재실행 PASS로 수정했다. 첫 실패는 dashboard-preview-first-failure.log에 보존했다. 최신 두 서버 로그 오류0이며 8095 WAR의 파일 내용은 최종 빌드와 전부 일치해 재사용하고 fixture만 재기동했다. WAR의 테스트/H2/JUnit 제외·자산Check0·원본해시 일치, 공유 DML/DDL 없음. raw 증거는 Git 제외 target-admin/dashboard-{build-final,jsp,oracle,http-final}.log, dashboard-weekly.png/dashboard-metrics.png다. 코드 뒤 문서만 수정했다. 최종 문서 커밋/Push·PR 상태는 PR head와 최종 전달 결과에서 확인한다.
