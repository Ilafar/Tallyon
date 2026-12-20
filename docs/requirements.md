# Tallyon — Funksional Tələblər, User Story-lər və "Çətin Hissə" Ssenariləri

Bu sənəd **Tallyon** tətbiqinin istifadəçi hekayələrini (User Stories), qəbul meyarlarını (Acceptance Criteria) və müdafiənin əsas diqqət mərkəzi olan **"çətin hissə"** biznes qaydaları üçün **Given–When–Then** ssenarilərini təsvir edir.

---

## 1. User Story-lər və Qəbul Meyarları

### US-01: Yeni Oyunçunun Siyahıya Əlavə Edilməsi
**İstifadəçi hekayəsi:**
Oyun təşkilatçısı kimi mən ad, emblem və aksent rəngi seçərək yeni oyunçu əlavə etmək istəyirəm ki, oyunlarda iştirakçıları fərqləndirə bilim.

**Qəbul meyarları:**
- Oyunçu adının əvvəlindəki və sonundakı boşluqlar avtomatik silinir, ilk hərf böyük hərfə çevrilir (`AddPlayerUseCase`).
- Boş ad daxil edildikdə qeydiyyat bloklanır və `AddPlayerError.BlankName` xətası göstərilir.
- 20 simvoldan uzun ad daxil edildikdə qeydiyyat bloklanır və `AddPlayerError.NameTooLong` xətası göstərilir.
- İstifadəçi 12 emblemdən (`PlayerEmblem`) və 5 aksent rəngindən (`AccentColor`) birini seçə bilir.
- Maksimum oyunçu sayı 10 ilə məhdudlaşır; 10 oyunçuya çatdıqda "Əlavə et" düyməsi deaktiv edilir.
- Uğurla əlavə olunan oyunçu lokal SQLite (`players`) bazasına yazılır və dərhal siyahıda görünür.

---

### US-02: Oyunçu Siyahısının İdarə Edilməsi və Təhlükəsiz Təmizlənməsi
**İstifadəçi hekayəsi:**
İstifadəçi kimi mən istəmədiyim oyunçunu siyahıdan silə və ya bütün siyahını təsadüfi toxunuşdan qorunaraq təmizləyə bilmək istəyirəm.

**Qəbul meyarları:**
- Siyahıdakı hər oyunçunun yanında fərdi silmə (`DeletePlayerUseCase`) düyməsi mövcuddur.
- Bütün oyunçuları silmək üçün "Danger Zone" kartında 2 addımlı təsdiq tələb olunur (ilk toxunuş 4 saniyəlik təsdiq rejiminə keçir, ikinci toxunuş `ClearPlayersUseCase` əməliyyatını icra edir).
- 4 saniyə ərzində ikinci toxunuş olmazsa, düymə avtomatik ilkin vəziyyətinə qayıdır.

---

### US-03: Yeni Aktiv Oyunun (Matçın) Başladılması
**İstifadəçi hekayəsi:**
Oyun aparıcısı kimi mən oyunun adını və ümumi raund sayını daxil edərək yeni aktiv matç başlatmaq istəyirəm ki, iştirakçıların xallarını raundlar üzrə izləyə bilim.

**Qəbul meyarları:**
- Oyun başlatmaq üçün siyahıda ən azı **2 oyunçu** olmalıdır; əks halda istifadəçiyə xəbərdarlıq göstərilir və "Oyunçu əlavə et" ekranına keçid təklif olunur.
- Oyun adı boş ola bilməz, ümumi raund sayı isə ən azı `1` (müsbət tam ədəd) olmalıdır.
- Oyun başladıldıqda mövcud oyunçu siyahısından izolyasiya olunmuş iştirakçı nüsxəsi (`active_match_players`) `score = 0` ilə yaradılır (`AddNewGameUseCase`).
- Aktiv oyunun başlama vaxtı (`createdAt`) avtomatik qeyd edilir və baza (`active_game`) yenilənir.

---

