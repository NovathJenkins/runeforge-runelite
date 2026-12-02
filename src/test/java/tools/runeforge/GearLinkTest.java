package tools.runeforge;

import java.net.URI;
import org.junit.Test;
import static org.junit.Assert.*;

public class GearLinkTest
{
	@Test
	public void linkHasOnlyFixedOriginAndFragment()
	{
		String url = GearLink.encode(new int[]{0, 0, 0, 4151, 0, 0, 0, 0, 0, 0, 0});
		assertEquals("https://runeforge.tools/#basic?rf=1.0,0,0,4151,0,0,0,0,0,0,0", url);
		URI parsed = URI.create(url);
		assertNull(parsed.getQuery());
		assertNull(parsed.getUserInfo());
		assertEquals("runeforge.tools", parsed.getHost());
		assertTrue(url.length() < 160);
	}

	@Test
	public void maximumPayloadIsBounded()
	{
		int[] ids = new int[11];
		java.util.Arrays.fill(ids, GearLink.MAX_ITEM_ID);
		assertTrue(GearLink.encode(ids).length() < 160);
	}

	@Test(expected = IllegalArgumentException.class)
	public void rejectsExtraSlots() { GearLink.encode(new int[12]); }

	@Test(expected = IllegalArgumentException.class)
	public void rejectsInvalidItem() { GearLink.encode(new int[]{0, 0, 0, -1, 0, 0, 0, 0, 0, 0, 0}); }

	@Test
	public void includesEachOptionalCategoryOnlyWhenSupplied()
	{
		int[] gear = {0, 0, 0, 4151, 0, 0, 0, 0, 0, 0, 0};
		int[] stats = {80, 85, 75, 90, 92, 77, 88, 60, 70, 65};
		assertEquals("https://runeforge.tools/#basic?rf=2.0,0,0,4151,0,0,0,0,0,0,0&stats=80,85,75,90,92,77,88,60,70,65&prayers=8192&style=1,2&book=1",
			GearLink.encode(gear, stats, 8192, new int[]{1, 2}, 1));
		assertTrue(GearLink.encode(gear, null, 0, null, null).endsWith("&prayers=0"));
		assertFalse(GearLink.encode(gear, null, 0, null, null).contains("&stats="));
		assertFalse(GearLink.encode(gear, stats, null, null, null).contains("&prayers="));
		assertTrue(GearLink.encode(gear, null, null, null, 0).endsWith("&book=0"));
		assertTrue(GearLink.encode(gear, null, null, null, null, "&target=8061&variant=").contains("rf=2."));
	}

	@Test(expected = IllegalArgumentException.class)
	public void rejectsBoostedStats() { GearLink.encode(new int[11], new int[]{118, 99, 99, 99, 99, 99, 99, 99, 99, 99}, null, null, null); }

	@Test(expected = IllegalArgumentException.class)
	public void rejectsUnknownPrayerBits() { GearLink.encode(new int[11], null, 1 << 22, null, null); }
}
