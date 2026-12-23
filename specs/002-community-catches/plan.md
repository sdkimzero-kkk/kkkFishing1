# Implementation Plan: 수다방 커뮤니티, 조황 사진, 어종 태그 및 환경정화 이벤트

**Branch**: `002-community-catches` | **Date**: 2026-12-22 | **Spec**: [spec.md](./spec.md)

**Note**: This plan adheres strictly to `.specify/memory/constitution.md` (v1.1.0) and extends `001-auth-home-sos` without breaking existing Home, SOS, or Auth flows.

## Summary

`낚시인` 앱의 2차 수직 슬라이스(`002`)로 **수다방 커뮤니티(월간 환경정화·좋은 포인트 이벤트 포함)**, **조황 사진(사진 EXIF 위치 자동 추출 → 대략적 지역/권역 자동 입력, 미포함 시 권역+장소명 수동 입력)**, **방파제 어종 태그 필터**, **홈 화면 `최근 조황·소식` 실데이터 연동**, 그리고 **나의 조행기(내 글 모아보기)**를 구현한다. 데이터는 Cloud Firestore(`posts/{postId}` 및 `posts/{postId}/comments/{commentId}`)에 저장하고, 사진(최대 3장, 긴 변 1,600px / 2MB 이하 압축·EXIF 정밀 좌표 제거)은 **Cloud Storage for Firebase**에 업로드한다.

## Technical Context

**Language/Version**: Kotlin `2.2.10` (Java 11 compile target), Android Gradle Plugin `9.5.3`, Kotlin DSL + Version Catalog (`gradle/libs.versions.toml`)

**Primary Dependencies** *(신규 추가 항목은 `libs.versions.toml` 선언 및 사유 명시)*:
- **기존**: Compose BOM (`2026.02.01`), Material 3, Navigation Compose (`2.9.0`), Lifecycle Compose (`2.9.0`), Firebase BoM (`34.7.0`), `firebase-auth`, `firebase-firestore`
- **신규 추가**:
  - `com.google.firebase:firebase-storage` (Firebase BoM 관리, `-ktx` 금지): 조황 사진 및 수다방 첨부 사진 업로드·삭제
  - `io.coil-kt.coil3:coil-compose` (`3.1.0`) & `io.coil-kt.coil3:coil-network-okhttp` (`3.1.0`): Compose에서 원격 Firebase Storage 사진 및 로컬 Photo Picker 미리보기 로딩
  - `androidx.exifinterface:exifinterface` (`1.4.2`): 사용자가 선택한 사진의 EXIF GPS 좌표 추출

**Storage**: Cloud Firestore (`posts`, `posts/{postId}/comments`) + Cloud Storage for Firebase (`posts/{uid}/{postId}/{fileName}.jpg`)

**Testing**: JUnit 4 (`testImplementation`) — `PostValidatorTest` (수다방/조황 사진/댓글 입력 검증), `SeaRegionClassifierTest` (한국 해역 좌표 → 동해/서해/남해/제주 분류 및 주소 정제), `CommunityViewModelTest` (목록 필터, 홈 최근 소식, 작성·댓글·삭제 상태 전이) + Compose UI 테스트 + `.\gradlew.bat assembleDebug` + Firestore/Storage Security Rules 검증

**Target Platform**: Android (`minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`), 한국어(`ko`)

**Project Type**: Android single-module mobile app (`app`)

**Performance Goals**: 홈 최근 조황 비동기 로딩(홈 진입 블로킹 없음), 사진 압축 백그라운드(`Dispatchers.IO`) 처리, 목록 60fps 스크롤

**Constraints**:
- Composable 내 사용자 표시 문자열 하드코딩 금지 (`strings.xml` + `stringResource()`)
- Firebase `-ktx` 모듈 금지 (`firebase-storage` 메인 모듈 사용)
- 수동 DI (`AppContainer` + `ViewModelProvider.Factory`) 유지
- 업로드 JPEG에서 EXIF 정밀 GPS 좌표 자동 제거(프라이버시 보호)
- `firestore.rules` 변경은 `firestore-rules-author` 전문 에이전트에 위임

**Scale/Scope**: 2차 MVP (`002-community-catches`) — 4개 신규 화면(`ChatFeedScreen`, `CatchPhotoFeedScreen`, `PostDetailScreen`, `PostComposerScreen`) + `MyLogScreen` + 홈 `최근 조황·소식` 실데이터 연동 + `firestore.rules` 확장 + `storage.rules` 신규 작성

## Constitution Check

