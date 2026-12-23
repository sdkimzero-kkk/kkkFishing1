# Contract: Navigation Routes & External App/System Actions (`001-auth-home-sos`)

## 1. App Navigation Routes

| Route Key | Type | Screen | Auth Required | Notes |
| --- | --- | --- | --- | --- |
| `home` | Bottom Tab 1 | `HomeScreen` | No | 상단 히어로(`낚시인`, `평생 무료 · 선사 홍보 무료`, `SOS 3회`), 3종 퀵 바, 12개 `낚시 메뉴`, `최근 조황·소식`, 푸터 |
| `map` | Bottom Tab 2 | `ComingSoonScreen(지도)` | No | 3차 예정 안내 |
| `chat` | Bottom Tab 3 | `ComingSoonScreen(수다방)` | No | 2차 예정 안내 |
| `favorites` | Bottom Tab 4 | `ComingSoonScreen(즐겨찾기)` | No | 3차 예정 안내 |
| `profile` | Bottom Tab 5 | `ProfileScreen` | No (UI 분기) | 비로그인 시 로그인/가입 진입, 로그인 시 프로필·로그아웃 |
| `coming_soon/{menuId}` | Sub-Screen | `ComingSoonScreen` | No | 12개 메뉴·3종 퀵 바 선택 시 메뉴명·예정 안내 및 뒤로가기 |
| `auth/login` | Sub-Screen | `LoginScreen` | No | 이메일/비밀번호 로그인, Google로 계속하기, 비밀번호 찾기, 회원가입 이동 |
| `auth/signup` | Sub-Screen | `SignUpScreen` | No | 닉네임, 이메일, 비밀번호, 비밀번호 확인, Google로 계속하기 |

## 2. External Intents Contract (SOS 긴급구조 안내)

| Action Button | Primary Intent | Fallback Behavior | Permission Required |
| --- | --- | --- | --- |
| `내 GPS 좌표 확인` | `FusedLocationProviderClient.getCurrentLocation(HIGH_ACCURACY)` | `lastLocation` 조회 → 실패/권한 거부 시 다이얼로그 내 한국어 안내 문구 표시 | Runtime `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` (버튼 탭 시 요청) |
| `해로드 열기 (미설치 시 스토어)` | `packageManager.getLaunchIntentForPackage("kr.co.avad.marineinfo")` (`AndroidManifest.xml` `<queries>` 필수) | `ACTION_VIEW` `market://details?id=kr.co.avad.marineinfo` → 미지원 시 `https://play.google.com/store/apps/details?id=kr.co.avad.marineinfo` | None |
| `해양경찰 122 전화 연결` | `Intent(ACTION_DIAL, Uri.parse("tel:122"))` | `ActivityNotFoundException` 시 "전화 기능이 없는 기기입니다. 122로 직접 신고해 주세요." 안내 | None (자동 발신 금지) |
| `소방 119 전화 연결` | `Intent(ACTION_DIAL, Uri.parse("tel:119"))` | `ActivityNotFoundException` 시 "전화 기능이 없는 기기입니다. 119로 직접 신고해 주세요." 안내 | None (자동 발신 금지) |
| `취소` | 다이얼로그 닫기 + `tapCount = 0` + `gpsState = Idle` | N/A | None |
