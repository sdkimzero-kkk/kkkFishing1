# Contract: Firestore & Cloud Storage Security Rules (`002-community-catches`)

## 1. Cloud Firestore (`firestore.rules` — updated via `firestore-rules-author`)

Existing `users/{userId}` rules from `001-auth-home-sos` MUST remain intact. Add:

### `match /posts/{postId}`
- `allow read`: `true` (비로그인·로그인 모두 수다방·조황 사진·홈 최근 소식 열람 가능)
- `allow create`:
  - `request.auth != null && request.resource.data.authorUid == request.auth.uid`
  - Exact keys (`hasAll` + `hasOnly`): `['postId', 'boardType', 'category', 'authorUid', 'authorNickname', 'title', 'content', 'seaRegion', 'locationName', 'fishSpecies', 'imageUrls', 'imagePaths', 'commentCount', 'createdAt']`
  - `postId == postId` path variable
  - `boardType in ['chat', 'catch_photo']`
  - `category` valid and consistent (`catch_photo` board uses `'catch_photo'`; `chat` board uses `['catch_share', 'point_share', 'eco_cleanup', 'free_talk']`)
  - `authorNickname`: string, trimmed length `2..15` (raw `<= 30`)
  - `title` & `content` bounds:
    - If `boardType == 'chat'`: `title.trim().size() in 2..60`, `content.trim().size() in 5..1000`, `imageUrls.size() <= 3`
    - If `boardType == 'catch_photo'`: `title.trim().size() <= 60`, `content.trim().size() <= 1000`, `seaRegion in ['east', 'west', 'south', 'jeju', 'other']`, `locationName.trim().size() in 2..30`, `imageUrls.size() in 1..3`
  - `imagePaths.size() == imageUrls.size()`
  - `fishSpecies is list && fishSpecies.size() <= 5`
  - `commentCount == 0`
  - `createdAt == request.time`
- `allow update`: `false` (2차 MVP에서는 게시글 수정 미지원 — 작성·조회·삭제만 허용하여 타인 변조 및 스키마 오염 원천 차단)
- `allow delete`: `request.auth != null && resource.data.authorUid == request.auth.uid`

### `match /posts/{postId}/comments/{commentId}`
- `allow read`: `true`
- `allow create`:
  - `request.auth != null && request.resource.data.authorUid == request.auth.uid`
  - Exact keys: `['commentId', 'postId', 'authorUid', 'authorNickname', 'content', 'createdAt']`
  - `commentId == commentId` and `postId == postId` path variables
  - `authorNickname`: string, trimmed length `2..15` (raw `<= 30`)
  - `content`: string, trimmed length `1..300` (raw `<= 400`)
  - `createdAt == request.time`
- `allow update`: `false`
- `allow delete`: `request.auth != null && resource.data.authorUid == request.auth.uid`

## 2. Cloud Storage for Firebase (`storage.rules`)

- `rules_version = '2';`
- `match /b/{bucket}/o`:
  - Default deny-all
  - `match /posts/{userId}/{postId}/{fileName}`:
    - `allow read`: `true` (공개 조황·수다방 이미지 표시)
    - `allow create, update`: `request.auth != null && request.auth.uid == userId && request.resource.size <= 2 * 1024 * 1024 && request.resource.contentType.matches('image/.*')`
    - `allow delete`: `request.auth != null && request.auth.uid == userId`
