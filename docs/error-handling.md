# Tallyon — Xəta İdarəetmə Arxitekturası (Error Handling)

Bu sənəd **Tallyon** layihəsində Clean Architecture qatları boyunca xətaların necə tutulmasını, daşınmasını, loglanmasını və istifadəçiyə göstərilməsini müəyyən edir.

---

## 1. Qatlar Üzrə Məsuliyyət Bölgüsü

```text
DataSource (Room DAO) ──► real exception atır (heç vaxt AppResult qaytarmır)
Repository            ──► exception-ları tutur (safeDbCall), AppResult<T, DataError> qaytarır
UseCase               ──► AppResult<T, DomainError> qaytarır (biznes qaydaları / validasiya əlavə edir)
ViewModel             ──► AppResult-ı emal edir, xətanı UiText-ə çevirir (ErrorMapper)
UI (Composable)       ──► yalnız State vasitəsilə UiText görür; DataError və ya Throwable görmür
```

**Əsas prinsip:** `AppResult` Repository qatında başlayır və ViewModel qatında bitir. Repository-dən yuxarı qatlar heç vaxt xam exception (`Throwable`) görmür; aşağı qatlar isə `AppResult` haqqında məlumatlı deyil.

---

## 2. Əsas Tiplər (`core/domain/error/`)

- **`AppError`:** Bütün domen və verilənlər xətaları üçün ümumi marker interfeysi.
- **`AppResult<out D, out E : AppError>`:** Tip-təhlükəsiz nəticə konteyneri (`Success(data)` / `Error(error)`), `EmptyResult<E>` (`AppResult<Unit, E>`) və `map`, `onSuccess`, `onError` köməkçi funksiyaları.
- **`DataError : AppError`:**
  - `DataError.Local`: `DISK_FULL`, `NOT_FOUND`, `UNKNOWN` və s. lokal verilənlər bazası xətaları.
  - Gələcəkdə uzaq server (HTTP API) qoşulduqda `DataError.Network` (`NO_INTERNET`, `REQUEST_TIMEOUT`, `UNAUTHORIZED`, `SERVER_ERROR` və s.) eyni `sealed interface` altına əlavə edilir.
- **Xüsusiyyətə xas xətalar (məsələn `player/domain/error/AddPlayerError.kt`):**
  - `BlankName` — oyunçu adı boşdur.
  - `NameTooLong` — oyunçu adı 20 simvoldan uzundur.
  - `Data(error: DataError)` — verilənlər bazası xətasını domen xətasına bükür.

---

## 3. Repository Qatında Təhlükəsiz Çağırış (`core/data/local/SafeCall.kt`)

Bütün Room əməliyyatları `safeDbCall` köməkçisi daxilində icra olunur:

```kotlin
suspend inline fun <T> safeDbCall(
    crossinline block: suspend () -> T,
): AppResult<T, DataError.Local> = try {
    AppResult.Success(block())
} catch (e: CancellationException) {
    throw e // Coroutine ləğvini heç vaxt udmaq olmaz!
} catch (e: Throwable) {
    Napier.e(message = "Database error", throwable = e, tag = "DB")
    AppResult.Error(e.toLocalError())
}
```

### Vacib Qaydalar
1. **`CancellationException` mütləq yenidən atılmalıdır (`throw e`)** — əks halda Kotlin strukturlaşdırılmış paralelliyi (`viewModelScope` ləğvi) pozular.
2. **Loglama yalnız xətanın baş verdiyi nöqtədə (`safeDbCall`) bir dəfə aparılır** — ViewModel-də təkrar loglama dublikat stack trace yaradır.

---

## 4. UseCase Qatında Biznes Validasiyası

UseCase-lər `BaseUseCase<in P, out D, out E : AppError>` sinfindən törəyir və domen qaydalarını verilənlər bazasından əvvəl yoxlayır.

Nümunə (`AddPlayerUseCase`):
- Adın əvvəlindəki/sonundakı boşluqları silir və ilk hərfi böyüdür (`trim().replaceFirstChar(Char::titlecase)`).
- Boşdursa `AppResult.Error(AddPlayerError.BlankName)` qaytarır.
- Uzunluğu 20 simvoldan çoxdursa `AppResult.Error(AddPlayerError.NameTooLong)` qaytarır.
- Yalnız validasiyadan keçdikdən sonra `playerRepository.addPlayer(...)` çağırılır.

---

## 5. ViewModel və `UiText` Çevirməsi (`core/presentation/util/`)

ViewModel `AppResult` nəticəsini qəbul edir, `ErrorMapper` vasitəsilə `AppError`-u lokallaşdırıla bilən `UiText` tipinə çevirir və ya sahə xətası (`nameError: UiText?`) kimi `State`-ə yazır, ya da qlobal `SnackbarController` üzərindən istifadəçiyə bildiriş göndərir.

`sealed interface` üzərində `when` ifadəsi tam əhatəli (exhaustive) olduğu üçün gələcəkdə yeni xəta növü əlavə edildikdə Kotlin kompilyatoru bütün mapper-lərin yenilənməsini məcbur edir.

---

## 6. Reaktiv Müşahidə (`Flow`) və Tək-Dəfəlik Əməliyyatlar (`suspend`) — SSOT Prinsipi

Tallyon **Single Source of Truth (SSOT)** modelindən istifadə edir:

- **Lokal oxuma (davamlı müşahidə):** Room DAO-larından gələn reaktiv axınlar (`Flow<List<Player>>`, `Flow<Game?>`, `Flow<List<MatchRecord>>`) birbaşa UI vəziyyətini yeniləyir. Bazaya yazılan istənilən dəyişiklik avtomatik əks olunur.
- **Yazma / yeniləmə əməliyyatları:** `suspend` funksiyalar `AppResult<T, E>` qaytarır (məsələn `addPlayer`, `lockRound`, `completeActiveGame`).
- **Gələcək uzaq API inteqrasiyası üçün qayda:** Lokal `Flow` müşahidəsi ilə uzaq şəbəkə yeniləməsi heç vaxt eyni `Flow` daxilində qarışdırılmır — `observe*()` lokal bazanı dinləyir, `refresh*()` isə `suspend` olaraq şəbəkədən məlumat çəkib bazaya yazır. Beləliklə, şəbəkə kəsildikdə keşlənmiş məlumat ekranda qalır və ayrıca xəta bildirişi göstərilə bilir.
