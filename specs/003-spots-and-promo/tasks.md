# Tasks: `003-spots-and-promo`

- [X] T001 Create `specs/003-spots-and-promo/{spec.md,plan.md,tasks.md}`
- [X] T002 Add `SpotModels.kt`, `SpotCatalog.kt`, `FavoritesPreferences.kt`
- [X] T003 Add pure-Kotlin `YoutubeUrlParser.kt`, `PaidCatchValidator.kt`, and unit tests (`YoutubeUrlParserTest.kt`, `PaidCatchValidatorTest.kt`)
- [X] T004 Update `firestore.rules` with `paid_catches` and `youtube_promos` via `firestore-rules-author` subagent
- [X] T005 Add `PromoRepository.kt`, `FirebasePromoRepository.kt`, `ExternalLinkActions.kt`, `SpotsPromoViewModel.kt`, and wire into `AppContainer.kt`
- [X] T006 Add all Korean strings for 003 features in `app/src/main/res/values/strings.xml`
- [X] T007 Implement 003 Compose screens (`SpotsListScreen`, `SpotDetailScreen`, `MapHubScreen`, `FavoritesScreen`, `PaidFishingScreen`, `YoutubePromoScreen`)
- [X] T008 Update `AppRoute.kt`, `HomeMenuCatalog.kt`, and `FishingApp.kt` to activate all 003 menus and bottom tabs
- [X] T009 Run `.\gradlew.bat testDebugUnitTest assembleDebug` and verify build/tests pass
