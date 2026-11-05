# 공지·답변·포인트 거래 시퀀스 연결

추가 검증: [공지·건의 Oracle 쓰기17건](admin-notice-inquiry-oracle-writes.md)을 완료했다. 이번에는 시퀀스를 소비하지 않았으며 아래 번호각1개 발급과 실행 결과는b405949 단계 이력이다.

2026-11-04 (Asia/Seoul). 구현·검증 기준은 `b40594945390eeaef1880272f02ef8b9ff6d1d40`다. feature/admin-dohyun / dev 대상 PR #1 Open/Draft이며 팀 승인 전 미병합이다.

## 합의된 번호 생성

| 대상 | 기존 Oracle 시퀀스 | 명시적으로 지정할 설정 |
| --- | --- | --- |
| 공지 | seq_service_notice | ADMIN_NOTICE_ID_MODE=SEQUENCE |
| 공식 답변 | seq_suggestion_reply | ADMIN_REPLY_ID_MODE=SEQUENCE |
| 포인트 거래 | seq_point_transaction | ADMIN_POINT_TRANSACTION_ID_MODE=SEQUENCE |

각 Mapper의 정적인 SELECT NEXTVAL SQL과 공통 SequenceNoticeIdGenerator를 연결했다. 동적 SQL 식별자·임의 시퀀스명·기본 역할/세션을 추가하지 않는다. SEQUENCE를 선택한 요청은 DB 실패 시 임의 번호로 대체하지 않는다. 기존 RANDOM_LONG은 이전 명시적 선택/테스트 호환용이며 새 운영 기본값으로 사용하지 않는다. 모드 미설정의 기존 차단은 유지한다.

```powershell
$env:ADMIN_NOTICE_ID_MODE = 'SEQUENCE'
$env:ADMIN_REPLY_ID_MODE = 'SEQUENCE'
$env:ADMIN_POINT_TRANSACTION_ID_MODE = 'SEQUENCE'
```

이 설정은 번호 생성기만 준비한다. 답변 정책·건의 종류·포인트 거래/원인 코드, 실제 관리자 세션·현재 역할·CSRF·revision 검사는 별도로 통과해야 한다. 누락된 답변 정책/취소 코드가 시퀀스 존재만으로 활성화되지 않음을 회귀 검증했다.

## 현재 DB와 담당자 경계

- DB에서 seq_member·seq_auth 및 위 관리자 시퀀스3개, 총5개를 읽어 확인했고 팀원이 동일한 관리자 시퀀스 이름을 통보했다. 기존 정의를 사용하며 CREATE/ALTER/DROP/초기화/재생성을 실행하지 않았다. 제약조건도 변경하지 않았다.
- tblAuth.member_id UNIQUE와 역할2·3·4 각1행을 조회했다. seed_staff 역할4 반영은 팀원이 확인했다. 비밀번호 BCrypt와 실제 로그인은 담당자 완료 통보 후 확인한다. auth는 화면용이고 관리자 권한은 memberId(Long)·DB 현재 역할4로 검사한다.
- 조회 당시 login_id UNIQUE는 아직 없었다. 적용은 회원/로그인 담당자 업무이며 이 브랜치에서 중복 실행하지 않는다. 별도의 잠금 조회는 현재 계정 권한이 없어 원인을 특정하지 못했다. 이를 특정 팀원의 잠금으로 단정하지 않는다.
- 지급 종류/정책/거래는 각1행을 확인했다. REVIEW·DAILY·EARN/REVIEW, 건의 SUGGESTION, 리뷰 요청 CHECK는 저장된 값으로 관측했다. 포인트 취소 transaction_type/source_type, 리뷰 승인/반려 코드·공개 소비 정책 등은 행이나 NOT NULL 제약만으로 확정할 수 없어 기본 차단을 유지한다.

## 검증 결과

