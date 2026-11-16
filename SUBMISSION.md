# Plugin Hub submission package

Status: prepared locally; not published, submitted or approved.

## Public repository

Proposed name: `NovathJenkins/runeforge-runelite`.
Plugin listing name: **RuneForge.tools DPS Calculator**. Search tags: `dps,calc,calculator,equipment,gear`.
Description: `Manually export worn equipment from RuneLite to the RuneForge.tools DPS calculator.`

Publish only this standalone directory, with its own new Git history. Do not publish the parent RuneForge repository or its history. Include the tracked source, resources, documentation, BSD-2-Clause license, Gradle configuration and wrapper. Exclude build output, Gradle caches, IDE files, game profiles, logs and user data. The existing `.gitignore` covers development output.

The root `icon.png` is a 48-by-48 PNG for the Hub listing. The bundled sidebar icon is the RuneForge logo. The plugin is version 0.1.0 and remains a development preview until review.

## Marker

After publishing and verifying the public commit, create `plugins/runeforge` on a feature branch of a fork of `runelite/plugin-hub`:

```properties
repository=https://github.com/NovathJenkins/runeforge-runelite.git
commit=<full 40-character public plugin commit SHA>
```

The placeholder is intentional: do not use the parent private repository commit, a branch name, or a shortened hash. Verify the public repository is readable without authentication and the marker matches its exact source. Recheck the Hub's `runelite.version` and build before submission.

## Pull-request title

Add RuneForge.tools DPS Calculator

## Pull-request body

RuneForge adds an opt-in sidebar action that opens the user's currently worn equipment in the RuneForge Basic calculator. It targets a separate calculator destination, with no dependency on WikiSync or changes to the existing Wiki export.

Each accepted click checks login state and reads eleven worn equipment slots on the client thread. RuneLite's LinkBrowser opens a fixed HTTPS destination. Item IDs are encoded in a bounded URL fragment; there are no account identifiers, bank contents, inbound servers, direct API requests, background synchronization, tick listeners or additional runtime dependencies. Export consent defaults off and includes the third-party-server warning. Rapid clicks are throttled and queued actions are invalidated on shutdown.

The site validates the equipment IDs and creates a new Basic setup. It does not import levels, prayers, spellbooks, loaded darts or quiver contents; these limitations are documented. Visiting the website exposes normal browser request metadata to its host, and the fragment may remain in browser/debug history even though it is not sent in the HTTP page request.

Validation: Java 11 bytecode target against RuneLite 1.13.6; four passing URL/protocol unit tests. The owner manually confirmed the branded sidebar action opens worn equipment in the calculator. The owner also confirmed consent-off, logged-out, rapid-double-click and disable/re-enable checks passed. Other manual edge cases are documented in REVIEW.md and are not claimed as completed.

Generated-by: OpenAI Codex

## Final submission checks

- Consent off, logged out, rapid clicks and disable/re-enable: owner confirmed passed. Additional representative empty/two-handed/protected equipment checks remain documented in REVIEW.md.
- Confirm the public source contains only the intended plugin files and the license/icon are present.
- Replace the marker placeholder with the public commit and verify it.
- Submit one pull request; address review feedback in that same pull request by updating its pinned commit.
- Do not describe the plugin as Hub-approved until it has been accepted.

References: [submission instructions](https://github.com/runelite/plugin-hub), [review policy](https://github.com/runelite/runelite/wiki/Plugin-Hub-Review).
