# Implementation Plan: 낚시인 홈 화면, SOS 긴급 안내 및 회원 인증

**Branch**: `001-auth-home-sos` | **Date**: 2026-12-19 | **Spec**: [spec.md](./spec.md)

**Note**: This plan was generated via the Spec Kit `/speckit-plan` workflow and adheres strictly to `.specify/memory/constitution.md` (v1.1.0).

## Summary

`낚시인` 앱의 1차 수직 슬라이스(`001`)를 Jetpack Compose(Material 3) + MVVM + 수동 의존성 주입(`AppContainer`) + Firebase(Authentication, Cloud Firestore) 기반으로 구현한다. 비로그인 상태에서도 참고 화면 구조의 메인 홈(`평생 무료 · 선사 홍보 무료` 상단 노출, 3종 퀵 바, 12개 `낚시 메뉴`, `최근 조황·소식`, 푸터, 하단 5탭)과 3회 연속 터치 기반 `SOS 긴급구조 안내`(GPS 좌표 확인, 해로드 실행/스토어 이동, 122·119 다이얼)를 즉시 사용할 수 있으며, `내 정보` 탭에서 이메일/비밀번호 및 Google(Credential Manager) 회원가입·로그인·세션 유지·로그아웃을 제공한다.

## Technical Context

**Language/Version**: Kotlin `2.2.10` (Java 11 compile target), Android Gradle Plugin `9.5.3`, Kotlin DSL (`build.gradle.kts`) + Version Catalog (`gradle/libs.versions.toml`)

**Primary Dependencies** *(모두 `gradle/libs.versions.toml` 등록 및 도입 사유 명시)*:
- **기존**: `androidx.compose.bom` (`2026.02.01`), `material3`, `activity-compose`, `core-ktx`, `lifecycle-runtime-ktx`
- **추가 — UI/Navigation/State**:
  - `androidx.navigation:navigation-compose` (`2.9.0`): 하단 5탭 및 인증/준비 중 서브 화면 내비게이션과 백스택 상태 관리
  - `androidx.lifecycle:lifecycle-viewmodel-compose` & `lifecycle-runtime-compose` (`2.9.0`): MVVM ViewModel 및 `collectAsStateWithLifecycle()` 연동
  - `androidx.compose.material:material-icons-extended` (Compose BOM 관리): 12개 낚시 메뉴 및 하단 5탭 아이콘 제공
- **추가 — Firebase (BoM 통합, `-ktx` 모듈 금지)**:
  - Plugin `com.google.gms.google-services` (`4.6.0`) — `app/google-services.json` 존재 시에만 조건부 적용 (`if (file("google-services.json").exists())`)하여 미배치 환경에서도 로컬 빌드 성공 보장
  - `com.google.firebase:firebase-bom` (`35.3.0`)
  - `com.google.firebase:firebase-auth`: 이메일/비밀번호 및 Google 인증, 세션 유지
  - `com.google.firebase:firebase-firestore`: `users/{uid}` 사용자 프로필 저장·조회
- **추가 — Google Sign-In & GPS**:
  - `androidx.credentials:credentials` & `credentials-play-services-auth` (`1.5.0`), `com.google.android.libraries.identity.googleid:googleid` (`1.1.1`): 공식 Credential Manager 기반 Google 로그인
  - `com.google.android.gms:play-services-location` (`21.3.0`): `내 GPS 좌표 확인` 버튼 클릭 시 현재 위도·경도 조회
  - `org.jetbrains.kotlinx:kotlinx-coroutines-play-services` (`1.10.2`): Firebase/Location `Task.await()` 코루틴 연동

**Storage**: Cloud Firestore (`users/{uid}` 프로필 문서) + Firebase Auth 내부 로컬 영속 세션. (001 단계에서는 사진 업로드 없음 → Cloud Storage for Firebase는 002 단계에서 도입)

**Testing**: JUnit 4 (`testImplementation`) — 입력 검증기(`AuthValidator`, Google 표시 이름 2~15자 정규화 포함), SOS 3회 연속 터치 상태 머신(`SosTapController`), `AuthViewModel` 상태 전이 단위 테스트 + Compose UI 자동 테스트(`androidTest`: `HomeAndSosUiTest`) + `.\gradlew.bat assembleDebug` 빌드 검증 + 에뮬레이터(`Medium_Phone_API_37.0`, 마일스톤 전 API 26~29 권장) 수동 E2E 검증 + Firebase Security Rules 검증

**Target Platform**: Android (`minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`), 기본 UI 언어 한국어(`ko`)

**Project Type**: Android single-module mobile app (`app`)

