# MOABANG

방서희(22500323), 성하민(22500354), 윤세나(22500454)

프로젝트 명 : 모아방 (MOABANG)
소개 : 흘러가는 채팅 대신, 남아 있는 게시물로. 한동대학교 실명 카톡방을 대체하는 교내 게시판 서비스

구분	주소
서비스	https://moabang-kappa.vercel.app/
API 서버	https://moabang-finaldeplot.onrender.com/


1. 프로젝트 소개
- 해결하려는 문제 : 실명 카톡방에는 하루에 수백 개의 메시지가 올라와서, 필요한 공지와 홍보가 금방 묻힌다. 따라서 같은 내용을 여러 방에 따로 올려야 해서 홍보하는 사람도, 찾는 사람도 불편하다. 이미 지나간 메세지는 뭐가 나에게 필요한 글인지 파악할 수 없다.

- 모아방이 하는 일
    교내 소식을 카테고리별 게시물로 남긴다.
    검색·정렬·마감일·구독으로 필요한 정보만 골라 본다.
    한동대 구글 계정으로만 로그인해서, 실명 카톡방처럼 학교 구성원만 쓰는 공간을 유지한다.
- 대상 사용자 : 실명 카톡방에서 정보를 놓치는 한동대 학생, 행사·모집·홍보를 알리고 싶은 학생, 동아리, 학생회

2. 주요 기능
- 기본 기능 : 게시글 작성·조회·수정·삭제 (CRUD), 카테고리별 게시글 보기, 제목 키워드 검색, 게시글 이미지 업로드 및 표시
- 확장 기능 : 
    - 1. 구글 로그인 (한동대 계정 전용)	@handong.ac.kr, @handong.edu 계정만 로그인 가능. 첫 로그인 시 자동 가입
    - 2. 복합 검색·정렬 카테고리·키워드·작성일·마감 기간 조건을 함께 사용. 최신순 / 마감 임박순 정렬
    - 3. 마감일 자동 만료, 매시 정각 스케줄러가 마감일이 지난 글을 "마감" 상태로 변경
    - 4. D-day 배지	마감까지 남은 일수 표시, 3일 이하는 강조
    - 5. 카테고리 구독·맞춤 피드, 관심 카테고리를 구독하면 "내 피드"에서 구독한 글만 모아 보기
    - 6. 관리자 공지, 공지 카테고리는 관리자만 작성·수정·삭제 가능
    - 7. 작성자 권한, 본인이 쓴 글만 수정·삭제 가능 (관리자는 전체 관리)

- 카테고리 분야 : 실제 실카방을 보며 최근 가장 많이 올라온 분야 8가지를 분석해 구성했고, 해당 카테고리 이외에도 글을 올릴 수 있는 기타 항목, 관리자만 글을 올릴 수 있는 공지 기능이 있음
    공지 · 행사/공연 · 장사 · 리쿠르팅 · 설문조사 · 분실물 · 홍보글 · 총학공지 · 신앙 · 기타


3. 기술 스택
영역 <= 기술
Frontend <= React 19, Vite, axios, @react-oauth/google
Backend <= Java 21, Spring Boot 4.2, Spring Data JPA, Spring Security, JWT (jjwt), springdoc-openapi
Database <= MariaDB
파일 저장 <= Cloudinary
배포 <= Vercel (Frontend), Render + Docker (Backend)

4. 시스템 구조
[브라우저] ── 화면 요청 ──▶ [Vercel: React]
    │
    └──── REST API (JSON, JWT) ──▶ [Render: Spring Boot] ──▶ [MariaDB]
                                         ├──▶ [Cloudinary: 이미지]
                                         └──▶ [Google: 로그인 토큰 검증]

<ERD>
엔티티	주요 컬럼	관계
USER	user_id (PK), email, name, password	USER 1 : N POST
CATEGORY	category_id (PK), name, sort_order, admin_only	CATEGORY 1 : N POST
POST	id (PK), user_id (FK), category_id (FK), title, content, image_path, deadline, status, created_at	
SUBSCRIPTION	id (PK), user_id (FK), category_id (FK)	USER N : M CATEGORY

