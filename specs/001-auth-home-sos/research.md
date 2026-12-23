# Phase 0 Research: 낚시인 홈 화면, SOS 긴급 안내 및 회원 인증

**Feature**: `001-auth-home-sos`  
**Date**: 2026-12-19

## 1. Firebase Android SDK 및 의존성 관리

- **Decision**: Firebase Android BoM(`com.google.firebase:firebase-bom:35.3.0`)과 `com.google.gms.google-services` 플러그인(`4.6.0`)을 `gradle/libs.versions.toml`에 선언하고, `firebase-auth`, `firebase-firestore` 메인 모듈을 사용한다. 폐지된 `-ktx` 모듈은 사용하지 않는다.
- **Rationale**: Constitution v1.1.0의 원칙 III·IV 및 기술 스택 제약을 준수하며, BoM을 통해 Firebase 라이브러리 간 버전 충돌을 원천 차단한다. 최신 메인 모듈은 Kotlin 확장 API(`Firebase.auth`, `Firebase.firestore`)를 기본 포함한다.
- **Alternatives considered**:
  - 구형 `firebase-auth-ktx` / `firebase-firestore-ktx` 모듈: Firebase BoM 최신 버전에서 제거되었고 Constitution 위반이므로 기각.
  - 개별 라이브러리 버전 수동 지정: 호환성 오류 위험이 높아 기각.

## 2. Google 간편 로그인 (Credential Manager + Firebase Auth)

- **Decision**: AndroidX Credential Manager(`androidx.credentials:credentials`, `androidx.credentials:credentials-play-services-auth`)와 Google ID 라이브러리(`com.google.android.libraries.identity.googleid:googleid`)를 사용해 Google ID 토큰을 획득한 뒤 `GoogleAuthProvider.getCredential(idToken, null)`로 Firebase Authentication에 연동한다.
- **Rationale**: 기존 `play-services-auth`의 `GoogleSignInClient`는 폐지(deprecated)되었으며, Credential Manager가 `minSdk 26` 이상에서 구글 공식 표준이다. `GetGoogleIdOption.Builder().setServerClientId(getString(R.string.default_web_client_id)).setFilterByAuthorizedAccounts(false)` 구성으로 신규·기존 사용자 모두 일관된 계정 선택 경험을 제공한다.
- **Alternatives considered**:
  - 레거시 `GoogleSignInClient`: 공식 폐지 예정이므로 기각.
  - FirebaseUI Auth: Material 3 커스텀 Compose 화면과 스타일 일관성이 떨어져 기각.
- **Setup Prerequisites**: Firebase Console에서 Authentication(Email/Password + Google) 활성화, 디버그 키스토어 SHA-1/SHA-256 지문 등록 후 최신 `app/google-services.json` 로컬 배치(`.gitignore` 제외).

## 3. 해로드(바다해) 앱 실행 및 미설치 시 스토어 이동

- **Decision**: 해양수산부 공식 **해로드(Hearod)** 패키지명 `kr.co.avad.marineinfo`를 대상으로 `PackageManager.getLaunchIntentForPackage("kr.co.avad.marineinfo")` 실행을 시도하고, 미설치(`null`) 시 `market://details?id=kr.co.avad.marineinfo` (실패 시 웹 URL `https://play.google.com/store/apps/details?id=kr.co.avad.marineinfo`)로 이동한다. `AndroidManifest.xml`에 `<queries><package android:name="kr.co.avad.marineinfo" /></queries>`를 반드시 선언한다.
- **Rationale**: Android 11(API 30) 이상에서는 패키지 가시성 제한 때문에 `<queries>` 선언 없이 `getLaunchIntentForPackage`를 호출하면 앱이 설치되어 있어도 `null`을 반환한다. `targetSdk = 37` 환경에서 안정적인 해로드 실행을 보장한다.
- **Alternatives considered**:
  - 공공데이터포털 자동 구조신고 API 직접 호출: 민간 앱용 자동 신고 Open API가 존재하지 않아 불가능(조회용 관서 데이터만 제공).
  - 해로드 실행 실패 시 안내 메시지만 표시: 긴급 상황 또는 초기 설치 시 사용자 이탈이 커 스토어 폴백 채택.

