# Android Node.js Runtime Decision

Status: **investigation / not yet approved for production**  
Date: 2026-12-23

## Requirements

The existing WhatsApp bot declares Node.js `>=20` and pins Baileys
`6.7.24`. The Android app therefore must embed a real Node.js runtime that
satisfies that engine requirement. Setting `engine-strict=false`, bypassing
npm engine checks, or changing the package metadata does not establish runtime
compatibility.

The first supported target should be Android `arm64-v8a`. Other ABIs can be
added after device coverage is available.

## Findings

### Official nodejs-mobile

The official `nodejs-mobile/nodejs-mobile` release line currently exposes
Node.js `18.20.4` as its latest published release. It has Android binaries,
but Node 18 is below this bot's declared Node >=20 requirement.

Decision: **do not use the official v18.20.4 binary for this bot**.

### Node 24 mobile fork candidate

The `fogtape/nodejs-mobile` repository describes a Node.js 24 LTS mobile
recipe and Android `libnode.so` artifacts for arm64-v8a, armeabi-v7a, and
x86_64. The repository describes its `recipe` branch as Node 24.22.1 and its
release assets as preview/prerelease builds.

Decision: **candidate for a controlled compatibility spike only**. Do not
vendor an unverified binary or treat a prerelease as a production dependency.
Before adoption, pin an immutable release/tag and source commit, verify
checksums and license, inspect Android ABI/page-size requirements, and build
a reproducible artifact in CI.

## Compatibility spike acceptance criteria

1. Embed the selected runtime in a minimal Android app and confirm
   `process.version` reports Node >=20 on a physical ARM64 device.
2. Run a smoke test for the exact bot dependency lock/tree, especially
   Baileys 6.7.24, WebSocket, TLS, crypto, DNS, streams, timers, and filesystem.
3. Check every transitive native addon. The current bot has optional `sharp`;
   Android must either supply a compatible build or reliably use the existing
   ffmpeg fallback. Do not assume desktop prebuilds work on Android.
4. Verify the runtime's process/thread model and shutdown behavior. Do not
   assume that child processes, signals, or native module loading behave like
   desktop Linux.
5. Verify foreground-service operation, notification, reconnect behavior,
   memory use, and battery behavior on supported Android versions.
6. Publish the exact runtime source revision, binary checksum, ABI, NDK
   version, and test results before enabling Start/Stop in the UI.

## Multi-instance architecture

Do not launch multiple bots by mutating global `process.env` between starts.
The existing bot is built around module-level state and a startup module that
registers process-level signal handlers. Multiple independent instances need
an explicit per-instance configuration and lifecycle boundary.

Preferred sequence:

1. Extract a bot instance factory that accepts immutable configuration and
   owns its Baileys socket, auth directory, data directory, timers, HTTP
   listener (or disables the panel), and log/event callbacks.
2. Keep `node bot.js` as a backward-compatible single-instance CLI wrapper.
3. Run one isolated runtime context per bot only after the embedded runtime's
   concurrency model is proven. If contexts cannot safely isolate modules,
   use separate supported runtime processes; do not simulate isolation with
   shared module globals.
4. Store each instance's auth and data beneath the app-private sandbox. Never
   share WhatsApp credentials between instances.

## Current product status

The Android app remains a profile-management scaffold. It must continue to
show that the runtime is unavailable until the compatibility spike passes.
No APK or on-device runtime test is claimed by this decision record.
