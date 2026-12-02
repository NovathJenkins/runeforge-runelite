package tools.runeforge;

import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class RuneForgePanelTest
{
	@BeforeClass
	public static void useHeadlessRendering()
	{
		System.setProperty("java.awt.headless", "true");
	}

	@Test
	public void bundledCatalogIncludesEveryIconAndKeepsWebsiteGrouping()
	{
		assertSame(TargetCatalog.WEBSITE, TargetCatalog.CHOICES.get(0));
		assertTrue(TargetCatalog.CHOICES.size() > 1400);
		Set<String> names = new HashSet<>();
		boolean otherTargets = false;
		for (TargetCatalog.Choice choice : TargetCatalog.CHOICES.subList(1, TargetCatalog.CHOICES.size()))
		{
			assertTrue(names.add(choice.name));
			if (choice.icon.isEmpty()) otherTargets = true;
			else
			{
				assertFalse("Boss icons precede other targets", otherTargets);
				assertNotNull(choice.icon, RuneForgePanel.class.getResource("targets/" + choice.icon));
			}
			assertTrue(choice.fragment().startsWith("&target=" + choice.id + "&variant="));
			assertTrue(choice.fragment().contains("&targetName="));
		}
		assertEquals("", TargetCatalog.WEBSITE.fragment());
	}

	@Test
	public void searchesWebsiteAliasesAndPunctuationWithoutChangingOrder()
	{
		assertEquals("King Black Dragon", TargetCatalog.search("kbd").get(0).name);
		assertEquals("Kree'arra", TargetCatalog.search("kree’arra").get(0).name);
		assertEquals("General Graardor", TargetCatalog.search("bandos").get(0).name);
		List<TargetCatalog.Choice> cox = TargetCatalog.search("cox");
		assertTrue(cox.stream().anyMatch(choice -> choice.name.equals("Great Olm")));
		assertTrue(cox.stream().anyMatch(choice -> choice.name.equals("Tekton")));
		assertTrue(TargetCatalog.search("not a real target qqqqq").isEmpty());
	}

	@Test
	public void keyboardSelectionEmptySearchAndLongLabelsRenderAtSidebarWidth() throws Exception
	{
		SwingUtilities.invokeAndWait(() -> {
			AtomicInteger exports = new AtomicInteger();
			RuneForgePanel panel = new RuneForgePanel(exports::incrementAndGet);
			assertEquals("", panel.targetFragment());
			panel.search.setText("vork");
			assertEquals(1, panel.matches.size());
			invoke(panel.search, "choose-target");
			assertTrue(panel.targetFragment().contains("&variant=Post-quest"));
			assertTrue(panel.targetButton.getText().startsWith("Vorkath"));
			assertNotNull(panel.targetButton.getIcon());
			assertEquals(0, exports.get());
			panel.search.setText("dag kings");
			assertEquals(3, panel.matches.size());
			invoke(panel.search, "next-target");
			assertEquals(1, panel.results.getSelectedIndex());
			invoke(panel.search, "previous-target");
			assertEquals(0, panel.results.getSelectedIndex());
			panel.search.setText("no matching target qqqqq");
			assertEquals("No matching targets", panel.matchStatus.getText());
			invoke(panel.search, "choose-target");
			assertTrue(panel.targetButton.getText().startsWith("Vorkath"));
			panel.search.setText("Lizardman shaman Chambers");
			assertEquals(1, panel.matches.size());
			invoke(panel.search, "choose-target");
			assertTrue(panel.targetButton.getToolTipText().contains("Lizardman shaman (Chambers of Xeric)"));
			panel.setSize(270, 370);
			layout(panel);
			assertTrue(panel.targetButton.getWidth() <= 250);
			assertTrue(panel.targetButton.getX() >= 0);
			panel.search.setText("");
			panel.pickerContent.setSize(270, 340);
			layout(panel.pickerContent);
			assertEquals(0, panel.results.getVisibleRect().y);
			JLabel rendered = (JLabel) panel.results.getCellRenderer().getListCellRendererComponent(panel.results, TargetCatalog.search("vork").get(0), 0, false, false);
			assertNotNull(rendered.getIcon());
			assertEquals(24, rendered.getIcon().getIconWidth());
			render(panel, "target-panel-long-label.png");
			render(panel.pickerContent, "target-picker.png");
			panel.search.setText("website");
			invoke(panel.search, "choose-target");
			assertEquals("", panel.targetFragment());
		});
	}

	private static void invoke(JComponent component, String action)
	{
		component.getActionMap().get(action).actionPerformed(new ActionEvent(component, 0, action));
	}

	private static void layout(Container parent)
	{
		parent.doLayout();
		for (Component child : parent.getComponents()) if (child instanceof Container) layout((Container) child);
	}

	private static void render(JComponent component, String name)
	{
		BufferedImage image = new BufferedImage(component.getWidth(), component.getHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		component.printAll(graphics);
		graphics.dispose();
		File folder = new File("build/reports/target-picker");
		if (!folder.isDirectory() && !folder.mkdirs()) throw new AssertionError("Cannot create render output");
		try { ImageIO.write(image, "png", new File(folder, name)); }
		catch (IOException error) { throw new AssertionError(error); }
	}
}
