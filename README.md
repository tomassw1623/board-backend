# 게시판 프로젝트

회원가입/로그인, 게시글 CRUD, 댓글, 검색, 페이징을 지원하는 게시판 웹 애플리케이션입니다.

## 기술 스택

| 구분 | 사용 기술 |
|---|---|
| Backend | Java 17, Spring Boot, MyBatis, PostgreSQL |
| Frontend | React 19, Vite |
| 인증 | 세션(쿠키) 기반 로그인, BCrypt 비밀번호 암호화 |
| 테스트 | JUnit 5, Mockito, MockMvc |

## 주요 기능

- 회원가입 / 로그인 / 로그아웃 (세션)
- 게시글 작성·조회·수정·삭제, 제목·내용 검색, 페이징
- 조회수 (DB에서 원자적으로 증가)
- 댓글 작성·삭제
- **본인 글/댓글만 수정·삭제 가능** (서버에서 검증, 401/403 응답)
- 입력값 검증과 일관된 에러 응답 형식

## 실행 방법

### 1. DB 준비
기본 설정에서는 서버가 시작될 때 [db/schema.sql](db/schema.sql)을 실행합니다. 연결할 PostgreSQL 데이터베이스는 먼저 생성되어 있어야 합니다. 기존 게시판에는 빠진 열과 테이블, 인덱스를 추가합니다. 기존 글의 기본 분류는 자유입니다. 기존 테이블의 열 이름과 타입을 임의로 변환하지 않습니다.

DDL 권한을 분리한 환경에서는 관리자가 해당 SQL을 먼저 실행하고 서버 환경변수 `BOARD_SCHEMA_MODE=never`를 설정합니다.

### 2. 백엔드
```bash
cd board-backend
# DB 접속 정보는 환경변수로 전달합니다 (Windows cmd 기준)
set SPRING_DATASOURCE_PASSWORD=(본인 DB 비밀번호)
gradlew bootRun
```
- 기본 접속 주소: `jdbc:postgresql://localhost:5432/postgres` (`DB_URL`, `DB_USERNAME`으로 변경 가능)
- 서버 주소: http://localhost:8080

### 3. 프론트엔드
```bash
cd board-frontend
npm install
npm run dev
```
- 접속 주소: http://localhost:5173

### 4. 테스트
```bash
cd board-backend
gradlew test
```

## API 명세

| Method | URL | 설명 | 인증 |
|---|---|---|---|
| POST | `/api/members/signup` | 회원가입 | - |
| POST | `/api/members/login` | 로그인 | - |
| POST | `/api/members/logout` | 로그아웃 | - |
| GET | `/api/members/me` | 내 정보 | 필요 |
| GET | `/api/posts?keyword=&page=&size=` | 글 목록 (검색, 페이징) | - |
| GET | `/api/posts/{id}` | 글 상세 (세션당 최초 1회 조회수 +1) | - |
| POST | `/api/posts` | 글 작성 | 필요 |
| PUT | `/api/posts/{id}` | 글 수정 | 작성자 본인 |
| DELETE | `/api/posts/{id}` | 글 삭제 | 작성자 본인 |
| GET | `/api/posts/{postId}/comments` | 댓글 목록 | - |
| POST | `/api/posts/{postId}/comments` | 댓글 작성 | 필요 |
| DELETE | `/api/comments/{id}` | 댓글 삭제 | 작성자 본인 |
| PUT | `/api/comments/{id}` | 댓글 내용 수정 | 작성자 본인 |
| GET | `/api/members/me/comments` | 내 댓글과 답글 | 필요 |
| PUT | `/api/members/me` | nickname, currentPassword, 선택적 newPassword | 필요 |
| GET, PUT, DELETE | `/api/posts/{id}/like` | 좋아요 여부 조회, 등록, 취소 | 필요 |
| GET | `/api/posts/{id}/image` | 사진 조회 | - |

### 목록과 작성 옵션

- 목록은 본문 대신 commentCount와 likeCount를 제공합니다. 검색 범위 field는 all, title, content, author 중 선택합니다. sort는 latest, views, popular(좋아요순)를 지원합니다. mine=true는 로그인한 회원의 글만 반환합니다.
- category는 자유, 질문, 정보 중 선택합니다. image는 접두사 없는 Base64 PNG 또는 JPEG 한 장이며 원본과 재인코딩 결과 모두 3MB 이하, 800만 화소 이하입니다. 수정 시 사진을 생략하면 유지하며 removeImage=true로 삭제합니다.
- 댓글 작성 시 같은 글에 속한 원댓글의 parentId를 보내면 답글이 됩니다. 답글이 남은 원댓글을 삭제하면 내용과 작성자 표시를 지우고 자리를 유지합니다.
- 회원정보 수정에는 현재 비밀번호가 필요하며 닉네임 변경은 기존 글과 댓글에도 반영됩니다.

### 에러 응답 형식
```json
{
  "status": 400,
  "message": "입력값이 올바르지 않습니다.",
  "errors": { "title": "제목을 입력해주세요." },
  "timestamp": "2026-11-03T14:32:19"
}
```
`400` 입력값 오류 · `401` 로그인 필요 · `403` 권한 없음 · `404` 대상 없음 · `409` 아이디 중복 · `500` 서버 오류(상세 내용은 서버 로그에만 기록)

## 설계에서 신경 쓴 점

- 작성자는 클라이언트가 보낸 값이 아니라 **세션의 로그인 회원**으로 결정합니다.
- 비밀번호는 BCrypt로 암호화해 저장하고, 응답에는 포함하지 않습니다.
- 로그인 실패 시 아이디/비밀번호 중 무엇이 틀렸는지 구분하지 않고 같은 메시지를 반환합니다.
- 서버 내부 오류는 사용자에게 일반 메시지만 보여주고, 원인은 로그로만 남깁니다.
- 서비스 단위 테스트와 컨트롤러 테스트로 권한 검사(401/403)를 자동 검증합니다.

## PostgreSQL 통합 테스트

전용 테스트 DB에 SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME, SPRING_DATASOURCE_PASSWORD를 지정하고 BOARD_DB_TEST=true로 설정한 후 `gradlew test --rerun-tasks`를 실행합니다. 테스트 데이터는 트랜잭션 종료 시 롤백됩니다. 스키마 초기화와 시퀀스 증가는 유지됩니다.

로컬 개발에서는 src/main/resources/board-local.properties 파일에 spring.datasource.password 값을 지정할 수도 있습니다. 이 파일은 Git 및 배포 JAR에서 제외됩니다. JAR 실행 시 SPRING_DATASOURCE_PASSWORD를 설정하세요.
