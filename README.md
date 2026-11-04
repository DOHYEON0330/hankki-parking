# 한끼주차

맛집·주차장 조회, 커뮤니티, 건의 게시판, 회원 기능과 그룹톡을 제공하는 Spring MVC 웹 프로젝트입니다.

## 개발 환경

- Java 11
- Maven, WAR 패키징
- Spring Framework 5.3
- Oracle Database 로컬 개발 스키마
- SQL Developer
- Apache Tomcat 9

> DB 스크립트는 개인 로컬 개발 DB에서만 실행하세요. 팀 공용 `HANKKI@192.168.10.51`에는 DDL, setup, seed 스크립트를 실행하지 마세요.

## 새 컴퓨터에서 로컬 DB 준비하기

### 1. Oracle과 SQL Developer 준비

Oracle Database(예: Oracle XE)와 SQL Developer를 설치합니다. SQL Developer에서 로컬 DB에 연결할 별도 사용자(schema)를 준비하세요. `SYSTEM`이나 `SYS` 계정으로 애플리케이션을 실행하지 않습니다.

Oracle 관리자 계정으로 SQL Worksheet를 열어 아래와 같이 개발용 사용자를 만들 수 있습니다. 비밀번호와 tablespace는 설치 환경에 맞게 바꾸세요.

```sql
CREATE USER HANKKI_LOCAL IDENTIFIED BY "원하는_로컬_비밀번호"
  DEFAULT TABLESPACE USERS
  TEMPORARY TABLESPACE TEMP
  QUOTA UNLIMITED ON USERS;

GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE TO HANKKI_LOCAL;
```

SQL Developer에서 `HANKKI_LOCAL`로 새 접속을 만듭니다. 일반적인 Oracle XE 예시는 다음과 같습니다.

| 설정 | 값 |
|---|---|
| 호스트 | `localhost` |
| 포트 | `1521` |
| SID/서비스 이름 | 설치된 Oracle에 맞는 `XE`, `XEPDB1` 등의 SID 또는 서비스 이름 |
| 사용자 이름 | `HANKKI_LOCAL` |
| 비밀번호 | 위에서 지정한 로컬 비밀번호 |

Oracle 버전이나 설치 방식에 따라 접속 방식과 이름이 다를 수 있습니다. 예시 파일은 XE SID 형식(`@localhost:1521:xe`)입니다. PDB 서비스 이름으로 접속한다면 URL을 `jdbc:log4jdbc:oracle:thin:@//localhost:1521/XEPDB1`처럼 서비스 이름 형식으로 바꾸세요. SQL Developer 접속 설정과 애플리케이션 URL에 같은 SID/서비스 이름을 사용해야 합니다.

### 2. 애플리케이션 DB 접속 설정

프로젝트 루트에서 예시 설정 파일을 복사합니다.

```powershell
Copy-Item src\main\resources\db.properties.example src\main\resources\db.properties
```

`src/main/resources/db.properties`를 열어 사용자 이름, 비밀번호와 서비스 이름을 수정합니다.

```properties
db.driverClassName=net.sf.log4jdbc.sql.jdbcapi.DriverSpy
db.jdbcUrl=jdbc:log4jdbc:oracle:thin:@localhost:1521:xe
db.username=HANKKI_LOCAL
db.password=여기에_로컬_DB_비밀번호
```

`db.properties`는 `.gitignore`에 포함되어 Git에 올라가지 않습니다. 다른 컴퓨터마다 각자 만들고, 실제 비밀번호를 공유하거나 커밋하지 마세요. XE SID 형식과 PDB 서비스 형식은 위 예시처럼 URL 구문도 다릅니다.

### 3. 테이블과 시연 데이터 생성

SQL Developer에서 `HANKKI_LOCAL` 접속을 선택하고, 아래 파일을 **순서대로 하나씩 열어 F5(Run Script)** 로 실행합니다. Ctrl+Enter는 현재 문장만 실행하므로 전체 파일을 실행할 때는 F5를 사용하세요.

1. `sql/DDL.sql` — 테이블, 제약조건, 시퀀스를 생성합니다.
2. `sql/member-setup.sql` — 회원가입에 필요한 시퀀스·제약조건·약관 동의 컬럼을 보완합니다.
3. `sql/chat-setup.sql` — 그룹톡 시퀀스와 기본 제보 항목을 준비합니다.
4. `sql/comment-setup.sql` — 기존 schema에 댓글 번호 시퀀스가 없을 때 보완합니다. 현재 DDL에 포함되어 있어도 실행해도 됩니다.
5. `sql/seed.sql` — 맛집·주차장·상태·리뷰·도면 등 화면 시연 데이터를 넣습니다. 한 번만 실행하세요.
6. `sql/post-demo-setup.sql` — 커뮤니티 게시글 예시를 추가합니다.
7. `sql/inquiry-demo-seed.sql` — 건의와 관리자 답변 예시를 추가합니다.
8. `sql/verify-db.sql` — 테이블과 시연 데이터가 생성됐는지 조회합니다.

`seed.sql`과 `inquiry-demo-seed.sql`에는 `SET DEFINE OFF`가 포함되어 있습니다. SQL Developer에서 별도로 입력하지 않아도 됩니다. 모든 setup/seed 스크립트는 개인 로컬 DB에서만 실행하세요.

