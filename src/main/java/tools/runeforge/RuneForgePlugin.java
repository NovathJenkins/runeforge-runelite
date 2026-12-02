package tools.runeforge;

import com.google.inject.Provides;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.inject.Inject;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.LinkBrowser;
import net.runelite.client.util.ImageUtil;

@PluginDescriptor(name = "RuneForge.tools DPS Calculator", description = "Export worn gear to the RuneForge.tools DPS calculator", tags = {"dps", "calc", "calculator", "equipment", "gear"})
public class RuneForgePlugin extends Plugin
{
	// Protocol order, not RuneLite's inventory indexes. Keep in sync with GearLink.
	private static final EquipmentInventorySlot[] SLOTS = {
		EquipmentInventorySlot.HEAD, EquipmentInventorySlot.CAPE, EquipmentInventorySlot.AMULET,
		EquipmentInventorySlot.WEAPON, EquipmentInventorySlot.BODY, EquipmentInventorySlot.SHIELD,
		EquipmentInventorySlot.LEGS, EquipmentInventorySlot.GLOVES, EquipmentInventorySlot.BOOTS,
		EquipmentInventorySlot.RING, EquipmentInventorySlot.AMMO
	};

	@Inject private Client client;
	@Inject private ClientThread clientThread;
	@Inject private ClientToolbar toolbar;
	@Inject private RuneForgeConfig config;
	private NavigationButton button;
	private RuneForgePanel panel;
	private volatile Object session;
	private final AtomicBoolean pending = new AtomicBoolean();
	// Accessed only by Swing's event thread; prevents accidental rapid browser launches.
	private long lastClick;

	@Provides
	RuneForgeConfig provideConfig(ConfigManager manager)
	{
		return manager.getConfig(RuneForgeConfig.class);
	}

	@Override
	protected void startUp()
	{
		session = new Object();
		panel = new RuneForgePanel(this::exportGear);
		button = NavigationButton.builder().tooltip("RuneForge: export setup")
			.icon(ImageUtil.resizeImage(ImageUtil.loadImageResource(RuneForgePlugin.class, "runeforge.png"), 24, 24)).priority(10).panel(panel).build();
		toolbar.addNavigation(button);
	}

	@Override
	protected void shutDown()
	{
		session = null;
		if (button != null)
		{
			toolbar.removeNavigation(button);
			button = null;
		}
		panel = null;
	}

	private void exportGear()
	{
		long now = System.nanoTime();
		Object current = session;
		if (current == null || (lastClick != 0 && now - lastClick < 2_000_000_000L) || !pending.compareAndSet(false, true))
		{
			return;
		}
		lastClick = now;
		String targetFragment = panel == null ? "" : panel.targetFragment();
		if (!config.allowExports())
		{
			finish(current, null, "Enable worn gear export in RuneForge's plugin settings first. Opens runeforge.tools only when you click this button.");
			return;
		}
		clientThread.invokeLater(() -> {
			if (session != current || !config.allowExports())
			{
				finish(current, null, null);
				return;
			}
			if (client.getGameState() != GameState.LOGGED_IN)
			{
				finish(current, null, "Log in before exporting worn gear.");
				return;
			}
			ItemContainer worn = client.getItemContainer(InventoryID.WORN);
			if (worn == null)
			{
				finish(current, null, "Worn equipment is not available yet. Try again once logged in.");
				return;
			}
			int[] ids = new int[SLOTS.length];
			for (int i = 0; i < SLOTS.length; i++)
			{
				Item item = worn.getItem(SLOTS[i].getSlotIdx());
				ids[i] = item == null || item.getId() < 0 ? 0 : item.getId();
			}
			try
			{
				int options = optionMask();
				String link = GearLink.encode(ids,
					(options & 1) != 0 ? CombatExport.stats(client) : null,
					(options & 2) != 0 ? CombatExport.prayers(client) : null,
					(options & 4) != 0 ? CombatExport.style(client) : null,
					(options & 8) != 0 ? client.getVarbitValue(VarbitID.SPELLBOOK) : null, targetFragment);
				finish(current, link, null, options);
			}
			catch (RuntimeException exception)
			{
				finish(current, null, "Combat settings are not available yet. Try exporting again once the game has loaded.");
			}
		});
	}

	private int optionMask()
	{
		return (config.exportStats() ? 1 : 0) | (config.exportPrayers() ? 2 : 0)
			| (config.exportAttackStyle() ? 4 : 0) | (config.exportSpellbook() ? 8 : 0);
	}

	private void finish(Object current, String link, String message)
	{
		finish(current, link, message, -1);
	}

	private void finish(Object current, String link, String message, int options)
	{
		SwingUtilities.invokeLater(() -> {
			try
			{
				if (session != current)
				{
					return;
				}
				if (message != null)
				{
					JOptionPane.showMessageDialog(null, message, "RuneForge", JOptionPane.INFORMATION_MESSAGE);
				}
				else if (link != null && config.allowExports() && options == optionMask())
				{
					LinkBrowser.browse(link);
				}
			}
			finally
			{
				pending.set(false);
			}
		});
	}

}
