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
		description = "Allow the RuneForge toolbar button to open runeforge.tools with your worn equipment IDs. No automatic exports.",
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers"
	)
	default boolean allowExports()
	{
		return false;
	}
}
