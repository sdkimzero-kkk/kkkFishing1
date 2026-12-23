# Quickstart & Validation Guide: `002-community-catches`

**Feature**: 수다방 커뮤니티, 조황 사진, 어종 태그 및 환경정화 이벤트  
**References**: [spec.md](./spec.md) | [data-model.md](./data-model.md) | [firestore-and-storage.md](./contracts/firestore-and-storage.md)

## 1. Prerequisites (Firebase 콘솔 Blaze & Storage 1회 설정)

1. **Firebase Blaze 요금제 업그레이드**:
   - Firebase 콘솔 왼쪽 하단 **`업그레이드`** → 기존 Google 결제 계정 연결 → 예산 알림(예: 월 1,000원/5,000원) 설정 권장.
2. **Cloud Storage for Firebase 활성화**:
   - 왼쪽 메뉴 **`데이터베이스 및 스토리지` > `Storage`** → **시작하기** → 프로덕션 모드 선택 → 버킷 위치 선택 *(무료 할당량 5GB 사용 시 미국 리전 `us-central1` 권장)*.
   - 상단 **규칙(Rules)** 탭에 `D:\Dev\kkkFishing1\storage.rules` 내용 붙여넣기 후 **게시(Publish)**.
3. **Cloud Firestore 보안 규칙 업데이트**:
   - 왼쪽 메뉴 **`데이터베이스 및 스토리지` > `Firestore Database` > `규칙(Rules)`** 탭에 업데이트된 `D:\Dev\kkkFishing1\firestore.rules` 전체 내용 붙여넣기 후 **게시(Publish)**.

## 2. Build & Automated Tests

```powershell
cd D:\Dev\kkkFishing1
.\gradlew.bat testDebugUnitTest compileDebugAndroidTestKotlin assembleDebug
```

**Expected**: 기존 001 테스트(18개) + 신규 002 테스트(`PostValidatorTest`, `SeaRegionClassifierTest`, `CommunityViewModelTest`) 전부 PASS, `assembleDebug` 성공.

## 3. Emulator / Device E2E Validation Checklist

1. **수다방 & 월간 환경정화 이벤트 (US1)**
   - 비로그인 상태에서 하단 `수다방` 탭 및 홈 `환경정화` 메뉴 진입 → 월간 이벤트 배너, 카테고리 필터, 목록 열람 확인; 글쓰기 버튼 탭 시 로그인 안내 확인.
   - 로그인 후 수다방 글 작성 → 목록 최상단 노출, 상세 보기, 댓글 작성, 본인 글/댓글 삭제 확인.
2. **조황 사진 & EXIF 자동 위치 추출 + 어종 필터 (US2)**
   - 홈 `조황 사진` 진입 → 위치 정보 있는 사진 선택 시 권역·대략적 장소명 자동 입력 및 수정 가능 확인.
   - 위치 정보 없는 사진 선택 시 수동 입력 안내 표시 및 장소 미입력 시 차단 확인.
   - 등록 후 어종 태그 필터(예: `감성돔`) 동작 확인.
3. **홈 `최근 조황·소식` 실데이터 & `나의 조행기` (US3, US4)**
   - 글 작성 후 홈 화면 하단 `최근 조황·소식`에 최신 글 카드(최대 5건) 노출 및 탭 시 상세 이동 확인.
   - 홈 `나의 조행기`에서 내가 쓴 글만 최신순 표시 확인.
4. **Security Rules 검증**
   - Firestore Rules Playground에서 비인증 글쓰기/삭제 **DENY**, 타인 글/댓글 삭제 **DENY**, 본인 정상 생성/삭제 **ALLOW** 검증.
   - Storage Rules에서 비인증/타인 경로 업로드 **DENY**, 2MB 초과 업로드 **DENY**, 본인 JPEG 업로드 **ALLOW** 검증.
