# Tasks: 낚시인 홈 화면, SOS 긴급 안내 및 회원 인증

**Input**: Design documents from `/specs/001-auth-home-sos/`
**Prerequisites**: `plan.md` (required), `spec.md` (required), `research.md`, `data-model.md`, `contracts/firestore-schema.md`, `contracts/navigation-and-sos.md`, `quickstart.md`

**Tests**: Constitution 원칙 V 및 `plan.md`에 따라 핵심 순수 로직(`SosTapController`, `AuthValidator`)과 `AuthViewModel` 상태 전이 JUnit 단위 테스트를 포함한다.

**Organization**: Tasks are grouped by user story (`US1`, `US2`, `US3`) to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (`[US1]`, `[US2]`, `[US3]`)
- Include exact file paths in descriptions

## Path Conventions

- Android single-module project at repository root (`D:\Dev\kkkFishing1/`):
  - App Kotlin sources: `app/src/main/java/com/example/kkkfishing1/`
  - App Android resources: `app/src/main/res/`
  - JVM unit tests: `app/src/test/java/com/example/kkkfishing1/`
  - Root configs: `.gitignore`, `build.gradle.kts`, `gradle/libs.versions.toml`, `firestore.rules`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: 의존성 버전 카탈로그, Firebase/Google 플러그인, Git 보안 제외, Manifest 권한·가시성 설정

- [X] T001 Add `app/google-services.json` exclusion rule per Constitution Principle III in `.gitignore`
- [X] T002 Declare Navigation Compose, Lifecycle ViewModel/Runtime Compose, Material Icons Extended, Firebase Android BoM (`35.3.0`), `firebase-auth`, `firebase-firestore` (no `-ktx` modules), Credential Manager, Google ID, Play Services Location, Coroutines Play Services, and `google-services` plugin (`4.6.0`) in `gradle/libs.versions.toml`
- [X] T003 [P] Register `google-services` plugin (`apply false`) in `build.gradle.kts`
- [X] T004 Apply `google-services` plugin conditionally (`if (file("google-services.json").exists()) { apply(plugin = "com.google.gms.google-services") }`) and wire all catalog dependencies in `app/build.gradle.kts`
- [X] T005 Configure `ACCESS_COARSE_LOCATION`, `ACCESS_FINE_LOCATION`, `<queries><package android:name="kr.co.avad.marineinfo" /></queries>`, and `android:name=".FishingApplication"` in `app/src/main/AndroidManifest.xml`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: 모든 유저 스토리가 공유하는 테마, 전체 한국어 리소스(`strings.xml`), 수동 DI 컨테이너, 앱 진입점 및 공용 라우트 기반 구축

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [X] T006 [P] Define sea navy, deep teal, SOS red, warning amber, and warm cream color palette in `app/src/main/java/com/example/kkkfishing1/ui/theme/Color.kt`
- [X] T007 [P] Configure Material 3 light color scheme and typography in `app/src/main/java/com/example/kkkfishing1/ui/theme/Theme.kt` and `app/src/main/java/com/example/kkkfishing1/ui/theme/Type.kt`
- [X] T008 [P] Author all Korean UI strings (home hero, free promo banner, 3 quick items, 12 fishing menu titles, footer disclaimers, SOS tap hints, emergency dialog copy, auth labels, and user-friendly error messages) in `app/src/main/res/values/strings.xml`
- [X] T009 [P] Define bottom 5-tab and sub-screen route keys per `contracts/navigation-and-sos.md` in `app/src/main/java/com/example/kkkfishing1/ui/navigation/AppRoute.kt`
- [X] T010 [P] Create `AuthProvider` enum and `UserProfile` model implementing `data-model.md` (`UserProfile.uid`, `UserProfile.email`, `UserProfile.nickname`, `UserProfile.authProvider`) in `app/src/main/java/com/example/kkkfishing1/data/model/AuthProvider.kt` and `app/src/main/java/com/example/kkkfishing1/data/model/UserProfile.kt`
- [X] T011 Create manual DI `AppContainer` (with Firebase initialization safety guard per `research.md`) and `FishingApplication` in `app/src/main/java/com/example/kkkfishing1/di/AppContainer.kt` and `app/src/main/java/com/example/kkkfishing1/FishingApplication.kt`

