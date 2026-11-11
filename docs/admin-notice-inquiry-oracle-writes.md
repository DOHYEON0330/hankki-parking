# 공지·건의 Oracle 쓰기 검증

2026-11-04 (Asia/Seoul). 검증 도구 기준은 `9a44dd3e92dfb000bacfa1da015e382148c09fa7`, 실제 서비스 소스는 `b40594945390eeaef1880272f02ef8b9ff6d1d40` 그대로다. feature/admin-dohyun / PR #1 Open/Draft·dev 미병합을 유지한다.

## 실행 범위와 데이터 정리

사용자 지시에 따라 승인된 공유 Oracle에서 기존 ServiceNoticeMapper/InquiryMapper XML을 그대로 실행했다. tools/Check-AdminNoticeInquiryWrites.java는 --rollback-only를 명시해야 접속하며, 인수 없이는 종료코드2로 거부한다. HANKKI_DB_*는 현재 프로세스에서만 읽고 접속값·비밀번호·실제 회원 자료를 출력하지 않는다.

로그인 아이디·닉네임·공지 제목·건의 종류/제목·본문에 고유한 test_admin_ 식별자를 사용한다. 회원은 사용 중지/차단 상태이고 tblAuth를 만들지 않는다. 임시 ID는 한 트랜잭션의 FK/PK 검증용이며 운영 번호 생성기의 대체값이 아니다. 실제 업무의 건의 종류·공식 답변 정책을 설정하거나 서버 인증을 우회하지 않는다.

Oracle PK·외래키·컬럼을 읽고, 활성 트리거/기존 ID 충돌이 없는 것을 확인한 뒤 새 전용 행만 만든다. 모든 UPDATE는 이번에 만든 공지 ID에 한정한다. 기존 임시 계정·자료는 수정하지 않고 광범위한 DELETE도 실행하지 않는다. 한 JDBC 트랜잭션에서 검사하고 finally의 명시적 rollback 후 새 연결로 이번 검증행이0건임을 확인했다. 실패 시에도 rollback/연결 종료를 수행한다.

## 실제 Oracle 검증17건 — PASS

| 번호 | 검증 |
| --- | --- |
| 1 | Oracle/autoCommit=false·활성 트리거 없음·기존 ID/식별자 충돌 없음 |
| 2 | 공지 INSERT·한글/이모지/줄바꿈/태그를 포함한 CLOB 원문·등록자/시각 보존 |
| 3 | 전용 식별자의 공지 검색·개수·페이지 결과 일치 |
| 4 | 공지 UPDATE·원등록자/관리자 번호 보존·수정자/시각 기록 |
| 5 | 실제 Oracle 행의 변경 전 revision을 NoticeRevision이409로 거부 |
| 6 | VARCHAR2(200 BYTE)에 한글201바이트 제목을 보내면 ORA-12899, 기존 제목 보존 |
| 7 | 숨김 후 공개 필터0/숨김 필터1·본문 보존 |
| 8 | 복구 후 공개 필터1·본문 보존 |
| 9 | 없는 공지 UPDATE/상태 UPDATE는0행·기존 검증공지 유지 |
| 10 | savepoint rollback으로 공지 원문·상태·수정 이력 원복 |
| 11 | 비공개 건의 CLOB/공개 필터·미답변 검색·건의 종류 범위 확인 |
| 12 | 공식 답변 INSERT·CLOB·작성자/시각·답변됨 필터·건의 원문/revision 보존 |
| 13 | 같은 reply_id의 PK 중복을 ORA-00001로 거부 |
| 14 | 없는 건의를 참조하는 답변을 외래키 ORA-02291로 거부 |
| 15 | 공지 UPDATE와 답변 INSERT 후 FK 실패 시 같은 트랜잭션 rollback으로 둘 다 원복 |
| 16 | 검사 중 다른 연결에서 미커밋 검증행이 보이지 않음 |
| 17 | 전체 rollback 후 새 연결에서 이번 검증용 회원/공지/건의/답변 잔존0 |

