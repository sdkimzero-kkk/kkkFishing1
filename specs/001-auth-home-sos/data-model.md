# Data Model: 낚시인 홈 화면, SOS 긴급 안내 및 회원 인증

**Feature**: `001-auth-home-sos`  
**Date**: 2026-12-19

## 1. Cloud Firestore Entity: `users/{uid}`

회원가입(이메일) 또는 최초 Google 로그인 시 생성되는 사용자 프로필 문서.

| Field | Type | Required | Validation / Rules | Description |
| --- | --- | --- | --- | --- |
| `uid` | `String` | Yes | 문서 ID 및 `request.auth.uid`와 일치 | Firebase Auth 사용자 고유 ID |
| `email` | `String` | Yes | 유효한 이메일 문자열 (최대 254자) | 사용자 이메일 주소 |
| `nickname` | `String` | Yes | 앞뒤 공백 제거 후 2~15자 | 앱 내 표시 닉네임 (Google 최초 가입 시 표시 이름 기반 기본값 생성, 2~15자 보정) |
| `authProvider` | `String` | Yes | `"email"` 또는 `"google"` | 최초 가입/인증 수단 |
| `createdAt` | `Timestamp` | Yes | 서버 타임스탬프(`FieldValue.serverTimestamp()`), 생성 후 변경 불가 | 가입 일시 |
| `updatedAt` | `Timestamp` | Yes | 서버 타임스탬프 | 최근 프로필 갱신 일시 |

### Validation Rules (Client + Security Rules)
- `nickname`: `trimmed.length in 2..15`
- `email`: 표준 이메일 형식 검증 (`Patterns.EMAIL_ADDRESS` 또는 순수 Kotlin 정규식 — 단위 테스트 가능하도록 순수 Kotlin 검증기 사용)
- `password` (인증 요청 전용, Firestore에 절대 저장하지 않음): 최소 6자 이상, 회원가입 시 `password == confirmPassword` 일치 필수
- Security Rules (세부 구현은 `firestore-rules-author` 전문 에이전트를 통해 `firestore.rules` 작성):
  - 본인(`request.auth != null && request.auth.uid == userId`)만 자신의 `users/{userId}` 문서 읽기·생성·수정 가능
  - 비인증 사용자 및 타인 UID 문서 접근 전면 거부
  - 허용 필드 외 임의 필드 주입 차단(`hasOnly`), `createdAt` 및 `uid` 변조 차단, 삭제 차단

## 2. Client Domain Models (In-Memory / UI State)

### `UserProfile`
```text
- uid: String
- email: String
- nickname: String
- authProvider: AuthProvider (EMAIL | GOOGLE)
```

### `AuthUiState`
```text
- currentUser: UserProfile?         (null이면 비로그인)
- isLoading: Boolean                (중복 제출 방지 및 로딩 표시)
- errorMessageResId: Int?           (strings.xml 기반 한국어 오류 메시지)
- infoMessageResId: Int?            (비밀번호 재설정 발송 등 안내 메시지)
```

### `HomeMenuItem`
```text
- id: HomeMenuId                    (12개 낚시 메뉴 + 3개 퀵 바로가기)
- titleResId: Int                   (strings.xml 리소스 ID)
- category: MenuCategory            (QUICK_BAR | FISHING_GRID)
- isImplemented: Boolean            (001에서는 모두 false -> 준비 중 화면 연결)
```

### `SosGuideState` (State Machine)
```text
- tapCount: Int                     (0..3)
- lastTapEpochMs: Long              (0L 초기값)
- isDialogVisible: Boolean          (3회 연속 터치 완료 시 true)
- gpsState: GpsLookupState
    - Idle                          ("현재 좌표 미확인")
    - Loading                       ("GPS 좌표를 확인하고 있습니다...")
    - Success(latitude: Double, longitude: Double)
    - PermissionDenied              ("위치 권한이 필요합니다...")
    - Error(reasonResId: Int)       ("GPS가 꺼져 있거나 좌표를 가져올 수 없습니다...")
```

### State Transitions (`SosGuideState`)
1. `Idle (tapCount=0)` → 사용자가 `SOS 3회` 탭 → `tapCount=1`, 남은 횟수(2회) 스낵바/배지 안내
2. `tapCount in 1..2` → 3초(`3000ms`) 경과 → `tapCount=0` 자동 초기화
3. `tapCount=2` → 3초 이내 3번째 탭 → `tapCount=0`, `isDialogVisible=true`, `gpsState=Idle`
4. `isDialogVisible=true` 상태에서 추가 탭 발생 → 무시 (중복 다이얼로그 방지)
5. `isDialogVisible=true` → `내 GPS 좌표 확인` 탭 → 위치 권한 요청 → 허용 시 `gpsState=Loading` → `Success(lat, lng)` 또는 `Error`
6. `isDialogVisible=true` → `취소` 탭 → `isDialogVisible=false`, `tapCount=0`, `gpsState=Idle`