**Checkpoint**: Foundation ready — user story implementation (`US1`, `US2`, `US3`) can now proceed independently

---

## Phase 3: User Story 1 - 메인 홈 진입, 평생 무료 안내 및 메뉴 뼈대 탐색 (Priority: P1) 🎯 MVP

**Goal**: 비로그인 상태로도 즉시 열리는 `낚시인` 홈 화면(상단 히어로·**"평생 무료 · 선사 홍보 무료"** 배너·`SOS 3회` 버튼 슬롯·3종 퀵 바·12개 낚시 메뉴 그리드·최근 조황 빈 상태·푸터 면책 문구), 하단 5탭 내비게이션, 준비 중 안내 화면을 완성한다.

**Independent Test**: 비로그인 상태에서 앱을 실행해 상단 무료 배너, 3종 퀵 바, 12개 낚시 메뉴, `수다방 바로가기`, 하단 5탭 전환 및 준비 중 화면 복귀가 크래시 없이 동작하는지 단독 검증한다.

### Implementation for User Story 1

- [X] T012 [P] [US1] Create sea dawn hero header drawable asset in `app/src/main/res/drawable/bg_home_hero.xml`
- [X] T013 [P] [US1] Define `HomeMenuItem` catalog (3 quick bar items and 12 fishing menu items) adhering to `data-model.md` (`HomeMenuItem.id`, `HomeMenuItem.titleResId`, `HomeMenuItem.category`, `HomeMenuItem.isImplemented`) in `app/src/main/java/com/example/kkkfishing1/ui/navigation/HomeMenuCatalog.kt`
- [X] T014 [P] [US1] Implement shared placeholder screen with feature title, coming-soon message, and back action using `stringResource()` in `app/src/main/java/com/example/kkkfishing1/ui/common/ComingSoonScreen.kt`
- [X] T015 [US1] Implement `HomeScreen` (hero banner with `낚시인` title, `평생 무료 · 선사 홍보 무료` top badge, `SOS 3회` button slot, 3-item quick bar, 3×4 `낚시 메뉴` grid, `최근 조황·소식` empty card with `수다방 바로가기` button, and footer disclaimers; all strings via `stringResource()`) in `app/src/main/java/com/example/kkkfishing1/ui/home/HomeScreen.kt`
- [X] T016 [US1] Implement `FishingApp` root Scaffold with bottom 5-tab bar (`홈`, `지도`, `수다방`, `즐겨찾기`, `내 정보`) and `NavHost` routing per `contracts/navigation-and-sos.md` in `app/src/main/java/com/example/kkkfishing1/ui/FishingApp.kt`
- [X] T017 [US1] Wire `MainActivity` to render `KkkFishing1Theme` and `FishingApp(appContainer)` in `app/src/main/java/com/example/kkkfishing1/MainActivity.kt`

**Checkpoint**: User Story 1 (MVP) is complete and independently runnable on `Medium_Phone_API_37.0`

---

## Phase 4: User Story 2 - 3회 연속 터치 기반 SOS 긴급구조 안내 및 연동 (Priority: P1)

**Goal**: `SOS 3회` 버튼의 3초 내 3회 연속 터치 상태 머신, 첨부 이미지 기반 **`긴급구조 안내`** 다이얼로그(경고문, `내 GPS 좌표 확인`, `해로드 열기(미설치 시 스토어)`, `해양경찰 122 전화 연결`, `소방 119 전화 연결`, `취소`)를 완성한다.