### US-04: Aktiv Oyunda Real-Vaxt Xal Tənzimlənməsi
**İstifadəçi hekayəsi:**
Oyun aparıcısı kimi mən oyun zamanı hər bir iştirakçının xalını sürətli düymələrlə və ya fərdi rəqəm yazaraq dəyişmək istəyirəm ki, oyun axını ləngiməsin.

**Qəbul meyarları:**
- Hər oyunçu kartında sürətli dəyişmə düymələri (`-1`, `+1`, `+5`, `+10`) və fərdi xal dialoqu (`CustomScoreDialog`) mövcuddur.
- Xal dəyişiklikləri `AdjustScoreUseCase` vasitəsilə `active_match_players` cədvəlinə yazılır və UI `Flow` vasitəsilə dərhal yenilənir.
- Tətbiq bağlanıb yenidən açıldıqda aktiv oyundakı bütün xallar və cari raund itmədən bərpa olunur.

---

### US-05: Raundun Kilidlənməsi (Lock Round)
**İstifadəçi hekayəsi:**
Oyun aparıcısı kimi mən bir raund bitdikdə onu kilidləyib növbəti raunda keçmək və istəyə bağlı olaraq oyunçu xallarını sıfırlamaq və ya toplayaraq davam etmək istəyirəm.

**Qəbul meyarları:**
- Raund kilidləmə dialoqu istifadəçiyə iki seçim verir: **"Sıfırla"** (`resetScores = true`) və **"Sıfırlamadan davam et"** (`resetScores = false`).
- `resetScores = true` seçildikdə bütün aktiv iştirakçıların xalı `0`-a endirilir və `currentRound` 1 vahid artır (`LockRoundUseCase`).
- `resetScores = false` seçildikdə xallar qorunur və yalnız `currentRound` artır.
- Son raunda (`currentRound == maxRounds`) çatdıqda "Lock Round" düyməsi gizlədilir, yalnız oyunu bitirmə (Finish) əməliyyatı aktiv qalır.

---

### US-06: Aktiv Oyunun Bitirilməsi və Nəticələrin Yadda Saxlanması
**İstifadəçi hekayəsi:**
Oyun aparıcısı kimi mən matçı bitirdikdə qalibin avtomatik müəyyən edilməsini, nəticənin tarixçəyə yazılmasını və oyunçuların ümumi statistikasının yenilənməsini istəyirəm.

**Qəbul meyarları:**
- Aktiv oyun bitirildikdə (`CompleteActiveGameUseCase`):
  1. İştirakçılar xala görə azalan sırada düzülür və yerləri (`rank = 1..N`) hesablanır (`calculateRanks()`).
  2. Oyunun müddəti dəqiqələrlə hesablanır (minimum `1` dəqiqə — `calculateDurationMinutes()`).
  3. Matç nəticəsi `match_history` cədvəlinə əlavə olunur.
  4. `MatchRosterGateway.recordMatchOutcome` vasitəsilə `player` modulunda hər oyunçunun ümumi xalı (`totalScore`) və qələbə/məğlubiyyət (`wins`/`losses`) statistikaları yenilənir (`rank == 1` qalib sayılır).
  5. `active_game` və `active_match_players` cədvəlləri təmizlənir.
- İstifadəçiyə yekun nəticə kartı (`MatchResultCard`) göstərilir.

---

### US-07: Ümumi Liderlik Cədvəli və Podium
**İstifadəçi hekayəsi:**
Oyunçu kimi mən bütün oyunlar üzrə kimin lider olduğunu, qələbə/oyun nisbətini və ümumi xalları podium və cədvəl şəklində görmək istəyirəm.

**Qəbul meyarları:**
- Liderlik cədvəli (`ObserveLeaderboardUseCase`) oyunçuları əvvəlcə **qələbə sayına (`wins`)**, bərabərlik halında isə **ümumi xala (`totalScore`)** görə azalan sırada düzür (`toRankedEntries()`).
- İlk 3 oyunçu podium bölməsində (`PodiumSection`), qalan oyunçular isə reytinq sətrlərində (`RankingRow`) göstərilir.
- Heç bir oyunçu olmadıqda yönləndirici boş ekran (`EmptyLeaderboardContent`) göstərilir.

---