## 4. 긴급 전화 연결 (`122`, `119`) 및 GPS 좌표 조회

- **Decision**:
  - 전화 연결: `Intent(Intent.ACTION_DIAL, Uri.parse("tel:122"))` 및 `tel:119`를 사용하여 다이얼 화면만 열고 자동 발신하지 않는다. `ActivityNotFoundException` 발생 시 안전하게 번호 안내 메시지로 대체한다.
  - GPS 좌표 조회: `com.google.android.gms:play-services-location`의 `FusedLocationProviderClient`를 사용하여 사용자가 `내 GPS 좌표 확인` 버튼을 눌렀을 때만 런타임 위치 권한(`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`)을 요청하고 `getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY)`로 현재 위도·경도를 조회한다(실패 시 `lastLocation` 폴백).
- **Rationale**: `ACTION_DIAL`은 민감 권한(`CALL_PHONE`) 없이 동작하며 오작동 자동 발신을 예방한다. 런타임 위치 권한을 앱 첫 실행이 아닌 SOS 버튼 클릭 시점에만 요청하여 불필요한 권한 거부율을 낮춘다.
- **Alternatives considered**:
  - `Intent.ACTION_CALL`: `CALL_PHONE` 위험 권한과 오발신 위험이 있어 기각.
  - `LocationManager` 직접 사용: 실내·해안가에서 첫 fix 지연과 기기별 편차가 커 `FusedLocationProviderClient` 채택.

## 5. 화면 내비게이션 및 의존성 주입 (DI)

- **Decision**:
  - 내비게이션: `androidx.navigation:navigation-compose`로 하단 5탭(`홈`, `지도`, `수다방`, `즐겨찾기`, `내 정보`)과 서브 화면(`준비 중 안내`, `이메일 로그인`, `이메일 회원가입`, `비밀번호 재설정`)을 관리한다.
  - DI: Constitution 원칙 II에 따라 `Application` 서브클래스(`FishingApplication`)가 보유하는 `AppContainer`와 각 ViewModel의 `ViewModelProvider.Factory`로 수동 주입한다.
  - UI 아이콘: `androidx.compose.material:material-icons-extended`를 사용해 12개 낚시 메뉴 및 하단 탭 아이콘을 벡터로 일관되게 구성한다.
- **Rationale**: 1차 MVP에서 최소한의 검증된 공식 라이브러리만 도입하면서 2~4차 화면 확장에 바로 대응할 수 있다. Hilt/KSP 없이 AGP 9.5.3·Kotlin 2.2.10 빌드 안정성을 극대화한다.
- **Alternatives considered**:
  - Jetpack Navigation 3 + Kotlin Serialization 플러그인: 추가 컴파일러 플러그인 설정이 필요해 1차 단순성 우선 원칙에 따라 보류.
  - Hilt DI: Constitution v1.1.0에서 수동 주입으로 고정되어 기각.

## 6. Firebase 설정 미완료 시 안전 동작 (개발·테스트 복원력)

- **Decision**: `app/google-services.json`이 아직 배치되지 않았거나 Firebase 초기화가 누락된 개발 초기 상태에서도 앱이 실행 직후 크래시하지 않도록 `FirebaseApp.getApps(context)` 확인 가드를 `AppContainer`에 두고, 미연동 상태에서는 `내 정보` 로그인 시도 시 명확한 한국어 안내("Firebase 설정 파일이 필요합니다")를 표시한다. 단, 정상 Firebase 연동 시 `FirebaseAuth` 및 `FirebaseFirestore`가 즉시 동작한다.
- **Rationale**: `google-services.json`을 Git에 커밋하지 않는 Constitution 원칙 III 하에서, 새 환경 체크아웃 또는 초기 UI 확인 단계에서도 홈 화면과 SOS 기능을 즉시 빌드·검증할 수 있다.
- **Alternatives considered**:
  - 미연동 시 크래시 허용: 개발자/초보자 초기 실행 경험이 나빠져 기각.
