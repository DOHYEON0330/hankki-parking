# 관리자 헤더 로그아웃 연동 준비

2026-11-03. 애플리케이션 `929e59ca46d9eba66e6ab9b1b05729c9dac8a444`. 시작 head는 `1b03b2599b443736c0a251b1a068f046d09695ef`이며 문서 포함 최종 head는 PR #1에서 확인한다.

관리자 공통 `admin/inc/header.jsp`에 **로그아웃 · 연동 대기** 버튼을 추가했다. 6개 담당 메뉴와 해당 공통 헤더를 사용하는 상세/오류 화면에 표시된다. 기존 서비스 화면 보기·사용자 표시·아바타와 관리자 CSS/JS를 유지한다.

## 현재 동작

- 버튼은 native disabled, type=button이다. 공통 로그아웃 계약 미확정 안내를 title로 제공하고 aria-label/aria-describedby를 지정했다.
- URL, form/formaction, 클릭 핸들러, Controller/임시 로그아웃 엔드포인트를 추가하지 않았다. 실제 로그아웃·세션 삭제·인증 해제·페이지 이동은 수행하지 않는다. 미리보기와 실제 서비스의 오류 화면에서도 동일하게 비활성이다.
- 설정/요청 파라미터로 자동 활성화하는 기능은 없다. 공통 계약 확정 후 실제 팀 처리 코드에 연결하는 별도 변경이 필요하다. 단순히 disabled만 제거해서 완료로 표시하지 않는다.
- 8096은 격리 H2 읽기 전용 미리보기, 8095는 실제 Oracle 서비스/인증 계약 미정503을 유지한다. 팀 로그인 모듈/공통 Security XML/권한·업무 코드/SQL·DB 스키마는 변경하지 않았다.

## 로그인 담당자에게 받을 공통 로그아웃 계약

1. 실제 로그아웃 URL과 HTTP 메서드, 이를 처리하는 Controller/Spring Security 설정의 파일·커밋.
2. CSRF 사용 여부와 토큰 전달 규약. 관리자 전용 CSRF와 공통 인증의 CSRF를 임의로 같은 것으로 취급하지 않는다.
3. HttpSession과 Spring Security 인증 정보를 정리하는 방식. 인증 쿠키/remember-me를 사용하면 해당 정리 규칙도 확인한다.
4. 성공 후 이동 경로, 미로그인/만료 요청 처리 방식.
5. 실제 세션 키/저장 객체 타입·회원번호 위치, 서비스 관리자 role_id 및 정상 로그인 검증 절차. 현재 Long 어댑터에 맞추려고 다른 담당자 로그인 구조를 임의 변경하지 않는다.

다른 담당자 브랜치의 `/auth/logout` 마이페이지 링크만으로 URL/메서드·처리 완료를 확정하지 않는다. 기존 공통 처리 구현을 확인하고 일반 서비스와 관리자 헤더가 같은 인증 종료 동작을 사용하도록 연결한다.

## 활성화 이후 필요한 검증

실제 관리자 로그인 → 관리자 화면에서 직접 로그아웃 → 정해진 화면 이동 → 관리자/비공개 데이터 재접근 차단을 검증한다. 일반 서비스에서 로그아웃해도 관리자 세션이 종료되는지, CSRF·세션 만료·뒤로가기/캐시·인증 쿠키 처리가 맞는지도 확인한다. 읽기 전용 fixture는 실제 로그아웃으로 연결하지 않는다. 미확정 계약 차단을 해제하거나 dev에 병합하는 승인은 별도다.

## 이번 검증 결과

| 항목 | 결과 |
| --- | --- |
| Java11 Maven package/기존 회귀 | PASS:113개, 실패/오류/skip0. UI 준비 변경으로 새 JUnit 테스트는 추가하지 않음 |
| Jasper | PASS:JSP38개/오류0 |
| HTTP/Tomcat | PASS:88건. 관리자 HTML 응답68건에서 disabled/type/설명 연결·동작 URL/폼·onclick 없음 확인. 새 WAR 배포/시작·로그 오류0·배포 WAR=빌드 해시 |
| Chrome PC | PASS:6메뉴 로그아웃 비활성/안내, 헤더 겹침·가로 넘침 없음, 수집 warn/error0. 기본1920px 화면에서 확인 |
| 기존 파일/배포 | PASS:CSS/JS·공통/다른 담당자 업무 불변, 팀dev 메인/공통자산6개 동일, 원본HTML SHA256 동일, 자산Check0, 운영WAR 테스트/H2/JUnit/spring-test 제외 |
| Oracle SQL | 이번에는 NOT TESTED(미재실행):SQL/DB 변경 없음. 이전 e4977bc의 SELECT88+PARSE24 PASS는 이력으로 유지. 공유 DML/DDL 없음 |
| 실제 공통 로그아웃/로그인·Oracle 쓰기 | BLOCKED:계약 및 실제 인증/격리 Oracle 연동 필요. 버튼 표시를 로그아웃 완료로 보고하지 않음 |

로컬 증거는 Git 제외 target-admin/logout-build.log, logout-jsp.log, logout-http.log, logout-header-preview.png와 surefire-reports에 있다. 다른 PC에서는 재실행한다. [인수인계](handoff/admin-handoff.md)와 [검증 JSON](admin-validation.json)을 따른다. PR #1 Open/Draft·dev 병합 보류를 유지한다.
