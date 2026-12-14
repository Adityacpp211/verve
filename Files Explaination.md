Main files (significance):
- app/src/main/AndroidManifest.xml — 
Declares permissions and app components (MainActivity, intervention overlay activity, accessibility service, widget).


- app/build.gradle.kts — 
App module build config: SDK versions, dependencies (Compose, D
ataStore, Moshi, Firebase, etc.), plugins.


- build.gradle.kts / settings.gradle.kts — 
Project-level Gradle setup and module inclusion (:app).


- app/src/main/java/com/example/FocusGuardApplication.kt — 
Application entry; creates shared AppContainer (single repository, preferences, blocking engine, etc.) for the whole process.


- app/src/main/java/com/example/MainActivity.kt — 
Main Compose activity; checks accessibility/usage permissions on resume and shows onboarding or the main app.


- app/src/main/java/com/example/ui/navigation/Screen.kt — 
Defines navigation route names/titles.


- app/src/main/java/com/example/ui/navigation/FocusGuardNavHost.kt — 
App scaffold + NavHost; connects bottom nav/screens and collects ViewModel state.


- app/src/main/java/com/example/viewmodel/FocusGuardViewModel.kt — 
UI-facing state/actions; bridges screens to repository and handles sheet/dialog/edit flows.


- app/src/main/java/com/example/data/repository/FocusGuardRepository.kt — 
Central source of truth; manages rules, session timer, usage/attempt logs, persistence, and derived stats.


- app/src/main/java/com/example/data/local/FocusGuardPreferences.kt — 
DataStore persistence layer (Moshi JSON read/write for rules/session/config/history).


- app/src/main/java/com/example/data/model/Models.kt / BlockingModels.kt — 
Core data models (rules, sessions, attempts, block decisions, usage snapshots).


- app/src/main/java/com/example/data/model/AppCatalog.kt / ContentCatalog.kt — 
Known app package mapping and per-app blockable content targets/signatures.


- app/src/main/java/com/example/data/analytics/FocusAnalytics.kt — 
Pure calculations for Home/Insights metrics (focus score, streaks, recovered time, weekly balance).


- app/src/main/java/com/example/service/BlockingEngine.kt — 
Blocking policy: decides allow/block based on rules, schedule, usage limits, and content detection.


- app/src/main/java/com/example/service/FocusAccessibilityService.kt — 
Accessibility observer; tracks foreground/content usage, evaluates engine decisions, and launches intervention.


- app/src/main/java/com/example/service/ScheduleEvaluator.kt — 
Parses schedule text and checks if a rule is active now.


- app/src/main/java/com/example/service/BlockSuppressor.kt — 
Grace-period suppression to prevent intervention/block loops.


- app/src/main/java/com/example/service/ScreenLearner.kt — 
“Teach this screen” capture logic for device-specific content signatures.


- app/src/main/java/com/example/service/detection/Detectors.kt / ContentDetector.kt — Accessibility-tree scanning/detection for selected content surfaces (Reels/Shorts/etc.).


- app/src/main/java/com/example/ui/intervention/InterventionActivity.kt — 
Full-screen overlay activity that shows the intervention/chamber UI when blocking occurs.


- app/src/main/java/com/example/ui/screens/* — 
Feature screens (Home, Blocks, Insights, Settings, Chamber, Editor, Onboarding).


- app/src/main/java/com/example/ui/components/* — 
Reusable Compose UI components (cards, dialogs, nav, charts, toggles).