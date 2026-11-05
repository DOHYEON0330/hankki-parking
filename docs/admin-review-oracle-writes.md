# 리뷰 숨김·복구 및 업체 요청 Oracle 쓰기 검증

2026-11-04 (Asia/Seoul). 검증 도구 기준은 `0422ab2070c03978724145508029fb4b8186db62`, 실제 서비스 소스는 `b40594945390eeaef1880272f02ef8b9ff6d1d40` 그대로다. feature/admin-dohyun / PR #1 Open/Draft·팀 승인 전 dev 병합 보류를 유지한다.

## 범위와 데이터 정리

사용자 승인에 따라 공유 Oracle에서 기존 `mappers/review/ReviewMapper.xml`을 변경 없이 실행했다. `tools/Check-AdminReviewWrites.java`는 `--rollback-only`를 명시해야 접속하며, 인수가 없으면 접속 전에 종료코드2로 거부한다. HANKKI_DB_*는 프로세스 환경변수로만 읽고 접속값·비밀번호·기존 회원 자료를 출력하지 않는다.

먼저 실제 컬럼·기본값·PK/UNIQUE·FK·CHECK·활성 트리거를 조회했다. 숨김 사유는 VARCHAR2(500 BYTE), 처리 결과는 VARCHAR2(1000 BYTE)다. 요청 종류/승인·반려 상태를 확정할 CHECK는 없으며, 임의 상태 저장이 가능하다는 사실은 업무 계약의 확정 근거가 아니다. 실제 DB에 tblReview.member_id UNIQUE가 있어 리뷰별로 별도 검증 회원을 사용했다. 이 제약의 업무상 적절성이나 변경은 이번 범위 밖이다.

이번 메타데이터 조회에서는 tblMember.login_id UNIQUE도 확인했다. 이전 인증/PR 기록의 '조회 당시 없음'은 과거 상태이며 이번에 제약을 생성한 것은 아니다. 회원/로그인 담당자의 DB 변경을 중복 실행하지 않는다.

고유한 test_admin_ 식별자로 비활성/차단 회원4건, 시설2건, 업체 연결1건, 리뷰4건, 요청5건만 한 JDBC 트랜잭션에 만들었다. 각 회원의 login_id는 영문 소문자/숫자/_의20자다. 로그인 가능한 비밀번호나 tblAuth 행을 만들지 않으며 기존 계정도 수정하지 않는다. 임시 양수 ID는 FK/PK 검증용이고 운영 번호 생성기에 사용하지 않는다. 생성할 ID·식별자와 미존재 검사용 ID의 충돌을 쓰기 전에 확인한다.

승인/반려 SQL에는 이 도구 내부의 **SQL_CHECK_APPROVED / SQL_CHECK_REJECTED**만 사용했다. 요청 종류/시설 종류도 미커밋 검증용 값이다. 운영 환경변수·서버 계약을 설정하거나 인증을 우회하지 않았다. 운영에 이 표식이나 테스트 코드를 복사하면 안 된다.

모든 변경은 이번에 생성한 ID로 한정하고, finally에서 명시적으로 rollback한다. 새 연결에서 전용 회원·시설·업체 연결·리뷰·요청 및 관련 권한/포인트 원장의 잔존0건을 확인했다. 광범위한 DELETE, commit, DDL, 시퀀스 생성/초기화/NEXTVAL, 제약조건 변경은 없다. 도구의 실패 경로에도 rollback·연결 종료·새 연결 정리 검사를 두었다.

## 실제 Oracle 검증26건 — PASS

