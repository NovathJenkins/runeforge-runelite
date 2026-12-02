package tools.runeforge;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Bundled target names and IDs only; never reads the game scene or a remote catalog. */
final class TargetCatalog
{
	static final Choice WEBSITE = new Choice(0, "", "Use last website target", "", "use last website target current active");
	static final List<Choice> CHOICES = load();

	private TargetCatalog() {}

	static final class Choice
	{
		final int id;
		final String version;
		final String name;
		final String icon;
		final String search;

		Choice(int id, String version, String name, String icon, String search)
		{
			this.id = id;
			this.version = version;
			this.name = name;
			this.icon = icon;
			this.search = search;
		}

		String fragment()
		{
			return id == 0 ? "" : "&target=" + id + "&variant=" + encode(version) + "&targetName=" + encode(name);
		}

		private static String encode(String value)
		{
			return URLEncoder.encode(value, StandardCharsets.UTF_8);
		}

		@Override
		public String toString() { return name; }
	}

	static String normalize(String query)
	{
		return query.toLowerCase(Locale.ROOT).replaceAll("['’]", "").replaceAll("[^a-z0-9]+", " ").trim();
	}

	static List<Choice> search(String query)
	{
		String normalized = normalize(query);
		if (normalized.isEmpty()) return CHOICES;
		String[] tokens = normalized.split("\\s+");
		return CHOICES.stream().filter(choice -> {
			for (String token : tokens) if (!choice.search.contains(token)) return false;
			return true;
		}).collect(Collectors.toList());
	}

	private static List<Choice> load()
	{
		List<Choice> choices = new ArrayList<>();
		choices.add(WEBSITE);
		try (InputStream source = TargetCatalog.class.getResourceAsStream("targets.tsv"))
		{
			if (source == null) throw new IllegalStateException("Missing RuneForge target catalog");
			try (BufferedReader reader = new BufferedReader(new InputStreamReader(source, StandardCharsets.UTF_8)))
			{
				String line;
				while ((line = reader.readLine()) != null)
				{
					if (line.isEmpty() || line.startsWith("#")) continue;
					String[] fields = line.split("\t", -1);
					if (fields.length != 5 || fields[2].isEmpty() || (!fields[3].isEmpty() && !fields[3].matches("[a-z0-9]+\\.png")))
						throw new IllegalStateException("Invalid bundled RuneForge target");
					int id = Integer.parseInt(fields[0]);
					if (id < 1 || id > 1_000_000) throw new IllegalStateException("Invalid bundled RuneForge target ID");
					choices.add(new Choice(id, fields[1], fields[2], fields[3], fields[4]));
				}
			}
		}
		catch (IOException error)
		{
			throw new IllegalStateException("Cannot read RuneForge target catalog", error);
		}
		return Collections.unmodifiableList(choices);
	}
}
