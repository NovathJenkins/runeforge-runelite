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
}
