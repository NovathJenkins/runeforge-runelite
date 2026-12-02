# Contributing

## Build and local test

Use JDK 17 to run Gradle 8.10. Compiled plugin bytecode targets **Java 11**. The development build pins RuneLite **1.13.6**; the Plugin Hub build uses its current client version.

```sh
./gradlew test --no-daemon
./gradlew run
```

On Windows, use `gradlew.bat`. The Gradle wrapper and SHA-256-pinned distribution come from RuneLite's official example plugin. Plugin code is BSD-2-Clause licensed; RuneForge's calculator retains its separate GPL license.

For Jagex accounts, follow RuneLite's [development-client instructions](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts). Perform the manual checks in [REVIEW.md](REVIEW.md) when changing export behavior. Unit tests do not establish that an in-game export works.

## Implementation constraints

Keep exports user-initiated and the destination fixed. Read equipment on the client thread and open the browser off that thread. Preserve click throttling and cancellation of queued work when the plugin or export setting is disabled.

Avoid background polling, tick/frame listeners, scene scans, inbound servers, direct API requests and additional runtime dependencies. Export only worn-slot item IDs, enabled combat-setting categories and an optional public game target; never account identifiers or bank contents. Target choices and pixel icons are bundled locally. See [PROTOCOL.md](PROTOCOL.md) for versioned fields and API references.
