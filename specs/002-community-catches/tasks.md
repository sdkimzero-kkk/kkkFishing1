# Tasks: 수다방 커뮤니티, 조황 사진, 어종 태그 및 환경정화 이벤트

**Input**: Design documents from `/specs/002-community-catches/`
**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/firestore-and-storage.md`, `contracts/navigation-002.md`, `quickstart.md`

**Tests**: Constitution 원칙 V 및 `plan.md`에 따라 `PostValidatorTest`, `SeaRegionClassifierTest`, `CommunityViewModelTest` JVM 단위 테스트를 포함한다.

**Organization**: Tasks are grouped by user story (`US1`–`US4`) to enable independent implementation and testing.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (`[US1]`, `[US2]`, `[US3]`, `[US4]`)
- Include exact file paths in descriptions

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: 신규 의존성(`firebase-storage`, Coil 3, `exifinterface`), Cloud Storage 및 Firestore 보안 규칙 구성

- [X] T001 Declare `firebase-storage` (under existing Firebase BoM, no `-ktx`), `coil-compose` (`3.1.0`), `coil-network-okhttp` (`3.1.0`), and `androidx.exifinterface:exifinterface` (`1.4.2`) in `gradle/libs.versions.toml`
- [X] T002 Wire `firebase-storage`, `coil-compose`, `coil-network-okhttp`, and `androidx-exifinterface` dependencies in `app/build.gradle.kts`
- [X] T003 [P] Author Cloud Storage security rules (`posts/{userId}/{postId}/{fileName}` public read, owner-only JPEG <= 2MB write/delete) per `contracts/firestore-and-storage.md` in `storage.rules`
- [X] T004 [P] Extend `firestore.rules` (preserving `users/{userId}` and adding `posts/{postId}` and `posts/{postId}/comments/{commentId}` enforcing `data-model.md` `posts.postId`, `posts.boardType`, `posts.category`, `posts.authorUid`, `posts.authorNickname`, `posts.title`, `posts.content`, `posts.seaRegion`, `posts.locationName`, `posts.fishSpecies`, `posts.imageUrls`, `posts.imagePaths`, `posts.commentCount`, `posts.createdAt`, `comments.commentId`, `comments.postId`, `comments.authorUid`, `comments.authorNickname`, `comments.content`, `comments.createdAt`) by delegating to `firestore-rules-author` in `firestore.rules`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: 커뮤니티 공통 도메인 모델, 순수 검증/지역 분류 로직, 사진 압축·EXIF 추출기, Repository, 문자열 리소스, 라우트 및 DI 등록

**⚠️ CRITICAL**: No user story UI work can begin until this phase is complete

- [X] T005 [P] Add all Korean UI strings for chat feed, monthly eco-cleanup event banner, categories, sea regions, fish species tags, catch photo composer, EXIF auto-location hints, post detail, comments, my log, and errors in `app/src/main/res/values/strings.xml`
- [X] T006 [P] Define `BoardType`, `PostCategory`, `SeaRegion`, `FishSpecies`, `CommunityPost`, and `PostComment` models adhering to `data-model.md` (`posts.*`, `comments.*`) in `app/src/main/java/com/example/kkkfishing1/data/model/CommunityEnums.kt` and `app/src/main/java/com/example/kkkfishing1/data/model/CommunityPost.kt`
- [X] T007 [P] Write JVM unit tests for chat/catch-photo/comment validation rules in `app/src/test/java/com/example/kkkfishing1/domain/PostValidatorTest.kt`
- [X] T008 [P] Write JVM unit tests for Korean sea region classification and coarse address formatting in `app/src/test/java/com/example/kkkfishing1/domain/SeaRegionClassifierTest.kt`
- [X] T009 [P] Implement pure-Kotlin `PostValidator` enforcing `data-model.md` (`posts.title`, `posts.content`, `posts.seaRegion`, `posts.locationName`, `posts.fishSpecies`, `posts.imageUrls`, `comments.content`) in `app/src/main/java/com/example/kkkfishing1/domain/PostValidator.kt`
- [X] T010 [P] Implement pure-Kotlin `SeaRegionClassifier` (coordinate-to-region classification for East/West/South/Jeju/Other and coarse address sanitizer excluding street numbers) in `app/src/main/java/com/example/kkkfishing1/domain/SeaRegionClassifier.kt`
- [X] T011 [P] Implement `PhotoCompressor` (resize <= 1,600px long edge, JPEG compress <= 2MB, automatic EXIF strip) in `app/src/main/java/com/example/kkkfishing1/platform/PhotoCompressor.kt`
- [X] T012 [P] Implement `PhotoLocationExtractor` (reads EXIF GPS via `ExifInterface`, reverse-geocodes to coarse area + `SeaRegion`, returns null safely when absent) in `app/src/main/java/com/example/kkkfishing1/platform/PhotoLocationExtractor.kt`
- [X] T013 Define `CommunityRepository` interface and implement `FirebaseCommunityRepository` (Firestore `posts` & `comments` CRUD + Cloud Storage upload/delete + Firebase-unconfigured safety guard enforcing `data-model.md` `posts.*` and `comments.*`) in `app/src/main/java/com/example/kkkfishing1/data/repository/CommunityRepository.kt` and `app/src/main/java/com/example/kkkfishing1/data/repository/FirebaseCommunityRepository.kt`
- [X] T014 Write JVM unit tests for feed filtering, recent home posts, post/comment creation, deletion, and duplicate-submit guard using a fake repository in `app/src/test/java/com/example/kkkfishing1/ui/community/CommunityViewModelTest.kt`
- [X] T015 Implement `CommunityViewModel` (plus `ViewModelProvider.Factory`) exposing feed, detail, composer, and my-log states (`CommunityFeedUiState`, `PostDetailUiState`, `PostComposerUiState`) in `app/src/main/java/com/example/kkkfishing1/ui/community/CommunityViewModel.kt`
- [X] T016 Register `CommunityRepository`, `PhotoCompressor`, and `PhotoLocationExtractor` in `AppContainer` and add `002` route definitions (`catch_photos`, `my_log`, `post/detail/{postId}`, `post/compose/{boardType}`) per `contracts/navigation-002.md` in `app/src/main/java/com/example/kkkfishing1/di/AppContainer.kt`, `app/src/main/java/com/example/kkkfishing1/ui/navigation/AppRoute.kt`, and `app/src/main/java/com/example/kkkfishing1/ui/navigation/HomeMenuCatalog.kt`

**Checkpoint**: Foundation ready — all 002 screens can now be implemented

---

## Phase 3: User Story 1 - 수다방 실시간 조황·포인트 공유 및 월간 환경정화 이벤트 (Priority: P1) 🎯 MVP

**Goal**: 하단 `수다방` 탭, 홈 `수다방`·`수다방 바로가기`·`환경정화` 메뉴에서 월간 이벤트 공지 배너, 카테고리 필터, 게시글 목록·상세·댓글·본인 삭제 및 수다방 글쓰기를 완성한다.

**Independent Test**: 비로그인으로 수다방·환경정화 목록 및 상세 조회, 로그인 후 글 작성·댓글 작성·본인 글/댓글 삭제를 독립 검증한다.

- [X] T017 [P] [US1] Implement shared community UI components (post summary card, category/region/species chips, monthly eco-cleanup event banner, login-required dialog, delete confirm dialog; 100% `stringResource()`) in `app/src/main/java/com/example/kkkfishing1/ui/community/CommunityComponents.kt`
- [X] T018 [P] [US1] Implement `ChatFeedScreen` (monthly event banner, category filter chips, post list, FAB to compose with guest login prompt) in `app/src/main/java/com/example/kkkfishing1/ui/community/ChatFeedScreen.kt`
- [X] T019 [P] [US1] Implement `PostDetailScreen` (photo gallery via Coil 3, author/timestamp/region/location/species metadata, full body, comment list, comment input bar, owner-only delete buttons with confirmation) in `app/src/main/java/com/example/kkkfishing1/ui/community/PostDetailScreen.kt`
- [X] T020 [US1] Implement `PostComposerScreen` supporting both chat and catch-photo modes (category selector, Photo Picker up to 3 images, automatic EXIF location extraction with editable region/location fields and fallback hint, fish species multi-select up to 5, title/content validation, loading/error states) in `app/src/main/java/com/example/kkkfishing1/ui/community/PostComposerScreen.kt`

---

## Phase 4: User Story 2 - 조황 사진 등록(EXIF 자동 위치 / 수동 입력) 및 어종 태그 필터 (Priority: P1)

**Goal**: 홈 `조황 사진` 메뉴에서 사진 카드 목록, 9종 방파제 어종 태그 필터, EXIF 위치 자동 입력(미포함 시 수동 입력) 조황 사진 업로드를 완성한다.

**Independent Test**: `조황 사진` 목록 조회, 어종 필터링, 위치 포함/미포함 사진 선택 시 동작, 사진·장소 누락 차단, 상세 이동을 독립 검증한다.

- [X] T021 [P] [US2] Implement `CatchPhotoFeedScreen` (fish species filter chip row, photo-first catch cards showing image, region/location, species tags, author, timestamp, and upload FAB) in `app/src/main/java/com/example/kkkfishing1/ui/community/CatchPhotoFeedScreen.kt`

---

## Phase 5: User Story 3 & User Story 4 - 홈 `최근 조황·소식` 실데이터 & `나의 조행기` (Priority: P2 / P3)

**Goal**: 홈 화면 `최근 조황·소식`을 실제 최신 커뮤니티 글(최대 5건)로 연동하고, `나의 조행기`에서 본인 작성 글 모아보기를 완성한다.

**Independent Test**: 글 등록 후 홈 `최근 조황·소식` 최신 5건 표시 및 상세 이동, `나의 조행기` 로그인/비로그인 분기 표시를 독립 검증한다.

- [X] T022 [P] [US4] Implement `MyLogScreen` (guest login prompt vs signed-in user's own posts across chat and catch photos ordered newest-first) in `app/src/main/java/com/example/kkkfishing1/ui/community/MyLogScreen.kt`
- [X] T023 [US3] Update `HomeScreen` to render up to 5 live recent community post summary cards in `최근 조황·소식` (falling back to empty-state message when empty) with click-to-detail navigation in `app/src/main/java/com/example/kkkfishing1/ui/home/HomeScreen.kt`
- [X] T024 [US1] [US2] [US3] [US4] Wire `CommunityViewModel` and all `002` routes (`chat`, `catch_photos`, `my_log`, `post/detail/{postId}`, `post/compose/{boardType}`, home `환경정화` category jump, and home recent posts) in `app/src/main/java/com/example/kkkfishing1/ui/FishingApp.kt`

---

## Phase 6: Polish & Verification

**Purpose**: 문자열 하드코딩 감사, 빌드·단위 테스트·UI 테스트 검증, 보안 규칙 검증 및 Git 커밋

- [X] T025 Audit all new/updated Composables under `app/src/main/java/com/example/kkkfishing1/ui/` for zero hardcoded Korean strings (100% `stringResource()`)
- [X] T026 Run `.\gradlew.bat testDebugUnitTest`, `.\gradlew.bat compileDebugAndroidTestKotlin`, and `.\gradlew.bat assembleDebug` and fix any issues
- [ ] T027 Guide user through Firebase Blaze + Cloud Storage enablement, publishing `firestore.rules` and `storage.rules`, and executing `specs/002-community-catches/quickstart.md` E2E verification
- [X] T028 Create clean Git checkpoint commit(s) confirming `app/google-services.json` remains ignored
