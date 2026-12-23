# Multi-instance storage and runtime boundary

The Android profile manager now allocates a private directory tree for every profile:

```text
files/bots/<instance-id>/
  project/
  auth/
  data/
  logs/
```

The WhatsApp credentials for one profile must never be shared with another profile. Removing a profile removes only that profile's directory tree.

## Existing Node bot compatibility

The existing `node bot.js` command remains the legacy single-instance entry point. Its defaults are unchanged:

- auth: `bot/auth`
- data: `bot/data`
- HTTP control port: `3000`

The bot configuration now accepts process-scoped overrides so a future Android service can launch one Node process per profile without mutating global environment variables inside a shared process:

- `BOT_INSTANCE_ID`: diagnostic instance identifier (defaults to `default`)
- `AUTH_DIR`: that process' Baileys multi-file auth directory
- `DATA_DIR`: that process' database and generated owner-token directory
- `PORT`: that process' HTTP control port
- `BOT_NAME`, `OWNER_NUMBER`, `PAIR_NUMBER`, and the other existing environment options remain supported

Example (run from the `bot/` directory):

```sh
BOT_INSTANCE_ID=alpha AUTH_DIR=/private/bots/alpha/auth DATA_DIR=/private/bots/alpha/data PORT=3101 node bot.js
BOT_INSTANCE_ID=beta  AUTH_DIR=/private/bots/beta/auth  DATA_DIR=/private/bots/beta/data  PORT=3102 node bot.js
```

Each instance must have a unique auth directory, data directory, and port. Do not launch multiple instances with the default paths.

## Android runtime gate

This is storage and process-isolation groundwork, not a claim that WhatsApp can already run inside the APK. The Android app still needs a verified Node.js >=20 ARM64 runtime, a foreground service/process supervisor, secure environment/config injection, lifecycle handling, and device tests before Start/QR/pairing controls are enabled.

Never place owner tokens or WhatsApp credentials in exported/shared storage or logs.
