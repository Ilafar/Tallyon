# ADR-001: Feature-based Modul Monolit, Clean Architecture və MVI Seçimi

- **Status:** Qəbul edilib (Accepted)
- **Tarix:** 2026-12-01
- **Müəlliflər:** Tallyon komandası

---

## Kontekst

Tallyon tətbiqinin ilkin mərhələsində bütün ekranlar tək paket altında toplanmış, `AddPlayer` və `Match` ekranları bir-birindən ayrı lokal UI vəziyyətlərində işləyirdi, domen modelləri (`AccentColor`, `PlayerEmblem`) isə birbaşa Compose UI növlərini import edirdi. Layihə genişləndikcə (Room bazası, liderlik cədvəli, aktiv oyun dövrü, oyun tarixçəsi) modul sərhədlərinin pozulması, gizli asılılıqlar və test çətinliyi riski yarandı.

Semestr layihəsinin arxitektura tələbinə əsasən tətbiq **ən azı üç açıq interfeysli moduldan ibarət modul monolit** kimi qurulmalı, mikroservis əlavə mürəkkəbliyindən qaçınmalı və hər bir sətir komanda tərəfindən asanlıqla izah edilə bilməlidir.

---

## Qərar

Paylaşılan `:shared` nüvəsini **4 aydın sərhədli daxili modula** bölən **Feature-based Modul Monolit + Clean Architecture + MVI** arxitekturası qəbul edildi:

1. **`core` modulu:** Yalnız paylaşılan infrastruktur primitivləri (`AppResult`, `DataError`, `BaseUseCase`, `BaseViewModel`, `TallyonTheme`, ümumi UI komponentləri, `SnackbarController`). Heç bir feature modulunu import etmir.
2. **`player` modulu:** Oyunçu siyahısı (`roster`) və liderlik cədvəli (`leaderboard`) — öz `data` (`PlayerEntity`, `PlayerDao`, `PlayerRepositoryImpl`), `domain` (`Player`, `RankingEntry`, `PlayerRepository`, UseCase-lər), `di` və `presentation` qatları ilə.
3. **`match` modulu:** Aktiv oyun arenası (`active`) və oyun tarixçəsi (`history`) — öz `data` (`ActiveGameEntity`, `ActiveMatchPlayerEntity`, `MatchHistoryEntity`), `domain`, `di` və `presentation` qatları ilə.
4. **`app` modulu (Kompozisiya Kökü):** Bütün modulları birləşdirən yeganə qat — `App.kt`, `AppDatabase.kt`, Koin DI quraşdırması (`AppModules.kt`) və modullararası adapter (`MatchRosterGatewayImpl`).

### Açıq İnterfeys (Port & Adapter)
`match` modulu `player` modulunun daxili Repository və ya Entity siniflərini birbaşa çağırmır. Bunun əvəzinə:
- `match/domain/gateway/MatchRosterGateway.kt` açıq port interfeysini təyin edir (`observeAvailableRoster`, `getAvailableRoster`, `recordMatchOutcome`).
- `app/bridge/MatchRosterGatewayImpl.kt` bu interfeysi `PlayerRepository` üzərindən reallaşdırır və Koin ilə injekt edir.

### Birtərəfli Məlumat Axını (MVI)
Hər ekran `State` (dəyişməz `data class`) → UI → `Event` (`sealed class`) → `BaseViewModel` → `State` / `Effect` (`Channel`) axınını izləyir.

---

## Nəzərdən Keçirilən Alternativlər

| Alternativ | Niyə Seçilmədi? |
| :--- | :--- |
| **Qatlara görə (Layer-first) Monolit** (`data/`, `domain/`, `ui/` hamısı bir yerdə) | Xüsusiyyətlər böyüdükcə `player` və `match` sinifləri bir-birinə qarışır, modul izolyasiyası pozulur və paralel komanda işi çətinləşir. |
| **Mikroservis Arxitekturası** | Lokal mobil/masaüstü tətbiq üçün tamamilə lazımsız şəbəkə, yerləşdirmə və sinxronizasiya mürəkkəbliyi yaradır (tapşırıq qaydaları da mikroservisi tövsiyə etmir). |
| **MVVM (çoxlu ayrılmış LiveData/StateFlow)** | Çoxlu asinxron vəziyyət dəyişəninin (oyun, raund, dialoqlar, xətalar) sinxronizasiyası çətinləşir; MVI tək `State` obyekti ilə vəziyyəti deterministik saxlayır. |

---

## Nəticələr (Müsbət və Mənfi Tərəflər)

### Müsbət
- `player` və `match` modulları müstəqil şəkildə inkişaf etdirilə və test oluna bilir (komanda üzvləri arasında paralel iş üçün ideal).
- `domain` qatları saf Kotlin olduğu üçün Android emulatoru olmadan sürətli JVM unit testləri yazmaq mümkündür.
- `active_match_players` cədvəli + `MatchRosterGateway` aktiv oyun zamanı oyunçu siyahısındakı dəyişikliklərdən matçı tam qoruyur.
- `MaterialTheme` mərkəzləşdirməsi sayəsində bütün UI teması bir paketdən dəyişdirilə bilir.

### Mənfi / Trade-off-lar
- `MatchRosterGateway` və Mapper-lər kiçik layihələrə nisbətən əlavə köməkçi siniflər (boilerplate) tələb edir.
- Bütün modullar hələlik tək `:shared` Gradle modulunun içində paket səviyyəsində ayrılıb; layihə daha da böyüyərsə ayrı Gradle submodullarına (`:feature:player`, `:feature:match`) köçürülməsi asandır.
