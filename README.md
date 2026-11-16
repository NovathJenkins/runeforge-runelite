# RuneForge.tools DPS Calculator

![RuneForge](icon.png)

One click on the **RuneForge sidebar button** opens your currently worn equipment in RuneForge Basic calc. This is a manual export from RuneLite, not a website-to-client connection. It is not yet submitted to or approved by the Plugin Hub.

## Use

1. Open the plugin configuration and turn on **Enable worn gear export**. The plugin starts enabled after installation, but export permission defaults off.
2. Log in and equip the gear you want to calculate.
3. Click the **RuneForge icon** in RuneLite's toolbar. RuneForge opens a new Basic setup; existing setups are preserved.

The website copies target and levels from its active Basic setup. Verify these settings. Loaded blowpipe darts, quiver contents, charged-weapon settings, spellbooks, prayers and boosted skills are not exported. This version exports only the eleven visible worn-slot item IDs. Empty slots remain empty. Unknown items fail the import rather than silently substituting gear.

## Efficiency and privacy

- No API requests, HTTP server, WebSocket server, telemetry, timers, tick/frame listeners, scene scans, player tracking or disk writes.
- No third-party runtime libraries. Only RuneLite's provided API/UI classes and the JDK.
- One login-state check and one worn-item-container lookup per accepted click, followed by eleven slot reads. The item snapshot is collected on the client thread; browser opening is dispatched through RuneLite's `LinkBrowser` off that thread.
- At most one export is queued; repeat clicks within two seconds are ignored. Disabling the plugin invalidates queued work and removes its toolbar action. Disabling export consent before dispatch prevents a pending export from opening.
- The destination is fixed to `https://runeforge.tools/`. There is no configurable endpoint or remotely provided command.
- IDs are carried in a bounded URL fragment, not a query string. Browsers do not send fragments in the page request. The website reads and clears the fragment, validates every slot, and saves a new setup locally. Opening the website still sends your IP address and normal browser request metadata to its host. Browser history/sync, extensions and RuneLite's own debug/failure logging can retain the URL; do not treat the fragment as encrypted or secret.
- No names, credentials, account identifiers, chat, locations, bank contents, other-player information or game input are read.

## Build and local test

Use JDK 17 to run Gradle 8.10; compiled plugin bytecode targets **Java 11**. RuneLite is pinned to **1.13.6**, the Plugin Hub version checked on 2026-11-15. The standard Hub build uses its own current client version.

```sh
./gradlew test --no-daemon
./gradlew run
```

On Windows use `gradlew.bat`. The Gradle wrapper and SHA-256-pinned distribution come from RuneLite's official example plugin. Runtime code is independently written and BSD-2-Clause licensed. RuneForge's calculator remains under its existing GPL license.

The owner has confirmed the branded sidebar export works in-game. Additional manual edge checks are recorded separately in REVIEW.md. Only you should operate the game client. A successful compile or unit test does not establish that an in-game export works. Follow RuneLite's [Jagex account development-client instructions](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts) if needed. Use the manual checks in [REVIEW.md](REVIEW.md) before submission.

## Submission status

This directory is a standalone plugin project staged inside RuneForge's private repository. Publish **only this directory** to a new public plugin repository after manual testing and owner approval; do not make the private calculator repository public. Follow [Plugin Hub submission instructions](https://github.com/runelite/plugin-hub). No submission or approval is implied by this source or its version.
