# Tallyon — C4 Arxitektura Diaqramları

Bu sənəd **C4 modeli** üzrə **Tallyon** sisteminin **Səviyyə 1 (Kontekst)**, **Səviyyə 2 (Konteyner)** və **Səviyyə 3 (Modul Monolit Komponent)** diaqramlarını təqdim edir.

---

## 1. C4 Səviyyə 1 — Sistem Kontekst Diaqramı (System Context)

Sistemin kənar istifadəçilərlə və əməliyyat sistemi mühiti ilə əlaqəsini göstərir. Tallyon tam oflayn-first (offline-first) lokal tətbiqdir və işləmək üçün xarici server tələb etmir.

```mermaid
flowchart LR
    user["Oyun aparıcısı<br/>(Əsas istifadəçi)<br/>Oyunçuları idarə edir, matç başladır, xalları və raundları yeniləyir"]
    tallyon["Tallyon tətbiqi<br/>Kotlin Multiplatform + Compose Multiplatform<br/>Oyunçu idarəetməsi, aktiv matç, xal və raundlar, reytinq və tarixçə"]
    os["Cihazın əməliyyat sistemi<br/>Android, iOS, Windows, macOS və ya Linux<br/>Platforma API-ləri, fayl sistemi və sistem teması"]

    user -->|"Oyunçuları və matçı idarə edir"| tallyon
    tallyon -->|"Platforma və lokal fayl imkanlarından istifadə edir"| os
    os -->|"Sistem temasını və platforma imkanlarını təqdim edir"| tallyon
```

---

## 2. C4 Səviyyə 2 — Konteyner Diaqramı (Container Diagram)

Tallyon-un platforma host tətbiqlərini, paylaşılan KMP nüvəsini (`:shared`) və lokal SQLite verilənlər bazasını göstərir.

```mermaid
flowchart LR
    user["İstifadəçi<br/>(Oyun aparıcısı)"]

    subgraph hosts["Platforma host tətbiqləri"]
        direction LR
        android["androidApp<br/>Android tətbiqi — Kotlin<br/>TallyonApp və MainActivity"]
        ios["iosApp<br/>iOS host — SwiftUI<br/>ContentView və Shared.framework"]
        desktop["desktopApp<br/>Desktop tətbiqi — JVM / Compose<br/>main.kt və Window"]
    end

    subgraph shared[":shared — Paylaşılan KMP kod bazası"]
        direction LR
        ui["Presentation<br/>Compose UI və MVI ViewModel-lər<br/>Match, Add Player, Leaderboard, History"]
        domain["Domain<br/>UseCase-lər və biznes qaydaları<br/>Oyun prosesi, validasiya və sıralama"]
        data["Data<br/>Repository implementasiyaları və DAO-lar<br/>Room KMP, SafeCall və Napier"]
    end

    db[("Lokal SQLite bazası<br/>app_database.db<br/>players · active_game · active_match_players · match_history")]

    user --> android
    user --> ios
    user --> desktop

    android -->|"App() çağırışı"| ui
    ios -->|"Shared.framework / MainViewController()"| ui
    desktop -->|"Window { App() }"| ui

    ui -->|"ViewModel-lər UseCase-ləri çağırır"| domain
    domain -->|"Repository interfeysləri vasitəsilə"| data
    data -->|"Room DAO-ları və SQLite driver"| db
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
