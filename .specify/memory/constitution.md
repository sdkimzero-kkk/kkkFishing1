# kkkFishing1 Constitution

## Core Principles

### I. Spec-First & Vertical Slices (명세 우선 및 작은 수직 단위 구현)
모든 기능 개발은 코드 작성 전에 Spec Kit 표준 워크플로우(`constitution` → `specify` → `[clarify]` → `plan` → `tasks` → `analyze` → `implement`)를 따라야 하며, 구현(`implement`) 전 반드시 `analyze` 단계로 명세·설계·작업 목록이 서로 및 본 Constitution과 일치하는지 검증해야 한다(MUST). 한 번에 전체 앱을 구현하지 않으며, 독립적으로 실행하고 검증할 수 있는 최소 수직 기능 단위(MVP 우선)로 점진적으로 구현해야 한다(MUST).
*근거*: AI 기반 개발에서 요구사항 누락과 설계 일탈을 방지하고, 매 단계마다 실제로 동작하는 앱 상태를 유지한다.

### II. Modern Android Architecture (Jetpack Compose & 단방향 데이터 흐름)
모든 사용자 화면은 XML 레이아웃이 아닌 **Jetpack Compose (Material 3)**로 작성해야 한다(MUST). Composable UI 함수에 비즈니스 로직이나 Firebase SDK 직접 호출을 두지 않으며, `UI (Compose) → ViewModel (StateFlow) → Repository (Data/Firebase)` 구조의 단방향 데이터 흐름(UDF)과 MVVM 패턴을 준수해야 한다(MUST). 의존성 주입(DI)은 **수동 의존성 주입(`AppContainer` 및 `ViewModelProvider.Factory`)**을 표준으로 사용하며, 본 헌법 개정 없이 Hilt·Koin 등 외부 DI 프레임워크를 임의로 도입하지 않는다(MUST NOT).
*근거*: 화면·상태·데이터 계층의 책임을 명확히 분리하고, 최신 AGP/Kotlin 환경에서 불필요한 애노테이션 프로세서 충돌 없이 단순하고 예측 가능한 구조를 유지한다.

### III. Firebase-First Backend & Security by Default (Firebase 백엔드 및 기본 보안)
회원가입 및 인증은 **Firebase Authentication**, 구조화된 데이터 저장은 **Cloud Firestore**, 사진 등 미디어 저장은 **Cloud Storage for Firebase**를 표준 백엔드로 사용해야 한다(MUST). 모든 Firestore 및 Cloud Storage for Firebase 데이터 접근은 클라이언트 검증에만 의존하지 않고 최소 권한 원칙을 따르는 **Firebase Security Rules**로 보호해야 하며(MUST), 인증되지 않은 사용자의 타인 데이터 읽기·수정·삭제를 허용하지 않는다(MUST NOT). 비밀 키, 서비스 계정 인증 파일, 그리고 **`app/google-services.json`**은 모두 `.gitignore`에 등록해 Git에 커밋하지 않고 로컬 환경에서만 관리한다(MUST NOT).
*근거*: 별도 서버 구축 없이 안전한 클라우드 백엔드를 운영하면서, 저장소 공개 시 설정·인증 파일 노출 및 무단 접근·과금을 예방한다.

### IV. Simplicity & YAGNI (단순성 우선)
현재 명세에 포함되지 않은 과도한 추상화, 불필요한 멀티 모듈 분리, 검증되지 않은 서드파티 라이브러리를 미리 도입하지 않는다(MUST NOT). 모든 외부 의존성은 반드시 `gradle/libs.versions.toml` (Version Catalog)을 통해 선언하며, 새 라이브러리 추가 시 `plan.md`에 도입 사유를 명시해야 한다(MUST).
*근거*: 프로젝트 복잡도를 낮춰 빌드 속도와 AI 코드 생성 정확도를 일관되게 유지한다.

### V. Verification & Git Checkpoints (실행 검증 및 Git 저장점)
각 구현 작업(Task)은 최소한 Gradle 디버그 빌드(`assembleDebug`) 성공과 기본 에뮬레이터(`Medium_Phone_API_37.0`) 또는 실제 기기에서의 정상 동작 확인을 통과해야 완료로 인정한다(MUST). `minSdk 26` 하위 호환성을 보장하기 위해 주요 기능 마일스톤 및 릴리스 전에는 낮은 API 레벨(API 26~29) 에뮬레이터 또는 실제 기기에서도 동작을 확인해야 한다(SHOULD). 입력 검증 및 ViewModel 상태 로직 등 핵심 비즈니스 규칙에는 JUnit 단위 테스트를 작성한다(SHOULD). 정상 동작이 확인된 작업 단위가 끝날 때마다 Git 커밋으로 저장점을 남겨야 한다(MUST).
*근거*: 기능 추가 중 오류가 발생하더라도 직전 정상 상태로 즉시 복구할 수 있고, 최신 API 전용 동작으로 인한 구형 기기 크래시를 예방한다.

