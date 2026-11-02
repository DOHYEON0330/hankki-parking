# 원본 HTML 기반 관리자 UI

최우선 디자인 원본은 사용자가 지정한 `C:/요구사항_spring/hankki-all.html`이다. 원본은 읽기만 하고 변경하지 않는다.

분석 시작 SHA256: `bf795aeae890a8f5b1da25fc1c3cc5497d3b71c4a3e141b056ac75c060083711`.

## 구조 분석

원본은 158개 HTML 문서, 5개 계정별 경로 사전, 17개 정적 자산을 JSON으로 묶은 화면 확인용 파일이다. 화면은 iframe의 srcdoc로 교체되고, 부모의 hash와 postMessage로 경로/가상 계정 전환을 처리한다. 관리자 공통 CSS 24,882바이트와 admin.js, dashboard.js, 로고 SVG가 들어 있다.

운영 코드에는 이 iframe, JSON 화면 묶음, 가상 계정 전환기, `data-demo` 저장 차단 스크립트, 고정 통계/차트 데이터를 이식하지 않았다. 관리자 CSS와 로고를 분리하고 실제 JSP/Controller URL로 연결한다.

## 디자인 및 경로 대응

| 원본 화면 | 실제 MVC 경로 | 처리 |
| --- | --- | --- |
| admin/home.do | /admin/dashboard | 같은 주요 현황/처리 대기/분석 패널 구조. 확인 가능한 지표와 최근 7일 가입을 실제 Mapper에 연결 |
| admin/content/list.do 및 tab=review | /admin/reviews | 리뷰 목록, 4개 요약, 공통 콘텐츠 탭·검색·페이지 |
| tab=post / tab=comment | /admin/community?kind=posts / comments | 게시글/댓글 목록과 원문 보존 숨김 |
| tab=request | /admin/reviews/requests | 업체 요청 목록 |
| admin/content/view.do?type=... | /admin/reviews/{id}, /admin/community/posts/{id}, /admin/community/comments/{id} | 원문/처리 카드 및 연결 댓글 |
| admin/content/request.do | /admin/reviews/requests/{id} | 요청/대상 리뷰 비교와 처리 영역. 미확정 변경은 비활성 |
| admin/suggestion/list.do | /admin/suggestions | 목록/상세·답변 분할, 행 선택을 실제 GET으로 연결 |
| 원본에 없는 기존 공지 기능 | /admin/notices | 이미 구현한 기능 유지, 같은 공통 디자인 적용 |

- 사이드바 232px, 상단 바 60px, 콘텐츠 여백 26px/28px/48px.
- Pretendard 및 원본 fallback, 원본 로고, 네이비 #161b26, 강조 #2f6fed, 배경 #f4f6f9.
- 카드 radius 10px, 표 13.5px/헤더 12.5px, 입력·버튼·탭·배지·모달을 원본 값으로 적용.
- `admin-reference.css`의 모든 선택자는 `body.sa-app` 안으로 제한했다. 팀의 공통 CSS/다른 역할 화면은 변경하지 않는다.
- 회원·업체·시설·데이터·포인트 메뉴는 원본 위치에 두되 미연결 항목을 비활성으로 표시한다. 담당자가 구현한 경로를 추측해 생성하지 않는다. 기존 담당 5영역과 Controller URL은 유지한다.
- 원본의 탭 클릭은 실제 MVC GET 이동으로 바꿨다. 검색/필터는 서버 조회, 건의 행 선택은 실제 선택 번호를 전달한다. 데이터 상태를 브라우저에서 가짜로 변경하지 않는다.
- 숨김 사유 입력은 원본 공통 모달 디자인을 사용한다. Escape/취소/닫기·초점 복귀·중복 제출 방지를 지원한다.

## 데이터와 기능 경계

HTML의 예시 회원·식당·통계 값을 운영 데이터로 사용하지 않는다. 활성 회원/업체 관계/시설/오늘 콘텐츠/신청·리뷰 요청 대기/설정된 건의 미답변/음수 잔액 회원과 최근 7일 가입은 실제 테이블 조회다. 집계되지 않은 주차 현황·제보·수집 실행 이력·포인트 지급 차트는 동일한 패널 위치에 연동 대기로 표시하며 임의 비율이나 수치를 만들지 않는다.

역할 번호·세션·건의 코드가 미확정인 상태는 계속 차단한다. 리뷰 승인/반려와 공개 평점 계약은 활성화하지 않는다. 원본의 최고관리자 admin 표시나 가상 로그인 로직을 실제 인증으로 쓰지 않는다.

화면 확인용 테스트 서버는 격리된 H2 데이터를 사용하고 저장을 거부한다. 원본 비교 서버는 지정한 파일 하나만 루프백에서 읽기 전용으로 제공한다. 이 비교 서버/원본 HTML은 운영 WAR에 포함되지 않는다. PC 화면을 우선 검증하며 모바일 전용 화면/내비게이션은 추가하지 않는다.

## 검증 기록

Maven/Jasper/Oracle 및 최종 PC 시각 비교 결과는 `admin-validation.json`, `codex-admin-progress.md`에 기록한다. 원본과 데이터 내용·행 수가 다른 부분, 실제 정책 연동 대기 부분을 시각적 재현 완료와 혼동하지 않는다.

## 최종 조작 검증 및 캐시 수정

원본과 동일한 1365px PC 화면에서 사이드바 232px, 상단 바 60px, 통계 카드 95.75px, 분할 열 697/360px, 제목 22px, 배경 rgb(244,246,249), 활성 메뉴 rgb(47,111,237)이 일치했다. 데이터 내용/행 수와 연동 대기 통계는 실제 계약 상태를 반영하므로 원본 예시와 다르다.

이전 JS가 브라우저에 캐시되어 새 모달 이벤트가 적용되지 않는 현상을 실제 클릭으로 재현했다. JS/CSS/로고 URL에 파일 내용의 SHA256 일부를 붙여 수정했다. 이후 모달 열기·닫기·Escape·초점 복귀, 500자 입력 제한, 미리보기 최종 저장 차단을 확인했다. 건의 행 클릭은 선택 번호를 포함한 실제 GET으로 이동하고, 공개 필터로 비공개 건의와 상세가 제거되는 것을 확인했다.

자산을 바꾼 뒤에는 `tools/Update-AdminAssetVersions.ps1`를 실행한다. `-Check`는 파일을 수정하지 않고 오래된 자산 참조가 있으면 실패한다.

## 포인트 추가 이식 (b33be83)

원본 JSON blobs/routes의 admin/point/setting.do와 admin/point/list.do를 직접 추출해 분석했다. 두 페이지의 PC 공통 프레임, 설정/현재값 2열 카드, 4개 집계 카드, 필터·거래표·취소 모달을 point JSP와 기존 공통 CSS로 적용했다. 추가 CSS는 .sa-points에 한정했다. 원본 GPS 가산·사용 정책 예시/고정 수치는 DB 계약이 없어 적용하지 않았다. 정책 종류별 기존 행 선택과 회원별 잔액 탭은 이번 사용자의 추가 기능 요구에 맞췄다. 현재 구현/제한/스크린샷 근거는 admin-points.md를 따른다. 이전 문서의 포인트 메뉴 비활성 기록은 추가 구현 전 이력이다.
