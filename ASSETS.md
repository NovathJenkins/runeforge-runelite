# Bundled target data and icons

The target picker uses a local catalog generated from RuneForge's bundled monster names, NPC IDs and default forms. Its source is the calculator's `cdn/json/monsters.json`, originally maintained from the [OSRS Wiki](https://oldschool.runescape.wiki/). It contains identifiers and search labels, not combat formulas or calculator implementation code.

The pixel-art boss images are copied unchanged from RuneForge's `cdn/hiscore-icons` assets. RuneScape artwork and trademarks belong to their respective owners, including Jagex Limited. These third-party assets are **not** relicensed under this plugin's BSD code license. RuneForge is not affiliated with Jagex or the OSRS Wiki; this notice does not assert a new license grant for the artwork.

`desktop/generate-runelite-targets.ts` in the calculator repository regenerates `targets.tsv` and its referenced images from the same target preferences, ordering, abbreviations and icon aliases as the website. The plugin loads only these bundled resources; searching does not contact a server or inspect nearby NPCs.

Run the generator with `--check` to verify that the catalog and copied images match the calculator source. `RuneForgePanelTest` verifies the packaged resources and renders the Swing picker at the RuneLite sidebar width without a logged-in client.
