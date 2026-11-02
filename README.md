# hankki-parking
한끼주차 - Spring 프로젝트

## 서비스 관리자 개발

개인 브랜치의 관리자 구현/환경/연동 경계는 [통합 안내](docs/admin-integration.md), [HTML 디자인 이식](docs/admin-ui-reference.md), [진행 기록](docs/codex-admin-progress.md)을 참고합니다.
Java 11에서 `mvnw -Padmin-validation package`로 검증합니다. 로그인·역할·건의 코드 미설정 상태는 접근을 차단합니다. 팀 리뷰 전 dev 병합은 하지 않습니다.

작업을 이어갈 때는 [개발 지침](CLAUDE.md), [관리자 인수인계](docs/handoff/admin-handoff.md), [자체 코드 리뷰](docs/admin-self-review.md)를 먼저 읽습니다.

현재 PR #1은 팀 승인 전 Draft/미병합입니다. [최신 병합 전 검증](docs/admin-premerge-verification.md)의 로컬 PASS·CI 미실행·미확정 계약과 후속 브랜치 절차를 확인합니다.

포인트 설정·관리 추가 범위, 실제 DB 구조와 미확정 쓰기 계약, 51개 테스트/HTTP 56건은 [포인트 기능 인수인계](docs/admin-points.md)를 참고합니다.
