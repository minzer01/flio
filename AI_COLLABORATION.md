> **English summary**
> - **Claude Code did:** traced why creating a post failed, wrote the fixes, the fetch join query and the unit tests.
> - **I decided:** to treat the author ID in the request body as a security issue (IDOR), and to extend the fix to editing and deleting posts and comments.
> - **I verified:** ownership rules with unit tests, and the query count with query logs (13 to 1 on local test data).

# AI 협업 사례: Flio 보안·성능 점검

동아리에서 만든 개인 프로젝트를 다시 점검하면서 Claude Code와 함께 보안 문제와 성능 문제를 고친 과정입니다.
AI에 맡긴 것, 직접 판단한 것, 직접 검증한 것을 나눠 정리했습니다.

## 상황

Flio는 Spring Boot, JWT, MySQL로 만든 여행 정보 커뮤니티입니다.
다시 점검하려고 Docker Compose로 로컬에 띄워 게시글 작성을 확인하던 중, 요청이 실패하는 문제를 만났습니다.

## AI에 맡긴 것

- 게시글 작성이 실패하는 원인을 찾기 위한 코드 흐름 조사
- 정해둔 방향에 맞춘 수정 코드 작성
- 목록 조회용 Fetch Join 쿼리 작성
- 소유권 검증과 회원 탈퇴 규칙의 단위 테스트 코드 작성

## 직접 판단한 것

**무엇을 문제로 볼지**
화면 쪽 요청에 인증 토큰이 빠져 있던 것을 고치다가, 게시글 작성 요청 본문에 작성자 ID를 담아 보내는 구조를 발견했습니다.
이 구조에서는 다른 사용자의 ID를 넣어 그 사람 이름으로 글을 쓸 수 있어서, 단순한 오류가 아니라 권한 검증 문제(IDOR)로 판단했습니다.

**어디까지 고칠지**
- 작성자 ID는 요청 본문에서 빼고, JWT로 인증된 사용자에서 꺼내도록 했습니다.
- 같은 문제가 수정과 삭제에도 있을 수 있어서, 게시글과 댓글 모두 작성자 본인만 수정·삭제할 수 있게 범위를 넓혔습니다.

**어떻게 고칠지**
게시글 목록에서 작성자를 게시글마다 따로 읽는 N+1 문제는, 연관관계를 전부 즉시 로딩으로 바꾸지 않고 목록 조회에만 Fetch Join을 적용했습니다.
작성자 정보가 필요 없는 곳에서까지 항상 함께 읽어오지 않게 하기 위해서입니다.

## 직접 검증한 것

| 확인한 것 | 방법 |
| --- | --- |
| 작성자가 아닌 사용자의 수정·삭제 요청이 거부되는지 | 단위 테스트 (Mockito로 Repository를 대체해 서비스의 권한 검사만 확인) |
| 작성자가 인증된 사용자로 저장되는지 | 단위 테스트 |
| 회원 탈퇴 시 개인정보는 지우고 상태만 바뀌는지 | 단위 테스트 |
| Fetch Join 적용 후 쿼리 수가 줄었는지 | p6spy 쿼리 로그 비교 (로컬 테스트 데이터 기준 목록 조회 13번 → 1번) |

- 테스트 코드: [`PostServiceTest`](src/test/java/com/flio/service/PostServiceTest.java), [`UserTest`](src/test/java/com/flio/entity/user/UserTest.java)
- 쿼리 수 확인 스크립트: [`test-n-plus-one.sh`](test-n-plus-one.sh)

## 관련 커밋

- [`e965033`](https://github.com/minzer01/flio/commit/e965033) 게시글·댓글 목록 조회에 Fetch Join 적용해 N+1 해결
- [`371882a`](https://github.com/minzer01/flio/commit/371882a) 보안 취약점 수정 (작성자 ID를 JWT에서 추출, 수정·삭제 소유권 검증, API 요청에 인증 헤더 추가)
- [`79c1517`](https://github.com/minzer01/flio/commit/79c1517) 소유권 검증, 회원 탈퇴 단위 테스트 추가

## 배운 점

원인 조사와 구현은 AI에 맡길 수 있었지만, 무엇을 문제로 볼지, 어디까지 고칠지, 무엇을 확인해야 끝난 것인지는 직접 정해야 했습니다.
AI가 만든 코드도 테스트와 쿼리 로그로 직접 확인한 뒤에야 결과를 믿을 수 있었습니다.
