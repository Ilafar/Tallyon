# Tallyon — Lokal Verilənlər Bazası Dizaynı və Room KMP Planı

> **Status:** Tətbiq edilib (Hazırda layihədə Room KMP `2.8.5` + `BundledSQLiteDriver` aktivdir və `AppDatabase` 4 cədvəl ilə işləyir).

---

## 1. Kontekst və Məqsəd

Tallyon-un ilkin prototip mərhələsində bütün məlumatlar (oyunçu siyahısı, xallar, liderlik cədvəli və tarixçə) yalnız yaddaşda saxlanılırdı və ekranlar bir-birindən ayrı idi. Bu arxitektura sənədi **Room KMP** və **SQLite** əsasında vahid lokal məlumat mənbəyinin (Single Source of Truth) necə layihələndirildiyini izah edir.

### Əsas Məqsədlər
1. Oyunçu siyahısının, aktiv oyunun, aktiv matç iştirakçılarının və oyun tarixçəsinin tətbiq bağlandıqdan sonra qalıcı olması.
2. Android, iOS və Desktop (JVM) platformalarında eyni SQLite mühərrikinin (`BundledSQLiteDriver`) işləməsi.
3. Hər feature modulunun (`player`, `match`) öz DAO, Entity və Repository siniflərinə sahib olması, `AppDatabase` kompozisiyasının isə `app/local/` daxilində toplanması.

---

## 2. Verilənlər Bazası Sxemi (`app_database.db`)

`shared/src/commonMain/kotlin/com/tallyon/app/app/local/AppDatabase.kt`:

```kotlin
@Database(
    entities = [
        PlayerEntity::class,
        ActiveGameEntity::class,
        ActiveMatchPlayerEntity::class,
        MatchHistoryEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun gameDao(): GameDao
    abstract fun activeMatchPlayerDao(): ActiveMatchPlayerDao
    abstract fun historyDao(): HistoryDao
}
```

### Cədvəllər və Münasibətlər

1. **`players` (`PlayerEntity` — `player` modulu)**
   - Sütunlar: `id` (PK, autoGenerate), `name`, `emblem`, `accent`, `totalScore`, `wins`, `losses`.
   - İstifadə: Oyunçu siyahısı və ümumi liderlik cədvəli (`ObserveLeaderboardUseCase`).

2. **`active_game` (`ActiveGameEntity` — `match` modulu)**
   - Sütunlar: `id` (sabit `1` — eyni anda ən çox bir aktiv oyun), `name`, `currentRound`, `maxRounds`, `createdAt`.
   - İstifadə: Aktiv matçın meta məlumatı və raund sayğacı.

3. **`active_match_players` (`ActiveMatchPlayerEntity` — `match` modulu)**
   - Sütunlar: `playerId` (PK), `name`, `emblem`, `accent`, `score`.
   - İstifadə: Aktiv oyun başladılan anda `MatchRosterGateway` vasitəsilə `players` siyahısından götürülən **izolyasiya olunmuş snapshot**. Bu cədvəl sayəsində aktiv oyun davam edərkən istifadəçi `Add Player` ekranında oyunçu əlavə etsə və ya silsə belə, cari matçın iştirakçıları və xalları pozulmur.

4. **`match_history` (`MatchHistoryEntity` — `match` modulu)**
   - Sütunlar: `id` (PK, autoGenerate), `title`, `durationMinutes`, `createdAt`, `participantsJson` (və ya seriyalaşdırılmış iştirakçı siyahısı).
   - İstifadə: Bitirilmiş oyunların xronoloji arxivi.

---

## 3. Çoxplatformalı Platforma Konfiqurasiyası (`expect` / `actual`)

Room bazasının fayl yolunu hər əməliyyat sistemi fərqli təyin etdiyi üçün `DatabaseFactory` `expect`/`actual` mexanizmi ilə yazılıb:

- **Android (`androidMain`):** `context.getDatabasePath(AppDatabase.DB_NAME)`
- **iOS (`iosMain`):** `NSDocumentDirectory` / `AppDatabase.DB_NAME`
- **Desktop JVM (`jvmMain`):**
  - Windows: `%APPDATA%\Tallyon\app_database.db`
  - macOS: `~/Library/Application Support/Tallyon/app_database.db`
  - Linux: `~/.local/share/Tallyon/app_database.db`

Bütün platformalarda `BundledSQLiteDriver()` və `Dispatchers.IO` qoşulur ki, SQLite versiya fərqləri (Android OEM-ləri vs iOS vs JVM) aradan qaldırılsın.

---

## 4. KSP və Sxem Miqrasiyaları

`shared/build.gradle.kts` faylında Room Gradle plagini və KSP konfiqurasiya olunub:
- `room { schemaDirectory("$projectDir/schemas") }` — sxem versiyalarının ixracı və gələcək avtomatik/manual miqrasiyalar (`Migration(1, 2)`) üçün qovluq təyin edilib.
- KSP generatorları: `kspAndroid`, `kspIosArm64`, `kspIosSimulatorArm64`, `kspJvm`.

### Gələcək Sxem Miqrasiyası Strategiyası
Hazırda baza `version = 1` mərhələsindədir. Gələcəkdə cədvəl dəyişikliyi (məsələn yeni sütun əlavə edilməsi) lazım olduqda:
1. `@Database` annotasiyasında `version` artırılır və `exportSchema = true` aktiv edilir.
2. `shared/schemas/` qovluğunda JSON sxem fərqləri qeydə alınır.
3. `addMigrations(MIGRATION_1_2)` ilə məlumat itkisi olmadan miqrasiya yazılır və testlə yoxlanır.

---

## 5. Web Hədəfi Qeydi (`js` / `wasmJs`)

AndroidX Room KMP hazırda Android, iOS və JVM hədəflərini dəstəkləyir, brauzer (JS/Wasm) SQLite sürücüsünü dəstəkləmir. Buna görə `shared` modulu Android, iOS və JVM hədəflərinə fokuslanıb; gələcəkdə tam Web dəstəyi lazım olduqda Repository interfeysləri dəyişdirilmədən `InMemory` və ya `IndexedDB` əsaslı adapter əlavə edilə bilər.
