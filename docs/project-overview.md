# Tallyon — Layihənin Texniki İcmalı

Bu sənəd layihəyə yeni qoşulan inkişaf etdirici, müəllim və ya kod icmalçısı üçün **Tallyon** kod bazasının cari vəziyyətini əks etdirən tam texniki bələdçidir.

---

## 1. Layihə Nədir?

**Tallyon** — dostlar arası masaüstü, kart və ya idman oyunlarında xalları, raundları, ümumi liderlik cədvəlini və oyun tarixçəsini real vaxtda izləmək üçün yaradılmış **Kotlin Multiplatform (KMP)** tətbiqidir.

İstifadəçi axını:
1. Oyunçu siyahısına (`player` modulu) 2–10 arası oyunçu əlavə edilir (ad, emblem, aksent rəngi).
2. Aktiv Oyun ekranında (`match` modulu) oyunun adı və ümumi raund sayı daxil edilərək matç başladılır.
3. Hər raundda oyunçuların xalları tənzimlənir (`-1`, `+1`, `+5`, `+10` və ya fərdi dəyər) və raundlar kilidlənir.
4. Matç bitirildikdə yekun sıralama, müddət və çempion hesablanır, tarixçəyə yazılır və oyunçuların ümumi statistikaları yenilənir.
5. **Liderlik Cədvəli** və **Oyun Tarixçəsi** lokal SQLite (Room KMP) bazasından reaktiv `Flow` axınları ilə avtomatik yenilənir.

---

## 2. Texnologiya Yığını

| Sahə | Seçim | Versiya (`gradle/libs.versions.toml`) |
| :--- | :--- | :--- |
| Proqramlaşdırma dili | Kotlin Multiplatform | `2.4.20` |
| UI Framework | Compose Multiplatform + Material 3 API (Material 1 tema) | `1.12.0` / `1.9.0` |
| İkonlar | `material-icons-extended` | `1.7.3` |
| Asılılıq İnjektoru (DI) | Koin (`koin-core`, `koin-android`, `koin-compose`, `koin-compose-viewmodel`) | `4.2.2` |
| Lokal Verilənlər Bazası | AndroidX Room KMP + `sqlite-bundled` + KSP | Room `2.8.5` / SQLite `2.7.1` / KSP `2.3.12` |
| Asinxronluq | `kotlinx-coroutines` (`StateFlow`, `Flow`, `Channel`) | `1.11.0` |
| Lifecycle / ViewModel | `androidx.lifecycle` (Multiplatform ViewModel & Runtime Compose) | `2.11.0` |
| Loglama | Napier | `2.7.1` |
| Android Qurucusu | AGP (`compileSdk 37`, `minSdk 30`, `targetSdk 37`) | `9.4.0` |

---

## 3. Gradle Modulları və Hədəflər

`settings.gradle.kts` (`rootProject.name = "Tallyon"`) üzrə layihə strukturu:

- **`:shared`** — Əsas KMP modulu. Bütün biznes məntiqi, verilənlər bazası, DI və Compose UI burada (`commonMain`) yerləşir. Platformaya xas hissələr (`DatabaseFactory`) `androidMain`, `iosMain` (`iosArm64`, `iosSimulatorArm64`) və `jvmMain` mənbə dəstlərində reallaşdırılıb.
- **`:androidApp`** — İncə Android host modulu (`TallyonApp` Koin-i başladır, `MainActivity` `App()` composable-nı çağırır). Paket: `com.tallyon.app`.
- **`:desktopApp`** — İncə Compose Desktop (JVM) host modulu (`main.kt` Koin-i başladır və `Window` daxilində `App()` göstərir).
- **`iosApp/`** — SwiftUI host Xcode layihəsi (`ContentView.swift` `Shared.framework` içindəki `MainViewControllerKt.MainViewController()` funksiyasını yerləşdirir). Bundle ID: `com.tallyon.app`.
- **`:webApp`** — JS/WasmJs host şablonu (`index.html`, favikonlar və `ComposeViewport`).

---

## 4. Arxitektura: Feature-based Modul Monolit + Clean Architecture + MVI

Paylaşılan kod bazası (`com.tallyon.app`) 4 aydın sərhədli daxili modula bölünmüşdür:

```text
com.tallyon.app/
├── app/                     # Kompozisiya kökü (Composition Root)
│   ├── App.kt               # Əsas Scaffold, naviqasiya və qlobal Snackbar
│   ├── bridge/              # MatchRosterGatewayImpl (modullararası körpü)
│   ├── di/                  # AppModules, InitKoin
│   └── local/               # AppDatabase (Room), expect/actual DatabaseFactory
├── core/                    # Yalnız paylaşılan primitivlər (feature importu YOXDUR)
│   ├── data/local/          # SafeCall (safeDbCall)
│   ├── domain/              # AppResult, AppError, DataError, BaseUseCase, AccentColor, PlayerEmblem
│   └── presentation/        # BaseViewModel, UiState/UiEvent/UiEffect, TallyonTheme, komponentlər, SnackbarController
├── player/                  # Oyunçu Siyahısı və Liderlik Modulu
│   ├── data/                # PlayerEntity, PlayerDao, PlayerMapper, PlayerRepositoryImpl
│   ├── di/                  # PlayerModule
│   ├── domain/              # Player, RankingEntry, PlayerMatchResult, AddPlayerError, PlayerRepository, 5 UseCase
│   └── presentation/        # roster/ (AddPlayer) və leaderboard/ (Leaderboard)
└── match/                   # Aktiv Oyun və Tarixçə Modulu
    ├── data/                # ActiveGameEntity, ActiveMatchPlayerEntity, MatchHistoryEntity, DAO-lar, Repo-lar
    ├── di/                  # MatchModule
    ├── domain/              # Game, MatchParticipant, MatchRecord, MatchRosterGateway portu, 7 UseCase
    └── presentation/        # active/ (Match) və history/ (History)
```