### US-08: Oyun Tarixçəsinə Baxış
**İstifadəçi hekayəsi:**
İstifadəçi kimi mən əvvəlki matçların tarixçəsini, hər oyunun çempionunu, davametmə müddətini və bütün iştirakçıların xallarını sonradan nəzərdən keçirmək istəyirəm.

**Qəbul meyarları:**
- Tarixçə ekranı (`ObserveMatchHistoryUseCase`) bitirilmiş oyunları `match_history` bazasından reaktiv olaraq oxuyur.
- Hər matç kartında oyunun adı, müddəti, çempion bloku (`ChampionSpotlight`) və iştirakçıların sıralanmış cədvəli (`StandingsGrid`) görünür.
- Hələ heç bir oyun bitirilməyibsə, yeni oyuna başlamağa yönləndirən boş ekran (`EmptyHistoryContent`) göstərilir.

---

## 2. Layihənin "Çətin Hissəsi" (Core Complex Domain Logic)

**Tallyon** layihəsinin əsas mürəkkəblik mərkəzi:
> **Aktiv Oyun Həyat Dövrü (Match Lifecycle State Machine), İştirakçı İzolyasiyası (`MatchRosterGateway` + `active_match_players` snapshot) və Çox-Cədvəlli Nəticə/Reytinq Hesablanması.**

### Niyə məhz bu hissə çətindir?
1. **Modul izolyasiyası və Snapshot qoruması:** Aktiv oyun gedərkən istifadəçi `Add Player` ekranına keçib oyunçu əlavə edə və ya mövcud oyunçunu silə bilər. Əgər aktiv oyun birbaşa `players` cədvəlinə bağlı olsaydı, oyun ortasında iştirakçıların itməsi və ya xal korlanması baş verərdi. Buna görə `match` modulu `player` modulundan tam ayrılıb, oyun başlanğıcında `MatchRosterGateway` vasitəsilə iştirakçıların izolyasiya olunmuş snapshot-ını `active_match_players` cədvəlinə köçürür.
2. **Çoxmərhələli tamamlanma ardıcıllığı (`CompleteActiveGameUseCase`):** Oyun bitiriləndə eyni axında 4 fərqli vəziyyət dəyişikliyi koordinasiya olunur: sıralama + müddət hesablanması → `match_history` yazılması → `MatchRosterGateway` ilə `players` statistikasının yenilənməsi → `active_game` və `active_match_players` təmizlənməsi. İstənilən addımda `AppResult.Error` yaranarsa növbəti dağıdıcı addımlar icra edilmir.
3. **Sərhəd halları (Edge Cases):** Minimum 2 oyunçu məhdudiyyəti, aktiv oyun olmadıqda `CompleteActiveGameUseCase`-in `DataError.Local.NOT_FOUND` qaytarması, 1 dəqiqədən qısa oyunların `coerceAtLeast(1)` ilə 1 dəqiqə kimi qeyd edilməsi, eyni qələbə sayına malik oyunçuların `totalScore` üzrə sıralanması.

---

## 3. "Çətin Hissə" Üçün Given–When–Then Ssenariləri

### Ssenari 1: Minimum oyunçu sayı təmin edilmədən oyun başlada bilməmə
- **Given:** Lokal `players` bazasında yalnız 1 oyunçu (`"Əli"`) qeydiyyatdadır.
- **When:** İstifadəçi Aktiv Oyun arenasında mərkəzi `START` düyməsinə toxunur.
- **Then:** Yeni oyun dialoqu açılmır / oyun başlamır, istifadəçiyə ən azı 2 oyunçu tələb olunduğu barədə məlumat göstərilir və `active_game` cədvəli boş qalır.

### Ssenari 2: Oyun başladıldıqda iştirakçıların izolyasiya olunmuş snapshot-ının yaradılması
- **Given:** `players` bazasında 3 oyunçu (`"Əli"`, `"Aysel"`, `"Murad"`) mövcuddur və aktiv oyun yoxdur.
- **When:** İstifadəçi `"Şahmat Turniri"` adı və `maxRounds = 3` ilə `AddNewGameUseCase` əməliyyatını icra edir, daha sonra `Add Player` ekranında `"Murad"` oyunçusunu siyahıdan silir.
- **Then:** `active_match_players` cədvəlində `"Əli"`, `"Aysel"` və `"Murad"` hamısı `score = 0` ilə qorunur; aktiv oyun `currentRound = 1` vəziyyətində pozulmadan davam edir.