| Constitution Rule (v1.1.0) | Status | Verification |
| --- | --- | --- |
| **I. Spec-First & Vertical Slices** | **PASS** | `002/spec.md` 16/16 통과 후 `plan → tasks → analyze → implement` 준수 |
| **II. Modern Android Architecture** | **PASS** | Compose M3 + `UI → ViewModel(StateFlow) → Repository`, `AppContainer` 수동 DI 유지 |
| **III. Firebase-First & Security by Default** | **PASS** | Cloud Firestore + Cloud Storage for Firebase 사용, `firestore.rules`(`firestore-rules-author`) + `storage.rules` 작성 및 검증 |
| **IV. Simplicity & YAGNI** | **PASS** | 단일 모듈 유지, 신규 3종 라이브러리(`firebase-storage`, `coil3`, `exifinterface`) 사유 명시, 복합 인덱스 불필요 쿼리 |
| **V. Verification & Git Checkpoints** | **PASS** | JVM 단위 테스트 3종 추가, `assembleDebug`·에뮬레이터 검증·Git 커밋 포함 |
| **Tech Stack: No `-ktx` & `strings.xml` 의무화** | **PASS** | `firebase-storage` 메인 모듈, 모든 문자열 `strings.xml` 관리 |

**Post-Design Gate Result**: ALL PASS

## Project Structure

### Documentation (this feature)

```text
specs/002-community-catches/
├── spec.md
├── research.md
├── data-model.md
├── plan.md
├── quickstart.md
├── contracts/
│   ├── firestore-and-storage.md
│   └── navigation-002.md
├── checklists/
│   └── requirements.md
└── tasks.md                       # 다음 단계(/speckit-tasks)에서 생성
```

### Source Code Additions / Updates (repository root)

```text
D:\Dev\kkkFishing1/
├── firestore.rules                                    # users + posts + comments 보안 규칙 (firestore-rules-author)
├── storage.rules                                      # Cloud Storage posts/{uid}/{postId}/{file} 보안 규칙
├── gradle/libs.versions.toml                          # firebase-storage, coil3, exifinterface 추가
└── app/
    ├── build.gradle.kts                               # 신규 3종 의존성 연결
    └── src/
        ├── main/
        │   ├── res/values/strings.xml                 # 002 커뮤니티/조황/이벤트/오류 문자열 추가
        │   └── java/com/example/kkkfishing1/
        │       ├── di/AppContainer.kt                 # CommunityRepository, PhotoMetadataExtractor, PhotoCompressor 등록
        │       ├── data/
        │       │   ├── model/
        │       │   │   ├── CommunityEnums.kt          # BoardType, PostCategory, SeaRegion, FishSpecies
        │       │   │   └── CommunityPost.kt           # CommunityPost, PostComment
        │       │   └── repository/
        │       │       ├── CommunityRepository.kt     # 커뮤니티 CRUD + 사진 업로드 인터페이스
        │       │       └── FirebaseCommunityRepository.kt # Firestore + Cloud Storage 구현체
        │       ├── domain/
        │       │   ├── PostValidator.kt               # 순수 Kotlin 글/조황/댓글 입력 검증기
        │       │   └── SeaRegionClassifier.kt         # 순수 Kotlin 좌표→권역 분류 및 주소 정제
        │       ├── platform/
        │       │   ├── PhotoCompressor.kt             # Bitmap 리사이즈(<=1600px)·JPEG 압축(EXIF 제거)
        │       │   └── PhotoLocationExtractor.kt      # ExifInterface + Geocoder 대략적 지역 추출
        │       └── ui/
        │           ├── FishingApp.kt                  # 002 라우트 및 홈 최근 조황 연결
        │           ├── navigation/AppRoute.kt         # catch_photos, my_log, post/detail, post/compose 추가
        │           ├── navigation/HomeMenuCatalog.kt  # 수다방·조황 사진·환경정화·나의 조행기 활성화
        │           ├── home/HomeScreen.kt             # 최근 조황·소식 최대 5건 카드 + 상세 이동 연결
        │           └── community/
        │               ├── CommunityViewModel.kt      # 피드·상세·작성·나의 조행기 상태 관리
        │               ├── ChatFeedScreen.kt          # 수다방 (월간 이벤트 배너 + 카테고리 필터 + 글 목록)
        │               ├── CatchPhotoFeedScreen.kt    # 조황 사진 (어종 필터 + 사진 카드 목록)
        │               ├── MyLogScreen.kt             # 나의 조행기 (내 글 모아보기)
        │               ├── PostDetailScreen.kt        # 상세 보기 + 사진 + 댓글 + 본인 삭제
        │               ├── PostComposerScreen.kt      # 글쓰기/조황 사진 올리기 (Photo Picker + EXIF 자동 위치)
        │               └── CommunityComponents.kt     # 공용 카드·어종 칩·로그인 안내 다이얼로그
        └── test/java/com/example/kkkfishing1/
            ├── domain/
            │   ├── PostValidatorTest.kt               # 제목/본문/장소/사진/댓글 검증 단위 테스트
            │   └── SeaRegionClassifierTest.kt         # 동해/서해/남해/제주 분류 및 주소 정제 테스트
            └── ui/community/
                └── CommunityViewModelTest.kt          # FakeRepository 기반 목록·필터·작성·댓글·삭제 테스트
```

## Complexity Tracking

> Constitution Check 위반 항목 없음 — 예외 승인 불필요.
