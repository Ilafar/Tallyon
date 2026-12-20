# ADR-002: Texnologiya Yığını Seçimi (KMP, Compose Multiplatform, Room KMP, Koin)

- **Status:** Qəbul edilib (Accepted)
- **Tarix:** 2026-12-01
- **Müəlliflər:** Tallyon komandası

---

## Kontekst

Tallyon tətbiqinin həm Android, həm iOS, həm də masaüstü (Windows/macOS/Linux Desktop) cihazlarda eyni biznes məntiqi, eyni lokal SQLite bazası və ardıcıl UI ilə işləməsi hədəflənir. Eyni zamanda komanda tip-təhlükəsiz, müasir, test oluna bilən və qalıcı lokal verilənlər bazası dəstəkləyən texnologiyalar seçməlidir.

---

## Qərar

Aşağıdakı əsas texnologiya yığını seçildi:

1. **Kotlin Multiplatform (`2.4.20`) + Compose Multiplatform (`1.12.0`):**
   - Biznes məntiqi (`domain`/`data`) və deklarativ UI (`presentation`) bir dəfə `commonMain` daxilində yazılır və Android, iOS (`Shared.framework`), Desktop (JVM) üçün yerli (native/JVM) kod kimi kompilyasiya olunur.
2. **AndroidX Room KMP (`2.8.5`) + `BundledSQLiteDriver` (`2.7.1`) + KSP (`2.3.12`):**
   - Kompilyasiya vaxtı SQL sorğu yoxlaması, tip-təhlükəsiz DAO-lar, reaktiv `Flow` müşahidəsi və bütün platformalarda eyni SQLite mühərriki.
3. **Koin (`4.2.2`):**
   - Saf Kotlin Multiplatform DI (Hilt kimi Android-only məhdudiyyəti yoxdur, `koinViewModel()` ilə Compose inteqrasiyası sadədir).
4. **Kotlinx Coroutines (`1.11.0`) + Napier (`2.7.1`):**
   - Strukturlaşdırılmış paralellik (`StateFlow`, `Channel`, `viewModelScope`) və çoxplatformalı strukturlu loglama.
5. **Material Design 1 (`MaterialTheme` üzərindən):**
   - Bütün rənglər, tiplər və künclər `MaterialTheme` tokenlərindən gəlir (İşıqlı/Qaranlıq sistem rejimi dəstəyi ilə).

---

## Nəzərdən Keçirilən Alternativlər

| Sahə | Alternativ | Niyə Seçilmədi? |
| :--- | :--- | :--- |
| **Çoxplatformalı Framework** | **Flutter (Dart)** | Komandanın əsas bilik və karyera hədəfi Kotlin/Android ekosistemidir; KMP mövcud Kotlin/Android alətlərindən (Room, ViewModel, Coroutines) birbaşa yararlanmağa imkan verir. |
| **Çoxplatformalı Framework** | **React Native (JS/TS)** | Bridge/runtime əlavə yükü və Kotlin-in güclü statik tip/sealed class təhlükəsizliyindən məhrum olma. |
| **Ayrı-ayrı Native Tətbiqlər** | **Kotlin (Android) + Swift (iOS)** | Eyni biznes məntiqinin (oyun dövrü, sıralama, xəta idarəsi) iki dəfə yazılması və sinxronizasiya riskinin artması. |
| **Lokal Verilənlər Bazası** | **SQLDelight** | SQLDelight güclüdür, lakin Room KMP rəsmi AndroidX ekosistemi ilə (Lifecycle, KSP, standart `@Entity`/`@Dao`) birbaşa inteqrasiya olunur. |
| **DI Framework** | **Dagger / Hilt** | Yalnız Android/JVM-ə bağlıdır, iOS (`iosArm64`) KMP hədəfini dəstəkləmir. |

---

## Nəticələr və Məhdudiyyətlər

### Müsbət
- Tək kod bazası ilə Android, iOS (hətta Windows-dan `xcross` vasitəsilə fiziki iPhone-a) və Desktop (JVM) buraxılışları.
- Room + KSP sayəsində SQL sintaksis və tip xətaları işləmə vaxtında yox, kompilyasiya vaxtında aşkarlanır.
- Bütün əsas kitabxanalar açıq mənbəli və tanınmış lisenziyalara (Apache 2.0) malikdir.

### Məhdudiyyətlər
- **Web (`js`/`wasmJs`) hədəfi:** Room KMP hazırda brauzer SQLite sürücüsünü dəstəkləmədiyi üçün `:shared` modulu Android, iOS və Desktop hədəflərinə fokuslanıb (`webApp` modulu gələcək genişləndirmə şablonu kimi saxlanılıb).
- **Windows-da iOS qurulması:** `kotlin.native.enableKlibsCrossCompilation=true` və `-Xklib-duplicated-unique-name-strategy=allow-first-with-warning` konfiqurasiyası tələb olunur.