**Independent Test**: 홈 화면에서 `SOS 3회` 1~2회 탭 안내, 3초 초과 초기화, 3회 연속 탭 시 다이얼로그 1회 표시, GPS 권한 허용/거부 처리, 해로드 실행/스토어 이동, 122·119 다이얼 이동, 취소 동작을 독립 검증한다.

### Tests for User Story 2

- [X] T018 [P] [US2] Write JVM unit tests for 1–2 tap countdown, 3-second timeout reset, 3-tap trigger, rapid multi-tap deduplication, and cancel reset in `app/src/test/java/com/example/kkkfishing1/domain/SosTapControllerTest.kt`

### Implementation for User Story 2

- [X] T019 [P] [US2] Implement pure-Kotlin `SosTapController` enforcing `data-model.md` (`SosGuideState.tapCount`, `SosGuideState.lastTapEpochMs`, `SosGuideState.isDialogVisible`) in `app/src/main/java/com/example/kkkfishing1/domain/SosTapController.kt`
- [X] T020 [P] [US2] Implement `EmergencyActions` (launch `kr.co.avad.marineinfo` with Play Store fallback, `ACTION_DIAL` for `tel:122` and `tel:119` with no-telephony fallback) per `contracts/navigation-and-sos.md` in `app/src/main/java/com/example/kkkfishing1/platform/EmergencyActions.kt`
- [X] T021 [P] [US2] Implement `GpsLocationProvider` using `FusedLocationProviderClient` (`getCurrentLocation` with `lastLocation` fallback) in `app/src/main/java/com/example/kkkfishing1/platform/GpsLocationProvider.kt`
- [X] T022 [US2] Implement `HomeViewModel` (plus `ViewModelProvider.Factory`) managing `SosGuideState` (`data-model.md` `SosGuideState.tapCount`, `SosGuideState.lastTapEpochMs`, `SosGuideState.isDialogVisible`, `SosGuideState.gpsState`) and 3-second auto-reset timer in `app/src/main/java/com/example/kkkfishing1/ui/home/HomeViewModel.kt`
- [X] T023 [US2] Implement `SosGuideDialog` matching the reference emergency dialog layout (warning banner, GPS status/coordinates display, inline fallback message when telephony is unavailable, and 5 action buttons with runtime location permission launcher; all strings via `stringResource()`) in `app/src/main/java/com/example/kkkfishing1/ui/home/SosGuideDialog.kt`
- [X] T024 [US2] Connect `HomeViewModel`, SOS tap hint snackbar, and `SosGuideDialog` into `AppContainer`, `HomeScreen`, and `FishingApp` in `app/src/main/java/com/example/kkkfishing1/di/AppContainer.kt`, `app/src/main/java/com/example/kkkfishing1/ui/home/HomeScreen.kt`, and `app/src/main/java/com/example/kkkfishing1/ui/FishingApp.kt`

**Checkpoint**: User Stories 1 AND 2 both work independently without login

---

## Phase 5: User Story 3 - 이메일 및 Google 회원가입·로그인 및 내 정보 관리 (Priority: P2)

**Goal**: `내 정보` 탭에서 이메일/비밀번호 및 Google(Credential Manager) 회원가입·로그인, Firestore `users/{uid}` 프로필 저장·조회, 세션 유지, 로그아웃, 비밀번호 재설정, 그리고 최소 권한 `firestore.rules`를 완성한다.

**Independent Test**: `내 정보` 탭에서 잘못된 입력 검증, 이메일 회원가입 → 프로필 표시 → 앱 재실행 세션 유지 → 로그아웃 → Google 로그인 → 로그아웃과 Firestore Security Rules 4종 시나리오를 독립 검증한다.

### Tests for User Story 3

- [X] T025 [P] [US3] Write JVM unit tests for email format, password length/confirmation, nickname trim/length boundaries, and Google displayName 2–15 char normalization in `app/src/test/java/com/example/kkkfishing1/domain/AuthValidatorTest.kt`
- [X] T026 [P] [US3] Write JVM unit tests for login, sign-up, Google sign-in, logout, duplicate submit guard, and error mapping using a fake repository in `app/src/test/java/com/example/kkkfishing1/ui/auth/AuthViewModelTest.kt`

