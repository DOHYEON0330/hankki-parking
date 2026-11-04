# 최종 로그인 통합 전 6개 관리자 메뉴 회귀 검증

2026-11-04 (Asia/Seoul). 검증 소스는 `a9811002c862591bfef785fd3c862650b91010b0`, 실제 서비스 소스는 `b40594945390eeaef1880272f02ef8b9ff6d1d40` 그대로다. feature/admin-dohyun / PR #1 Open/Draft·dev 미병합이다.

## 이번 결과

최종 통합 커밋을 기다리는 동안 실제 로그인 없이 가능한 코드 검토·격리 H2/MockMvc·현재 Tomcat HTTP 회귀를 수행했다. 이번 범위에서 추가 오류가 재현되지 않아 **운영 Controller/Service/Mapper/JSP/CSS/JavaScript·인증/설정은 수정하지 않았다.** 테스트를 통과시키기 위한 계약값·수동 세션·가상 관리자를 운영에 추가하지 않았다.

| 검증 | 결과 | 범위 |
| --- | --- | --- |
| Java11/Maven test | PASS | 기존126개, 실패·오류·skip0. 현재 소스에서 전체 재실행 |
| Jasper JSP | PASS | 실제 JSP38개 컴파일·오류0 |
| Tomcat HTTP | PASS | 기존89건·실패0, 관리자 헤더68개 검사. 8096 조회/상태/오류 화면과 쓰기405, 8095 인증 미설정503 유지 |
| 관리자 JavaScript | PASS | Node --check, 문법 오류0. 실제 브라우저 Console 검사는 이번 미실행 |
| 자산/보존 | PASS | 자산 버전 검사0, 팀dev 보호7파일/원본HTML SHA256 동일, 기존 tracked target/classes/config/mybatis-config.xml 변경 보존 |
| 실제 관리자 로그인/로그아웃·통합6메뉴 | BLOCKED | 로그인 코드의 최종 통합 커밋·배포 대기. 시험 아이디는 seed_staff로 사용자 확인 완료 |
| 실제 Oracle SQL/쓰기·동시성·commit | NOT TESTED | 이번에는 Oracle 검증 도구·DDL/DML/시퀀스 변경을 실행하지 않음. 이전 Oracle PASS를 이번 실행으로 합산하지 않음 |
| 실제 브라우저 조작/Console·다른PC·CI·병합 후 검증 | NOT TESTED | HTTP/JSP/H2 회귀와 구분. dev 미병합 |

실제 서비스8095는 현재 인증 환경변수 미설정 상태의 차단을 검사했다. 정상 로그인한 관리자의 동작으로 해석하지 않는다. 8096은 테스트 전용 H2 읽기 전용 미리보기이며 실제 서비스 인증을 우회하는 수단이 아니다. 기존 서버/창을 재시작·종료하지 않았다.

## 6개 메뉴에서 확인한 범위

| 메뉴 | 로그인 없이 수행한 검토·회귀 |
| --- | --- |
| 서비스 관리자 홈 | 집계 Service/Controller·기간 입력·조회/권한/오류 복귀·세션 만료 회귀 |
| 콘텐츠 관리 | 게시글/댓글·리뷰/업체 요청 조회·필터·revision/중복·숨김/복구·조건부 승인/반려·서버 권한/CSRF 차단 회귀 |
| 건의 관리 | 공개/비공개 관리자 열람·종류 범위·검색/필터·답변 입력/재시도·미확정 답변 정책·권한 차단 회귀 |
| 공지사항 관리 | 조회/검색·등록/수정·상태·입력 오류·등록 토큰/재전송·번호 생성기·트랜잭션 회귀 |
| 포인트 설정 | 정책 선택/조회·폼 입력·revision·서버 처리자/저장·권한 회수·CSRF 회귀 |
| 포인트 관리 | 회원/원장 조회·검색/필터·입력·정합성·명세상 음수 전액 취소·중복/경합/rollback·미확정 임의 조정 차단 회귀 |

H2/MockMvc 테스트의 TEST_* 값·테스트 세션은 src/test의 격리 환경만 사용한다. 이를 운영 계약 확정이나 실제 seed_staff 로그인의 증거로 사용하지 않는다. 특히 실제 Oracle 다중 세션 정합성·공개 소비자/다른 원장 생산자와의 전체 흐름은 별도 검증이 필요하다.