| 번호 | 검증 |
| --- | --- |
| 1 | Oracle·autoCommit=false·활성 트리거 없음·생성/미존재 검사 ID와 식별자 충돌 없음 |
| 2 | 한글/이모지/줄바꿈/태그 CLOB 원문·별점·등록자/시각·작성자 JOIN |
| 3 | 공개 평점/개수에서 비활성 리뷰·다른 시설 제외 |
| 4 | 리뷰 검색·개수·페이지 결과와 비활성 필터 |
| 5 | 500 UTF-8 BYTE 숨김 사유 저장·처리자/시각 기록·원문/별점/작성 정보 보존 |
| 6 | 숨김 리뷰의 공개 직접 상세 제외·동적 평점/개수·숨김/공개 필터 반영 |
| 7 | 이전 hidden_flag를 기대한 중복/경합 UPDATE는0행 |
| 8 | 501 UTF-8 BYTE 숨김 사유는 ORA-12899·기존 행 보존 |
| 9 | 실제 Oracle 행의 변경 전 revision을409로 거부 |
| 10 | 복구 시 숨김 사유/시각 NULL·공개 상세/평점 복원·원문 보존 |
| 11 | 공개 리뷰가 없으면 COUNT0·AVG NULL (0점으로 만들지 않음) |
| 12 | savepoint rollback으로 두 리뷰와 평점 원복 |
| 13 | 비활성/없는 리뷰의 상태 UPDATE0행 |
| 14 | 요청·현재 업체 연결의 단일 테이블 잠금/시설 관계 조회·대기 검색·비활성 상세 제외 |
| 15 | 같은 JDBC 트랜잭션의 승인 SQL이 리뷰 숨김과 요청 결과/처리자/시각 저장·원문 보존 |
| 16 | 이미 처리한 요청 재처리는0행·기존 결과 보존 |
| 17 | 반려 SQL은 요청 결과만 변경하고 리뷰 revision·평점 보존 |
| 18 | 비활성/처리 시각이 이미 있는/없는 요청의 처리 UPDATE0행 |
| 19 | 1002 UTF-8 BYTE 처리 결과는 ORA-12899·PENDING/결과 NULL 보존 |
| 20 | 1000 UTF-8 BYTE 처리 결과 저장·처리됨/대기 필터 일치 |
| 21 | 요청 PK 중복은 ORA-00001 |
| 22 | 없는 업체 연결을 참조하는 요청은 FK ORA-02291 |
| 23 | 실제 리뷰/요청 변경 후 FK 오류·공통 savepoint rollback으로 리뷰·요청·평점 모두 원복 |
| 24 | 검증 회원 잔액1000 유지·포인트 거래/권한 행0 |
| 25 | 검사 중 다른 연결에 미커밋 검증행이 보이지 않음 |
| 26 | 전체 rollback 후 새 연결에서 이번 검증행 잔존0 |

예상한 ORA 오류는 제약 검증이며 최종 FAIL은0건이다. 직접 Mapper 호출은 ReviewService의 권한·업체 자격·revision 등 전체 업무 검사를 대신하지 않는다. 특히 SQL 자체가 승인 코드의 의미나 업체 권한을 판단한다고 해석하면 안 된다.

## 회귀와 검증 경계

- **PASS**: Java11 `mvnw -Padmin-validation test`, 기존126개, 실패/오류/skip0. 리뷰 전용16개 H2 서비스/MockMvc 회귀에 권한·CSRF·미확정 계약·시설 불일치·비활성/중복·경합·서비스 rollback 검사가 포함된다. Oracle26건을 JUnit 수에 합산하지 않는다.
- **PASS**: 위26개는 실제 Oracle Mapper/JDBC 쓰기·조회·수동 트랜잭션 rollback 검증이다. 이번 제품 오류는 발견되지 않았으며 Controller/Service/Mapper/JSP/CSS/JS·인증/업무 기본값은 변경하지 않았다.
- **BLOCKED**: 실제 로그인/로그아웃·Spring 서비스/Controller의 Oracle 전체 쓰기 흐름. 실제 인증 구현과 공개 소비자/업체 요청 코드 계약이 준비돼야 한다.
- **NOT TESTED**: Oracle commit·다중 세션 잠금 경합/동시 요청, 실제 일반 사용자/업체 화면의 리뷰 목록·상세·평점 연동, 다른PC·GitHub CI·병합 후 검증. 단일 연결 FOR UPDATE 성공과 H2 경합 검사를 실제 Oracle 동시성 성공으로 보고하지 않는다.
- 이전 b405949의 JSP38/HTTP89·헤더68, Oracle SELECT88/PARSE27·포인트 rollback12건·시퀀스각1개 발급 및 9a44dd3의 공지/건의 rollback17건은 **이전 PASS 이력**이며 이번에는 반복하지 않았다. 서비스 소스가 같아 Tomcat 재시작/재배포는 하지 않았다.
- 기존 tracked `target/classes/config/mybatis-config.xml` 로컬 변경은 보존하고 Commit에서 제외한다. DB 시퀀스/제약조건 변경은 담당자가 수행하며 중복 실행하지 않는다.