### Implementation for User Story 3

- [X] T027 [P] [US3] Author production Firestore Security Rules for `users/{userId}` per `contracts/firestore-schema.md` (enforcing `data-model.md` `users.uid`, `users.email`, `users.nickname`, `users.authProvider`, `users.createdAt`, `users.updatedAt`) by delegating to the `firestore-rules-author` specialist subagent in `firestore.rules`
- [X] T028 [P] [US3] Implement pure-Kotlin `AuthValidator` enforcing `data-model.md` (`users.email`, `users.nickname`, password >= 6 chars, password confirmation match, and deterministic Google displayName normalization to 2–15 chars) in `app/src/main/java/com/example/kkkfishing1/domain/AuthValidator.kt`
- [X] T029 [P] [US3] Implement `GoogleSignInHelper` using AndroidX Credential Manager (`GetGoogleIdOption`, `GoogleIdTokenCredential`) with graceful user-cancel handling in `app/src/main/java/com/example/kkkfishing1/platform/GoogleSignInHelper.kt`
- [X] T030 [US3] Define `AuthRepository` interface and implement `FirebaseAuthRepository` (Firebase Auth email/Google + Firestore `users/{uid}` create/read adhering to `data-model.md` `users.uid`, `users.email`, `users.nickname`, `users.authProvider`, `users.createdAt`, `users.updatedAt`, plus safe unconfigured-Firebase fallback) in `app/src/main/java/com/example/kkkfishing1/data/repository/AuthRepository.kt` and `app/src/main/java/com/example/kkkfishing1/data/repository/FirebaseAuthRepository.kt`
- [X] T031 [US3] Implement `AuthViewModel` (plus `ViewModelProvider.Factory`) exposing `AuthUiState` per `data-model.md` (`AuthUiState.currentUser`, `AuthUiState.isLoading`, `AuthUiState.errorMessageResId`, `AuthUiState.infoMessageResId`) in `app/src/main/java/com/example/kkkfishing1/ui/auth/AuthViewModel.kt`
- [X] T032 [P] [US3] Implement `ProfileScreen` (logged-out sign-in/sign-up prompt vs logged-in nickname/email/provider card and logout confirmation) in `app/src/main/java/com/example/kkkfishing1/ui/auth/ProfileScreen.kt`
- [X] T033 [P] [US3] Implement `LoginScreen` (email/password login, Google sign-in button, password reset dialog, link to sign-up, loading/error states) in `app/src/main/java/com/example/kkkfishing1/ui/auth/LoginScreen.kt`
- [X] T034 [P] [US3] Implement `SignUpScreen` (nickname, email, password, confirm password, Google sign-in button, validation feedback, loading/error states) in `app/src/main/java/com/example/kkkfishing1/ui/auth/SignUpScreen.kt`
- [X] T035 [US3] Register `AuthRepository` and `GoogleSignInHelper` in `AppContainer` and connect `ProfileScreen`, `LoginScreen`, and `SignUpScreen` routes in `app/src/main/java/com/example/kkkfishing1/di/AppContainer.kt` and `app/src/main/java/com/example/kkkfishing1/ui/FishingApp.kt`

**Checkpoint**: All 3 user stories (`US1`, `US2`, `US3`) are independently functional and integrated

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: 전체 문자열·접근성 점검, 빌드·단위 테스트·에뮬레이터 검증, 보안 규칙 검증, Git 저장점

