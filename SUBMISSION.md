# Plugin Hub submission package

Status: the initial submission was accepted on 2026-11-16. This directory contains plugin 1.1; the [current Plugin Hub marker](https://github.com/runelite/plugin-hub/blob/master/plugins/runeforge) determines which public commit is distributed.

Public source: https://github.com/NovathJenkins/runeforge-runelite

Historical initial submitted commit: `313449d6e67648fad182a5e9b0014bba7768b54e` (plugin-only history).

Initial Plugin Hub PR (merged): https://github.com/runelite/plugin-hub/pull/20806

Historical initial fork branch: `NovathJenkins/plugin-hub:codex/add-runeforge`. Only `plugins/runeforge` changed.

## Public repository

Public repository: `NovathJenkins/runeforge-runelite`.
Plugin listing name: **RuneForge.tools DPS Calculator**. Search tags: `dps,calc,calculator,equipment,gear`.
Description: `Manually export worn equipment from RuneLite to the RuneForge.tools DPS calculator.`

Publish only this standalone directory, with its own new Git history. Do not publish the parent RuneForge repository or its history. Include the tracked source, resources, documentation, BSD-2-Clause license, Gradle configuration and wrapper. Exclude build output, Gradle caches, IDE files, game profiles, logs and user data. The existing `.gitignore` covers development output.

The root `icon.png` is a 48-by-48 PNG for the Hub listing. The bundled sidebar icon is the RuneForge logo. Local source is now version **1.1**; the historical submission commit recorded above predates its optional combat settings and target picker. Version updates require a new Hub pull request pointing to a verified public commit.

## Marker

After publishing and verifying the public commit, update `plugins/runeforge` on a new feature branch of a fork of `runelite/plugin-hub`, based on its current `upstream/master`. The following is the historical initial marker; replace its commit with the verified version 1.1 public commit:

```properties
repository=https://github.com/NovathJenkins/runeforge-runelite.git
commit=313449d6e67648fad182a5e9b0014bba7768b54e
```

The marker uses the public plugin commit, not the parent private repository commit. Verify the public repository is readable without authentication and the marker matches its exact source. Recheck the Hub's `runelite.version` and build before submission.

## Pull-request title

Update RuneForge.tools DPS Calculator to 1.1

## Submitted 0.1 pull-request body (historical)

The text below records the original submission. Version 1.1 behavior is documented in README.md and PROTOCOL.md; publishing it requires a new verified plugin commit and an explicit submission update.

RuneForge adds an opt-in sidebar action that opens the user's currently worn equipment in the RuneForge Basic calculator. It targets a separate calculator destination, with no dependency on WikiSync or changes to the existing Wiki export.

Each accepted click checks login state and reads eleven worn equipment slots on the client thread. RuneLite's LinkBrowser opens a fixed HTTPS destination. Item IDs are encoded in a bounded URL fragment; there are no account identifiers, bank contents, inbound servers, direct API requests, background synchronization, tick listeners or additional runtime dependencies. Export consent defaults off and includes the third-party-server warning. Rapid clicks are throttled and queued actions are invalidated on shutdown.

The site validates the equipment IDs and creates a new Basic setup. It does not import levels, prayers, spellbooks, loaded darts or quiver contents; these limitations are documented. Visiting the website exposes normal browser request metadata to its host, and the fragment may remain in browser/debug history even though it is not sent in the HTTP page request.

Validation: Java 11 bytecode target against RuneLite 1.13.6; four passing URL/protocol unit tests. The owner manually confirmed the branded sidebar action opens worn equipment in the calculator. The owner also confirmed consent-off, logged-out, rapid-double-click and disable/re-enable checks passed. Other manual edge cases are documented in REVIEW.md and are not claimed as completed.

Generated-by: OpenAI Codex

## Final submission checks

- Consent off, logged out, rapid clicks and disable/re-enable: owner confirmed passed. Additional representative empty/two-handed/protected equipment checks remain documented in REVIEW.md.
- Confirm the public source contains only the intended plugin files and the license/icon are present.
- Replace the historical marker commit with the new public commit and verify it.
- Submit one new pull request for each version update; address feedback in that update's pull request by changing its pinned commit. The initial PR #20806 is already merged.
- Do not describe the plugin as Hub-approved until it has been accepted.

References: [submission instructions](https://github.com/runelite/plugin-hub), [review policy](https://github.com/runelite/runelite/wiki/Plugin-Hub-Review).

## Review follow-up — 2026-11-16

Addressed the request for an end-user README: removed submission/approval wording, simplified usage and privacy information, and moved development instructions into CONTRIBUTING.md. Updated the existing PR marker to the public commit above. Runtime behavior is unchanged; the reviewer clarified that the export warning is optional.
