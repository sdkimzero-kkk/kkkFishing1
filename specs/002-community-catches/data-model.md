# Data Model: 수다방 커뮤니티, 조황 사진, 어종 태그 및 환경정화 이벤트

**Feature**: `002-community-catches`  
**Date**: 2026-12-22

## 1. Cloud Firestore Entity: `posts/{postId}`

수다방 글과 조황 사진 게시물을 통합 저장하는 문서.

| Field | Type | Required | Validation / Rules | Description |
| --- | --- | --- | --- | --- |
| `postId` | `String` | Yes | 문서 ID와 일치 (`1..64`자) | 게시글 고유 ID |
| `boardType` | `String` | Yes | `"chat"` 또는 `"catch_photo"` | 게시판 유형 |
| `category` | `String` | Yes | `"catch_share"`, `"point_share"`, `"eco_cleanup"`, `"free_talk"`, `"catch_photo"` | 분류 카테고리 (`boardType == "catch_photo"`일 때 `"catch_photo"`) |
| `authorUid` | `String` | Yes | `request.auth.uid`와 일치, 생성 후 변경 불가 | 작성자 UID |
| `authorNickname` | `String` | Yes | 공백 제외 2~15자 | 작성 당시 작성자 닉네임 |
| `title` | `String` | Yes | `chat`: 공백 제외 2~60자 / `catch_photo`: 공백 제외 0~60자 | 게시글 제목 (조황 사진은 선택) |
| `content` | `String` | Yes | `chat`: 공백 제외 5~1,000자 / `catch_photo`: 공백 제외 0~1,000자 | 본문 또는 조황 메모 |
| `seaRegion` | `String` | Yes | `""`, `"east"`, `"west"`, `"south"`, `"jeju"`, `"other"` (`catch_photo`는 빈 문자열 금지) | 공개 해역 권역 |
| `locationName` | `String` | Yes | `catch_photo`: 공백 제외 2~30자 / `chat`: 공백 제외 0~30자 | 대략적 장소명 (EXIF 자동 입력 또는 수동 입력) |
| `fishSpecies` | `List<String>` | Yes | 최대 5개, 허용 어종 키 목록(`black_porgy`, `rockfish`, `flounder`, `mackerel`, `jacopever`, `sea_bass`, `webfoot_octopus`, `cuttlefish`, `other`)의 부분집합 | 방파제 어종 태그 |
| `imageUrls` | `List<String>` | Yes | `chat`: 0~3개 / `catch_photo`: 1~3개 (각 항목 `https://` 문자열) | Cloud Storage 다운로드 URL 목록 |
| `imagePaths` | `List<String>` | Yes | `imageUrls`와 동일 개수 (`posts/{authorUid}/{postId}/...`) | 삭제 시 정리할 Cloud Storage 경로 목록 |
| `commentCount` | `Int` | Yes | 생성 시 `0`, `>= 0` 정수 | 표시용 댓글 수 (실제 댓글 목록 크기로 동기화) |
| `createdAt` | `Timestamp` | Yes | 서버 타임스탬프(`FieldValue.serverTimestamp()`), 변경 불가 | 작성 일시 |

## 2. Cloud Firestore Entity: `posts/{postId}/comments/{commentId}`

특정 게시글의 댓글 문서.

| Field | Type | Required | Validation / Rules | Description |
| --- | --- | --- | --- | --- |
| `commentId` | `String` | Yes | 문서 ID와 일치 (`1..64`자) | 댓글 고유 ID |
| `postId` | `String` | Yes | 상위 `postId`와 일치 | 소속 게시글 ID |
| `authorUid` | `String` | Yes | `request.auth.uid`와 일치 | 댓글 작성자 UID |
| `authorNickname` | `String` | Yes | 공백 제외 2~15자 | 댓글 작성자 닉네임 |
| `content` | `String` | Yes | 공백 제외 1~300자 | 댓글 본문 |
| `createdAt` | `Timestamp` | Yes | 서버 타임스탬프(`FieldValue.serverTimestamp()`), 변경 불가 | 작성 일시 |

## 3. Cloud Storage Object: `posts/{userId}/{postId}/{fileName}`

- Content-Type: `image/jpeg` (클라이언트 리사이즈·압축 후 업로드, EXIF 정밀 좌표 자동 제거)
- Size Limit: 파일당 최대 `2 * 1024 * 1024` bytes (2MB)
- Access: 읽기 공개(앱 내 목록/상세 표시), 쓰기·삭제는 `request.auth.uid == userId` 본인만 허용

## 4. Client Domain Models & Enums

### `BoardType`
- `CHAT("chat")`, `CATCH_PHOTO("catch_photo")`

### `PostCategory`
- `CATCH_SHARE("catch_share")`, `POINT_SHARE("point_share")`, `ECO_CLEANUP("eco_cleanup")`, `FREE_TALK("free_talk")`, `CATCH_PHOTO("catch_photo")`

### `SeaRegion`
- `EAST("east")`, `WEST("west")`, `SOUTH("south")`, `JEJU("jeju")`, `OTHER("other")`

### `FishSpecies`
- `BLACK_PORGY("black_porgy")`, `ROCKFISH("rockfish")`, `FLOUNDER("flounder")`, `MACKEREL("mackerel")`, `JACOPEVER("jacopever")`, `SEA_BASS("sea_bass")`, `WEBFOOT_OCTOPUS("webfoot_octopus")`, `CUTTLEFISH("cuttlefish")`, `OTHER("other")`

### `CommunityPost` & `PostComment`
- Firestore 문서와 1:1 매핑되며 `createdAtEpochMs: Long`을 포함해 UI 상대/날짜 포맷에 사용.

### `CommunityFeedUiState` / `PostDetailUiState` / `PostComposerUiState`
- `isLoading`, `isSubmitting`, `posts`, `selectedCategory`, `selectedSpecies`, `errorMessageResId`, `locationAutoFilledFromPhoto: Boolean`
