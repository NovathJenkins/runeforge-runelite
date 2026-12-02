# RuneForge plugin 1.1 transfer

The fixed destination is `https://runeforge.tools/#basic?rf=...`. No fields are sent in the initial HTTP request. The calculator validates and clears the fragment, then adds a separate setup. Version 1 gear-only links remain supported. New optional fields use version 2; all options off with no target still emits the original version 1 format.

| Field | Value |
| --- | --- |
| `rf` | `1.` or `2.` followed by eleven comma-separated item IDs: head, cape, neck, weapon, body, shield, legs, hands, feet, ring, ammo. Zero means empty. |
| `stats` | Ten base levels, 1–99: Attack, Strength, Defence, Ranged, Magic, Prayer, Hitpoints, Mining, Herblore, Farming. |
| `prayers` | A 22-bit mask of RuneForge's supported combat prayer IDs, filtered by real levels and permanent unlocks. Zero explicitly means no available supported prayers. |
| `style` | Client combat slot 0–5, then a stance code: Accurate 0, Aggressive 1, Controlled 2, Defensive 3, Rapid 4, Longrange 5, Autocast 6, Defensive Autocast 7, non-attacking 8. |
| `book` | RuneLite spellbook value: Standard 0, Ancient 1, Lunar 2, Arceuus 3. |
| `target`, `variant`, `targetName` | Optional NPC ID and exact bundled variant/name to disambiguate shared IDs. No target fields means retain the active website target. |

The receiver rejects duplicate, unknown, oversized or malformed fields. Prayer availability is separate from exported stats, so disabling stats does not enable prayers the account lacks. Lower calculator levels can still make a prayer unusable. RuneLite cache labels combine some ranged/powered styles; the receiver resolves the raw slot against the imported weapon's legal styles to preserve both attack type and stance. Staff casting slots use the explicit defensive-casting bit. Unknown cache style labels omit the style field rather than inventing a stance.

Omitted categories inherit the effective active card, including private modifiers and a private spellbook. A stance incompatible with the new weapon resolves to a legal style. A spellbook change replaces incompatible spell selection and removes incompatible autocast; the actual in-game selected spell is not transferred. New cards retain private modifiers so an import does not overwrite other cards' combat choices. Choosing an explicit target follows Basic calc's existing shared-target behavior.

## Implementation evidence

Checked on 2026-12-02 against the pinned RuneLite 1.13.6 API jar and RuneLite source revision `8fc9548c6bd9b8573b471d862998e6ec0a4fc3c6`:

- [Generated VarbitID](https://github.com/runelite/runelite/blob/8fc9548c6bd9b8573b471d862998e6ec0a4fc3c6/runelite-api/src/main/java/net/runelite/api/gameval/VarbitID.java): spellbook, prayer unlocks, weapon category and defensive-autocast identifiers. Zeal unlock is 16578; the ordinary prayer-active bit is distinct and is not used as an unlock.
- [Attack Styles implementation](https://github.com/runelite/runelite/blob/8fc9548c6bd9b8573b471d862998e6ec0a4fc3c6/runelite-client/src/main/java/net/runelite/client/plugins/attackstyles/AttackStylesPlugin.java) and [cache stance names](https://github.com/runelite/runelite/blob/8fc9548c6bd9b8573b471d862998e6ec0a4fc3c6/runelite-client/src/main/java/net/runelite/client/plugins/attackstyles/AttackStyle.java): `COM_MODE`, `WEAPON_STYLES`/`ATTACK_STYLE_NAME`, defensive casting and the Blue moon spear/partisan fallbacks.
- [RuneLite prayer implementation](https://github.com/runelite/runelite/blob/8fc9548c6bd9b8573b471d862998e6ec0a4fc3c6/runelite-client/src/main/java/net/runelite/client/plugins/prayer/PrayerType.java): permanent Zeal, Deadeye and Mystic Vigour unlock checks. Temporary LMS overrides are deliberately not exported as account unlocks.
- [Decoded client prayer-availability script](https://github.com/RuneStar/cs2-scripts/blob/master/scripts/%5Bproc%2Cprayer_isavailable%5D.cs2): legacy Knight Waves state threshold 8 and Defence gates. This is client-cache implementation evidence, not server-code access. Prayer level requirements match RuneForge's existing sourced prayer requirements and are covered at boundaries.

Local unit/UI tests validate protocol handling, option independence and receiver behavior. They do not establish a logged-in game export, unlock state on every account, Plugin Hub approval, or live browser launching from the RuneLite client.
