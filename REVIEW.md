# Review preparation

Checked 2026-11-15 against:
- [Plugin Hub Review](https://github.com/runelite/runelite/wiki/Plugin-Hub-Review)
- [Rejected or Rolled-Back Features](https://github.com/runelite/runelite/wiki/Rejected-or-Rolled-Back-Features)
- [Official example agent guidelines](https://github.com/runelite/example-plugin/blob/master/AGENTS.md)
- [Plugin Hub creation/submission guide](https://github.com/runelite/plugin-hub)

## Decisions intended to reduce review risk

The published restrictions list plugins that expose player information over HTTP as not accepted. Existing WikiSync is not evidence that a new local bridge will receive the same permissions. This plugin therefore has no inbound server at all. It opens a fixed website only following an explicit toolbar click and opt-in. There are no remote instructions, background exports, combat recommendations, boss overlays, input automation, reflection, dynamic code loading, native code or additional runtime dependencies.

Java 11 target, `build=standard`, a unique package/config group, a permissive plugin-only license, and full lifecycle removal follow the example. No filesystem APIs or new config-backed data storage are used beyond RuneLite's own configuration. Build tooling and the development-client entry point are not shipped as plugin behavior. The standard Hub build may replace `build.gradle`; none of the safety properties depend on a custom Gradle validation hook.

## Review risks that remain

- RuneLite may prefer extending its existing Wiki export instead of another calculator plugin; the guide encourages avoiding fragmented overlapping plugins. Explain the fixed RuneForge destination and API-free transfer without claiming this guarantees acceptance.
- Explicit external navigation still opens a third-party website. Keep the opt-in warning, destination and limited data scope clear in the submission.
- This plugin avoids serving data; reviewers still decide whether the overall export flow is acceptable under current rules.
- Names, icon, API compatibility and practical behavior need manual review. Unit tests do not validate real client login/equipment transitions or OS browser launching.
- The source must be in a public **plugin-only** repository with reachable immutable commit before Hub submission. No private source credentials or local settings belong there.

## Manual checks before submitting

- Plugin enabled after installation; confirm a RuneForge sidebar action appears once. Export consent remains off by default.
- With export permission off, open the RuneForge panel and click **Open in RuneForge**: explain the setting without opening a browser. Enable permission and acknowledge RuneLite's warning.
- Logged out: **Open in RuneForge** should show a login message without exporting.
- Logged in: export normal gear, empty slots, a two-handed weapon, ornamented/protected variants and unarmed equipment. Check all eleven slots in the new Basic setup.
- Confirm existing Basic setups are untouched, the URL becomes `#basic`, and refreshing does not add another setup.
- For a blowpipe, select darts manually; no claim of loaded-dart or quiver export is made.
- Double-click RuneForge: no duplicate browser burst. Disable/re-enable the plugin: no duplicate toolbar action or stale browser launch. Revoke export consent before a queued action: no browser launch.
- Disable plugin: toolbar action disappears. Observe idle CPU/client behavior; there should be no scheduled work or network traffic from the plugin.
- Invalid/unknown item on the website: show an error and preserve saved setups. Denied local storage: no destructive replacement.

## Recorded manual results

### Version 1.1 local validation — 2026-12-02

The sidebar now opens a panel; its **Open in RuneForge** button performs the consent-gated export. Stats, prayer availability, attack style and spellbook each have an independent default-on option. The optional target picker is local and searchable, with bundled HiScores icons; its default preserves the website target.

Gradle `test jar` passes 14 Java tests, including the bounded versioned protocol, default options, permanent prayer unlock/level boundaries, stance labels, target catalog, keyboard selection and a headless 270-pixel panel render. Receiver tests cover all 16 combat-option combinations, private active-card inheritance, no invented locked fallback prayer, exact style slots, compatible spellbook handling and old links. TypeScript checks pass. These are local checks; the 1.1 client snapshot has not been exercised while logged into the game, and the prior owner-confirmed 0.1 export checks below do not validate the new fields.

Before publishing 1.1, manually check real base levels while boosted, accounts with and without prayer scrolls/Zeal, each optional toggle, Accuracy/Rapid/Longrange and staff casting, all four spellbooks, target search/reset, and consent revocation while work is queued. Verify omitted categories preserve the active website card where compatible. Source/API references and protocol scope are in [PROTOCOL.md](PROTOCOL.md).

2026-11-15: owner confirmed an in-game export opened a new Basic setup with worn gear (including a mystic steam staff). This confirms the normal export path. After restarting the development client, the owner also confirmed that the branded sidebar button works. The owner subsequently confirmed all four checks passed: export permission off, logged-out clicks, rapid double-clicks, and disabling/re-enabling the plugin. Representative protected variants, all-empty gear and the remaining website failure checks are not claimed as manually tested.

## Standalone validation

2026-11-15: copied the 20 intended plugin files to an isolated directory, without parent calculator source or game profiles. Gradle `test jar` passed all four tests against RuneLite 1.13.6. The 7,306-byte jar contains Java 11 classes and the sidebar resource, with no test classes. The listing icon is a valid 48-by-48 PNG. Diff whitespace checks and a source/document scan for credential patterns and machine paths passed. This is a local build, not the Plugin Hub CI or approval.

## Submission draft

See [SUBMISSION.md](SUBMISSION.md) for the proposed public repository, publication boundary, marker template and pull-request body.

## Suggested submission description

Adds a manually triggered RuneForge setup export. After opting in, **Open in RuneForge** snapshots eleven worn item IDs and enabled combat-setting categories on the client thread, then opens a fixed HTTPS calculator URL. An optional local target picker can replace the website target. Data stays in a URL fragment; no direct API request, inbound server, background synchronization or additional runtime dependency is used. Rate limiting and session invalidation bound queued work. The website validates the fragment, clears it and creates a separate Basic setup.

Include actual manual-test results, the public repository URL and exact commit when ready. Attribute assistance accurately, for example `Generated-by: OpenAI Codex`; do not copy another tool's attribution from the example verbatim. Do not submit until manual results exist.

## Plugin Hub feedback

PR #20806: removed `enabledByDefault = false` from the descriptor as requested by the review bot. Explicitly installed plugins start enabled; the separate external-export permission remains opt-in and defaults off.
