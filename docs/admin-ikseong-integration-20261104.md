# 익성 브랜치 통합 기록

2026-11-04 (Asia/Seoul). [요한 브랜치 통합](admin-yohan-integration-20261104.md) 커밋 `409f958` 위에 `origin/feature/admin-ikseong`의 `43fdc02`를 사용자 지시로 병합했다. 세션 키, 역할 번호, 로그인과 로그아웃은 요한 브랜치 기준을 따른다. dev 병합은 팀 승인 전 보류한다.

## 변경 내용

| 항목 | 내용 |
| --- | --- |
| 병합 | 충돌 없음 |
| 권한 | `AdminNoticeInterceptor`가 `/admin/**` 전체에서 현재 DB 역할을 확인. 업무 서비스의 기존 확인은 유지 |
| CSRF | 회원·업체·시설 POST 폼 5개에 `_csrf` 추가 |
| 화면 | JSP 8개에 관리자 공통 머리말·사이드바·헤더·푸터를 적용하고 임시 `border`, `<b>`, 탭 구분자 제거 |
| 메뉴 | 사이드바의 회원·업체·시설·데이터 메뉴를 실제 화면에 연결 |
| 오류 화면 | 네 메뉴의 복귀 경로와 로그인 후 복귀 경로 추가 |
| 차단 | 관리자가 본인 계정을 차단하지 못하게 막음 |
| 세션 키 | `AdminSessions.MEMBER_ID`를 `AuthDto.SESSION_MEMBER_ID`에서 가져오도록 통일 |
| 테스트 | `AdminTeamMenuIntegrationTest`, 시험 스키마의 시설·API 테이블 9개, 8096 미리보기 화면 추가 |

공통 인터셉터로 올린 이유는 익성 브랜치 서비스에 역할 확인이 없어, 그대로 합치면 로그인한 일반 회원이 회원 차단과 업체 승인을 할 수 있었기 때문이다. 앞으로 추가하는 `/admin/**` 화면도 기본으로 닫힌다.

## 검증 결과

Java 11, 작업 트리를 임시 폴더에 복사한 깨끗한 빌드 기준이다.

| 검증 | 결과 |
| --- | --- |
| Maven package | PASS: 테스트 138개, 실패·오류·건너뜀 0 |
| JSP 컴파일 | PASS: 57개 |
| 실제 Tomcat 9 기동 (DB 미연결) | PASS: SEVERE 로그 0 |
| HTTP 회귀 | PASS: 103건, 헤더 84건. DB가 필요한 `/`, `/index` 2건은 제외 |
| H2 권한 | PASS: 7개 화면 비로그인 401·다른 역할 403, 쓰기 6개 다른 역할·CSRF 없음 403 |
| H2 업무 | PASS: 차단 처리자 기록, 승인 후 역할·시설 연결, 회수, 승인 중 실패 시 전체 되돌림 |
| 브라우저 | PASS: 업체 신청 상세, 회원 목록, 시설 상세 표시와 콘솔 오류 0 |
| Oracle 실제 SQL·실제 계정 | NOT TESTED |

## 남은 확인

- `seq_business_manager`가 `sql/sequence.sql`에 없다. DB에 없으면 업체 승인은 실패하고 전체 되돌림된다. DB 담당자 확인이 필요하다.
- 요한 브랜치 마이페이지에는 `tblBusinessApplication` 저장이 없고 `mypage.js`의 신청 화면은 예시 데이터를 쓴다. 저장이 연결되어야 사용자 신청이 관리자 화면에 들어온다.
- 저장할 `place_type`은 익성 코드 기준 `RESTAURANT`, `PARKING`이어야 한다. 화면 값 `food`, `park`를 그대로 저장하면 승인할 수 없다.
- 회원 목록과 업체 목록에는 페이지 나눔이 없다.

## 실제 8095 시험 결과

2026-11-04 `4eafb63` 기준. Oracle 21에 연결한 실제 WAR에서 `seed_staff`로 로그인했다. 비밀번호와 세션 값은 기록하지 않는다.

| 시험 | 결과 |
| --- | --- |
| 로그인 후 `/admin/dashboard` 이동 | PASS |
| 관리자 화면 17개 (6메뉴와 회원·업체·시설·데이터, 탭 포함) | PASS: 모두 200, 오류 표시 0 |
| 회원·시설·업체 신청 상세 | PASS: 200, `_csrf` 포함 |
| 사용자 화면 (`/map`, 시설 목록, 커뮤니티, 건의, 마이페이지) | PASS: 200 |
| `_csrf` 없는 POST | PASS: 403, 변경 없음 |
| 헤더 로그아웃 | PASS: `/map` 이동과 안내 표시 |
| 로그아웃 후 재접근 | PASS: 관리자 GET·POST 401, 마이페이지 이동 처리 |
| 서버 로그 | PASS: SEVERE·ORA 0 |
| `CheckAdminQueries` | SELECT 105, PARSE_ONLY 49 PASS, FAIL 17 |
| 일반 회원 실제 로그인 403 | PASS: 관리자 화면 13개, POST 7개 모두 403, 업무 데이터 미표시 |
| 업체 계정 실제 로그인 403 | NOT TESTED |
| 관리자 쓰기 작업의 Oracle 실행 | NOT TESTED: 공유 데이터를 바꾸지 않았다 |

