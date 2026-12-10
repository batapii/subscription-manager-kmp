# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project state

Freshly generated from the JetBrains KMP wizard — still template code (Greeting/Platform samples). The stack (DB, DI, networking, backend/auth) is undecided: ask before adding any major library.

## Modules

- `:core` — shared by apps and server. Targets: android, iosArm64, iosSimulatorArm64, jvm (only so `:server` can use it), js, wasmJs.
- `:app:shared` — Compose Multiplatform UI. Targets: android, iosArm64, iosSimulatorArm64 (static framework `Shared`), js, wasmJs. **No desktop/jvm target** — the README's jvmMain/Desktop mention is stale; supported clients are Android, iOS, Web only.
- `:app:androidApp` — thin Android shell. `:app:webApp` — web entry (source set `webMain`, shared by js + wasmJs). `app/iosApp` — SwiftUI shell, open in Xcode.
- `:server` — Ktor (Netty, port 8080).

Android library modules use the new `com.android.kotlin.multiplatform.library` plugin (`kotlin { android { ... } }`), not `androidTarget()`. Versions live in `gradle/libs.versions.toml`.

## Commands

- Android: `./gradlew :app:androidApp:assembleDebug`
- Server: `./gradlew :server:run`
- Web: `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun` (or `jsBrowserDevelopmentRun`)
- iOS: build from Xcode (`app/iosApp`); its build phase runs `./gradlew :app:shared:embedAndSignAppleFrameworkForXcode`. Device runs need `TEAM_ID` in `app/iosApp/Configuration/Config.xcconfig`.
- Tests:
  - `./gradlew :app:shared:testAndroidHostTest` (not `testDebugUnitTest`)
  - `./gradlew :app:shared:iosSimulatorArm64Test`
  - `./gradlew :app:shared:jsTest` / `:app:shared:wasmJsTest`
  - `./gradlew :server:test`

## Conventions

- Write code comments, commit messages, and UI strings in Japanese.
- expect/actual files are named `Platform.<target>.kt`; web code shared by js + wasmJs goes in `webMain`/`webTest`.
- No linter/formatter configured; follow `kotlin.code.style=official`.
