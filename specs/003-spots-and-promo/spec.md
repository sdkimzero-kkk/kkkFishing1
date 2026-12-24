# Feature Specification: 포인트·방파제·국립공원 정보, 유료 낚시터 조황 및 유튜브 홍보

**Feature Branch**: `003-spots-and-promo`  
**Created**: 2026-12-23  
**Status**: Ready for Implementation

## User Stories

### US1 - 방파제 · 국립공원 · 낚시 포인트 정보 및 즐겨찾기 (Priority: P1)
- 사용자는 홈 `방파제 정보`, `낚시 포인트`, 하단 `지도` 탭에서 권역별(동해/서해/남해/제주) 방파제·국립공원·낚시 포인트를 탐색할 수 있다.
- 각 포인트 상세 화면에서 **취사 가능 여부**(가능/금지/지정구역), **화장실 유무 및 등급(A~D등급)**, **국립공원 여부**, **주요 어종 태그**, **주차/주의사항**, **외부 지도 앱 길찾기(geo Intent)**를 확인할 수 있다.
- 사용자는 포인트를 **즐겨찾기**로 저장/해제하고, 하단 `즐겨찾기` 탭에서 모아볼 수 있다.

### US2 - 유료 낚시터 조황 및 사장님 무료 참여 안내 (Priority: P1)
- 홈 `유료 낚시터` 화면 상단에 **무료 제공 안내 및 사장님 참여 요청 공지 배너**가 항상 노출된다.
- 비로그인/로그인 모두 유료 낚시터 조황 목록을 열람할 수 있으며, 로그인 사용자는 조황(낚시터명, 권역, 어종 태그, 조황 내용, 연락처 선택)을 등록하고 본인 글을 삭제할 수 있다.

### US3 - 유튜브 홍보 (썸네일 전용 목록) (Priority: P1)
- 홈 `유튜브 홍보` 메뉴에서 로그인 사용자는 누구나 YouTube 영상/채널 URL을 등록할 수 있다.
- 목록 화면에서는 **썸네일만 노출**되며, 썸네일을 클릭하면 해당 유튜브 영상/채널로 외부 이동한다.
- 본인 등록 항목은 삭제할 수 있다.

### US4 - 선상 낚시 무료 홍보 안내 & 지도 탭 (Priority: P2)
- 홈 `선상 낚시` 메뉴에서 **"평생 무료 · 선사 홍보 무료"** 안내와 선상/출조 포인트 정보를 확인하고 `수다방`으로 바로 이동할 수 있다.
- 하단 `지도` 탭에서 권역별 포인트 목록을 탐색하고 외부 지도 앱으로 바로 열 수 있다.

## Non-Functional Requirements
- 신규 외부 라이브러리 추가 없음 (Coil 3, Material 3, Firebase BoM 재사용).
- 모든 UI 문자열은 `app/src/main/res/values/strings.xml` + `stringResource()` 사용.
- YouTube URL 및 외부 지도 Intent는 안전한 스킴(`https://` 및 허용 호스트 `youtube.com`, `youtu.be`, `m.youtube.com`, `www.youtube.com`)만 허용한다.
- Firestore 규칙(`paid_catches`, `youtube_promos`)은 `firestore-rules-author` 서브에이전트에 위임해 최소 권한으로 작성한다.