## 로그인 계약·계정 최신 상태

사용자가 정확한 시험 아이디를 **seed_staff**로 확인했다. 이전 seed_staff/seed-staff 혼용은 해결됐고 아이디를 다시 요청할 필요가 없다. 비밀번호·해시·쿠키는 문서/PR/로그에 남기지 않는다. 비밀번호·역할 수정 완료는 담당자 보고이며 이번에 실제 계정으로 로그인하거나 DB 행을 변경하지 않았다.

로그인/로그아웃 계약은 원격96d8ed6에서 확인한 memberId(Long)/화면용auth·관리자 role4, GET /auth/login·POST /auth/login(id,pw,back), GET/POST /auth/logout·공통 토큰 없음·세션 무효화·/map 이동이다. **최종 통합 브랜치·커밋은 여전히 대기**이며 현재 관리자/dev에 로그인 코드를 병합하지 않았다. [통합 체크리스트](handoff/admin-auth-integration-checklist.md)에 따라 실제 인증·권한·관리자 자체 CSRF·로그아웃 후 재접근을 검증한다.

최종 fetch에서는 origin/feature/main-member-yohan이 `b1ccf816d6748c0eb45a2dd9ab05d236a704adfb`로 갱신됐음을 확인했다(회원/지도/커뮤니티/건의/채팅 등 변경). 이 원격 갱신 자체를 담당자의 최종 통합본 통보로 해석하지 않는다. 새57개 파일의 통합/전체 흐름을 검증한 결과가 아니며 현재 관리자에 병합하지 않았다. 최종 대상 통보 후 실제 코드와 계약을 다시 대조한다.

헤더 로그아웃은 계속 native disabled이고8096은 변경405다. 건의 종류/공식 답변 정책, 리뷰 요청 상태·종류/공개 소비자, 포인트 원지급/취소/source/생산자 정책의 미확정 차단은 유지한다. DB 시퀀스·제약조건·기존 계정은 담당자 외 중복 변경하지 않는다. 팀 승인 전 Open/Draft·dev 병합 보류를 유지한다.

## 재현과 이전 Oracle 이력

인수인계의 JDK11 JAVA_HOME/PATH·Tomcat9·안전한 Oracle 환경변수 절차를 따른다. HTTP 검사는 인증 설정 미지정8095와 실행 중인8096에 대한 기존 계약을 기대한다. 실제 로그인 통합/환경설정 후에는 이 도구의503 기대값을 그대로 사용하지 않고 [통합 검증표](handoff/admin-auth-integration-checklist.md)를 적용한다.

```powershell
.\mvnw.cmd -Padmin-validation test
if ($LASTEXITCODE -ne 0) { throw 'Admin regression tests failed.' }
.\tools\Verify-AdminJsp.ps1 -TomcatHome 'C:\dev\apache-tomcat-9.0.122'
if ($LASTEXITCODE -ne 0) { throw 'JSP compilation failed.' }
.\tools\Verify-AdminHttp.ps1
if ($LASTEXITCODE -ne 0) { throw 'HTTP regression failed.' }
node --check src/main/webapp/resources/js/admin/admin.js
if ($LASTEXITCODE -ne 0) { throw 'Admin JavaScript syntax failed.' }
.\tools\Update-AdminAssetVersions.ps1 -Check
```

로컬 증거는 Git 제외 target-admin/prelogin-six-menu-baseline-20261104.log, prelogin-six-menu-jsp-20261104.log, prelogin-six-menu-http-20261104.log, http-results.json·surefire-reports다. Clone에는 포함되지 않으며 위 명령으로 재현한다.

Oracle 리뷰26건/잔존0은0422ab2, 공지/건의17건은9a44dd3, 포인트12·전체조회88/PARSE27·시퀀스각1개 발급은b405949의 이전 이력이다. 이번 Maven126/JSP38/HTTP89와 구분한다. [인수인계](handoff/admin-handoff.md)·[검증 JSON](admin-validation.json)을 함께 읽고 실제 수행하지 않은 시험을 PASS로 표시하지 않는다.