**Performance Goals**: 콜드 스타트 직후 로그인 대기 없이 홈 화면 즉시 표시, 60fps 스크롤, SOS 3회 연속 터치 후 `긴급구조 안내` 다이얼로그 즉각 표시, GPS 좌표 요청 응답 5초 이내(실외 기준)

**Constraints**:
- Composable 내 사용자 표시 문자열 하드코딩 금지 (`res/values/strings.xml` + `stringResource()` 필수)
- `app/google-services.json` Git 커밋 금지 (`.gitignore` 등록 필수)
- Firebase `-ktx` 모듈 사용 금지
- 수동 DI (`AppContainer` + `ViewModelProvider.Factory`) 준수 — Hilt/Koin 미사용
- `AndroidManifest.xml`에 `<queries><package android:name="kr.co.avad.marineinfo" /></queries>` 선언 필수

**Scale/Scope**: 1차 MVP (`001-auth-home-sos`) — 1개 메인 홈, 1개 SOS 긴급구조 안내 다이얼로그, 1개 준비 중 공용 화면, 3개 인증/프로필 화면(`Profile`, `Login`, `SignUp` + 비밀번호 재설정 다이얼로그), 1개 Firestore 컬렉션(`users`)

## Constitution Check

*GATE: Checked pre-Phase 0 and re-checked post-Phase 1 design.*

| Constitution Rule (v1.1.0) | Status | Verification |
| --- | --- | --- |
| **I. Spec-First & Vertical Slices** (`constitution → specify → [clarify] → plan → tasks → analyze → implement`) | **PASS** | `spec.md` 16/16 검증 완료 후 `plan` 진행 중. 001 범위(홈/SOS/인증)로 수직 슬라이스 한정 |
| **II. Modern Android Architecture** (Compose Material 3, UDF/MVVM, 수동 DI, Hilt 금지) | **PASS** | `UI(Compose) → ViewModel(StateFlow) → Repository` 구조, `AppContainer` + `ViewModelProvider.Factory` 수동 DI 채택 |
| **III. Firebase-First & Security by Default** (Auth/Firestore, Rules 필수, `google-services.json` 커밋 금지) | **PASS** | `users/{uid}` 최소 권한 규칙 계약 정의(`contracts/firestore-schema.md`), 실제 `firestore.rules`는 `firestore-rules-author` 에이전트로 작성 예정, `.gitignore`에 `app/google-services.json` 추가 계획 포함 |
| **IV. Simplicity & YAGNI** (단일 모듈, `libs.versions.toml` 관리, 도입 사유 명시) | **PASS** | 단일 `app` 모듈 유지, 모든 추가 의존성을 위 Technical Context에 사유와 함께 명시, Cloud Storage는 002로 연기 |
| **V. Verification & Git Checkpoints** (`assembleDebug`, 에뮬레이터 검증, JUnit 테스트, API 26~29 마일스톤 확인, Git 커밋) | **PASS** | 단위 테스트 대상(`AuthValidator`, `SosTapController`, `AuthViewModel`)과 `quickstart.md` E2E 검증 시나리오 설계 완료 |
| **Tech Stack: No `-ktx` Firebase modules** | **PASS** | `firebase-auth`, `firebase-firestore` 메인 모듈만 사용 |
| **Tech Stack: `strings.xml` + `stringResource()` 의무화** | **PASS** | 모든 화면 라벨·경고문·오류 메시지를 `res/values/strings.xml`로 집중 관리 |

**Post-Design Gate Result**: ALL PASS (위반 사항 없음)

## Project Structure

### Documentation (this feature)

```text
specs/001-auth-home-sos/
├── plan.md                        # 본 기술 설계서 (/speckit-plan)
├── research.md                    # Phase 0 기술 조사 결과
├── data-model.md                  # Firestore 스키마 및 도메인/상태 모델
├── quickstart.md                  # Firebase 설정·빌드·실행 검증 가이드
├── contracts/
│   ├── firestore-schema.md        # Firestore users/{uid} 및 Security Rules 계약
│   └── navigation-and-sos.md      # 화면 라우트 및 SOS 외부 Intent 계약
├── checklists/
│   └── requirements.md            # 명세 품질 체크리스트 (16/16 통과)
└── tasks.md                       # 다음 단계(/speckit-tasks)에서 생성
```

### Source Code (repository root)

