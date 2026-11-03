# 서비스 관리자 dev 병합 전 최종 검증

2026-11-02 (Asia/Seoul). **병합 보류: 팀의 명시적 승인 없음.** 이 문서는 병합 완료 보고가 아니다. PR #1은 Open/Draft를 유지하며 dev에 Commit/Push/Merge하지 않는다.

**이 문서는 포인트 추가 전 0206a7e의 검증 이력이다.** 이후 b33be83 포인트 기능이 추가됐다. 최신 57개 테스트/JSP 38/Oracle 100/HTTP 56과 신규 쓰기 계약은 [admin-points.md](admin-points.md), admin-validation.json을 따른다. 이전 head에 대한 리뷰 요청이 새 포인트 코드의 승인을 뜻하지 않는다. 2026-11-03 팀 리뷰 수정/실행 검증은 [복구 기록](admin-recovery-20261103.md)을 따른다. 서비스 관리자 전용 Claude 개발 지침은 docs/CLAUDE.md에 있으므로 후속 개발 시작 시 해당 문서를 명시적으로 읽어야 합니다.

## 확인한 GitHub와 Git 상태

- 개인 브랜치 `feature/admin-dohyun`: 검증 시작 로컬/원격 `90be7d4d0058a94be29060b17e6b92422ff0e858`, 미커밋 변경 없음. 현재 애플리케이션 코드는 `5d76082d1d7e1350f1457c9f0ea51f97245ec0e7`과 같다. `f42aa11`은 이전 리뷰 커밋이다.
- 최신 `origin/dev`: `1597ff176278e50097b5888f994bdcea6cca823a`. 이미 개인 브랜치의 `65a7c20`에 통합돼 있다. fetch 후 ancestor/merge-tree 검사 통과, 텍스트 충돌 없음. 충돌 해결을 위한 팀원 파일 편집 없음.
- PR https://github.com/yohan-02/hankki-parking/pull/1 : base `dev`, compare `feature/admin-dohyun`, Open/Draft, merged=false. 시작 시 변경 파일 116개(추가 109/수정 7), 삭제 없음. 이 검증 문서 추가에 따른 최종 파일 수는 PR에서 확인한다.
- 시작 시 리뷰 0, 대화 댓글 0, 인라인 댓글 0. 다른 팀원의 명시적 병합 승인을 발견하지 못했다. 본인 검증이나 이 작업 요청을 팀 승인으로 간주하지 않는다.
- GitHub Check Runs 0/commit statuses 0. combined status의 `pending`은 실행된 CI PASS가 아니다. 저장소에 추적된 Actions workflow도 없다. 로컬 검증을 GitHub CI 성공으로 표시하지 않는다.
- legacy branch metadata의 protected=false를 확인했으나 rules API는 403, protection API는 404다. 조직/저장소의 모든 유효 보호 규칙·필수 Checks 확인 완료를 뜻하지 않는다. 저장소 소유자가 병합 전 확인해야 한다. API에 merge/squash/rebase가 허용돼 있어도 팀의 Merge 방식으로 임의 선택하지 않는다.
- 연결 GitHub 도구의 404는 FAIL로 기록했다. GCM의 DOHYEON0330 계정으로 Git/REST 조회·Push가 정상임을 확인했다. 토큰은 파일/문서에 저장하지 않는다.

## 최종 재실행 결과

