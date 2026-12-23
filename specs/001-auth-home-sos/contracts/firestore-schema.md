# Contract: Firestore Schema & Security Rules (`001-auth-home-sos`)

## Collection: `users/{userId}`

### Read / Write Operations
1. **Create Profile (`users/{uid}`)**:
   - Trigger: 이메일 회원가입 성공 직후 또는 최초 Google 로그인 시 문서가 존재하지 않을 때
   - Payload: `{ uid, email, nickname, authProvider, createdAt: serverTimestamp, updatedAt: serverTimestamp }`
2. **Read Own Profile (`users/{uid}`)**:
   - Trigger: 앱 시작 후 로그인 세션 복원 시 또는 `내 정보` 탭 진입 시
   - Fallback: Firestore 문서가 아직 없으면 FirebaseAuth `currentUser`의 `displayName`/`email`로 안전하게 표시 후 문서 보완 생성

### Security Rules Contract (to be authored via `firestore-rules-author`)
- Default deny-all rule for all unmatched paths (`match /{document=**} { allow read, write: if false; }`)
- `match /users/{userId}`:
  - `allow get`: `request.auth != null && request.auth.uid == userId`
  - `allow list`: `false` (타인 사용자 목록 열람 금지)
  - `allow create`:
    - `request.auth != null && request.auth.uid == userId`
    - Allowed keys only: `['uid', 'email', 'nickname', 'authProvider', 'createdAt', 'updatedAt']`
    - Type & bounds checks:
      - `uid == userId`
      - `email is string && email.size() >= 3 && email.size() <= 254`
      - `nickname is string && nickname.trim().size() >= 2 && nickname.trim().size() <= 15`
      - `authProvider in ['email', 'google']`
      - `createdAt == request.time && updatedAt == request.time`
  - `allow update`:
    - `request.auth != null && request.auth.uid == userId`
    - Immutable fields: `uid`, `authProvider`, `createdAt`
    - `nickname` bounds check (`2..15`) and `updatedAt == request.time`
  - `allow delete`: `false` (계정 삭제는 추후 별도 탈퇴 플로우로 확장)

### Verification Contract (Constitution Quality Gate)
- Firebase 콘솔 규칙 시뮬레이터(Rules Playground) 또는 Firebase Local Emulator Suite로 아래 4가지 시나리오를 필수 검증한다:
  1. 비인증 사용자의 `users/{uid}` 읽기·쓰기 → **DENY**
  2. 사용자 A의 `users/{userB}` 읽기·쓰기 → **DENY**
  3. 사용자 A의 `users/{userA}` 정상 스키마 생성·읽기 → **ALLOW**
  4. 사용자 A가 허용되지 않은 필드 추가 또는 1자 닉네임으로 생성 시도 → **DENY**
