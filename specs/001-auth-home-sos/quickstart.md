# Quickstart & Validation Guide: `001-auth-home-sos`

**Feature**: 낚시인 홈 화면, SOS 긴급 안내 및 회원 인증  
**References**: [spec.md](./spec.md) | [data-model.md](./data-model.md) | [firestore-schema.md](./contracts/firestore-schema.md) | [navigation-and-sos.md](./contracts/navigation-and-sos.md)

## 1. Prerequisites (Firebase 최초 1회 설정)

1. **Firebase 프로젝트 생성 및 Android 앱 등록**
   - Firebase Console에서 프로젝트 생성 후 Android 앱 추가 (`package name`: `com.example.kkkfishing1`).
   - 디버그 SHA-1 지문 확인 (Google 로그인 필수):
     ```powershell
     cd D:\Dev\kkkFishing1
     .\gradlew.bat signingReport
     ```
   - 출력된 `Variant: debug`의 `SHA1`, `SHA-256` 값을 Firebase Console > 프로젝트 설정 > 내 앱(Android)에 등록.
2. **Authentication & Cloud Firestore 활성화**
   - Firebase Console > **Authentication > Sign-in method**에서 **이메일/비밀번호**와 **Google** 활성화.
   - Firebase Console > **Firestore Database** 생성 (리전: `asia-northeast3` 서울 권장).
3. **로컬 설정 파일 배치 (Git 커밋 금지)**
   - 최신 `google-services.json`을 다운로드해 `D:\Dev\kkkFishing1\app\google-services.json`에 복사.
   - `.gitignore`에 `app/google-services.json`이 포함되어 `git status`에 나타나지 않는지 확인.

## 2. Build & Unit Tests

```powershell
cd D:\Dev\kkkFishing1

# 1) JVM 단위 테스트 실행 (AuthValidator, SosTapController, AuthViewModel)
.\gradlew.bat testDebugUnitTest

# 2) 디버그 APK 빌드 확인
.\gradlew.bat assembleDebug
```

**Expected**: 모든 단위 테스트 PASS, `assembleDebug` 오류 0건.

## 3. Emulator / Device E2E Validation Checklist

Android Studio에서 `Medium_Phone_API_37.0` 에뮬레이터(또는 실제 기기)로 앱 실행 후 아래 시나리오를 순서대로 확인한다.

1. **홈 화면 & 상단 배너 (US1)**
   - 앱 실행 직후 로그인 강제 없이 홈 화면 진입 확인
   - 상단 히어로에 `낚시인`, `낚시인이 함께 만드는 바다`, **`평생 무료 · 선사 홍보 무료`**, **`SOS 3회`** 버튼 겹침 없이 노출 확인
   - 3종 퀵 바(`Windy`, `해양기상`, `물때 정보`), 12개 `낚시 메뉴`, `최근 조황·소식`, 하단 5탭 모두 클릭 시 크래시 없이 정상 화면 또는 준비 중 안내 표시 확인
2. **SOS 3회 연속 터치 & 긴급구조 안내 (US2)**
   - `SOS 3회` 1~2회 탭 시 남은 횟수 안내 확인, 3초 경과 후 카운트 초기화 확인
   - 3초 내 3회 연속 탭 시 **`긴급구조 안내`** 창 1개만 표시 확인
   - `내 GPS 좌표 확인` → 권한 허용 시 위도·경도 표시, 거부 시 안내 문구 표시 확인
   - `해로드 열기 (미설치 시 스토어)` → 해로드 설치 시 실행, 미설치 시 스토어 페이지 이동 확인
   - `해양경찰 122 전화 연결`, `소방 119 전화 연결` → 번호 입력된 다이얼 화면 이동(자동 통화 발신 안 됨) 확인
   - `취소` → 창 닫힘 및 카운트 초기화 확인
3. **이메일 & Google 인증 (US3)**
   - `내 정보` → 잘못된 이메일/짧은 비밀번호/불일치 입력 시 한국어 오류 안내 확인
   - 이메일 회원가입 → `내 정보`에 닉네임·이메일 표시 및 Firestore `users/{uid}` 문서 생성 확인
   - 앱 완전 종료 후 재실행 → 로그인 세션 자동 유지 확인
   - 로그아웃 → `Google로 계속하기` 로그인 → `내 정보` 프로필 표시 및 세션 유지 확인
4. **Firestore Security Rules 검증 (Constitution Quality Gate)**
   - `contracts/firestore-schema.md`의 4개 시나리오(비인증 거부, 타인 UID 거부, 본인 정상 생성·읽기 허용, 잘못된 필드/닉네임 거부)를 Firebase 콘솔 규칙 시뮬레이터 또는 로컬 에뮬레이터로 통과 확인.