- [X] T036 [P] Write Compose UI automated test (`HomeAndSosUiTest`: verifies top free-promo banner, 12 menus, 3-tap SOS opening `긴급구조 안내`, cancel reset, and tab navigation) in `app/src/androidTest/java/com/example/kkkfishing1/HomeAndSosUiTest.kt`
- [X] T037 Audit all Composables under `app/src/main/java/com/example/kkkfishing1/ui/` to confirm zero hardcoded user-facing strings (100% `stringResource()`) and clean layout under large system font scaling
- [X] T038 Run `.\gradlew.bat testDebugUnitTest`, `.\gradlew.bat compileDebugAndroidTestKotlin`, and `.\gradlew.bat assembleDebug` from `D:\Dev\kkkFishing1` and fix any compilation or test failures
- [ ] T039 Execute `specs/001-auth-home-sos/quickstart.md` E2E validation checklist on `Medium_Phone_API_37.0` emulator (plus lower API 26–29 milestone check SHOULD, and verify `contracts/firestore-schema.md` 4 Security Rules scenarios via Firebase Console Rules Playground or Local Emulator Suite)
- [X] T040 Create clean Git checkpoint commit(s) after confirming `app/google-services.json` is ignored by `git status`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — starts immediately (`T001`–`T005`)
- **Foundational (Phase 2)**: Depends on Phase 1 completion — blocks all user stories (`T006`–`T011`)
- **User Story 1 (Phase 3, P1)**: Depends on Phase 2 — delivers standalone runnable Home + Navigation MVP (`T012`–`T017`)
- **User Story 2 (Phase 4, P1)**: Depends on Phase 2 (and integrates with `HomeScreen`/`FishingApp` in `T024` after `T015`/`T016`) (`T018`–`T024`)
- **User Story 3 (Phase 5, P2)**: Depends on Phase 2 (and wires auth routes into `FishingApp` in `T035` after `T016`) (`T025`–`T035`)
- **Polish (Phase 6)**: Depends on completion of all desired user stories (`T036`–`T039`)

### Parallel Opportunities

- **Phase 2**: `T006`, `T007`, `T008`, `T009`, `T010` touch separate files and can run in parallel before `T011`.
- **Phase 3 (US1)**: `T012`, `T013`, `T014` can run in parallel before `T015` → `T016` → `T017`.
- **Phase 4 (US2)**: `T018`, `T019`, `T020`, `T021` can run in parallel before `T022` → `T023` → `T024`.
- **Phase 5 (US3)**: `T025`, `T026`, `T027`, `T028`, `T029` can run in parallel; then `T030` → `T031`; then `T032`, `T033`, `T034` can run in parallel before `T035`.

---

## Parallel Example: User Story 2

```text
# Parallel batch 1 (domain logic, platform helpers, unit tests):
Task T018: app/src/test/java/com/example/kkkfishing1/domain/SosTapControllerTest.kt
Task T019: app/src/main/java/com/example/kkkfishing1/domain/SosTapController.kt
Task T020: app/src/main/java/com/example/kkkfishing1/platform/EmergencyActions.kt
Task T021: app/src/main/java/com/example/kkkfishing1/platform/GpsLocationProvider.kt

# Sequential integration:
Task T022 -> Task T023 -> Task T024
```

---

## Implementation Strategy

### MVP First (User Story 1 → User Story 2 → User Story 3)

1. Complete **Phase 1 (Setup)** + **Phase 2 (Foundational)** → project compiles with all dependencies and theme/strings ready.
2. Complete **Phase 3 (US1)** → **Checkpoint 1**: run app on emulator and verify full `낚시인` Home + 5 tabs + Coming Soon screens.
3. Complete **Phase 4 (US2)** → **Checkpoint 2**: run `SosTapControllerTest` and verify `SOS 3회` + `긴급구조 안내` dialog (GPS, Hearod, 122, 119).
4. Complete **Phase 5 (US3)** → **Checkpoint 3**: run `AuthValidatorTest` + `AuthViewModelTest`, author `firestore.rules` via `firestore-rules-author`, connect `app/google-services.json`, and verify Email + Google Sign-In.
5. Complete **Phase 6 (Polish)** → full `assembleDebug`, `testDebugUnitTest`, E2E & Security Rules validation, Git commit.
