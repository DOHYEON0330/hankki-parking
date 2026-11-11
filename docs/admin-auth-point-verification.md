# 합의된 인증 계약과 로그인 전 포인트 검증

2026-11-04 후속: 시험 아이디는 seed_staff로 사용자 확인 완료다. [로그인 전 6메뉴 회귀](admin-prelogin-regression-20261104.md)에서 Maven126개·JSP38·HTTP89/헤더68·JS 구문/자산 검사를 재실행해 PASS했다. 추가 오류가 재현되지 않아 운영 소스는 변경하지 않았다. 최종 통합 커밋과 실제 인증/헤더 연결은 대기다. 비밀번호를 기록하지 않고 미확정 업무 계약·로그아웃 비활성·Open/Draft·dev 병합 보류를 유지한다. 아래 이전 단계의 수치/대기 사유는 해당 시점 기록이다.

2026-11-04 계약 추가 수신: 로그인/로그아웃 구현은 원격96d8ed6에서 읽어 확인했고 seed_staff 역할4·비밀번호 수정 완료를 통보받았다. [최종 통합 검증 준비](handoff/admin-auth-integration-checklist.md)를 따른다. 현재 개인 브랜치/dev에는 로그인 코드를 병합하지 않았으며 시험 아이디 seed_staff는 확정됐고 최종 통합본/실제 관리자 인증은 대기다. 공통 로그아웃 계약은 받았지만 헤더 연결은 계속 비활성이다. 아래 포인트/126개/Oracle 수치는 이전 검증 이력이며 이번 문서 수정으로 재실행하지 않았다.

2026-11-04 최신 구현·검증은 `b40594945390eeaef1880272f02ef8b9ff6d1d40`와 [시퀀스 연결 문서](admin-sequence-integration.md)를 따른다. 아래6803041/664a712 단계는 초기 검증 이력이며 현재 번호 생성 연결과 Maven126/JSP38/HTTP89·Oracle SELECT88/PARSE27을 추가 완료했다. feature/admin-dohyun / PR #1 Open/Draft·dev 미병합이다.

## 확정된 계약과 준비 상태

| 항목 | 합의 내용 | 실제 연동 상태 |
| --- | --- | --- |
| 회원번호 세션 | `memberId`, Java `Long`, 양수 회원번호 | 현재 ConfiguredSessionIdentity와 계약 일치. 원격 로그인 구현 확인, 최종 통합·배포·실제 세션 검증 대기 |
| 화면용 로그인 정보 | 세션 `auth` | id/nickname/role/blocked 구조를 원격 AuthDto에서 확인. 표시용이며 관리자 권한 판단에 사용하지 않음 |
| 역할 | 일반회원1은 tblAuth 행 없음, 음식점2, 주차장3, 서비스 관리자4 | AdminAuthorization은 서버 설정과 DB 현재 역할을 검사. 다른 역할/회수·차단·탈퇴는 거부 |
| 관리자 설정 | `ADMIN_SESSION_MEMBER_ID_ATTRIBUTE=memberId`, `ADMIN_SERVICE_ROLE_ID=4` | 합의 완료. 환경변수 미설정의 기본 차단은 유지하며 코드 기본값/가상 관리자/수동 세션은 추가하지 않음 |
| 임시 관리자 | seed_staff 역할4·비밀번호 수정 완료(담당자 통보) | 담당자도 seed_staff 시험은 미실행. 아이디는 seed_staff로 사용자 확인 완료, 최종 통합 후 실제 로그인 시험 대기 |
| 공통 로그아웃 | GET/POST /auth/logout, 공통 토큰 없음, 세션 무효화 후 /map | 원격 코드/계약 확인. 최종 통합·인증 정리/재접근 시험 전 관리자 팝업은 계속 disabled |

확인된 seed_staff로 최종 통합 커밋 배포 후 기존 실행 환경에서 다음 비밀정보 없는 값만 설정하고 실제 로그인으로 확인한다. 이 설정 자체는 로그인이나 권한을 생성하지 않는다. 세션의 auth에 표시되는 역할 대신 DB의 현재 권한을 매 요청 검사한다.

