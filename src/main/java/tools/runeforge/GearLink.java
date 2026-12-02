package tools.runeforge;

/** Small versioned fragment: no network client, serializer or account identifiers. */
final class GearLink
{
	static final int SLOT_COUNT = 11;
	static final int MAX_ITEM_ID = 1_000_000;

	private GearLink() {}

	static String encode(int[] ids)
	{
		return encode(ids, null, null, null, null);
	}

	static String encode(int[] ids, int[] stats, Integer prayers, int[] style, Integer book)
	{
		return encode(ids, stats, prayers, style, book, "");
	}

	static String encode(int[] ids, int[] stats, Integer prayers, int[] style, Integer book, String targetFragment)
	{
		if (ids.length != SLOT_COUNT)
		{
			throw new IllegalArgumentException("Expected eleven equipment slots");
		}
		if (targetFragment == null || targetFragment.length() > 1000 || (!targetFragment.isEmpty() && !targetFragment.startsWith("&target="))) throw new IllegalArgumentException("Invalid target");
		boolean extended = stats != null || prayers != null || style != null || book != null || !targetFragment.isEmpty();
		StringBuilder link = new StringBuilder("https://runeforge.tools/#basic?rf=").append(extended ? "2." : "1.");
		for (int i = 0; i < ids.length; i++)
		{
			if (ids[i] < 0 || ids[i] > MAX_ITEM_ID)
			{
				throw new IllegalArgumentException("Invalid equipment ID");
			}
			if (i > 0)
			{
				link.append(',');
			}
			link.append(ids[i]);
		}
		if (stats != null)
		{
			if (stats.length != 10) throw new IllegalArgumentException("Expected ten base levels");
			link.append("&stats=");
			for (int i = 0; i < stats.length; i++)
			{
				if (stats[i] < 1 || stats[i] > 99) throw new IllegalArgumentException("Invalid base level");
				if (i > 0) link.append(',');
				link.append(stats[i]);
			}
		}
		if (prayers != null)
		{
			if (prayers < 0 || prayers >= (1 << 22)) throw new IllegalArgumentException("Invalid prayer availability");
			link.append("&prayers=").append(prayers);
		}
		if (style != null)
		{
			if (style.length != 2 || style[0] < 0 || style[0] > 5 || style[1] < 0 || style[1] > 8) throw new IllegalArgumentException("Invalid attack style");
			link.append("&style=").append(style[0]).append(',').append(style[1]);
		}
		if (book != null)
		{
			if (book < 0 || book > 3) throw new IllegalArgumentException("Invalid spellbook");
			link.append("&book=").append(book);
		}
		return link.append(targetFragment).toString();
	}
}