| 항목 | 결과·범위 |
| --- | --- |
| Java11 Maven package | PASS:126개, 실패·오류·skip0. 기존118+포인트 시퀀스5+공지/답변3 |
| 신규 서비스 회귀 | PASS:각 시퀀스 사용·서버 수정자, 재시도 시 번호 추가 소비 없음, PK 충돌 시 다음 번호 사용, 실제 DML 후 실패 rollback/시퀀스는 되돌리지 않음, 미확정 업무 정책 차단 |
| Oracle SELECT/구문 | PASS:88 SELECT+27 PARSE_ONLY. NEXTVAL3개는 구문 검사만 수행하도록 읽기 전용 도구를 보강 |
| Oracle 실제 번호 발급 | PASS:포인트/공지/답변에서 양수·미사용 번호를 각1개 발급. 해당 시퀀스 번호 총3개 소비, 테이블 행 생성/수정과 DDL 없음 |
| Oracle 포인트 Mapper 쓰기 | PASS:별도 rollback-only12건. 모든 검증행 rollback·잔존0. 해당 모드는 시퀀스/권한 행을 사용하지 않음 |
| Jasper/Tomcat/HTTP | PASS:JSP38·오류0, 최신 WAR 배포·HTTP89건(헤더68). 첫 cold-start 요청60초 지연은 준비 후 재요청200·전체89건 PASS로 확인. 최신 Tomcat 오류0·배포WAR=빌드해시 |
| 보존/산출물 | PASS:팀 메인/공통6파일과 MyBatis 설정 동일·원본HTML 동일·자산Check0·운영WAR 테스트/H2/JUnit/이전 미사용 생성기 클래스 제외 |
| 실제 로그인·로그아웃·Oracle 전체 업무 흐름 | BLOCKED:seed_staff 암호화/로그인·공통 로그아웃·미확정 업무 정책 대기 |
| 실제 Oracle commit/동시 취소·다른 생산자·새PC·GitHub CI | NOT TESTED. H2 서비스 회귀·Oracle Mapper rollback·번호 발급과 구분 |

시퀀스 번호는 트랜잭션 rollback으로 되돌아가지 않으므로 검증에서 소비한3개는 정상적인 번호 공백이다. 번호를 맞추려고 시퀀스를 초기화하지 않는다. 체크 도구의 --rollback-only는 모든 행을 되돌리며, --sequence-probe는 포인트1개, --notice-reply-sequence-probe는 공지/답변 각1개를 의도적으로 발급한다. 지정 모드 없이 실행하면 접속 전에 종료코드2로 거부한다.

소스는 ServiceNoticeMapper/InquiryMapper/PointMapper와 각 XML, SequenceNoticeIdGenerator, AdminModuleConfiguration/InquiryService/PointService, 신규 시퀀스 회귀2개 클래스다. 읽기 전용 Check-AdminQueries의 NEXTVAL 구문 검사와 Check-AdminPointWrites의 명시적 번호 발급 모드도 포함한다. 신규 Mapper 메서드에 맞춰 기존 공지 단위 테스트 Stub을 보완했다.

## 실행과 다음 단계

[인증 계약·포인트 검증](admin-auth-point-verification.md)의 JDK11/Maven·HANKKI_DB_*·검증 도구 컴파일 절차를 따른다. 실제 로그인 완료 후 아래 인증 설정과 위 번호 모드를 서버 시작 프로세스에 적용한다. `.env` 자동 로드를 가정하지 않는다.

```powershell
$env:ADMIN_SESSION_MEMBER_ID_ATTRIBUTE = 'memberId'
$env:ADMIN_SERVICE_ROLE_ID = '4'
```

로그인 담당자가 BCrypt/로그인과 공통 로그아웃의 URL·메서드·CSRF·이동 정보를 제공하면 seed_staff로 실제 관리자 진입·권한 회수·로그아웃 후 재접근 차단을 확인한다. 답변/포인트 등 나머지 업무 계약이 확정된 범위부터 실제 Oracle 전체 흐름을 검증한다. 8095는 실제 WAR/Oracle, 8096은 H2 읽기 전용 미리보기이며 임시 로그인이나 운영 쓰기 우회를 추가하지 않았다.

로컬 증거는 Git 제외 target-admin/admin-sequence-build-final-20261104.log, admin-sequence-repackage-20261104.log, admin-sequence-oracle-queries-20261104.log, admin-notice-reply-sequence-probe-20261104.log, point-sequence-probe-20261104.log, point-sequence-oracle-writes-20261104.log, admin-sequence-jsp-20261104.log, admin-sequence-http-final-20261104.log 및 surefire-reports다. obsolete 생성기 클래스만 제거 후 재포장한 단계는 -DskipTests였고 전체126개 PASS는 앞선 전체 package 실행 결과다. 기존 tracked target/classes/config/mybatis-config.xml의 로컬 변경은 보존·Commit 제외한다.