### Ssenari 3: Raundun xalları sıfırlayaraq kilidlənməsi
- **Given:** Aktiv oyun `currentRound = 1`, `maxRounds = 3` vəziyyətindədir və iştirakçı xalları `Əli = 25`, `Aysel = 40`-dır.
- **When:** İstifadəçi `LockRoundUseCase(Params(resetScores = true))` əməliyyatını təsdiqləyir.
- **Then:** Bütün aktiv iştirakçıların xalları `0`-a sıfırlanır və aktiv oyunun `currentRound` dəyəri `2` olur.

### Ssenari 4: Raundun xalları qoruyaraq kilidlənməsi
- **Given:** Aktiv oyun `currentRound = 1`, `maxRounds = 3` vəziyyətindədir və iştirakçı xalları `Əli = 25`, `Aysel = 40`-dır.
- **When:** İstifadəçi `LockRoundUseCase(Params(resetScores = false))` əməliyyatını seçir.
- **Then:** İştirakçıların xalları dəyişməz qalır (`Əli = 25`, `Aysel = 40`) və `currentRound` dəyəri `2` olur.

### Ssenari 5: Aktiv oyunun bitirilməsi, sıralama və statistikaların yenilənməsi
- **Given:** Aktiv oyun (`"Catan"`, `createdAt = now - 42 dəqiqə`) davam edir; aktiv iştirakçı xalları `Aysel = 180`, `Əli = 120`, `Tural = 90`-dır.
- **When:** İstifadəçi `CompleteActiveGameUseCase` əməliyyatını icra edir.
- **Then:**
  - `calculateRanks()` nəticəsi: `Aysel (rank = 1)`, `Əli (rank = 2)`, `Tural (rank = 3)`.
  - `durationMinutes = 42` olaraq `match_history` cədvəlinə yazılır.
  - `MatchRosterGateway.recordMatchOutcome` çağırılır: `Aysel` üçün `wins += 1, totalScore += 180`; `Əli` və `Tural` üçün `losses += 1` və müvafiq xallar əlavə edilir.
  - `active_game` və `active_match_players` cədvəlləri tam təmizlənir.

### Ssenari 6: Aktiv oyun olmadığı halda bitirmə cəhdi (Sərhəd halı)
- **Given:** `active_game` cədvəli boşdur (`getActiveGame()` → `AppResult.Success(null)`).
- **When:** `CompleteActiveGameUseCase` çağırılır.
- **Then:** Əməliyyat `AppResult.Error(DataError.Local.NOT_FOUND)` qaytarır, `match_history`-yə heç bir qeyd yazılmır və oyunçu statistikaları dəyişmir.

### Ssenari 7: Çox qısa oyunların müddətinin hesablanması
- **Given:** Aktiv oyun 10 saniyə əvvəl başladılıb (`endTimeMillis - createdAt = 10_000 ms`).
- **When:** `Game.calculateDurationMinutes(endTimeMillis)` hesablanır.
- **Then:** Nəticə `0` əvəzinə minimum `1` dəqiqə qaytarır (`coerceAtLeast(1)`).

### Ssenari 8: Liderlik cədvəlində eyni qələbə sayında xala görə sıralama (Tie-Breaking)
- **Given:** `players` cədvəlində 3 oyunçu var: `Əli (wins = 3, totalScore = 400)`, `Aysel (wins = 3, totalScore = 520)`, `Tural (wins = 4, totalScore = 300)`.
- **When:** `ObserveLeaderboardUseCase` (`toRankedEntries()`) icra olunur.
- **Then:** Sıralama bu şəkildə olur: `#1 Tural` (4 qələbə), `#2 Aysel` (3 qələbə, 520 xal), `#3 Əli` (3 qələbə, 400 xal).
