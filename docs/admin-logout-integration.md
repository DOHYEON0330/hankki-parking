# 관리자 계정 메뉴·로그아웃 연동

2026-11-03. 현재 UI/검증 기준은 `664a712ffb49d0bb8104c66bfc4aca99b8bda7e0`다. 문서 포함 최종 head는 개인 브랜치/PR #1에서 확인한다.

## 현재 UI와 동작

관리자 헤더의 **관리자(관 아바타·화살표) 버튼을 누르면 관리자 표시와 로그아웃만 있는 계정 팝업**이 열린다. 사용자 요청에 따라 내 정보·내 활동·내 포인트·업체 신청·회원탈퇴는 관리자 계정 메뉴에서 제거했다. 이5개 항목은 연동 대기가 아닌 관리자 메뉴의 범위 제외이며 다시 추가하지 않는다. 일반 회원 화면과 사이드바의 별도 관리 메뉴는 변경하지 않았다.

- 원본 hankki-all.html의220px 흰색 카드·12px 모서리·그림자·관리자 역할 표시를 유지했다. 프로필/로그아웃 사이 구분선은 하나다. 실제 사용자 이름/프로필 조회나 로그인은 추가하지 않았다.
- 활성 트리거는 aria-expanded/aria-controls를 사용하고 팝업은 기본hidden이다. 클릭/Enter, Escape와 트리거 초점 복귀, 바깥 클릭, Tab으로 영역 이탈, 새로고침 시 닫힘을 유지한다.
- 로그아웃은 유일한 계정 동작이며 native disabled/type=button, 연동 대기·미확정 안내와 aria 설명을 유지한다. URL·form/formaction·클릭 핸들러·Controller/임시API·활성화 환경변수는 없다. 실제 세션/인증 해제·이동은 아직 수행하지 않는다.
- 서비스 화면 보기는 별도로 유지한다. 변경 파일은 관리자header.jsp/CSS와 CSS 캐시 참조head.jsp, HTTP 검증 도구다. 공통 헤더·다른 담당자 코드·Java/JS·인증/SQL·DB는 변경하지 않았다. 원본 HTML은 보존했다.

## 팀에서 받을 로그아웃 계약

1. 공통 로그아웃 URL·HTTP 메서드·처리 Controller/Spring Security 설정의 파일/커밋. 마이페이지의 `/auth/logout` 링크만으로 처리 완료를 추정하지 않는다.
2. 공통 CSRF 사용/토큰 전달 규약. 관리자 전용 CSRF를 같은 토큰이라고 가정하지 않는다.
3. 세션·Spring Security 인증 및 인증 쿠키/remember-me 정리 방식, 성공 후 이동 경로, 미로그인/만료 요청 처리.
4. 세션 memberId(Java Long)·서비스 관리자 role_id4는 합의 완료다. 실제 로그인과 임시 관리자 수정 완료 후 연결한다. auth는 화면용이고 권한 근거로 쓰지 않는다. 공통 로그아웃의 URL/메서드/CSRF·정리·이동 계약은 여전히 대기다.

계약 확정 후 공통 로그아웃에 연결하고 실제 로그인→관리자에서 로그아웃→정해진 화면 이동→관리자/비공개 자료 재접근 차단을 검증한다. 뒤로가기/캐시·CSRF·세션 만료·쿠키 처리도 포함한다. 읽기 전용 fixture는 실제 인증/로그아웃 요청에 연결하지 않는다. 제거한 일반 회원 항목의 URL 계약은 관리자 계정 메뉴의 후속 작업 대상에서 제외했다.

## 이번 검증

| 항목 | 결과 |
| --- | --- |
| Java11 Maven package | PASS:113개, 실패/오류/skip0. UI 정리로 새 JUnit은 추가하지 않음 |
| Jasper JSP | PASS:38개, 오류0 |
| HTTP/Tomcat | PASS:89건. 관리자HTML68응답의 초기 닫힘/트리거 연결·로그아웃만1개/비활성·동작미연결을 확인. 배포WAR=빌드해시·최신 오류로그0 |
| Chrome PC | PASS:6메뉴 모두220px 팝업/관리자 표시·로그아웃만 존재. 클릭/Enter·Escape/초점복귀·외부클릭·Tab·새로고침 닫힘. 가로넘침 없음·수집warn/error0 |
| 보존 | PASS:팀dev 메인/공통자산6개 및 MyBatis 파일 동일·원본HTML SHA256 동일·자산Check0 |
| Oracle SQL | 이번 NOT TESTED(미재실행):SQL/DB 미변경. 직전37638f8의 SELECT88+PARSE_ONLY24 PASS는 이력으로 유지. 공유 DML/DDL 없음 |
| 실제 로그아웃·로그인/Oracle쓰기 | BLOCKED:공통 계약/실제 인증·격리 Oracle 필요 |

처음 계정 팝업92463da에 표시했던 일반 회원5항목은 이번 변경으로 제거했다. dev 설정 통합37638f8의 Oracle 검증과 이전 UI 검증은 당시 이력이며 이번 실행 결과와 구분한다. 로컬 Git 제외 target-admin/admin-account-cleanup-*.log, admin-account-minimal.png 및 surefire-reports가 증거이며 Clone에는 포함되지 않는다. [인수인계](handoff/admin-handoff.md)/[검증 JSON](admin-validation.json)을 따른다. 미확정 계약 차단·PR #1 Open/Draft·dev 병합 보류를 유지한다.