현재 `DDL.sql`은 빈 schema에서 바로 실행할 수 있도록 사전 조회문을 분리했습니다. 분리된 조회는 데이터 생성 후 `verify-db.sql`에서 확인할 수 있습니다.

`sql/board-write-sequence-setup.sql`은 기존 schema에 게시글·건의 시퀀스가 빠져 있을 때 사용하는 보완 스크립트입니다. 새 schema는 `DDL.sql`에서 해당 시퀀스를 만들기 때문에 위 순서에서는 실행하지 않습니다.

### 4. 실행 결과 확인

`verify-db.sql`의 마지막 조회에서 `facilities`, `restaurants`, `parking_lots`, `hours_rows`, `reviews`, `chat_rooms` 건수를 확인합니다. `seed.sql`에는 시연 계정 `demo01`, `demo02`, `demo03`도 포함되어 있으며, 로그인 비밀번호는 `password`입니다. 시연 계정은 로컬 개발 확인용입니다.

같은 schema에서 seed를 다시 실행하면 PK 중복 오류가 날 수 있습니다. 이미 일부 스크립트가 실행되어 오류가 난 경우 `seed.sql` 전체를 무작정 다시 실행하지 말고 SQL Developer 오류와 해당 시연 ID를 확인하세요. 완전히 새로 시작하려면 기존 개발 schema를 백업/삭제한 뒤 빈 schema에서 이 절차를 다시 진행합니다.

## STS에서 실행

1. 프로젝트를 Maven 프로젝트로 가져옵니다.
2. `db.properties`가 로컬 접속 정보로 작성됐는지 확인합니다.
3. Maven Update Project를 실행하고 Tomcat 9에 프로젝트를 추가합니다.
4. 서버를 시작하고 STS의 Web Modules에 표시된 context path로 접속합니다. 예를 들어 context path가 `/hankki-parking`이면 `http://localhost:8080/hankki-parking/index`입니다.

`target/`은 Maven 빌드 산출물이므로 저장소에 포함하지 않습니다. Maven/STS가 소스에서 다시 생성합니다.

## 그룹톡 현장 제보 GPS 확인

현장 제보는 제보 버튼을 누른 순간에만 브라우저의 위치를 요청합니다. 실제 GPS 장치 없이 인증 흐름을 확인하려면 Chrome DevTools의 **Sensors**에서 브라우저 위치를 임시로 덮어쓸 수 있습니다. 이 기능은 개발 테스트용이며 실제 위치를 증명하지 않습니다.

### Chrome Sensors로 시설 좌표 설정하기

1. 로그인한 브라우저에서 시설 그룹톡 방 정보를 조회합니다. 예를 들어 시설 ID가 `9920001`이면 `http://localhost:8080/hankki/chat/api/rooms?facilityId=9920001`에 접속합니다.
2. JSON 응답에서 `latitude`, `longitude` 값을 확인합니다.
3. 그룹톡 페이지로 돌아와 개발자 도구를 엽니다(`F12`). `Ctrl+Shift+P`를 누르고 `Sensors`를 검색한 뒤 **Show Sensors**를 선택합니다. 또는 개발자 도구 메뉴의 **More tools > Sensors**를 엽니다.
4. Sensors의 위치 메뉴에서 **Custom location**(일부 Chrome 버전은 **Other...**)을 선택하고 시설 위도와 경도를 입력합니다.
5. 현장 제보 탭에서 혼잡도를 선택하고 제보합니다. 위치 권한을 요청하면 허용합니다. 시설 좌표와 같은 좌표면 계산 거리가 0m이므로 `GPS 인증`으로 표시됩니다.

### 시연 시설 ID

| 종류 | 시설명 | `facilityId` |
|---|---|---:|
| 맛집 | 성수한끼식당 | `9910001` |
| 맛집 | 서울숲 파스타 | `9910002` |
| 맛집 | 성수김밥 | `9910003` |
| 맛집 | 뚝섬 덮밥집 | `9910004` |
| 맛집 | 연무장 국수 | `9910005` |
| 주차장 | 성수역 공영주차장 | `9920001` |
| 주차장 | 서울숲 주차장 | `9920002` |
| 주차장 | 뚝섬 공영주차장 | `9920003` |
| 주차장 | 연무장길 주차장 | `9920004` |
| 주차장 | 성수2가 주차장 | `9920005` |

### 반경 밖·위치 불가 동작 확인

- 반경 밖을 테스트하려면 Sensors의 위도를 시설 위도보다 `0.002` 크게 설정하고 다시 제보합니다. 약 220m 차이라 `GPS 인증x`로 표시됩니다.
- Sensors에서 **Location unavailable**을 선택하거나 브라우저 위치 권한을 거부해도 제보는 저장되며 `GPS 인증x`로 표시됩니다.
- 테스트가 끝나면 Sensors 위치를 **No override**로 되돌립니다.

서버는 요청 좌표와 시설 좌표의 거리를 계산해 150m 이내면 `VERIFIED`, 그 밖이거나 좌표가 없으면 `NOT_VERIFIED`로 저장합니다. DB에는 좌표 자체가 아니라 GPS 상태와 인증 시각을 저장합니다. 브라우저 위치는 DevTools에서 바꿀 수 있으므로 이 기능은 시연·기능 확인용이지 부정 사용을 막는 보안 인증은 아닙니다.

