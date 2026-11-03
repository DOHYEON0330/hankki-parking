# 관리자 계정 드롭다운·로그아웃 연동

2026-11-03. 애플리케이션 `37638f86b6124aaa6435dec7c0327997f4cd9d1e` (최신 dev 통합), UI 구현 `92463da1dc685b607d13962c47ff31ab80a7c107`, 시작 head `b57121329b72e3c8c51939f040331ccee95ec9f9`. 문서 포함 최종 head는 개인 브랜치/PR #1에서 확인한다. 사용자가 첨부한 계정 팝업과 원본 hankki-all.html의 main.css/user-menu 구조를 대조했다. 원본은 수정하지 않았다.

## 현재 UI와 동작

관리자 헤더의 **관리자(관 아바타·화살표) 버튼을 누르면 계정 팝업**이 열린다. 팝업은 원본과 같은220px 폭·흰색 카드·12px 모서리·그림자·프로필/하단 구분선을 사용한다. 내 정보·내 활동·내 포인트·업체 신청·회원탈퇴·로그아웃을 같은 순서로 표시한다. 서비스 화면 보기는 별도 이동 요소로 유지한다. ‘관리자/서비스 관리자’는 UI 역할 표기이며 실제 닉네임/회원 프로필을 새로 조회하거나 로그인한 결과가 아니다.

- 활성 트리거는 aria-expanded/aria-controls로 열림 상태를 알린다. 팝업은 기본 hidden이며 단순 disclosure/region으로 구현했다. 열고 닫기, Enter, Escape와 트리거 초점 복귀, 바깥 클릭, Tab으로 영역 이탈, pageshow/새로고침 시 닫힘을 지원한다.
- 계정 항목5개는 일반 회원 담당 기능의 확정된 URL/API가 아직 연결되지 않아 native disabled이다. 관리자 포인트 화면 등을 ‘내 포인트’로 임의 연결하거나 회원탈퇴 요청을 만들지 않는다.
- 로그아웃은 팝업 맨 아래의 native disabled/type=button 항목이다. 연동 대기/미확정 안내와 aria 설명을 유지한다. URL·form/formaction·클릭 핸들러·Controller/임시API·활성화 환경변수는 없다. 실제 세션/인증 해제·이동을 수행하지 않는다.
- 관리자 전용 admin-account.css와 admin.js의 disclosure 동작만 추가했다. CSS는 body.sa-app .topbar에 한정하며 다른 담당자의 CSS/JS/헤더·로그인 모듈·공통 Security XML·SQL/스키마는 변경하지 않았다. 관리자 JSP16개 자산 참조 갱신은 새 JS/CSS의 캐시 버전 변경이다.

## 팀에서 받을 연결 계약

1. 내 정보/활동/포인트/업체 신청/회원탈퇴의 실제 일반 회원 화면 URL·요청/권한 계약과 구현 코드 위치. 확인 전 항목을 활성화하지 않는다.
2. 공통 로그아웃 URL·HTTP 메서드·처리 Controller/Spring Security 설정의 파일/커밋. 마이페이지의 `/auth/logout` 링크만으로 처리 완료를 추정하지 않는다.
3. 공통 CSRF 사용/토큰 전달 규약. 관리자 전용 CSRF를 같은 토큰이라고 가정하지 않는다.
4. 세션·Spring Security 인증 및 사용하는 경우 인증 쿠키/remember-me 정리 방식, 성공 후 이동 경로, 미로그인/만료 요청 처리.
5. 실제 세션 키/저장 타입·회원번호 위치/role_id와 표시할 사용자 이름의 제공 방법. 현재 Long 어댑터에 맞추려고 다른 담당자 로그인을 임의 수정하지 않는다.

계약 확정 후 일반 서비스와 같은 로그아웃 처리에 연결하고, 실제 로그인→관리자 화면에서 직접 로그아웃→정해진 화면 이동→관리자/비공개 자료 재접근 차단을 검증한다. 뒤로가기/캐시·CSRF·세션 만료·쿠키 처리도 포함한다. 읽기 전용 fixture는 실제 계정/로그아웃 요청에 연결하지 않는다.

## 검증

