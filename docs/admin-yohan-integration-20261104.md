# 요한 브랜치 통합 기록

2026-11-04 (Asia/Seoul). `origin/feature/main-member-yohan`의 `b1ccf81`을 `feature/admin-dohyun`의 `ab75071`에 사용자 지시로 병합했다. 담당자가 확정한 최종 통합 커밋(형준 코드 포함)이 아니므로 해당 커밋을 받으면 [통합 체크리스트](handoff/admin-auth-integration-checklist.md)로 다시 확인한다. dev 병합은 팀 승인 전 보류를 유지한다.

## 변경 내용

| 항목 | 내용 |
| --- | --- |
| 충돌 | `FacilityMapper.java` 1개. 요한 쪽 내용으로 해결 (`findFacilities` 포함) |
| 로그아웃 | 관리자 헤더를 공통 `POST /auth/logout` 폼에 연결. 8096 미리보기는 비활성 유지 |
| 비로그인 화면 | 관리자 401 오류 화면에 `로그인하기` 버튼 추가. `back`은 고정 메뉴 경로만 사용 |
| 테스트 | 공통 fixture가 관리자 서비스만 스캔하도록 변경. `tomcat-embed-websocket`을 test 범위로 추가. `AdminLoginIntegrationTest` 5개 추가 |
| 도구 | `Verify-AdminHttp.ps1`을 새 헤더(`class="gnb"`)와 로그아웃 폼에 맞춤 |

운영 Spring XML은 관리자 구성을 유지한다. 서비스는 root 컨텍스트, Controller는 servlet 컨텍스트에서 읽히며 `WebSocketConfig`도 root에서 로드된다. 관리자 화면은 `layout.css`를 쓰지 않아 요한 브랜치의 공통 CSS 변경 영향이 없다.

## 로그아웃 연결 근거

기존 지침은 계약 수신만으로 헤더 로그아웃을 켜지 말라고 정했다. 이번에는 사용자 지시로 공통 처리를 실제로 병합했고, 병합 코드에서 세션 무효화와 재접근 401을 검증한 뒤 연결했다. 실제 계정으로 하는 최종 확인은 남아 있다. 세션·권한 기본값과 가상 관리자는 추가하지 않았다.

## 실행 설정

아래 값은 코드 기본값이 아니라 환경변수로 넣어야 한다. 설정하지 않으면 관리자 화면은 503으로 차단된다.

```powershell
$env:ADMIN_SESSION_MEMBER_ID_ATTRIBUTE = 'memberId'
$env:ADMIN_SERVICE_ROLE_ID = '4'
$env:ADMIN_SUGGESTION_TYPE = 'SERVICE'
```

`SERVICE`는 요한 브랜치 `UserInquiryService`가 저장하는 건의 종류다. 값이 다르면 사용자 건의가 관리자 목록에 보이지 않는다. 추측값이 아니라 `UserInquiryService.INQUIRY_TYPE`의 코드 근거다.

## 검증 결과

Java 11, 작업 트리를 임시 폴더에 복사한 깨끗한 빌드 기준이다. 실행 중인 8095·8096은 이 변경을 반영하지 않았다.

| 검증 | 결과 |
| --- | --- |
| Maven package | PASS: 테스트 131개, 실패·오류·건너뜀 0. 운영 WAR에 H2/JUnit/spring-test/tomcat-embed 없음 |
| JSP 컴파일 | PASS: 49개 |
| 실제 Tomcat 9 기동 (DB 미연결) | PASS: SEVERE·ERROR 로그 0 |
| HTTP 회귀 | PASS: 87건, 헤더 68건. DB가 필요한 `/`, `/index` 2건은 제외 |
| 인증 설정 후 HTTP | PASS: 비로그인 관리자 401과 로그인 링크, GET·POST 로그아웃 302 `/map`, 채팅 WebSocket 경로 매핑 |
| 브라우저 | PASS: 계정 메뉴의 로그아웃 표시, `로그인하기`에서 로그인 화면 이동 |
| H2 로그인 흐름 | PASS: 실제 AuthController로 로그인, 관리자 200, 업체 403, 로그아웃 후 401 |
| Oracle·실제 계정 로그인 | NOT TESTED: `seed_staff` 비밀번호 입력과 실제 DB 조회 필요 |
| 일반 사용자 화면의 DB 조회 | NOT TESTED: 임시 서버에 DB 미연결 |

## 알려진 경계

- `feature/admin-ikseong`과 합치면 해당 관리자 POST 폼에 `_csrf`가 없어 403이 된다. 폼에 `csrfToken` hidden 입력을 추가해야 한다.
- `target/classes/com/hankki/app/map/MapController.class`가 추적 중이다. MapController 경로가 바뀌었으므로 Eclipse로 실행할 때 빈 이름 충돌이 나면 프로젝트 Clean을 실행한다.