```powershell
$env:ADMIN_SESSION_MEMBER_ID_ATTRIBUTE = 'memberId'
$env:ADMIN_SERVICE_ROLE_ID = '4'
```

## DB 변경 담당과 남은 업무 계약

- 회원/로그인 담당자가 seq_member·seq_auth를 각각100001부터 생성하고 login_id·tblAuth.member_id UNIQUE를 추가한다. 실행 직전 최대값 확인과 실행 결과 전달도 해당 담당자 업무다. 이 브랜치에서는 DDL·시퀀스 변경을 중복 실행하지 않는다.
- 2026-11-04 초기 조회 시 테이블42/시퀀스0/회원4·최대81002/권한3·최대81003이었다. 역할은2가2행·3이1행이고4는 없었다. login_id UNIQUE는 없었고 tblAuth는(member_id,role_id) 복합 UNIQUE만 있었다. 이것은 변경 전 조회 이력이며 담당자의 적용 완료 확인이 아니다.
- login_id는 trim 후 소문자, 영문 소문자·숫자·밑줄20자 이내로 가입·저장·중복 확인·로그인에서 통일한다. 기존 임시 계정은 삭제하지 않고 담당자가 암호 해시/역할만 수정한다. 관리자 코드에는 음식점/주차장 역할2·3을 하드코딩하지 않았다.
- 공지 seq_service_notice·답변 seq_suggestion_reply·포인트 거래 seq_point_transaction은 합의/DB 확인 완료이며 실제 SEQUENCE 생성기 연결도 완료했다. 각 ADMIN_*_ID_MODE=SEQUENCE를 명시한다. 시퀀스 생성/초기화/재생성은 실행하지 않았다.
- 건의 inquiry_type·답변 정책, 리뷰 요청/처리 코드·공개 소비, 포인트 원지급/취소/source 코드와 다른 원장 생산자의 잠금·잔액 갱신 규칙은 여전히 미확정이다. 운영 기본값과 변경 차단을 유지한다.

## 로그인 전 완료한 검증

신규 AdminAgreedIdentityContractTest는 기존 실제 Controller/Service/Mapper를 격리 H2·MockMvc에서 실행한다. 합의한 memberId(Long)/role4의 정책 조회·CSRF 저장/서버 수정자, auth 표시값·Integer/String 위조 거부, 역할2/3/과거 테스트 역할 거부, 이미 열린 폼의 역할 회수 후403·무변경, 환경변수 미설정503의5개 회귀를 추가했다. 실제 팀 로그인 성공을 의미하지 않는다.

공유 DB의 임시 데이터 쓰기 허용 및 사용자 지시에 따라 Check-AdminPointWrites.java를 실행했다. 현재 PointMapper XML을 그대로 사용하고, 한 JDBC 트랜잭션에서 test_admin_ 접두어의 비활성 회원·지급 종류·정책·원장만 새로 만든다. 회원은 차단/비활성이며 tblAuth를 만들지 않는다. 역할·인증 우회 없이 Mapper의 저장 동작만 검증한다. SQL_CHECK_*는 rollback되는 검증 데이터이고 운영 코드·환경변수의 계약값이 아니다. 번호도 해당 트랜잭션의 임시 ID이며 팀 시퀀스나 운영 번호 생성기로 사용하지 않는다.

| 검증 | 결과 |
| --- | --- |
| Java11 Maven package | PASS:126개, 실패·오류·skip0. 기존118+시퀀스 회귀8 |
| Oracle 실제 DML | PASS:12건. 정책 수정·audit/종류·기간 보존, NUMBER(19) 정확성, 음수 정책 CHECK 거부, 초기 잔액/원장 일치, 취소 후-700P·원지급 보존·audit, 원거래 UNIQUE·request_key UNIQUE 거부, 기대 잔액 불일치 UPDATE0, 실제 DML 후 rollback, 다른 연결의 미노출, 최종 검증행0 |
| 종료 정리 | PASS:finally의 명시적 JDBC rollback 후 새 연결로 검증행이 남지 않음을 확인. commit·DDL·시퀀스 소비·권한 행 수정 없음. 기존 임시 계정/자료 변경 없음 |
| 실행 모드 보호 | PASS:인수 미지정은 접속 전 종료코드2. rollback-only와 명시적 번호 발급 모드를 구분 |
| JSP/HTTP·Oracle 조회 전체 | PASS:JSP38/HTTP89·Oracle SELECT88/PARSE27 재실행. Chrome/JS는 미변경으로 이번 미재실행 |
| 실제 로그인/로그아웃·Spring 서비스의 Oracle 전체 흐름 | BLOCKED:최종 통합본/실제 관리자 로그인·헤더 로그아웃 시험과 미확정 업무 계약 대기. 번호 생성기 연결은 완료 |
| Oracle commit·다중 세션 동시 취소·실제 자동 지급/사용 생산자 | NOT TESTED. Oracle 검사기는 Mapper/JDBC rollback 범위이며 H2의 서비스 경합·실패 rollback PASS와 구분 |

