# Android Bot Manager (experimental scaffold)

This is the first native Android milestone for the existing ToolsWeb repository.
It is additive: the website, `bot/` source, Worker API, and current Termux
instructions are not removed or rewritten.

## Current state

- Native Kotlin Android application shell.
- Local instance-profile list (create/remove profiles).
- Runtime interface contract for future embedded Node.js integration.
- Explicit UI warning that WhatsApp bots cannot yet be started from this shell.

**This is not yet a working in-app WhatsApp runtime.** Do not treat this milestone
as a Termux replacement. The current bot package declares Node.js >=20 and uses
Baileys 6.7.24. Before enabling Start/Stop, the project needs a maintained Android
Node runtime at a compatible Node version, a reproducible Android build of its
native dependencies, and device tests for TLS, WebSocket, filesystem, QR/pairing,
background execution, and shutdown.

## Build

Open this `android/` directory in Android Studio with JDK 17 and Android SDK 35,
then build the `:app:assembleDebug` variant.

## Multi-instance design

Each instance must have an isolated project/config directory, WhatsApp auth
directory, data directory, log stream, and lifecycle. The preferred first
implementation is one Android-owned runtime host with isolated bot contexts only
after the current singleton globals are refactored. If that is not safe, use one
runtime process per instance. Never share Baileys auth state between instances.

## Next engineering gates

1. Select and pin an Android Node.js runtime that satisfies Node >=20.
2. Prove the existing bot dependency tree works on Android ARM64.
3. Refactor `bot/bot.js` so configuration, auth state, database, HTTP panel,
   and socket lifecycle are instance-scoped instead of process-global.
4. Add an Android foreground service with notification and explicit stop action.
5. Connect QR/pairing events and logs to the native UI.
6. Add automated build and device/instrumentation tests before declaring support.

The app must request only scoped access to a user-selected project directory.
Secrets and WhatsApp auth files must remain private to the app sandbox.
