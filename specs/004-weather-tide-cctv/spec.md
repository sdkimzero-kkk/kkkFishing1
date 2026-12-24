# Feature Specification: 바다 날씨·물때, 실시간 바다 CCTV 및 낚시 안전 가이드

**Feature Branch**: `004-weather-tide-cctv`  
**Created**: 2026-12-24  
**Status**: Ready for Implementation

## User Stories

### US1 - Windy 스타일 바다 날씨(바람·파고) 및 물때 정보 (Priority: P1)
- 홈 퀵 바 `Windy` 진입 시 내 위치(또는 한국 기본 좌표) 중심의 **바람 / 파고 / 강수** 레이어 전환 가능한 Windy 해양 날씨 화면을 제공한다.
- `해양기상`, `물때 정보`, `날씨·물때` 진입 시 주요 연안 관측소(속초·포항·인천·태안·여수·부산·통영·제주)별 물때(1~15물 / 사리·조금), 만조·간조 시각(고·저조)과 기상 확인 바로가기를 제공한다.

### US2 - 실시간 바다 CCTV (Priority: P1)
- 홈 `바다 CCTV` 메뉴에서 권역별 주요 방파제·항만 CCTV 목록을 거리순(내 위치 연동)으로 확인하고 실시간 영상/스틸컷 페이지를 열 수 있다.

### US3 - 낚시 안전 상세 가이드 (Priority: P2)
- 홈 `낚시 안전` 메뉴에서 방파제·갯바위·선상 안전 수칙과 긴급구조 바로가기(`해로드 열기`, `해양경찰 122`, `소방 119`)를 제공한다.

## Non-Functional Requirements
- 신규 외부 라이브러리 추가 없음 (Compose Material 3, WebView, Coil 3, 기존 `EmergencyActions` 재사용).
- 모든 UI 문자열은 `app/src/main/res/values/strings.xml` + `stringResource()` 사용.
- 외부 URL은 안전한 `https://` 스킴만 허용한다.
