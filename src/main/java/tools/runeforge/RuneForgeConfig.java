package tools.runeforge;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("runeforge")
public interface RuneForgeConfig extends Config
{
	@ConfigItem(
		keyName = "allowExports",
		name = "Enable worn gear export",
		description = "Allow RuneForge to open runeforge.tools with worn gear and enabled optional combat settings. No automatic exports.",
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers"
	)
	default boolean allowExports()
	{
		return false;
	}

	@ConfigItem(keyName = "exportStats", name = "Export stats", description = "Include base combat, Mining, Herblore and Farming levels. Boosted levels are not exported.", position = 1)
	default boolean exportStats() { return true; }

	@ConfigItem(keyName = "exportPrayers", name = "Export prayers", description = "Use the best available combat prayers based on your unlocks and real levels, including Piety when Zeal is unavailable.", position = 2)
	default boolean exportPrayers() { return true; }

	@ConfigItem(keyName = "exportAttackStyle", name = "Export attack style", description = "Include your selected weapon stance, such as Accurate, Aggressive, Rapid or Longrange.", position = 3)
	default boolean exportAttackStyle() { return true; }

	@ConfigItem(keyName = "exportSpellbook", name = "Export spellbook", description = "Include your current spellbook. Your selected spell is not exported.", position = 4)
	default boolean exportSpellbook() { return true; }
}
