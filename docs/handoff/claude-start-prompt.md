# Claude Code 시작 프롬프트

아래 문구를 최신 원격 개인 브랜치의 Clone/checkout에서 사용한다. 최신 커밋은 전달 메시지 또는 git rev-parse origin/feature/admin-dohyun으로 확인한다. 애플리케이션 검증 기준은 5d76082d1d7e1350f1457c9f0ea51f97245ec0e7이며 이후 인수인계 문서 커밋이 추가될 수 있다. origin/dev 1597ff1까지 개인 브랜치에 통합했다.

```text
Hankki Parking의 기존 Spring Legacy MVC 관리자 개발을 이어받으세요.
저장소: https://github.com/yohan-02/hankki-parking
브랜치: feature/admin-dohyun / dev 대상 Draft PR #1

먼저 git status와 인증을 확인해 기존 로컬 작업을 보존하고 git fetch origin을 실행하세요.
작업 트리가 깨끗할 때 개인 브랜치의 원격 최신 상태를 안전하게 반영하세요. 강제 덮어쓰기는 금지합니다.
CLAUDE.md, docs/handoff/admin-handoff.md, docs/admin-self-review.md,
docs/admin-integration.md와 docs/admin-validation.json을 읽고 실제 코드/원격 head와 대조하세요.

Java 11, Spring MVC/MyBatis/JSP, Tomcat 9, Oracle와 기존 디자인/URL을 유지하세요.
다른 PC의 JDK PATH/설치 경로/Oracle 환경변수는 인수인계의 단계별 명령으로 확인하세요.
8095는 실제 WAR/Oracle 서비스이며 미확정 인증은 차단됩니다.
8096은 H2 테스트 데이터의 읽기 전용 미리보기이며 실제 로그인/Oracle 쓰기 검증이 아닙니다.
세션 키/실제 타입, 관리자 role_id, 건의 코드 및 번호·답변 정책을 추측하거나 우회하지 마세요.
기준 검증은 테스트 36개·JSP 28개·Oracle SELECT 60/구문 12건·HTTP 38건 PASS입니다.
최신 dev의 메인/공통 헤더는 그대로 유지하며 /와 /index 모두 보존했습니다.
공지/답변의 번호 생성 계약이 미확정이면 UI와 서버에서 신규 저장을 차단합니다.
신규 번호가 불필요한 기존 공지 수정/숨김의 권한·CSRF·revision 검사는 그대로 유지하세요.
다른 PC에서 다시 확인하기 전에는 새 PC 검증 완료로 표시하지 마세요. 실제 Oracle 변경 E2E는 미검증입니다.

PC 디자인 원본 hankki-all.html은 Git에 없으며 별도 전달과 SHA256 확인이 필요합니다.
원본이 없어도 현재 구현의 빌드·실행은 가능하지만 원본 비교 UI 변경은 자료 확보 후 진행하세요.
기존 구현을 재작성하지 말고 실제 계약이 확인된 미완료 기능부터, 요청받은 범위만 이어서 작업하세요.
다른 팀원 기능/공통 설정을 임의 변경하지 말고 테스트·인수인계를 갱신한 뒤 개인 브랜치에 Commit/Push하세요.
PR #1은 Draft를 유지하고 dev 직접 Commit/Push/병합은 하지 마세요.
이번 요청이 인수인계 검증뿐이면 검증·문서 반영 후 결과를 보고하고 새 개발은 시작하지 마세요.
```
