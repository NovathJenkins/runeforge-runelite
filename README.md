# RuneForge.tools DPS Calculator

![RuneForge](icon.png)

Open your currently worn equipment in the [RuneForge.tools DPS calculator](https://runeforge.tools/) with one click on the RuneForge sidebar icon. Compare gear and calculate damage in your browser.

## Get started

1. In the plugin configuration, turn on **Enable worn gear export**.
2. Log in and equip the gear you want to calculate.
3. Click the **RuneForge icon** in RuneLite's sidebar. Your browser opens a new Basic calc setup; existing setups are preserved.

## What is imported?

The plugin exports the items in your eleven worn equipment slots, including empty slots. RuneForge copies the target and levels from your active Basic setup, so check those before comparing damage.

Loaded blowpipe darts, quiver contents, charged-weapon settings, spellbooks, prayers and boosted skills are not exported. Set these in the calculator as needed. If an item is not supported, RuneForge reports an import error instead of substituting different gear.

## Troubleshooting

- **Nothing opens:** check that Enable worn gear export is on and that you are logged in.
- **Repeated clicks do nothing:** wait two seconds before trying again; rapid clicks are ignored to avoid opening duplicate browser tabs.
- **Damage looks unexpected:** check the target, levels, prayers, boosts and weapon settings in Basic calc.

## Privacy

Export happens only when you click the sidebar icon. The plugin does not synchronize in the background or read your bank, account credentials, character name, chat or location.

The destination is always **https://runeforge.tools/**. Equipment item IDs travel in the URL fragment, which the website reads and clears. They are not included in the initial page request. The website saves the imported setup locally in your browser.

Opening the website sends normal browser request information, including your IP address, to its host. Browser history, sync, extensions or RuneLite debug logs may retain the export URL.
