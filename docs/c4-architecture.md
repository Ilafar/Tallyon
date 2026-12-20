# Tallyon — C4 Arxitektura Diaqramları

Bu sənəd **C4 modeli** üzrə **Tallyon** sisteminin **Səviyyə 1 (Kontekst)**, **Səviyyə 2 (Konteyner)** və **Səviyyə 3 (Modul Monolit Komponent)** diaqramlarını təqdim edir.

---

## 1. C4 Səviyyə 1 — Sistem Kontekst Diaqramı (System Context)

Sistemin kənar istifadəçilərlə və əməliyyat sistemi mühiti ilə əlaqəsini göstərir. Tallyon tam oflayn-first (offline-first) lokal tətbiqdir və işləmək üçün xarici server tələb etmir.

```mermaid
flowchart TD
    user["Oyun Aparıcısı / Oyunçular\n(İstifadəçi)\nOyunçuları idarə edir, canlı matçda xal qeyd edir,\nliderlik cədvəlinə və tarixçəyə baxır"]
    tallyon["Tallyon Tətbiqi\n(Kotlin Multiplatform + Compose)\nCanlı matç idarəetməsi, raund kilidləmə,\nreytinq və oyun tarixçəsi sistemi"]
    os["Cihazın Əməliyyat Sistemi\n(Android / iOS / Windows / macOS / Linux)\nFayl sistemi, sistem teması (İşıqlı/Qaranlıq),\nSQLite lokal saxlanc"]

    user -->|"Oyunçu əlavə edir, xal dəyişir,\nraund kilidləyir, nəticələrə baxır"| tallyon
    tallyon -->|"Lokal məlumatları saxlayır/oxuyur\nvə sistem temasını izləyir"| os
```

---

## 2. C4 Səviyyə 2 — Konteyner Diaqramı (Container Diagram)

Tallyon-un platforma host tətbiqlərini, paylaşılan KMP nüvəsini (`:shared`) və lokal SQLite verilənlər bazasını göstərir.

```mermaid
flowchart TD
    user["İstifadəçi\n(Oyun Aparıcısı)"]

    subgraph hosts["Platforma Giriş Konteynerləri"]
        android["androidApp\n(Android APK — Kotlin)\nTallyonApp + MainActivity"]
        ios["iosApp\n(iOS App — SwiftUI)\niOSApp.swift + ContentView.swift"]
        desktop["desktopApp\n(JVM Desktop — Compose)\nmain.kt Window host"]
    end

    subgraph shared[":shared Paylaşılan KMP Nüvəsi"]
        ui["Compose Multiplatform UI\n(Material 1 Theme + MVI Ekranlar)\nMatch, Leaderboard, AddPlayer, History"]
        domain["Domain və UseCase Qatı\n(Saf Kotlin)\nOyun dövrü, validasiya, sıralama"]
        data["Data və Repository Qatı\n(Room DAO + SafeCall + Napier)\nTip-təhlükəsiz DB əməliyyatları"]
    end

    db[("Lokal SQLite Bazası\n(app_database.db — Room KMP)\nplayers, active_game,\nactive_match_players, match_history")]

    user --> android
    user --> ios
    user --> desktop

    android -->|"setContent { App() }"| ui
    ios -->|"Shared.framework\nMainViewController()"| ui
    desktop -->|"Window { App() }"| ui

    ui -->|"Event / StateFlow"| domain
    domain -->|"Repository / Gateway"| data
    data -->|"BundledSQLiteDriver\nSQL & Reactive Flow"| db
```

---

## 3. Səviyyə 3 — Modul Monolit Sərhədləri (Daxili Komponentlər)

`:shared` konteyneri daxilində **4 modulun** bir-biri ilə asılılıq istiqamətini və **`MatchRosterGateway`** portunun rolunu göstərir.

```mermaid
flowchart LR
    subgraph app["app (Kompozisiya Kökü)"]
        AppKt["App.kt\nNaviqasiya və Scaffold"]
        DI["AppModules / InitKoin\nKoin DI"]
        AppDB["AppDatabase\nRoom KMP"]
        Bridge["MatchRosterGatewayImpl\nPort Adapteri"]
    end

    subgraph match["match Modulu"]
        MatchUI["Active Arena & History\n(MVI ViewModel + UI)"]
        MatchDomain["Match UseCase-lər\n(AddNewGame, LockRound,\nCompleteActiveGame)"]
        Gateway["MatchRosterGateway\n(Açıq Port İnterfeysi)"]
        MatchData["Game / ActiveMatchPlayer /\nHistory Repository & DAO"]
    end

    subgraph player["player Modulu"]
        PlayerUI["Roster & Leaderboard\n(MVI ViewModel + UI)"]
        PlayerDomain["Player UseCase-lər\n(AddPlayer, ObserveLeaderboard)"]
        PlayerRepo["PlayerRepository\n(Açıq İnterfeys)"]
        PlayerData["PlayerRepositoryImpl & DAO"]
    end

    subgraph core["core Modulu (Sıfır Feature Asılılığı)"]
        CoreBase["BaseViewModel, AppResult,\nDataError, TallyonTheme, Komponentlər"]
    end

    AppKt --> MatchUI
    AppKt --> PlayerUI
    DI --> Bridge
    Bridge -.->|"implements"| Gateway
    Bridge -->|"çağırır"| PlayerRepo

    MatchUI --> MatchDomain
    MatchDomain --> Gateway
    MatchDomain --> MatchData
    PlayerUI --> PlayerDomain
    PlayerDomain --> PlayerRepo
    PlayerRepo -.->|"implements"| PlayerData

    AppDB --> MatchData
    AppDB --> PlayerData

    MatchUI --> CoreBase
    PlayerUI --> CoreBase
    MatchDomain --> CoreBase
    PlayerDomain --> CoreBase
```
