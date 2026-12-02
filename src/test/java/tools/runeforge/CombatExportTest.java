package tools.runeforge;

import org.junit.Test;
import static org.junit.Assert.*;

public class CombatExportTest
{
	private boolean has(int mask, int prayer) { return (mask & (1 << prayer)) != 0; }

	@Test
	public void optionalExportsDefaultOnButGlobalConsentStaysOff()
	{
		RuneForgeConfig config = new RuneForgeConfig() {};
		assertFalse(config.allowExports());
		assertTrue(config.exportStats()); assertTrue(config.exportPrayers());
		assertTrue(config.exportAttackStyle()); assertTrue(config.exportSpellbook());
	}

	@Test
	public void highLevelsDoNotInventUnlocks()
	{
		int mask = CombatExport.prayerMask(99, 99, 99, 99, 0);
		for (int id : new int[]{12, 13, 14, 15, 19, 20, 21}) assertFalse(has(mask, id));
		assertTrue(has(mask, 8)); assertTrue(has(mask, 9)); assertTrue(has(mask, 10)); assertTrue(has(mask, 11));
	}

	@Test
	public void pietyRemainsAvailableWhenZealIsLockedOrBelowItsRequirements()
	{
		assertTrue(has(CombatExport.prayerMask(99, 99, 99, 99, 1), 13));
		assertFalse(has(CombatExport.prayerMask(99, 99, 99, 99, 1), 21));
		for (int[] levels : new int[][]{{74, 75, 70, 84}, {75, 74, 70, 84}, {75, 75, 69, 84}, {75, 75, 70, 83}})
			assertFalse(has(CombatExport.prayerMask(levels[0], levels[1], levels[2], levels[3], 63), 21));
		assertTrue(has(CombatExport.prayerMask(75, 75, 70, 84, 63), 21));
		assertFalse(has(CombatExport.prayerMask(99, 99, 69, 99, 63), 14));
		assertFalse(has(CombatExport.prayerMask(99, 99, 99, 76, 63), 15));
	}

	@Test
	public void cacheStanceLabelsKeepRangedAndDefensiveCastingDistinct()
	{
		assertEquals(0, CombatExport.stanceCode("Ranging", 0));
		assertEquals(4, CombatExport.stanceCode("Ranging", 1));
		assertEquals(5, CombatExport.stanceCode("Longrange", 3));
		assertEquals(3, CombatExport.stanceCode("Defensive", 3));
		assertEquals(7, CombatExport.stanceCode("Defensive", 5));
		assertEquals(6, CombatExport.stanceCode("Casting", 4));
		assertEquals(-1, CombatExport.stanceCode("unknown", 0));
	}
}
