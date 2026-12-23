# RuneForge.tools DPS Calculator

![RuneForge](icon.png)

Open your worn equipment and combat settings in the [RuneForge.tools DPS calculator](https://runeforge.tools/). Compare gear and calculate damage in your browser.

## From RuneLite to RuneForge

| 1. Find a target | 2. Open the calculator |
| :---: | :---: |
| <img src="docs/images/target-search.png" width="266" alt="RuneLite target search with Vorkath highlighted among matching bosses"> | <img src="docs/images/vorkath.png" width="290" alt="RuneForge sidebar with Vorkath selected above the Open in RuneForge button"> |

These previews show **version 1.1**. Select **Vorkath** to compare setups against that boss, or leave **Use last website target** selected to keep the target already open in your browser.

The [Plugin Hub update for 1.1](https://github.com/runelite/plugin-hub/pull/21727) is under review. If the target picker is missing in your installed version, choose the boss in your browser.

## Get started

1. In the plugin configuration, turn on **Enable worn gear export**.
2. Log in and equip the gear you want to calculate.
3. Open the **RuneForge icon** in RuneLite's sidebar. Optionally choose a target from the searchable list, then click **Open in RuneForge**. Your browser opens a new Basic calc setup; existing equipment setups are preserved.

## What is imported?

The plugin exports all eleven worn equipment slots, including empty slots. Four optional settings are **on by default** and can be disabled independently in RuneLite's plugin configuration:

- **Export stats:** base combat, Mining, Herblore and Farming levels. Boosted levels are excluded so calculator potions are applied once.
- **Export prayers:** available combat prayers, filtered by permanent unlocks and base levels. RuneForge chooses the best available prayer for each style, including Piety when Zeal is unavailable. This exports availability, not prayers active during a flick.
- **Export attack style:** the selected weapon style, including Accurate/Aggressive, the attack type, Rapid/Longrange, and staff autocast stance when available.
- **Export spellbook:** Standard, Ancient, Lunar or Arceuus. The selected spell itself is not exported; check the calculator's spell after importing.

**Use last website target** leaves your active Basic target unchanged. An explicit target becomes the shared Basic comparison target. Categories switched off retain your active setup's values, where compatible with the newly worn weapon. Imported combat choices stay on the new card instead of changing existing cards' modifiers.

Loaded blowpipe darts, quiver contents, charged-weapon settings and active potion boosts are not exported. Set these in the calculator as needed. Unsupported gear or malformed export data produces an error without replacing saved setups. Temporary minigame or seasonal prayer unlocks are not inferred.

## Troubleshooting

- **Nothing opens:** check that Enable worn gear export is on and that you are logged in.
- **Repeated clicks do nothing:** wait two seconds before trying again; rapid clicks are ignored to avoid opening duplicate browser tabs.
- **Damage looks unexpected:** check the target, levels, prayers, boosts and weapon settings in Basic calc.

## Privacy

Export happens only when you click **Open in RuneForge**. Opening the sidebar panel or changing its target does not export anything. The plugin does not synchronize in the background or read your bank, account credentials, character name, chat or location.

The destination is always **https://runeforge.tools/**. Equipment IDs, enabled combat settings and an optional target travel in the URL fragment, which the website reads and clears. They are not included in the initial page request. The website saves the imported setup locally in your browser. Target names identify game monsters, never your character.

Opening the website sends normal browser request information, including your IP address, to its host. Browser history, sync, extensions or RuneLite debug logs may retain the export URL.
