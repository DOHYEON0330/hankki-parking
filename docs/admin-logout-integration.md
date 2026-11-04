# 관리자 계정 메뉴·로그아웃 연동

2026-11-04 후속: 시험 아이디는 seed_staff로 사용자 확인 완료다. [로그인 전 6메뉴 회귀](admin-prelogin-regression-20261104.md)에서 Maven126개·JSP38·HTTP89/헤더68·JS 구문/자산 검사를 재실행해 PASS했다. 추가 오류가 재현되지 않아 운영 소스는 변경하지 않았다. 최종 통합 커밋과 실제 인증/헤더 연결은 대기다. 비밀번호를 기록하지 않고 미확정 업무 계약·로그아웃 비활성·Open/Draft·dev 병합 보류를 유지한다. 아래 이전 단계의 수치/대기 사유는 해당 시점 기록이다.

2026-11-04 계약 갱신: 로그인 담당자의96d8ed6를 읽어 GET/POST /auth/logout·공통 CSRF 토큰 없음·session.invalidate()·/map 이동을 확인했다. 역할4/비밀번호 수정 완료는 담당자 통보이며 실제 관리자 로그인은 미검증이다. 현재 관리자/dev에는 해당 커밋이 없고 형준 담당자와의 최종 통합 커밋을 기다린다. [즉시 검증할 절차](handoff/admin-auth-integration-checklist.md)를 따른다. 이번 수정은 문서만이며 헤더/서버/DB를 변경하지 않았고 로그아웃은 비활성 유지다. 아래 UI/113개 테스트는664a712 당시 이력이다.

2026-11-03. 현재 UI/검증 기준은 `664a712ffb49d0bb8104c66bfc4aca99b8bda7e0`다. 문서 포함 최종 head는 개인 브랜치/PR #1에서 확인한다.

## 현재 UI와 동작

관리자 헤더의 **관리자(관 아바타·화살표) 버튼을 누르면 관리자 표시와 로그아웃만 있는 계정 팝업**이 열린다. 사용자 요청에 따라 내 정보·내 활동·내 포인트·업체 신청·회원탈퇴는 관리자 계정 메뉴에서 제거했다. 이5개 항목은 연동 대기가 아닌 관리자 메뉴의 범위 제외이며 다시 추가하지 않는다. 일반 회원 화면과 사이드바의 별도 관리 메뉴는 변경하지 않았다.

- 원본 hankki-all.html의220px 흰색 카드·12px 모서리·그림자·관리자 역할 표시를 유지했다. 프로필/로그아웃 사이 구분선은 하나다. 실제 사용자 이름/프로필 조회나 로그인은 추가하지 않았다.
- 활성 트리거는 aria-expanded/aria-controls를 사용하고 팝업은 기본hidden이다. 클릭/Enter, Escape와 트리거 초점 복귀, 바깥 클릭, Tab으로 영역 이탈, 새로고침 시 닫힘을 유지한다.
- 로그아웃은 유일한 계정 동작이며 native disabled/type=button, 연동 대기·미확정 안내와 aria 설명을 유지한다. URL·form/formaction·클릭 핸들러·Controller/임시API·활성화 환경변수는 없다. 실제 세션/인증 해제·이동은 아직 수행하지 않는다.
- 서비스 화면 보기는 별도로 유지한다. 변경 파일은 관리자header.jsp/CSS와 CSS 캐시 참조head.jsp, HTTP 검증 도구다. 공통 헤더·다른 담당자 코드·Java/JS·인증/SQL·DB는 변경하지 않았다. 원본 HTML은 보존했다.

## 받은 로그인·로그아웃 계약과 남은 확인

- 원격 근거: feature/main-member-yohan / `96d8ed615177c7ad711806d4a5cb47fe0f305133`의 AuthController/AuthDto/MemberDto와 security-context. 세션 memberId(Long), 표시용auth(id/nickname/role/blocked), ADMIN_SERVICE_ROLE_ID=4다.
- 로그인: GET /auth/login, POST /auth/login(id, pw, back). 실제 인증 후 세션 ID 변경과 memberId/auth 저장을 확인했다.
- 로그아웃: 공통 /auth/logout의 GET·POST, CSRF 토큰 없음(현재 공통 Spring Security CSRF 비활성), 세션 무효화 후 /map 이동. 관리자 자체 `_csrf` 검사는 계속 유지한다.
- seed_staff 역할4·비밀번호 수정 완료 및 test_kim의 로그인/로그아웃 확인은 담당자 보고다. 담당자는 seed_staff 로그인은 직접 시험하지 않았다고 밝혔다. 아이디는 seed_staff로 사용자 확인 완료이며 비밀번호는 문서/PR/로그에 남기지 않는다.
- 최종 통합 브랜치/커밋·실제 관리자 로그인/헤더 로그아웃·인증 쿠키/SecurityContext/만료·재접근 차단은 대기다. 코드에서 명시적으로 확인한 종료 동작은 session.invalidate()이며 나머지 상태 정리를 시험했다고 간주하지 않는다.

헤더는 현재 native disabled와 기존 안내 문구를 유지한다. 최종 통합본에서 공통 POST 처리부터 검증한 뒤 실제 서비스 헤더에 연결하고 안내/회귀 검사를 함께 갱신한다.8096 읽기 전용 fixture는 계속 비활성이다. 제거한 일반 회원5개 항목을 재추가하지 않는다. 자세한 환경/실행/검증표·기존89건 도구의503 기대값 주의는 [통합 체크리스트](handoff/admin-auth-integration-checklist.md)를 따른다.

## 기존 UI 검증 이력 (664a712, 이번 미재실행)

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