## Technology Stack & Security Constraints

* **Target Platform**: Android (`minSdk = 26` / Android 8.0 Oreo, `compileSdk = 37`, `targetSdk = 37`)
* **Language & Build**: Kotlin `2.2.10`, Android Gradle Plugin `9.5.3`, Kotlin DSL (`build.gradle.kts`), Version Catalog (`gradle/libs.versions.toml`), Java 11 compile target
* **UI Framework**: Jetpack Compose (Compose BOM `2026.02.01`), Material 3
* **Dependency Injection**: 수동 의존성 주입 (`AppContainer` + `ViewModelProvider.Factory`)
* **Backend**: Firebase Android BoM으로 버전을 통합 관리하며 Authentication, Cloud Firestore, Cloud Storage for Firebase 메인 모듈을 사용한다. 폐지된 Firebase `-ktx` 모듈(예: `firebase-auth-ktx`, `firebase-firestore-ktx`, `firebase-storage-ktx`)은 사용하지 않는다(MUST NOT).
* **Localization**: 기본 UI 언어는 한국어(`ko`)로 작성한다. 모든 사용자 표시 화면 텍스트는 `app/src/main/res/values/strings.xml`에 정의하고 `stringResource()`로 참조해야 하며, Composable에 문자열을 직접 하드코딩하지 않는다(MUST NOT).
* **Release Readiness**: 초기 개발 단계의 `applicationId`(`com.example.kkkfishing1`)는 프로토타입 및 개발 용도로 사용하며, Google Play 스토어 배포 전에 반드시 고유한 패키지명으로 변경해야 한다(MUST).

## Development Workflow & Quality Gates

1. **표준 개발 사이클**: `constitution` → `specify` → `[clarify]` → `plan` → `tasks` → `analyze` → `implement` 순서를 따른다.
2. **작업 완료 품질 게이트 (Quality Gates)**:
   * `.\gradlew.bat assembleDebug` 빌드 오류 0건
   * 기본 에뮬레이터(`Medium_Phone_API_37.0`) 또는 실제 기기에서 핵심 사용자 흐름 수동 확인 및 Logcat 런타임 크래시 없음 확인 (주요 마일스톤/릴리스 전 API 26~29 하위 호환성 확인 SHOULD)
   * Firebase Security Rules 변경 시 **Firebase 콘솔 규칙 시뮬레이터(Rules Playground)** 또는 **Firebase Local Emulator Suite**로 비인증 사용자 및 타인 데이터 접근이 거부되는지 검증한다(MUST)
   * 검증 완료 후 의미 있는 커밋 메시지로 Git 커밋 생성

## Governance

본 Constitution은 `kkkFishing1` 프로젝트의 모든 명세, 설계, 코드 리뷰 판단에서 최상위 우선순위를 가진다. 모든 `plan.md`, `tasks.md`, 구현 작업은 `analyze` 단계와 코드 리뷰에서 본 문서의 핵심 원칙 준수 여부를 검증해야 한다(MUST).

* **개정 절차**: 원칙의 추가·수정·삭제는 `/speckit-constitution` 절차를 통해 문서와 버전을 함께 갱신하고, 변경 내용과 근거를 명시해야 한다(MUST).
* **버전 정책 (Semantic Versioning)**:
  * `MAJOR`: 기존 핵심 원칙 삭제 또는 하위 호환되지 않는 아키텍처·거버넌스 재정의
  * `MINOR`: 새 원칙·섹션 추가 또는 기존 가이드의 실질적 확장
  * `PATCH`: 문구 명확화, 오타 수정 등 의미 변화 없는 다듬기
* **예외 처리**: 불가피하게 원칙의 예외가 필요한 경우 `plan.md`에 구체적 사유와 대안 검토 내역을 기록하고 사용자 승인을 받아야 한다(MUST).

**Version**: 1.1.0 | **Ratified**: 2026-12-18 | **Last Amended**: 2026-12-18
