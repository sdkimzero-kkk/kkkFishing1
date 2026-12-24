# Implementation Plan: `003-spots-and-promo`

## Architecture
- **Models** (`data/model/`):
  - `SpotModels.kt`: `CookingPolicy`, `RestroomGrade` (A/B/C/D/NONE), `SpotType` (BREAKWATER/NATIONAL_PARK/FISHING_POINT/BOAT_PORT), `FishingSpot`, `PaidCatchReport`, `YoutubePromo`
- **Local Data & Favorites** (`data/local/`):
  - `SpotCatalog.kt`: 전국 주요 방파제·국립공원·낚시 포인트·선상 출조항 기본 시드 데이터 (API 키/과금 없이 즉시 동작)
  - `FavoritesPreferences.kt`: `SharedPreferences` 기반 즐겨찾기 ID 저장소
- **Domain Pure Logic** (`domain/`):
  - `YoutubeUrlParser.kt`: YouTube URL 검증(HTTPS, 허용 호스트), Video ID 추출, 썸네일 URL 생성 (`https://img.youtube.com/vi/{id}/hqdefault.jpg`)
  - `PaidCatchValidator.kt`: 유료 낚시터 조황 입력 검증
- **Repository** (`data/repository/`):
  - `PromoRepository.kt` & `FirebasePromoRepository.kt`: `paid_catches`, `youtube_promos` Firestore CRUD (미설정 시 안전 폴백)
- **Platform** (`platform/`):
  - `ExternalLinkActions.kt`: YouTube 외부 열기, `geo:` 외부 지도 앱 열기
- **ViewModel** (`ui/spots/`):
  - `SpotsPromoViewModel.kt`: 포인트 필터, 즐겨찾기, 유료 낚시터 조황, 유튜브 홍보 상태 관리 (`StateFlow`)
- **UI Screens** (`ui/spots/`):
  - `SpotsListScreen.kt` (방파제/국립공원/낚시 포인트/선상 낚시 공용 + 필터)
  - `SpotDetailScreen.kt` (취사·화장실 A~D등급·어종·즐겨찾기·지도 열기)
  - `MapHubScreen.kt` (하단 `지도` 탭)
  - `FavoritesScreen.kt` (하단 `즐겨찾기` 탭)
  - `PaidFishingScreen.kt` (무료/사장님 참여 배너 + 조황 목록 + 등록 다이얼로그)
  - `YoutubePromoScreen.kt` (썸네일 전용 2열 그리드 + 등록 다이얼로그)
- **Security Rules** (`firestore.rules`):
  - `paid_catches/{reportId}`: 공개 읽기, 로그인 생성(본인 `authorUid`, 스키마 검증), 작성자 본인 삭제, 수정 거부
  - `youtube_promos/{promoId}`: 공개 읽기, 로그인 생성(본인 `authorUid`, HTTPS YouTube URL 검증), 작성자 본인 삭제, 수정 거부
