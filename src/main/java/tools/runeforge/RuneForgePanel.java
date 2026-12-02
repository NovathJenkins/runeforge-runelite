package tools.runeforge;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

/** An explicit export action with a local, keyboard-searchable target picker. */
public final class RuneForgePanel extends PluginPanel
{
	private static final Icon EMPTY_ICON = new Icon()
	{
		public int getIconWidth() { return 24; }
		public int getIconHeight() { return 24; }
		public void paintIcon(Component component, Graphics graphics, int x, int y) {}
	};
	private final Map<String, Icon> icons = new HashMap<>();
	private TargetCatalog.Choice selected = TargetCatalog.WEBSITE;
	final JButton targetButton = new JButton();
	final JTextField search = new JTextField();
	final DefaultListModel<TargetCatalog.Choice> matches = new DefaultListModel<>();
	final JList<TargetCatalog.Choice> results = new JList<>(matches);
	final JPanel pickerContent = new JPanel(new BorderLayout(0, 6));
	final JPopupMenu popup = new JPopupMenu();
	final JLabel matchStatus = new JLabel();

	public RuneForgePanel(Runnable exportAction)
	{
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
		JLabel title = new JLabel("RuneForge");
		title.setForeground(ColorScheme.BRAND_ORANGE);
		add(title);
		add(Box.createVerticalStrut(12));
		JLabel targetLabel = new JLabel("Target");
		targetLabel.setForeground(Color.LIGHT_GRAY);
		add(targetLabel);
		add(Box.createVerticalStrut(5));
		targetButton.setHorizontalAlignment(JButton.LEFT);
		targetButton.setAlignmentX(Component.LEFT_ALIGNMENT);
		targetButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
		targetButton.setPreferredSize(new Dimension(230, 34));
		targetButton.getAccessibleContext().setAccessibleName("Choose RuneForge target");
		targetButton.addActionListener(event -> openPicker());
		updateSelected();
		add(targetButton);
		add(Box.createVerticalStrut(9));
		JTextArea hint = new JTextArea("Leave the website target selected to keep your active Basic calc target. A chosen boss opens its default form; adjust phases on the website.");
		hint.setEditable(false);
		hint.setFocusable(false);
		hint.setOpaque(false);
		hint.setLineWrap(true);
		hint.setWrapStyleWord(true);
		hint.setFont(title.getFont());
		hint.setForeground(Color.LIGHT_GRAY);
		hint.setAlignmentX(Component.LEFT_ALIGNMENT);
		hint.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
		hint.setPreferredSize(new Dimension(230, 90));
		add(hint);
		add(Box.createVerticalStrut(12));
		JButton export = new JButton("Open in RuneForge");
		export.setAlignmentX(Component.LEFT_ALIGNMENT);
		export.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
		export.setPreferredSize(new Dimension(230, 34));
		export.addActionListener(event -> exportAction.run());
		add(export);
		add(Box.createVerticalGlue());

		search.getAccessibleContext().setAccessibleName("Search RuneForge targets");
		search.setToolTipText("Search bosses, monsters or abbreviations");
		search.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		search.setForeground(Color.WHITE);
		search.setCaretColor(Color.WHITE);
		results.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		results.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		results.setForeground(Color.WHITE);
		results.setSelectionBackground(ColorScheme.BRAND_ORANGE);
		results.setSelectionForeground(Color.BLACK);
		results.setFixedCellHeight(30);
		results.setCellRenderer(new DefaultListCellRenderer()
		{
			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean active, boolean focus)
			{
				JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, active, focus);
				TargetCatalog.Choice choice = (TargetCatalog.Choice) value;
				label.setIcon(icon(choice));
				label.setIconTextGap(6);
				label.setToolTipText(choice.name + (choice.version.isEmpty() ? "" : " · " + choice.version));
				return label;
			}
		});
		results.getAccessibleContext().setAccessibleName("Matching RuneForge targets");
		results.addMouseListener(new MouseAdapter()
		{
			@Override public void mouseClicked(MouseEvent event)
			{
				int index = results.locationToIndex(event.getPoint());
				if (index >= 0 && results.getCellBounds(index, index).contains(event.getPoint())) chooseHighlighted();
			}
		});
		search.getDocument().addDocumentListener(new DocumentListener()
		{
			public void insertUpdate(DocumentEvent event) { filter(); }
			public void removeUpdate(DocumentEvent event) { filter(); }
			public void changedUpdate(DocumentEvent event) { filter(); }
		});
		bind(search, "DOWN", "next-target", () -> moveHighlight(1));
		bind(search, "UP", "previous-target", () -> moveHighlight(-1));
		bind(search, "ENTER", "choose-target", this::chooseHighlighted);
		bind(search, "ESCAPE", "close-targets", this::closePicker);
		bind(results, "ENTER", "choose-target", this::chooseHighlighted);
		bind(results, "ESCAPE", "close-targets", this::closePicker);
		pickerContent.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		pickerContent.setBackground(ColorScheme.DARK_GRAY_COLOR);
		JPanel searchHeader = new JPanel(new BorderLayout(0, 4));
		searchHeader.setOpaque(false);
		JLabel searchLabel = new JLabel("Search targets");
		searchLabel.setForeground(Color.LIGHT_GRAY);
		searchLabel.setLabelFor(search);
		searchHeader.add(searchLabel, BorderLayout.NORTH);
		searchHeader.add(search, BorderLayout.CENTER);
		pickerContent.add(searchHeader, BorderLayout.NORTH);
		JScrollPane scroll = new JScrollPane(results);
		scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		pickerContent.add(scroll, BorderLayout.CENTER);
		matchStatus.setForeground(Color.LIGHT_GRAY);
		pickerContent.add(matchStatus, BorderLayout.SOUTH);
		pickerContent.setPreferredSize(new Dimension(250, 340));
		popup.setLayout(new BorderLayout());
		popup.add(pickerContent);
		filter();
	}

	/** Call from the Swing event thread when the user clicks export. */
	public String targetFragment() { return selected.fragment(); }

	private void openPicker()
	{
		search.setText("");
		results.setSelectedValue(selected, true);
		pickerContent.setPreferredSize(new Dimension(Math.max(220, getWidth() - 20), 340));
		popup.show(targetButton, 0, targetButton.getHeight());
		SwingUtilities.invokeLater(() -> {
			results.ensureIndexIsVisible(results.getSelectedIndex());
			search.requestFocusInWindow();
		});
	}

	private void closePicker()
	{
		popup.setVisible(false);
		targetButton.requestFocusInWindow();
	}

	private void filter()
	{
		matches.clear();
		for (TargetCatalog.Choice choice : TargetCatalog.search(search.getText())) matches.addElement(choice);
		if (!matches.isEmpty())
		{
			results.setSelectedIndex(0);
			results.ensureIndexIsVisible(0);
			if (results.getParent() instanceof JViewport) ((JViewport) results.getParent()).setViewPosition(new Point());
		}
		results.getAccessibleContext().setAccessibleDescription(matches.size() + " matching targets");
		matchStatus.setText(matches.isEmpty() ? "No matching targets" : matches.size() + " targets");
	}

	private void moveHighlight(int direction)
	{
		if (matches.isEmpty()) return;
		int next = Math.max(0, Math.min(matches.size() - 1, results.getSelectedIndex() + direction));
		results.setSelectedIndex(next);
		results.ensureIndexIsVisible(next);
	}

	private void chooseHighlighted()
	{
		TargetCatalog.Choice choice = results.getSelectedValue();
		if (choice == null) return;
		selected = choice;
		updateSelected();
		closePicker();
	}

	private void updateSelected()
	{
		targetButton.setText(selected.name + "  ▾");
		targetButton.setIcon(selected.id == 0 ? null : icon(selected));
		targetButton.setToolTipText(selected.name + (selected.version.isEmpty() ? "" : " · " + selected.version));
	}

	private Icon icon(TargetCatalog.Choice choice)
	{
		if (choice.icon.isEmpty()) return EMPTY_ICON;
		return icons.computeIfAbsent(choice.icon, name -> {
			URL resource = RuneForgePanel.class.getResource("targets/" + name);
			if (resource == null) return EMPTY_ICON;
			try
			{
				Image image = ImageIO.read(resource);
				if (image == null) return EMPTY_ICON;
				double scale = Math.min(24.0 / image.getWidth(null), 24.0 / image.getHeight(null));
				int width = Math.max(1, (int) Math.round(image.getWidth(null) * scale));
				int height = Math.max(1, (int) Math.round(image.getHeight(null) * scale));
				return new Icon()
				{
					public int getIconWidth() { return 24; }
					public int getIconHeight() { return 24; }
					public void paintIcon(Component component, Graphics graphics, int x, int y)
					{
						graphics.drawImage(image, x + (24 - width) / 2, y + (24 - height) / 2, width, height, null);
					}
				};
			}
			catch (IOException error) { return EMPTY_ICON; }
		});
	}

	private static void bind(javax.swing.JComponent component, String key, String name, Runnable action)
	{
		component.getInputMap().put(KeyStroke.getKeyStroke(key), name);
		component.getActionMap().put(name, new AbstractAction()
		{
			@Override public void actionPerformed(ActionEvent event) { action.run(); }
		});
	}
}