FAIL 17건 중 16건은 코드 17004이며 도구가 단순값 파라미터에 Map을 넘긴 결과로 보인다. 이 중 로그인, 시설, 건의, 게시글 조회는 위 실제 화면에서 정상 동작했다. 채팅 조회는 화면으로 시험하지 않았다. 나머지 1건 `insertManager`는 `seq_business_manager` 미존재 가능성이 높으며 DB 확인이 필요하다.

## 형준 브랜치 통합

`5360023`을 사용자 지시로 병합했다. 형준 브랜치와 요한 브랜치는 같은 서비스를 따로 구현해 56개 파일이 충돌하고, 같은 namespace의 Mapper XML이 다른 경로에 있어 함께 두면 서버가 시작되지 않는다. 그래서 병합 기록은 남기고(`-s ours`) 실행 코드는 요한 기준을 유지했다.

| 구분 | 처리 |
| --- | --- |
| 옮긴 기능 | 현장 제보 혼잡도 코드 저장, `GET /chat/api/rooms/{roomId}/report-summary`, 지도 그룹톡 제보 탭의 최근 20분 집계 |
| 옮긴 파일 | `sql/`의 DDL·seed·검증·설정 SQL 9개 (실행하지 않음) |
| 반영하지 않은 코드 | 같은 기능의 Controller·Service·Mapper·JSP, `/community`·`/signup`·`/suggestion` 주소, `CustomUserDetailsService` 로그인, `chat.js` |
| 이후 변경 | 요한 브랜치 `d342ef3`이 혼잡도 집계를 다시 옮겼고 그 코드를 기준으로 삼는다. 명세 F-16-01에 따라 150m 밖이거나 위치가 없어도 제보를 저장하고 GPS 통과 표시만 뺀다 |

## 로컬 실행 포트

기본 실제 서버 포트를 8095에서 8080으로 바꿨다. 카카오 지도 등록 주소 `http://localhost:8080`에 맞춘 값이다. 이전 문서의 8095는 당시 기록이다. 재시작은 저장소 루트에서 아래 명령 하나로 한다.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File tools\Restart-AdminServer.ps1
```

## Oracle 롤백 쓰기 시험

`tools/Check-AdminIntegrationWrites.ps1`로 2026-11-04 `9bcc08f` 코드의 Mapper를 실제 Oracle에서 실행했다. `test_admin_` 임시 행을 한 트랜잭션에서 쓰고 끝에 롤백한다.

| 시험 | 결과 |
| --- | --- |
| 업체 신청, 중복 신청 차단 | PASS |
| 승인 시 역할 부여·시설 연결, 권한 회수 | PASS |
| 회원 차단·해제, 시설 노출 변경 | PASS |
| 현장 제보 저장과 혼잡도 집계 | PASS |
| 새 연결에서 잔존 행 확인 | PASS: 0건 |
| Controller·Service를 거친 브라우저 쓰기 | NOT TESTED |
| 일반 회원·업체 계정의 실제 로그인 403 | NOT TESTED |

시퀀스 번호는 롤백되지 않아 실행마다 몇 개씩 건너뛴다.

## 회원가입 500 수정

`web.xml`의 multipart 임시 경로 `C:/code/spring/temp`가 없는 PC에서는 파일 폼 요청이 500이 됐다. 고정 경로를 빼서 Tomcat 임시 폴더를 쓰게 했다.

## 2026-11-04 인수 후 정정 및 동시 승인 수정

이전의 seq_business_manager 미존재 추정은 정정한다. 실제 user_sequences에서 seq_business_manager와 seq_business_application을 포함한 기존 시퀀스 7개가 확인됐다. 기존 SQL 검사 17004/insertManager 오류는 Mapper 인자 타입을 잘못 제공한 도구 문제였으며, b3df995에서 고친 뒤 SELECT137/PARSE73/FAIL0이다. 시퀀스나 제약을 변경하지 않았다.

업체 권한 승인·회수는 시설→회원→신청 잠금과 대기 후 재조회로 동시 승인 오류를 보완했다. H2 경합 6개를 포함한 Maven147/JSP61 PASS다. 실제 Oracle 다중 연결 쓰기는 이번 NOT TESTED이며 이전 Mapper 롤백 30건을 새 서비스의 동시성 검증으로 간주하지 않는다. [최신 전체 결과](admin-business-concurrency-20261104.md)를 따른다.