5. API
Method	URL	설명 로그인
POST	/api/auth/google	구글 로그인 (JWT 발급)	
GET	    /api/categories	    카테고리 목록	
GET	    /api/posts	        게시글 목록·검색·정렬	
GET	    /api/posts/{id}	    게시글 상세	
GET	    /api/posts/feed	    구독 카테고리 피드	
POST	/api/posts	        게시글 작성	
PUT	    /api/posts/{id}	    게시글 수정 (작성자·관리자)	
DELETE	/api/posts/{id}	    게시글 삭제 (작성자·관리자)	
POST	/api/files/images	이미지 업로드	
POST	/api/categories/{categoryId}/subscribe	카테고리 구독	
DELETE	/api/categories/{categoryId}/subscribe	구독 취소	
GET	    /api/subscriptions	내 구독 목록	
GET     /api/posts 검색 조건: categoryId, keyword, createdFrom, deadlineFrom, deadlineTo, sort (latest / deadline)


6. 로컬 실행 방법
<Backend>
    bash
    cd backend
    ./gradlew bootRun
→ http://localhost:8080/swagger-ui.html

환경변수
이름	설명
DB_URL	MariaDB 주소 (예: jdbc:mariadb://host:3306/db)
DB_USERNAME / DB_PASSWORD	DB 계정
SPRING_JPA_HIBERNATE_DDL_AUTO	테이블 자동 생성·변경. update 권장
JWT_SECRET	JWT 서명 키 (32자 이상)
CLOUDINARY_CLOUD_NAME / CLOUDINARY_API_KEY / CLOUDINARY_API_SECRET	이미지 업로드
GOOGLE_CLIENT_ID	Google OAuth 클라이언트 ID
ADMIN_EMAILS	관리자 이메일 (쉼표로 구분)

<Frontend>
    bash
    cd frontend
    npm install
    npm run dev
→ http://localhost:5173 

환경변수
이름	설명
VITE_GOOGLE_CLIENT_ID	Google OAuth 클라이언트 ID
VITE_API_BASE_URL	배포 시 API 서버 주소. 로컬에서는 비워 둠


7. 팀원 및 역할
이름	GitHub	담당
윤세나	@5ena9	프로젝트 초기 설정, User·Category 엔티티, 예외 처리, Spring Security·JWT, 카테고리 구독·맞춤 피드, 구글 로그인 (한동대 계정 제한)
방서희	@seohui	게시글 작성·수정·삭제, 연관관계 매핑, Cloudinary 이미지 업로드, 게시글 작성 화면
성하민	@hamin25	게시글 조회·복합 검색·정렬, 마감 스케줄러, D-day, 카테고리 개편, 관리자·작성자 권한, 프론트 API 연동

협업 방식 : 각자 fork → feature/* 브랜치 → 팀 레포 develop으로 Pull Request → 코드 리뷰 후 merge
 
### 팀원별 브랜치와 PR
| 이름 | 브랜치 | PR | 작업 내용 |
|---|---|---|---|
| 윤세나 | `feature/sena` | #1 | 프로젝트 초기 설정, 엔티티 |
| | `feature/auth-subscription` | #7 | 인증·구독 기반 |
| | `feature/security` | #11 | Spring Security·JWT |
| | `develop` | #14 | develop 반영 및 오류 수정 |
| | `feature/subscription` | #15 | 카테고리 구독·맞춤 피드 |
| | `feature/google-oauth` | #18 | 구글 로그인, 한동대 이메일 제한 |
| | `refactor/google-oauth-only` | #20 | 구글 로그인 전용 전환 |
| 방서희 | `feature/post-crud` | #2 | 게시글 작성·수정·삭제 |
| | `feature/frontend` | #6 | 프론트엔드 화면 |
| | `feature/post-relation` | #9, #12, #16 | 연관관계 매핑, Cloudinary 이미지 업로드 |
| 성하민 | `feature/post-read-search` | #3, #5, #8 | 게시글 조회·검색, 응답 DTO |
| | `feature/post-search` | #10 | 복합 검색·정렬, 마감 스케줄러 |
| | `feature/api-integration` | #13 | 프론트–백엔드 API 연동, 로그인 화면 |
| | `feature/category-admin` | #17 | 마감일 입력, D-day, 카테고리 개편 |
| | `fix/response-status-handlerandimport` | #19 | 인증 에러 상태코드 수정 |
| | `feature/admin-role` | #21 | 관리자 공지, 작성자 권한 |
| | `fix/file-error-timezone` | #22 | 파일 오류 응답, 서버 시간대 |
