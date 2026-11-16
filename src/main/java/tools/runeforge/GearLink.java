package tools.runeforge;

/** Small versioned fragment: no network client, serializer or account identifiers. */
final class GearLink
{
	static final int SLOT_COUNT = 11;
	static final int MAX_ITEM_ID = 1_000_000;

	private GearLink() {}

	static String encode(int[] ids)
	{
		if (ids.length != SLOT_COUNT)
		{
			throw new IllegalArgumentException("Expected eleven equipment slots");
		}
		StringBuilder link = new StringBuilder("https://runeforge.tools/#basic?rf=1.");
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
		return link.toString();
	}
}
