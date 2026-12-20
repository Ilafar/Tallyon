This is a Kotlin Multiplatform project targeting Android, iOS, Web, Desktop (JVM).

* [/iosApp](./iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/shared](./shared/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./shared/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./shared/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./shared/src/jvmMain/kotlin)
    folder is the appropriate location.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :androidApp:assembleDebug`
- Desktop app:
  - Hot reload: `./gradlew :desktopApp:hotRun --auto`
  - Standard run: `./gradlew :desktopApp:run`
- Web app:
  - Wasm target (faster, modern browsers): `./gradlew :webApp:wasmJsBrowserDevelopmentRun`
  - JS target (slower, supports older browsers): `./gradlew :webApp:jsBrowserDevelopmentRun`
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it from there.

## About Tallyon

**Tallyon** is a cross-platform live scorekeeping and competitive match tracker built with **Kotlin Multiplatform**, **Compose Multiplatform**, **Room KMP**, and **Koin DI**, structured as a Feature-based Modular Monolith following **Clean Architecture** and strict **MVI** unidirectional data flow.

### Key Features
- **Active Match Arena:** Circular player radar, round tracking, one-tap score adjustments (`-1`, `+1`, `+5`, `+10`), custom score editor, round locking, and crash-safe persistence across restarts.
- **All-Time Leaderboard:** Top-3 champion podium and ranked player standings with cumulative points and win/match (`W / M`) records.
- **Player Roster & Customization:** Create up to 10 players with validated names, 12 selectable emblems, 5 accent colors, and two-step confirmation protection for roster resets.
- **Match History:** Automatic archival of finished games with duration, match champion spotlight, and full final standings.

### Screenshots

<table>
  <tr>
    <td align="center"><img src="./docs/screenshots/match-arena.png" alt="Active Match Arena" width="200" /><br /><sub><b>Active Match Arena</b></sub></td>
    <td align="center"><img src="./docs/screenshots/leaderboard.png" alt="Leaderboard" width="200" /><br /><sub><b>Leaderboard</b></sub></td>
    <td align="center"><img src="./docs/screenshots/add-player.png" alt="Add Player" width="200" /><br /><sub><b>Add Player</b></sub></td>
    <td align="center"><img src="./docs/screenshots/match-history.png" alt="Match History" width="200" /><br /><sub><b>Match History</b></sub></td>
  </tr>
</table>

### Documentation
- [Project Overview](./docs/project-overview.md)
- [Requirements & User Stories](./docs/requirements.md)
- [C4 Architecture Diagrams](./docs/c4-architecture.md)
- [Error Handling](./docs/error-handling.md)
- [ADR-001: Architecture Decision](./docs/adr/001-architecture-decision.md) · [ADR-002: Technology Selection](./docs/adr/002-technology-selection.md)

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html),
[Compose Multiplatform](https://kotlinlang.org/compose-multiplatform/),
[Kotlin/Wasm](https://kotl.in/wasm/)…

We would appreciate your feedback on Compose/Web and Kotlin/Wasm in the public Slack channel [#compose-web](https://slack-chats.kotlinlang.org/c/compose-web).
If you face any issues, please report them on [YouTrack](https://youtrack.jetbrains.com/newIssue?project=CMP).
