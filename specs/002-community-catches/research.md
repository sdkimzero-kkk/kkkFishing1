# Phase 0 Research: 수다방 커뮤니티, 조황 사진, 어종 태그 및 환경정화 이벤트

**Feature**: `002-community-catches`  
**Date**: 2026-12-22

## 1. Cloud Storage for Firebase (Blaze 요금제) & 사진 압축

- **Decision**: Firebase Android BoM(`34.7.0`)에서 `com.google.firebase:firebase-storage` 메인 모듈(`-ktx` 금지)을 추가하고, 업로드 전 `PhotoCompressor`가 이미지를 긴 변 최대 `1,600px`, JPEG 품질 `82%`, 파일 크기 `2MB` 이하로 변환해 `posts/{uid}/{postId}/{uuid}.jpg` 경로에 업로드한다.
- **Rationale**: 사용자가 Blaze 요금제 전환(Option B)을 선택했으며, Constitution 원칙 III의 공식 스토리지 표준과 100% 일치한다. 또한 Bitmap 재인코딩 과정에서 원본 EXIF 정밀 GPS 태그가 자동으로 제거되어 비밀 포인트 좌표 유출을 원천 차단한다.
- **Alternatives considered**:
  - 원본 이미지 무압축 업로드: 10MB+ 파일로 인한 OOM·데이터 낭비·원본 EXIF 좌표 노출 위험으로 기각.
  - Firestore Base64 저장: Blaze + Cloud Storage 선택에 따라 기각.

## 2. 사진 EXIF 위치 추출 및 대략적 주소 변환 (Privacy-Safe)

- **Decision**: `androidx.exifinterface:exifinterface` (`1.4.2`)로 사용자가 선택한 사진의 EXIF `latLong`를 먼저 읽고, 좌표가 있으면 `Geocoder(context, Locale.KOREA)`로 역지오코딩하여 **시/도 + 시/군/구 + 읍/면/동** 수준의 대략적 장소명(번지수 제외)과 `SeaRegionClassifier`로 추론한 권역(`동해`/`서해`/`남해`/`제주`/`기타`)을 입력칸에 자동 채워준다. EXIF가 없거나(Android Photo Picker 보안 정책으로 제거된 경우 포함) 역지오코딩에 실패하면 수동 입력(권역 + 장소명 2~30자)으로 자연스럽게 폴백한다.
- **Rationale**: 사용자의 Q2 요구사항("기본: 사진 위치정보 자동 입력, 없으면 수동 입력")과 프라이버시(정밀 좌표 비노출)를 모두 만족하며, Android 13+ Photo Picker의 EXIF 스트리핑 환경에서도 크래시나 막힘 없이 동작한다.
- **Alternatives considered**:
  - `ACCESS_MEDIA_LOCATION` + `READ_MEDIA_IMAGES` 위험 권한 강제 요청: 초기 진입 권한 장벽이 높고 Play 정책 심사가 까다로워, 시스템 Photo Picker(`PickMultipleVisualMedia`) 우선 + 미포함 시 수동 입력 폴백 채택.

## 3. 이미지 로딩 라이브러리 (Coil 3)

- **Decision**: `io.coil-kt.coil3:coil-compose` (`3.1.0`)와 `io.coil-kt.coil3:coil-network-okhttp` (`3.1.0`)를 `gradle/libs.versions.toml`에 추가해 로컬 `content://` 미리보기와 Firebase Storage HTTPS 원격 이미지를 통합 로딩한다.
- **Rationale**: Jetpack Compose 공식 권장 이미지 로더이며, 메모리/디스크 캐싱과 비동기 로딩을 최소 코드로 제공한다. Coil 3는 네트워크 로더를 별도 아티팩트(`coil-network-okhttp`)로 분리하므로 함께 선언한다.
- **Alternatives considered**:
  - Glide Compose: KSP/Annotation 의존 및 Compose 통합 유연성 면에서 Coil 3가 더 단순.

## 4. Firestore 단일 컬렉션 통합 및 무인덱스 쿼리 전략

- **Decision**: 수다방 글과 조황 사진 게시물을 단일 `posts/{postId}` 컬렉션에 `boardType`(`"chat"` | `"catch_photo"`)과 `category` 필드로 통합 저장하고, 댓글은 하위 컬렉션 `posts/{postId}/comments/{commentId}`에 저장한다. 초기 목록 조회는 단일 필드 정렬(`orderBy("createdAt", DESCENDING).limit(100)`)을 사용하고 클라이언트에서 카테고리·어종·본인 글(`authorUid`)을 필터링한다.
- **Rationale**: 홈 화면 `최근 조황·소식`과 `나의 조행기`가 수다방과 조황 사진을 한 번의 쿼리로 자연스럽게 통합 노출할 수 있으며, 신규 Firestore DB에서 복합 인덱스 미생성으로 인한 `FAILED_PRECONDITION` 크래시를 원천 예방한다.
- **Alternatives considered**:
  - `chat_posts`와 `catch_photos` 분리 컬렉션: 홈 최근 소식 및 나의 조행기 병합 쿼리 복잡도가 2배 증가하므로 기각.
  - 서버 복합 인덱스 필수 쿼리: 초기 배포 전 인덱스 누락으로 앱이 오류나는 위험이 높아 MVP 단계에서는 단일 정렬 + 클라이언트 필터 채택(필요 시 추후 `firestore.indexes.json` 추가).