예상한 ORA 오류는 정상적인 제약 검증이며 최종 FAIL은0건이다. 답변 PK 중복 검사는 같은 번호의 중복만 확인한다. 건의당 답변 개수/추가·수정·삭제 정책을 확정하거나 활성화한 결과가 아니다. 비공개 검사는 Mapper의 저장·필터 범위이고 실제 로그인/사용자 권한 검증을 대신하지 않는다.

## 추가 회귀와 미검증 경계

- Java11 `mvnw -Padmin-validation test` 전체126개 PASS, 실패·오류·skip0. 새 Oracle17건을 JUnit 수치에 합산하지 않는다.
- 이번 변경은 검증 도구·문서만이다. Controller/Service/Mapper/JSP/CSS/JS·공통 설정·인증/업무 기본값은 변경하지 않았다. 테스트 중 제품 오류는 발견되지 않았다.
- commit·DDL·시퀀스 소비·권한 행 변경은0이다. 기존 공지/답변/포인트 시퀀스3개 연결은 유지하며 새 번호 발급 검증을 반복하지 않았다.
- JSP38/HTTP89·Oracle SELECT88/PARSE27·포인트 rollback12건·시퀀스 번호각1개 발급은 이전 b405949 단계의 PASS이며 이번에는 반복하지 않았다. 서비스 소스가 같아 기존 Tomcat을 재시작하지 않았다.
- 실제 로그인/로그아웃·Spring 서비스/Controller의 Oracle 전체 쓰기 흐름은 BLOCKED다. BCrypt/로그인 구현·공통 로그아웃과 미확정 답변/업무 정책이 준비된 뒤 검증한다. Oracle commit·다중 세션 동시 답변/수정은 NOT TESTED이며 H2 회귀와 구분한다.
- GitHub CI·다른PC·다른 팀원 전체 흐름·병합 후 검증은 NOT TESTED다. 기존 tracked target/classes/config/mybatis-config.xml 로컬 변경은 보존하고 이번 Commit에 포함하지 않는다.

## 재현

[실행 인수인계](handoff/admin-handoff.md)대로 JDK11 JAVA_HOME/PATH와 승인된 HANKKI_DB_URL/USERNAME/PASSWORD를 현재 프로세스에 준비한다. `.env` 자동 로드를 가정하지 않는다. 기존 시퀀스/제약조건을 생성하거나 변경하는 절차는 없다.

```powershell
.\mvnw.cmd -Padmin-validation test
.\mvnw.cmd -q -Padmin-validation test-compile org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath '-Dmdep.outputFile=target-admin/test-classpath.txt' '-DincludeScope=test'
$noticeInquiryClasspath = 'target-admin/classes;' + (Get-Content target-admin/test-classpath.txt -Raw).Trim()
& "$env:JAVA_HOME\bin\javac.exe" -encoding UTF-8 -cp $noticeInquiryClasspath -d target-admin tools/Check-AdminNoticeInquiryWrites.java
if ($LASTEXITCODE -ne 0) { throw 'Notice/inquiry checker compilation failed.' }
& "$env:JAVA_HOME\bin\java.exe" '-Dfile.encoding=UTF-8' -cp ($noticeInquiryClasspath + ';target-admin') CheckAdminNoticeInquiryWrites --rollback-only
if ($LASTEXITCODE -ne 0) { throw 'Notice/inquiry Oracle rollback verification failed.' }
```

증거는 Git 제외 target-admin/notice-inquiry-schema-20261104.log, notice-inquiry-oracle-writes-20261104.log, notice-inquiry-write-guard-20261104.log, notice-inquiry-regression-20261104.log 및 surefire-reports다. 로그는 Clone에 포함되지 않으며 검증 도구로 재현한다. [시퀀스 연결](admin-sequence-integration.md), [인증 계약](admin-auth-point-verification.md), [검증 JSON](admin-validation.json)을 함께 읽는다.
