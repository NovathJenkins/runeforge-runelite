package tools.runeforge;

import java.util.Locale;
import net.runelite.api.Client;
import net.runelite.api.EnumComposition;
import net.runelite.api.EnumID;
import net.runelite.api.ParamID;
import net.runelite.api.Skill;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.gameval.VarPlayerID;

/** Read-only snapshots. Call on the client thread after checking login state. */
final class CombatExport
{
	private static final Skill[] SKILLS = {Skill.ATTACK, Skill.STRENGTH, Skill.DEFENCE,
		Skill.RANGED, Skill.MAGIC, Skill.PRAYER, Skill.HITPOINTS, Skill.MINING, Skill.HERBLORE, Skill.FARMING};
	// RuneForge prayer IDs, not RuneLite's enum ordinals.
	private static final int[] PRAYER_LEVELS = {4, 7, 8, 9, 13, 16, 26, 27, 31, 34, 44, 45, 60, 70, 74, 77, 1, 10, 28, 62, 63, 84};

	private CombatExport() {}

	static int[] stats(Client client)
	{
		int[] levels = new int[SKILLS.length];
		for (int i = 0; i < levels.length; i++) levels[i] = client.getRealSkillLevel(SKILLS[i]);
		return levels;
	}

	static int prayers(Client client)
	{
		int unlocks = client.getVarbitValue(VarbitID.KR_KNIGHTWAVES_STATE) >= 8 ? 1 : 0;
		int[] bits = {VarbitID.PRAYER_RIGOUR_UNLOCKED, VarbitID.PRAYER_AUGURY_UNLOCKED,
			VarbitID.PRAYER_DEADEYE_UNLOCKED, VarbitID.PRAYER_MYSTIC_VIGOUR_UNLOCKED, VarbitID.PRAYER_ZEAL_UNLOCKED};
		for (int i = 0; i < bits.length; i++) if (client.getVarbitValue(bits[i]) != 0) unlocks |= 1 << (i + 1);
		return prayerMask(client.getRealSkillLevel(Skill.ATTACK), client.getRealSkillLevel(Skill.STRENGTH),
			client.getRealSkillLevel(Skill.DEFENCE), client.getRealSkillLevel(Skill.PRAYER), unlocks);
	}

	static int prayerMask(int attack, int strength, int defence, int prayer, int unlocks)
	{
		int mask = 0;
		for (int id = 0; id < PRAYER_LEVELS.length; id++)
		{
			if (prayer < PRAYER_LEVELS[id]) continue;
			if (id == 12 && (defence < 65 || (unlocks & 1) == 0)) continue;
			if (id == 13 && (defence < 70 || (unlocks & 1) == 0)) continue;
			if (id == 14 && (defence < 70 || (unlocks & 2) == 0)) continue;
			if (id == 15 && (defence < 70 || (unlocks & 4) == 0)) continue;
			if (id == 19 && (unlocks & 8) == 0) continue;
			if (id == 20 && (unlocks & 16) == 0) continue;
			if (id == 21 && (attack < 75 || strength < 75 || defence < 70 || (unlocks & 32) == 0)) continue;
			mask |= 1 << id;
		}
		return mask;
	}

	static int[] style(Client client)
	{
		int slot = client.getVarpValue(VarPlayerID.COM_MODE);
		if (slot == 4) slot += client.getVarbitValue(VarbitID.AUTOCAST_DEFMODE);
		if (slot < 0 || slot > 5) return null;
		int category = client.getVarbitValue(VarbitID.COMBAT_WEAPON_CATEGORY);
		EnumComposition categories = client.getEnum(EnumID.WEAPON_STYLES);
		int styleEnum = categories.getIntValue(category);
		if (styleEnum == -1)
		{
			// These two categories use explicit fallbacks in RuneLite's Attack Styles plugin.
			int[] fallback = category == 22 ? new int[]{0, 1, -1, 3, 6, 7}
				: category == 30 ? new int[]{0, 1, 1, 3} : new int[0];
			return slot < fallback.length && fallback[slot] >= 0 ? new int[]{slot, fallback[slot]} : null;
		}
		int[] structs = client.getEnum(styleEnum).getIntVals();
		if (slot >= structs.length) return null;
		String stance = client.getStructComposition(structs[slot]).getStringValue(ParamID.ATTACK_STYLE_NAME);
		int code = stanceCode(stance, slot);
		return code < 0 ? null : new int[]{slot, code};
	}

	static int stanceCode(String name, int slot)
	{
		if (name == null) return -1;
		switch (name.toLowerCase(Locale.ROOT))
		{
			case "accurate": return 0;
			case "aggressive": return 1;
			case "controlled": return 2;
			case "defensive": return slot == 5 ? 7 : 3;
			case "rapid": return 4;
			case "ranging": return slot == 0 ? 0 : 4;
			case "longrange": return 5;
			case "casting": return 6;
			case "other": return 8;
			default: return -1;
		}
	}
}
