# Implementation Plan: `004-weather-tide-cctv`

- **Data** (`data/local/`): `MarineCatalog.kt` (8 coastal tide stations + 8 public coastal CCTV links)
- **Domain** (`domain/`): `TideCalculator.kt` (Korean 7-물때/15물 lunar approximation + daily high/low tide schedule) + `TideCalculatorTest.kt`
- **UI** (`ui/marine/`):
  - `WindyWeatherScreen.kt`: Embedded Windy `https://embed.windy.com/embed2.html` WebView with wind/waves/rain overlay chips + GPS center
  - `WeatherTideScreen.kt`: Station picker + nearest-by-GPS auto-select + daily tide schedule + jump to Windy
  - `SeaCctvScreen.kt`: Coastal CCTV list (region filter, GPS distance sort, open live CCTV `https://` page)
  - `FishingSafetyScreen.kt`: Safety checklist cards + direct Hearod/122/119 action buttons
- **Routing**: Activate `WINDY`, `MARINE_WEATHER`, `TIDE_INFO`, `WEATHER_TIDE`, `SEA_CCTV`, `FISHING_SAFETY` in `AppRoute.kt`, `HomeMenuCatalog.kt`, and `FishingApp.kt`