| 구분 | 실행한 범위 | 결과 |
| --- | --- | --- |
| Java/Maven | Java 11, wrapper Maven 3.9.11, `mvnw.cmd -Padmin-validation package` | PASS, BUILD SUCCESS |
| 자동 테스트 | 기존 단위/격리 H2 통합/실제 XML 컨텍스트 및 보안 필터 | PASS, 36개/실패 0/오류 0 |
| URL/기존 기능 | 실제 컨텍스트의 `/`, `/index`, FacilityMapper/서비스 단일 생성·트랜잭션, 관리자 라우팅 | PASS, 중복 Mapping으로 인한 시작 오류 없음 |
| JSP | Jasper 전체 사전 컴파일와 실제 HTTP 렌더링 | PASS, 28개 클래스 |
| Oracle | 현재 Mapper SQL SELECT 60 + 변경/잠금 PARSE_ONLY 12 | PASS, 72건. DML/DDL 실행 없음 |
| Oracle 메타데이터 | Oracle 21 접속, 공지/회원/권한 등 진단의 31개 컬럼과 테이블 존재 확인 | PASS. 역할/종류 코드의 업무 의미 확정 아님 |
| HTTP | 실제 WAR와 테스트 fixture, 페이지·검색·400/404·변경 차단·메인/자산 | PASS, 38건 |
| 권한 | 무세션/일반 회원/차단·탈퇴·역할 변경, CSRF/요청값 위조, 기본 미설정 관리자 503 | PASS. 실제 관리자 로그인 성공 아님 |
| Tomcat | 새로 빌드한 WAR를 자체 8095에 배포, 기존 8096 fixture 재사용 | PASS, 각 PID/base 확인, 최신 로그 오류 0 |
| PC 브라우저 | 관리자 6메뉴/메인, 검색·상세 이동·확인 모달·Escape·초점 복귀 | PASS, 콘솔 경고/오류·이미지 누락·가로 넘침 없음. 미리보기 저장 비활성 |
| CSS/JS 격리 | 관리자 자산은 관리자 JSP에서 로드, 실제 메인에 관리자 CSS 없음, 해시 검사 | PASS, 자산 참조 불일치 0 |
| 의존성 | dev/개인 브랜치 verbose dependency tree 비교 | PASS, 기존 버전 선택 생략 13건 동일/추가 차이 0. H2/JUnit/spring-test는 test, Servlet API는 provided |
| WAR | 운영 WAR에서 H2/JUnit/spring-test/fixture/test class 제외 | PASS |
| 원본/팀 파일 | 원본 HTML SHA256, 팀 메인·공통 자산 6개+보안 XML | PASS, 원본 미변경/팀 7개 파일 origin/dev와 동일 |
| 추가 줄의 비밀값 검사 | 토큰/키/비밀번호 리터럴·민감 파일/추적 target 산출물 패턴 | PASS, 검출 0. 정규식 기반 범위 검사이며 Git 전체 이력/전문 보안 감사 보증 아님 |
| GitHub CI | Check Runs/statuses 없음 | NOT TESTED, 로컬 PASS와 구분 |
| 실제 관리자 로그인/Oracle 변경 E2E | 세션·역할·건의 종류·번호/쓰기 정책 미확정 | BLOCKED, 차단 유지 |
| 다른 PC/OS·다른 팀원 기능 E2E | 이번 dev 스냅샷에 있는 메인/Facility 범위 이외 회원·식당·주차장 전체 흐름 | NOT TESTED, 다른 feature 브랜치를 임의 병합하지 않음 |
| dev 병합/병합 후 빌드 | 팀 승인 전 | BLOCKED/NOT TESTED, 병합 커밋 없음 |

첫 dependency-tree 명령은 PowerShell의 따옴표 없는 `-DoutputFile` 인자 처리로 `.txt` lifecycle 오류가 났다. 인자 전체를 따옴표로 묶어 재실행한 뒤 dev 기준과 비교해 통과했다. 브라우저 검색 검사도 화면 전환 대기 없이 조회한 시도는 실패했으나 navigation 대기 후 실제 검색 결과/상세/모달을 확인했다. 애플리케이션 결함으로 오인해 소스를 변경하지 않았다. 실패 로그는 로컬 target-admin에 보존한다.

원본 테스트 XML, SQL/메타데이터/HTTP/의존성/브라우저 증거는 Git 제외 `target-admin/premerge-*`에 있다. Clone에는 전달되지 않는다. 이번 세션은 애플리케이션·공통 설정을 변경하지 않고 검증 기록/인수인계만 갱신했다.

## 병합 전 팀 검토 사항

1. 현재 최종 PR head에 대한 다른 팀원의 명시적 승인. Draft 유지 중인 검토 요청은 PR 대화 댓글로 저장소 소유자 yohan-02에게 전달한다. Ready for Review/병합은 실행하지 않는다.
2. 기존 공통 root/servlet 스캔 분리·트랜잭션, `@Mapper` 등록 제한과 FacilityMapper annotation, camel-case 매핑의 향후 팀 기능 영향. 현재 dev에 있는 메인은 회귀 통과했으나 아직 dev에 없는 기능까지 보장하지 않는다.
3. 팀 PC의 HANKKI_DB_* 설정, 실제 로그인 세션 타입/속성명·role_id·inquiry_type 및 번호/답변/리뷰 정책. 미확정 상태의 503/비활성을 수용하는 통합인지 명확히 승인한다.
4. **기존 dev/과거 Git 이력에 하드코딩 DB 접속값이 존재한다.** PR head는 환경변수를 사용하며 이번 추가 줄에서 새 비밀값은 검출되지 않았다. 환경변수 전환만으로 과거 이력의 값이 폐기되지 않으므로 DB 담당자가 자격 증명 교체/기존 사용처 갱신을 확인해야 한다. 비밀번호 변경·Git 이력 재작성은 수행하지 않았다. 실제 값은 문서/PR/출력에 포함하지 않는다.
5. GitHub의 유효 보호 규칙/필수 Checks와 팀 Merge 방식, 미완료 기능 공유, 승인된 head가 변하지 않았는지 재확인. 새로운 코드/기준 dev가 들어오면 해당 범위를 다시 검증한다.

현재는 **로컬 검증 완료·팀 리뷰 대기**다. 승인/필수 조건이 충족됐다고 보고하지 않는다. 병합되지 않은 dev에서 관리자 구현이 이미 사용 가능하다고 안내하지 않는다. 실제 실행·주요 파일·후속 브랜치 절차는 [인수인계](handoff/admin-handoff.md)를 따른다.