```text
D:\Dev\kkkFishing1/
├── .gitignore                                         # app/google-services.json 제외 규칙 추가
├── firestore.rules                                    # users/{uid} 보안 규칙 (firestore-rules-author로 작성)
├── build.gradle.kts                                   # google-services 플러그인 선언
├── gradle/
│   └── libs.versions.toml                             # 모든 의존성 버전 카탈로그 관리
└── app/
    ├── build.gradle.kts                               # google-services 적용 및 의존성 연결
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml                    # 위치 권한, 해로드 <queries>, FishingApplication 등록
        │   ├── res/
        │   │   ├── drawable/                          # 홈 상단 바다 히어로 배경 이미지/그라데이션 리소스
        │   │   └── values/
        │   │       └── strings.xml                    # 모든 한국어 UI 문자열·경고문·오류 메시지
        │   └── java/com/example/kkkfishing1/
        │       ├── FishingApplication.kt              # AppContainer 보유 Application 클래스
        │       ├── MainActivity.kt                    # setContent { FishingApp(appContainer) }
        │       ├── di/
        │       │   └── AppContainer.kt                # 수동 DI 컨테이너 (AuthRepository, LocationHelper 등)
        │       ├── data/
        │       │   ├── model/
        │       │   │   ├── UserProfile.kt             # 회원 프로필 도메인 모델
        │       │   │   └── AuthProvider.kt            # EMAIL / GOOGLE 구분
        │       │   └── repository/
        │       │       ├── AuthRepository.kt          # 인증/프로필 인터페이스
        │       │       └── FirebaseAuthRepository.kt  # Firebase Auth + Firestore users/{uid} 구현체
        │       ├── domain/
        │       │   ├── AuthValidator.kt               # 순수 Kotlin 이메일/비밀번호/닉네임 검증기
        │       │   └── SosTapController.kt            # 순수 Kotlin 3초 내 3회 연속 터치 상태 머신
        │       ├── platform/
        │       │   ├── EmergencyActions.kt            # 해로드 실행/스토어 폴백, 122/119 ACTION_DIAL
        │       │   ├── GpsLocationProvider.kt         # FusedLocationProviderClient 위도·경도 조회
        │       │   └── GoogleSignInHelper.kt          # Credential Manager Google ID 토큰 획득
        │       └── ui/
        │           ├── FishingApp.kt                  # Scaffold + 하단 5탭 + NavHost + SOS 다이얼로그 호스트
        │           ├── navigation/
        │           │   ├── AppRoute.kt                # 하단 탭 및 서브 화면 라우트 상수
        │           │   └── HomeMenuCatalog.kt         # 3종 퀵 바 + 12개 낚시 메뉴 정의
        │           ├── home/
        │           │   ├── HomeScreen.kt              # 참고 화면 기반 메인 홈 (히어로, 배너, 퀵 바, 12메뉴, 최근 소식, 푸터)
        │           │   ├── HomeViewModel.kt           # SOS 연속 터치·GPS 상태 관리 ViewModel
        │           │   └── SosGuideDialog.kt          # 첨부 이미지 기반 '긴급구조 안내' 다이얼로그
        │           ├── auth/
        │           │   ├── AuthViewModel.kt           # 로그인/회원가입/Google 로그인/로그아웃/세션 상태 관리
        │           │   ├── ProfileScreen.kt           # '내 정보' 탭 (비로그인 안내 vs 로그인 프로필·로그아웃)
        │           │   ├── LoginScreen.kt             # 이메일 로그인 + Google로 계속하기 + 비밀번호 찾기
        │           │   └── SignUpScreen.kt            # 이메일 회원가입 + Google로 계속하기
        │           ├── common/
        │           │   └── ComingSoonScreen.kt        # 2~4차 예정 기능 공용 안내 화면
        │           └── theme/
        │               ├── Color.kt                   # 바다 네이비·딥틸·SOS 레드·웜크림 팔레트
        │               ├── Theme.kt                   # KkkFishing1Theme (Material 3)
        │               └── Type.kt                    # 가독성 중심 타이포그래피
        └── test/java/com/example/kkkfishing1/
            ├── domain/
            │   ├── AuthValidatorTest.kt               # 이메일/비밀번호/닉네임 경계값 단위 테스트
            │   └── SosTapControllerTest.kt            # 1~2회, 3초 타임아웃, 3회 트리거, 연타 중복 방지 테스트
            └── ui/auth/
                └── AuthViewModelTest.kt               # FakeAuthRepository 기반 로그인/가입/오류 상태 전이 테스트
```

**Structure Decision**: Constitution 원칙 IV(단순성 우선)에 따라 단일 `app` 모듈 구조를 유지하되, `di / data / domain / platform / ui` 계층으로 명확히 분리한다. 순수 Kotlin 로직(`AuthValidator`, `SosTapController`)과 `AuthRepository` 인터페이스를 분리함으로써 Android 기기 없이도 JVM JUnit 테스트가 즉시 실행되도록 설계했다.

## Complexity Tracking

> Constitution Check 위반 항목 없음 — 예외 승인 불필요.