| 항목 | 결과 |
| --- | --- |
| Java11 Maven package/기존 회귀 | PASS:113개, 실패/오류/skip0. UI 변경으로 새 JUnit은 추가하지 않음 |
| Jasper / JS | PASS:JSP38/오류0, Node --check admin.js 통과 |
| HTTP/Tomcat | PASS:89건(기존88+전용CSS1). 관리자HTML68응답의 초기 닫힘·트리거 연결·계정5항목/로그아웃 비활성·동작 미연결 확인. 새 WAR/시작/오류로그0·배포WAR=빌드해시 |
| Chrome PC | PASS:6메뉴의220px 팝업/항목순서·비활성, 클릭/Enter·Escape/초점 복귀·외부 클릭·Tab·새로고침 닫힘. 기존 리뷰 숨김 모달도 열기/Escape/초점 복귀·비활성 제출 유지 확인. 기본1920px에서 팝업 화면 밖 넘침·가로 넘침 없음·수집warn/error0 |
| 파일/배포 | PASS:팀dev 메인/공통자산6개 동일·원본HTML SHA256 동일·자산Check0·운영WAR 테스트/H2/JUnit/spring-test 제외. 화면 캡처의 영역 지정 지연은 일반 화면 캡처로 복구했고 제품 오류는 아님 |
| Oracle SQL | PASS:최신 dev의 MyBatis 설정을 통합한37638f8에서 SELECT88+PARSE_ONLY24를 재실행. 실제 Oracle DML/DDL은 실행하지 않음 |
| 실제 계정/로그아웃·로그인/Oracle쓰기 | BLOCKED:계약/실제 인증·격리 Oracle 필요. UI 표시/열림을 실제 계정 기능 완료로 보고하지 않음 |

로컬 Git 제외 target-admin/account-menu-*.log, admin-account-menu-open.png 및 surefire-reports에 증거가 있다. Clone에는 포함되지 않는다. [인수인계](handoff/admin-handoff.md)/[검증 JSON](admin-validation.json)을 따른다. 미확정 계약 차단·PR #1 Open/Draft·dev 병합 보류를 유지한다.

## 최신 dev 설정 통합 재검증 (2026-11-03, 37638f8)

- 최종 fetch에서 origin/dev가1597ff1에서 **fa103ca4f9fc993b9cce0d17a971e868cc014bb0**로 갱신됨을 확인했다. 변경 파일은 src/main/resources/config/mybatis-config.xml 한 개이며 팀원이 mapUnderscoreToCamelCase=true를 추가했다. 개인 브랜치에는 같은 값이 이미 있어 XML 서식만 충돌했다.
- 개인 브랜치에서 dev를 통합한 **37638f86b6124aaa6435dec7c0327997f4cd9d1e**에서 해당 파일을 origin/dev와 동일한 Git blob으로 보존했다. 설정은 한 번만 true로 존재한다. 다른 팀원의 코드를 덮어쓰거나 dev에 관리자 기능을 병합한 작업이 아니다.
- 이 통합 결과에서 Java11 Maven package **113개/실패·오류·skip0**, 공유 Oracle **SELECT88+PARSE_ONLY24**, 자체 Tomcat9의 **HTTP89건/헤더68검증**, 배포WAR=빌드해시·최신 오류로그0을 다시 확인했다. HTTP 검증을 감싼 셸의 남은 LASTEXITCODE를 실패로 오독한 기록은 실제 요청 실패와 구분했다. 개별89건 모두PASS/FAIL0임을 로그에서 재확인했다.
- UI 소스는92463da와 같으므로 해당 코드에서 실행한 Jasper38/Node 구문/Chrome6메뉴·키보드/기존 리뷰 모달 검증 결과를 유지한다. 원본 HTML·팀 메인/공통자산6개 및 최신 MyBatis 파일은 보존했다.
- 실제 관리자 로그인·공통 로그아웃·회원 메뉴 이동과 격리 Oracle 쓰기 E2E는 **BLOCKED**다. 공유 DML/DDL은 실행하지 않았다. 다른 팀원의 전체 사용자 흐름·새 PC·GitHub CI·병합 후 검증은 **NOT TESTED**다. 최신 dev 변경과 관리자6메뉴 영향 검토를 전체 서비스 E2E 완료로 확대 해석하지 않는다.
- 계약 미확정 항목은 서버 접근 차단/계정 항목 disabled를 유지한다. PR #1 Open/Draft·팀 승인 전 dev 병합 보류다. 문서 포함 최종 개인 브랜치 head는 원격/PR에서 확인한다.