### Modul İzolyasiyası Qaydası
- `core` modulu heç bir feature modulunu (`player` və ya `match`) import etmir.
- `player` və `match` modulları bir-birindən tamamilə müstəqildir.
- `match` modulu oyunçu siyahısını oxumaq və oyun nəticələrini qeyd etmək üçün yalnız öz açıq interfeysinə — **`MatchRosterGateway`** portuna — müraciət edir. Bu interfeysin konkret reallaşdırılması (`MatchRosterGatewayImpl`) `app/bridge/` kompozisiya kökündə bağlanır.
- Bütün `domain` qatları saf Kotlin-dir (heç bir Android/Compose/Room asılılığı yoxdur).

### MVI (Model-View-Intent) Birtərəfli Məlumat Axını
Bütün 4 ekran (`Match`, `Leaderboard`, `AddPlayer`, `History`) eyni ciddi MVI axınını izləyir:

```text
State (StateFlow) ──► UI (Pure Composable) ──► Event (Sealed Class) ──► ViewModel (BaseViewModel) ──► State / Effect (Channel)
```

`core/presentation/base/BaseViewModel.kt`:
- `uiState: StateFlow<State>` — ekranın dəyişməz cari vəziyyəti.
- `effect: Flow<Effect>` — bir dəfəlik hadisələr (naviqasiya və s.) üçün `Channel` əsaslı axın.
- `setEvent(event)` — UI-dan gələn istifadəçi niyyətlərini qəbul edir.
- `setState { copy(...) }` — saf reduktor funksiyası.

---

## 5. Lokal Verilənlər Bazası Sxemi (`AppDatabase`)

`app/local/AppDatabase.kt` (Room KMP + `BundledSQLiteDriver`, fayl adı: `app_database.db`) 4 cədvəldən ibarətdir:

| Cədvəl (`@Entity`) | Modul | Məqsəd |
| :--- | :--- | :--- |
| `players` (`PlayerEntity`) | `player` | Qeydiyyatlı oyunçular, emblemlər, aksent rənglər, ümumi xallar, qələbə və məğlubiyyətlər |
| `active_game` (`ActiveGameEntity`) | `match` | Cari aktiv oyunun adı, hazırkı raund, maksimum raund sayı və başlama vaxtı |
| `active_match_players` (`ActiveMatchPlayerEntity`) | `match` | Aktiv oyun başladılan anda oyunçuların izolyasiya olunmuş snapshot-ı və cari xalları |
| `match_history` (`MatchHistoryEntity`) | `match` | Bitirilmiş oyunların arxiv qeydləri (başlıq, müddət, tarix və sıralanmış iştirakçılar) |

---

## 6. Ekranlar və İstifadəçi Ssenariləri

1. **Aktiv Oyun (`match/presentation/active/`):** `MatchViewModel` + `ArenaRadarCard` (oyunçuları dairəvi arenada göstərir, mərkəzi FAB düyməsi oyunu başladır/bitirir) + `PlayerScoreEntryCard` (`-1`, `+1`, `+5`, `+10`, fərdi xal dialoqu) + `Lock Round` təsdiqi + nəticə dialoqu.
2. **Liderlik Cədvəli (`player/presentation/leaderboard/`):** `LeaderboardViewModel` → `ObserveLeaderboardUseCase` (`wins` ↓, sonra `totalScore` ↓ sıralaması), ilk 3 yer üçün `PodiumSection` + digər oyunçular üçün `RankingRow` və boş vəziyyət (`EmptyLeaderboardContent`).
3. **Oyunçu Əlavə Et / İdarə Et (`player/presentation/roster/`):** `AddPlayerViewModel` → `AddPlayerUseCase` (ad trim + baş hərf böyütmə, boş ad və 20 simvol yoxlaması, maks. 10 oyunçu), `EmblemPickerGrid`, `AccentColorPicker`, `RosterList`, `DangerZoneCard` (4 saniyəlik iki-addımlı təsdiq).
4. **Oyun Tarixçəsi (`match/presentation/history/`):** `HistoryViewModel` → `ObserveMatchHistoryUseCase`, hər matç üçün `MatchResultCard`, `ChampionSpotlight` və `StandingsGrid`.

---

## 7. Tema və Dizayn Sistemi

`core/presentation/theme/` bütün UI-ın yeganə dizayn mənbəyidir (**Material Design 1 — Android 5.0 Lollipop** üslubu):
- İşıqlı (`TallyonLightColorScheme`) və Qaranlıq (`TallyonDarkColorScheme`) rejimləri `isSystemInDarkTheme()` ilə avtomatik seçilir.
- İndiqo (`#3F51B5`) + Çəhrayı Aksent (`#FF4081`), `2.dp` kağız küncləri (`TallyonShapes`), real yüksəklik kölgələri (`2.dp` kart, `4.dp` AppBar, `6.dp` FAB, `8.dp` BottomNav) və Roboto tipografiya şkalası (`tallyonTypography`).
- Heç bir ekran və ya komponent `MaterialTheme`-dən kənar hardcoded rəng, şrift ölçüsü və ya künc radiusu istifadə etmir.
