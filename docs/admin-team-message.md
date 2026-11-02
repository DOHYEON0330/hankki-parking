# 팀 공유용 문구

아래는 단톡방에 붙여넣을 수 있는 최종 문구다. 외부 메신저에는 전송하지 않았다.

---

서비스 관리자 작업을 `feature/admin-dohyun`에 Commit/Push하고 dev 대상 Draft PR을 만들었습니다.

PR: https://github.com/yohan-02/hankki-parking/pull/1

`hankki-all.html` 원본을 보존하면서 PC 관리자 디자인을 JSP/CSS/JS로 적용했습니다. 대시보드 실제 집계·최근 7일 가입, 공지 업무, 게시글/댓글 관리, 건의 조회·답변 코드, 리뷰/업체 요청 조회를 구현했습니다. 기존 URL과 단일 Spring MVC 구조를 유지했습니다.

검증은 Java 11 Maven 테스트 28개, JSP 27개 컴파일, Oracle SELECT/구문 35건, HTTP 32건 PASS입니다. 실제 PC 화면과 원본의 주요 크기/색상을 비교했고 메뉴·검색·필터·페이지·모달도 확인했습니다. Oracle 공유 DB에는 변경 데이터를 실행하지 않았습니다.

팀 확인이 필요한 항목은 로그인 회원번호의 세션 키/타입, 서비스 관리자 role_id, 건의 inquiry_type, 공지/답변 번호 생성 및 답변 정책, 리뷰 처리·공개 평점 계약입니다. 미확정 항목은 서버 차단/비활성을 유지합니다. 실제 로그인 및 격리된 Oracle CRUD 전체 흐름은 아직 검증하지 못했습니다. 일부 대시보드 지표도 실제 집계 연동 대기입니다.

공통 변경은 `root-context.xml`의 DB 접속 환경변수(`HANKKI_DB_*`), Mapper 등록 및 트랜잭션 구성입니다. 실행 환경 설정과 로그인 어댑터를 함께 검토 부탁드립니다. 다른 담당자의 CSS/로그인 코드는 수정하지 않았습니다.

dev 직접 Commit/Push나 병합은 하지 않았습니다. Draft PR의 연동 항목을 확인하고 코드 리뷰/검증/승인 후 dev 병합을 검토해 주세요.