이번 작업은 신규 회귀5개와 Oracle 검증 도구 추가이며 서비스 코드의 오류 수정은 없었다. 기존 tracked target/classes/config/mybatis-config.xml의 로컬 변경은 보존하며 이번 Commit에 포함하지 않는다. GitHub CI·다른 PC·다른 팀원 전체 흐름·병합 후 검증은 별도다.

## 재현

JDK11의 JAVA_HOME/PATH와 승인된 HANKKI_DB_URL/USERNAME/PASSWORD를 현재 프로세스에 준비한다. 접속값·비밀번호는 문서/커밋/로그에 기록하지 않는다. `.env` 자동 로드를 가정하지 않는다. 기존 [실행 인수인계](handoff/admin-handoff.md)의 설치/접속 설정 절차를 따른다.

```powershell
.\mvnw.cmd -Padmin-validation package
.\mvnw.cmd -q -Padmin-validation test-compile org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath '-Dmdep.outputFile=target-admin/test-classpath.txt' '-DincludeScope=test'
$pointCheckClasspath = 'target-admin/classes;' + (Get-Content target-admin/test-classpath.txt -Raw).Trim()
& "$env:JAVA_HOME\bin\javac.exe" -encoding UTF-8 -cp $pointCheckClasspath -d target-admin tools/Check-AdminPointWrites.java
if ($LASTEXITCODE -ne 0) { throw 'Oracle point checker compilation failed.' }
& "$env:JAVA_HOME\bin\java.exe" '-Dfile.encoding=UTF-8' -cp ($pointCheckClasspath + ';target-admin') CheckAdminPointWrites --rollback-only
if ($LASTEXITCODE -ne 0) { throw 'Oracle point rollback verification failed.' }
```

로컬 증거는 Git 제외 target-admin/point-contract-build-20261104.log, point-oracle-writes-20261104.log, point-oracle-write-guard-20261104.log, auth-contract-inspection-20261104.log 및 surefire-reports다. Clone에 로그가 포함되지는 않으며 도구/테스트로 재실행한다.

현재 추가 조회에서는 시퀀스5개·역할2/3/4·tblAuth.member_id UNIQUE를 확인했다. login_id UNIQUE는 조회 당시 아직 없었으며 담당자가 적용한다. 기존 지급 종류/정책/거래 각1행과 REVIEW/DAILY/EARN·건의 SUGGESTION을 관측했으나, 취소 코드나 업무 정책을 NOT NULL/예시 행만으로 임의 확정하지 않는다. 실제 번호 검증은 포인트 --sequence-probe의1개 및 --notice-reply-sequence-probe의공지/답변각1개로 구분하며 총3개를 소비했다. rollback-only 검증은 번호 소비 없이 모든 검증행을 되돌린다. 최신 상세/명령/로그는 admin-sequence-integration.md를 따른다.

최신 담당자 통보는 시퀀스5개와 UQ_LOGIN_ID(tblMember.login_id)/UQ_AUTH_MEMBER_ID(tblAuth.member_id) 준비 완료다. login_id UNIQUE도 직전 리뷰 검증의 메타데이터에서 존재를 확인했다. 앞의 없음/적용 대기 기록은 과거 조회 이력이다. 이번에는 DB를 읽거나 변경하지 않았으며 담당자 DDL을 중복 실행하지 않는다.
