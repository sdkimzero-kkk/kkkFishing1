# Contract: Navigation Routes (`002-community-catches`)

| Route Key | Trigger | Screen | Auth Required | Notes |
| --- | --- | --- | --- | --- |
| `chat` (Bottom Tab 3) | 하단 `수다방` 탭, 홈 `수다방` 메뉴, 홈 `수다방 바로가기` | `ChatFeedScreen` | No (글쓰기 시 로그인 안내) | 월간 환경정화/포인트 이벤트 배너 + 카테고리 필터 + 최신 글 목록 |
| `chat?category=eco_cleanup` | 홈 `환경정화` 메뉴 | `ChatFeedScreen(initialCategory = ECO_CLEANUP)` | No | 환경정화 카테고리 사전 필터링 |
| `catch_photos` | 홈 `조황 사진` 메뉴 | `CatchPhotoFeedScreen` | No (등록 시 로그인 안내) | 어종 태그 필터 + 조황 사진 카드 목록 |
| `my_log` | 홈 `나의 조행기` 메뉴 | `MyLogScreen` | Yes (비로그인 시 로그인 안내) | 내 `authorUid` 글(수다방+조황 사진) 모아보기 |
| `post/detail/{postId}` | 수다방/조황 사진/홈 최근 소식/나의 조행기 항목 탭 | `PostDetailScreen` | No (댓글/삭제 시 로그인·본인 확인) | 사진 갤러리, 장소/어종 배지, 본문, 댓글 목록·작성, 본인 글/댓글 삭제 |
| `post/compose/{boardType}?category={category}` | 수다방 글쓰기 / 조황 사진 올리기 버튼 | `PostComposerScreen` | Yes | 사진 다중 선택(1~3장) + EXIF 위치 자동 추출 + 권역/장소 입력 + 어종 태그 선택 |