## 유지하는 운영 차단과 후속 작업

memberId(Java Long)·관리자 role_id4와 기존 공지/답변/포인트 시퀀스 이름 합의는 그대로다. 실제 로그인/BCrypt·공통 로그아웃 완료 통보를 기다리며 가상 관리자나 수동 세션을 넣지 않는다. 다음 리뷰 계약은 모두 운영 기본값 없이 유지한다.

- ADMIN_REVIEW_PUBLIC_READ_MODE: 일반 화면 목록·직접 상세·평점이 `usable_flag=Y AND hidden_flag=N`을 공유하고 동적으로 집계한다는 소비 담당자 확인. VISIBLE_ONLY_DYNAMIC은 명시적 선택안이다.
- ADMIN_REVIEW_REQUEST_APPROVED_STATUS / ADMIN_REVIEW_REQUEST_REJECTED_STATUS: 실제20바이트 이내 처리 상태. 서로 다르고 PENDING과 달라야 한다.
- ADMIN_REVIEW_REQUEST_TYPES: 실제 처리할 요청 종류 코드 목록. 임의 표식으로 채우지 않는다.

합의 후 승인된 환경에서 실제 관리자 인증·권한 회수·업체 현재 관계와 공개 소비자를 포함한 서비스 전체 흐름, Oracle 트랜잭션/동시 요청을 검증한다. [기존 리뷰 구현/요구사항](admin-review-moderation.md), [전체 실행 인수인계](handoff/admin-handoff.md), [검증 JSON](admin-validation.json)을 함께 읽는다. 8095는 실제 Oracle 서비스, 8096은 H2 읽기 전용 미리보기이며 이 검증으로8096 쓰기를 활성화하지 않는다. 팀 승인 전 PR #1 Open/Draft·dev 병합 보류를 유지한다.

## 다른 PC 재현

인수인계대로 JDK11 JAVA_HOME/PATH와 승인된 HANKKI_DB_URL/USERNAME/PASSWORD를 현재 프로세스에 준비한다. `.env` 자동 로드를 가정하지 않으며 비밀번호를 소스/문서/명령 이력에 남기지 않는다. 시퀀스·제약조건 생성 절차는 없다.

```powershell
.\mvnw.cmd -Padmin-validation test
.\mvnw.cmd -q -Padmin-validation test-compile org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath '-Dmdep.outputFile=target-admin/test-classpath.txt' '-DincludeScope=test'
$reviewClasspath = 'target-admin/classes;' + (Get-Content target-admin/test-classpath.txt -Raw).Trim()
& "$env:JAVA_HOME\bin\javac.exe" -encoding UTF-8 -cp $reviewClasspath -d target-admin tools/Check-AdminReviewWrites.java
if ($LASTEXITCODE -ne 0) { throw 'Review checker compilation failed.' }
& "$env:JAVA_HOME\bin\java.exe" '-Dfile.encoding=UTF-8' -cp ($reviewClasspath + ';target-admin') CheckAdminReviewWrites --rollback-only
if ($LASTEXITCODE -ne 0) { throw 'Review Oracle rollback verification failed.' }
```

로컬 증거는 Git 제외 target-admin/review-write-metadata-20261104.log, review-oracle-writes-20261104.log, review-write-guard-20261104.log, review-oracle-regression-20261104.log와 surefire-reports다. 로그는 Clone에 포함되지 않으며 커밋된 도구와 위 명령으로 재현한다.
