package com.spotfinder.ui;

import com.spotfinder.SpotFinderConfig;
import com.spotfinder.data.AccountSnapshot;
import com.spotfinder.data.GatheringSkill;
import com.spotfinder.data.GatheringSpot;
import com.spotfinder.data.ResourceType;
import com.spotfinder.data.SpotCatalog;
import com.spotfinder.overlay.SpotRouteManager;
import com.spotfinder.ranking.AccountMode;
import com.spotfinder.ranking.EvaluatedSpot;
import com.spotfinder.ranking.RankOptions;
import com.spotfinder.ranking.SortMode;
import com.spotfinder.ranking.SpotRanker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.DynamicGridLayout;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.IconTextField;
import net.runelite.client.util.AsyncBufferedImage;

public class SpotFinderPanel extends PluginPanel
{
	private static final String KEY_LAST_SKILL = "uiLastSkill";
	private static final String KEY_LAST_RESOURCE = "uiLastResource";
	private static final String KEY_LAST_SORT = "uiLastSort";
	private static final String KEY_FILTER_UNLOCKED = "uiFilterUnlocked";
	private static final String KEY_FILTER_F2P = "uiFilterF2p";
	private static final String KEY_FILTER_WILDY = "uiFilterWildy";
	private static final String KEY_FAVORITES = "uiFavoriteSpots";

	private static final Color ACCENT_TEAL = new Color(0, 204, 156);
	private static final Color ACCENT_TEAL_TEXT = new Color(110, 240, 204);
	private static final Color BANK_GOLD = new Color(245, 192, 72);
	private static final Color BOOSTABLE_TEXT = new Color(248, 214, 126);
	private static final Color FAV_ON_BG = new Color(72, 58, 24);
	private static final Color TAB_BG = new Color(50, 52, 56);
	private static final Color TAB_ACTIVE_BG = new Color(64, 68, 74);
	private static final Color TAB_BORDER = new Color(68, 70, 76);
	private static final Color PILL_OFF_BG = ColorScheme.DARKER_GRAY_COLOR;
	private static final Color PILL_OFF_BORDER = new Color(68, 70, 76);
	private static final Color PILL_ON_BG = new Color(22, 64, 56);
	private static final Color PILL_ON_TEXT = new Color(185, 252, 230);
	private static final Color PILL_GLOBAL_BG = new Color(34, 58, 92);
	private static final Color PILL_GLOBAL_BORDER = new Color(96, 168, 245);
	private static final Color PILL_GLOBAL_TEXT = new Color(195, 226, 255);
	private static final Color PILL_WILDY_BG = new Color(92, 36, 22);
	private static final Color PILL_WILDY_BORDER = new Color(216, 98, 52);
	private static final Color PILL_WILDY_TEXT = new Color(255, 212, 185);
	private static final Color BTN_BG = new Color(46, 46, 50);
	private static final Color BTN_HOVER_BG = new Color(62, 62, 68);
	private static final Color BTN_BORDER = new Color(72, 72, 78);

	private final SpotFinderConfig config;
	private final ConfigManager configManager;
	private final SkillIconManager skillIconManager;
	private final ItemManager itemManager;
	private final BiConsumer<GatheringSpot, SpotRouteManager.RouteDestination> onSelectSpot;
	private final Runnable onClearRoute;
	private final Runnable onManualRefresh;

	private final Map<GatheringSkill, JButton> skillButtons = new EnumMap<>(GatheringSkill.class);
	private final Map<ResourceType, ImageIcon> resourceIcons = new EnumMap<>(ResourceType.class);
	private final Set<String> favoriteIds = new LinkedHashSet<>();

	private final JLabel accountStatusLabel = new JLabel("Not logged in");
	private final IconTextField searchField = new IconTextField();
	private final JComboBox<ResourceType> resourceCombo = new JComboBox<>();
	private final JComboBox<SortMode> sortCombo = new JComboBox<>(SortMode.values());

	private final JButton hideLockedBtn = new JButton("Unlocked");
	private final JButton f2pOnlyBtn = new JButton("F2P");
	private final JButton wildyBtn = new JButton("Wildy");
	private final JButton globalBtn = new JButton("Global");
	private final JButton favsOnlyBtn = new JButton(SpotCardPanel.STAR_OUTLINE);

	private final JPanel activeBanner = new JPanel();
	private final JTextArea activeBannerText = SpotCardPanel.createWrappedText("", FontManager.getRunescapeSmallFont(), Color.WHITE);
	private final JTextArea activeRouteHint = SpotCardPanel.createWrappedText("", FontManager.getRunescapeSmallFont(), BANK_GOLD);
	private final JButton activeBankBtn = SpotCardPanel.createActionButton("Bank", BTN_BG, BTN_HOVER_BG, BANK_GOLD, BTN_BORDER);

	private final JLabel resultCountLabel = new JLabel();
	private final JPanel spotListPanel = new JPanel(new DynamicGridLayout(0, 1, 0, 6));
	private JScrollPane resultsScrollPane;

	private GatheringSkill selectedSkill = GatheringSkill.WOODCUTTING;
	private volatile SortMode selectedSortMode = SortMode.BEST_OVERALL;
	private boolean hideLockedOnly;
	private boolean f2pOnly;
	private boolean includeWilderness;
	private boolean globalHighlight;
	private boolean favoritesOnly;
	private String lastListContext = "";
	private AccountSnapshot accountSnapshot = AccountSnapshot.LOGGED_OUT;
	private GatheringSpot activeSpot;
	private SpotRouteManager.RouteDestination activeDestination = SpotRouteManager.RouteDestination.SPOT;
	private boolean shortestPathAvailable;
	private boolean updatingControls;

	public SpotFinderPanel(
		SpotFinderConfig config,
		ConfigManager configManager,
		SkillIconManager skillIconManager,
		ItemManager itemManager,
		BiConsumer<GatheringSpot, SpotRouteManager.RouteDestination> onSelectSpot,
		Runnable onClearRoute,
		Runnable onManualRefresh)
	{
		super(false);
		this.config = config;
		this.configManager = configManager;
		this.skillIconManager = skillIconManager;
		this.itemManager = itemManager;
		this.onSelectSpot = onSelectSpot;
		this.onClearRoute = onClearRoute;
		this.onManualRefresh = onManualRefresh;

		setLayout(new BorderLayout(0, 6));
		setBackground(ColorScheme.DARK_GRAY_COLOR);
		setBorder(new EmptyBorder(8, 8, 8, 8));

		ResourceType restoredResource = loadPersistedState();

		add(buildControlsPanel(), BorderLayout.NORTH);
		resultsScrollPane = buildResultsScrollPane();
		add(resultsScrollPane, BorderLayout.CENTER);

		populateResourceCombo(selectedSkill, restoredResource);
		rebuildSpotList();
	}

	public SortMode getSelectedSortMode()
	{
		return selectedSortMode;
	}

	public void updateAccountState(AccountSnapshot snapshot)
	{
		SwingUtilities.invokeLater(() -> {
			this.accountSnapshot = snapshot != null ? snapshot : AccountSnapshot.LOGGED_OUT;
			updateAccountStatusHeader();
			resourceCombo.repaint();
			rebuildSpotList();
		});
	}

	public void updateActiveSpot(GatheringSpot spot, SpotRouteManager.RouteDestination destination, boolean shortestPathAvailable)
	{
		SwingUtilities.invokeLater(() -> {
			this.activeSpot = spot;
			this.activeDestination = destination != null ? destination : SpotRouteManager.RouteDestination.SPOT;
			this.shortestPathAvailable = shortestPathAvailable;
			updateActiveBanner();
			rebuildSpotList();
		});
	}

	public void onConfigUpdated()
	{
		SwingUtilities.invokeLater(() -> {
			this.globalHighlight = !config.highlightOnlyNearSpot();
			updateFilterPillStyles();
			updateAccountStatusHeader();
			updateActiveBanner();
			rebuildSpotList();
		});
	}

	private ResourceType loadPersistedState()
	{
		selectedSkill = parseEnum(configManager.getConfiguration(SpotFinderConfig.GROUP, KEY_LAST_SKILL), GatheringSkill.class, GatheringSkill.WOODCUTTING);
		selectedSortMode = parseEnum(configManager.getConfiguration(SpotFinderConfig.GROUP, KEY_LAST_SORT), SortMode.class, config.defaultSortMode());
		sortCombo.setSelectedItem(selectedSortMode);

		hideLockedOnly = parseBool(configManager.getConfiguration(SpotFinderConfig.GROUP, KEY_FILTER_UNLOCKED), config.hideLockedByDefault());
		f2pOnly = parseBool(configManager.getConfiguration(SpotFinderConfig.GROUP, KEY_FILTER_F2P), false);
		includeWilderness = parseBool(configManager.getConfiguration(SpotFinderConfig.GROUP, KEY_FILTER_WILDY), config.includeWildernessByDefault());
		globalHighlight = !config.highlightOnlyNearSpot();

		favoriteIds.clear();
		String savedFavs = configManager.getConfiguration(SpotFinderConfig.GROUP, KEY_FAVORITES);
		if (savedFavs != null && !savedFavs.isEmpty())
		{
			for (String id : savedFavs.split(","))
			{
				String trimmed = id.trim();
				if (!trimmed.isEmpty())
				{
					favoriteIds.add(trimmed);
				}
			}
		}

		ResourceType savedResource = parseEnum(configManager.getConfiguration(SpotFinderConfig.GROUP, KEY_LAST_RESOURCE), ResourceType.class, ResourceType.OAK_TREE);
		return savedResource.getSkill() == selectedSkill ? savedResource : ResourceType.forSkill(selectedSkill)[0];
	}

	private void persistString(String key, String value)
	{
		if (configManager != null)
		{
			configManager.setConfiguration(SpotFinderConfig.GROUP, key, value);
		}
	}

	private void persistBool(String key, boolean value)
	{
		if (configManager != null)
		{
			configManager.setConfiguration(SpotFinderConfig.GROUP, key, value);
		}
	}

	private JPanel buildControlsPanel()
	{
		JPanel container = new JPanel();
		container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
		container.setOpaque(false);

		JPanel titleRow = new JPanel(new BorderLayout(6, 0));
		titleRow.setOpaque(false);
		titleRow.setAlignmentX(LEFT_ALIGNMENT);

		JLabel title = new JLabel("Spot Finder");
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(Color.WHITE);
		titleRow.add(title, BorderLayout.WEST);

		JPanel headerBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 3, 0));
		headerBtns.setOpaque(false);

		favsOnlyBtn.setOpaque(true);
		favsOnlyBtn.setFocusPainted(false);
		favsOnlyBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		favsOnlyBtn.setToolTipText("Show only starred favorite spots across all skills");
		favsOnlyBtn.addActionListener(e -> {
			favoritesOnly = !favoritesOnly;
			updateFavoritesButtonStyle();
			rebuildSpotList();
		});
		updateFavoritesButtonStyle();
		headerBtns.add(favsOnlyBtn);

		JButton bestBtn = SpotCardPanel.createActionButton("Best Lv", BTN_BG, BTN_HOVER_BG, ACCENT_TEAL_TEXT, BTN_BORDER);
		bestBtn.setToolTipText("Jump to the highest-level resource you can gather in this skill");
		bestBtn.addActionListener(e -> selectBestResourceForLevel());
		headerBtns.add(bestBtn);

		JButton refreshBtn = SpotCardPanel.createActionButton("Sync", BTN_BG, BTN_HOVER_BG, Color.LIGHT_GRAY, BTN_BORDER);
		refreshBtn.setToolTipText("Refresh account levels, quests, diaries, and position");
		refreshBtn.addActionListener(e -> onManualRefresh.run());
		headerBtns.add(refreshBtn);

		titleRow.add(headerBtns, BorderLayout.EAST);
		container.add(titleRow);

		accountStatusLabel.setFont(FontManager.getRunescapeSmallFont());
		accountStatusLabel.setForeground(Color.GRAY);
		accountStatusLabel.setBorder(new EmptyBorder(4, 0, 7, 0));
		accountStatusLabel.setAlignmentX(LEFT_ALIGNMENT);
		container.add(accountStatusLabel);

		JPanel skillTabs = new JPanel(new GridLayout(2, 4, 4, 4));
		skillTabs.setOpaque(false);
		skillTabs.setAlignmentX(LEFT_ALIGNMENT);
		skillTabs.setPreferredSize(new Dimension(PluginPanel.PANEL_WIDTH - 16, 64));
		skillTabs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

		for (GatheringSkill skill : GatheringSkill.values())
		{
			JButton tab = new JButton();
			BufferedImage icon = skillIconManager.getSkillImage(skill.getApiSkill(), false);
			if (icon != null)
			{
				tab.setIcon(new ImageIcon(scalePreservingAspect(icon, 19)));
			}
			else
			{
				tab.setText(skill.getDisplayName().substring(0, 2));
			}
			tab.setToolTipText(skill.getDisplayName());
			tab.setOpaque(true);
			tab.setFocusPainted(false);
			tab.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			tab.addActionListener(e -> selectSkill(skill));
			skillButtons.put(skill, tab);
			skillTabs.add(tab);
		}
		updateSkillTabStyles();
		container.add(skillTabs);
		container.add(Box.createVerticalStrut(7));

		searchField.setIcon(IconTextField.Icon.SEARCH);
		searchField.setPreferredSize(new Dimension(PluginPanel.PANEL_WIDTH - 16, 28));
		searchField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
		searchField.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		searchField.setHoverBackgroundColor(ColorScheme.DARK_GRAY_HOVER_COLOR);
		searchField.setAlignmentX(LEFT_ALIGNMENT);
		searchField.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				if (!updatingControls)
				{
					rebuildSpotList();
				}
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				if (!updatingControls)
				{
					rebuildSpotList();
				}
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				if (!updatingControls)
				{
					rebuildSpotList();
				}
			}
		});
		searchField.addClearListener(() -> {
			if (!updatingControls)
			{
				rebuildSpotList();
			}
		});
		container.add(searchField);
		container.add(Box.createVerticalStrut(6));

		resourceCombo.setAlignmentX(LEFT_ALIGNMENT);
		resourceCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
		resourceCombo.setRenderer(new ResourceCellRenderer());
		resourceCombo.addActionListener(e -> {
			if (!updatingControls)
			{
				clearSearchAndFavoritesQuietly();
				ResourceType selected = (ResourceType) resourceCombo.getSelectedItem();
				if (selected != null)
				{
					persistString(KEY_LAST_RESOURCE, selected.name());
				}
				rebuildSpotList();
			}
		});
		container.add(resourceCombo);
		container.add(Box.createVerticalStrut(6));

		JPanel sortRow = new JPanel(new BorderLayout(6, 0));
		sortRow.setOpaque(false);
		sortRow.setAlignmentX(LEFT_ALIGNMENT);
		sortRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

		JLabel sortLabel = new JLabel("Sort:");
		sortLabel.setFont(FontManager.getRunescapeSmallFont());
		sortLabel.setForeground(Color.LIGHT_GRAY);
		sortRow.add(sortLabel, BorderLayout.WEST);

		sortCombo.setFont(FontManager.getRunescapeSmallFont());
		sortCombo.addActionListener(e -> {
			SortMode chosen = (SortMode) sortCombo.getSelectedItem();
			if (chosen != null)
			{
				selectedSortMode = chosen;
				persistString(KEY_LAST_SORT, chosen.name());
			}
			rebuildSpotList();
		});
		sortRow.add(sortCombo, BorderLayout.CENTER);
		container.add(sortRow);
		container.add(Box.createVerticalStrut(6));

		JPanel filterRow = new JPanel(new GridLayout(1, 4, 3, 0));
		filterRow.setOpaque(false);
		filterRow.setAlignmentX(LEFT_ALIGNMENT);
		filterRow.setPreferredSize(new Dimension(PluginPanel.PANEL_WIDTH - 16, 24));
		filterRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

		initFilterPill(hideLockedBtn, "Hide spots you do not meet the requirements for yet", () -> {
			hideLockedOnly = !hideLockedOnly;
			persistBool(KEY_FILTER_UNLOCKED, hideLockedOnly);
			updateFilterPillStyles();
			rebuildSpotList();
		});
		initFilterPill(f2pOnlyBtn, "Show only Free-to-Play spots", () -> {
			f2pOnly = !f2pOnly;
			persistBool(KEY_FILTER_F2P, f2pOnly);
			updateFilterPillStyles();
			rebuildSpotList();
		});
		initFilterPill(wildyBtn, "Include Wilderness PvP spots", () -> {
			includeWilderness = !includeWilderness;
			persistBool(KEY_FILTER_WILDY, includeWilderness);
			updateFilterPillStyles();
			rebuildSpotList();
		});
		initFilterPill(globalBtn, "Highlight matching resource nodes anywhere (instead of only near the selected spot)", () -> {
			globalHighlight = !globalHighlight;
			persistBool(SpotFinderConfig.KEY_HIGHLIGHT_ONLY_NEAR_SPOT, !globalHighlight);
			updateFilterPillStyles();
		});
		updateFilterPillStyles();

		filterRow.add(hideLockedBtn);
		filterRow.add(f2pOnlyBtn);
		filterRow.add(wildyBtn);
		filterRow.add(globalBtn);
		container.add(filterRow);

		activeBanner.setLayout(new BorderLayout(0, 6));
		activeBanner.setBackground(new Color(20, 48, 44));
		activeBanner.setBorder(new CompoundBorder(
			new MatteBorder(1, 3, 1, 1, ACCENT_TEAL),
			new EmptyBorder(6, 7, 6, 7)
		));
		activeBanner.setAlignmentX(LEFT_ALIGNMENT);
		activeBanner.setVisible(false);

		JPanel bannerTextStack = new JPanel(new DynamicGridLayout(0, 1, 0, 2));
		bannerTextStack.setOpaque(false);
		bannerTextStack.add(activeBannerText);
		bannerTextStack.add(activeRouteHint);
		activeBanner.add(bannerTextStack, BorderLayout.CENTER);

		JPanel bannerBtns = new JPanel(new GridLayout(1, 2, 4, 0));
		bannerBtns.setOpaque(false);

		activeBankBtn.addActionListener(e -> {
			if (activeSpot == null)
			{
				return;
			}
			if (activeDestination == SpotRouteManager.RouteDestination.BANK)
			{
				onSelectSpot.accept(activeSpot, SpotRouteManager.RouteDestination.SPOT);
			}
			else if (activeSpot.getBank().hasBanking())
			{
				onSelectSpot.accept(activeSpot, SpotRouteManager.RouteDestination.BANK);
			}
		});
		bannerBtns.add(activeBankBtn);

		JButton clearBtn = SpotCardPanel.createActionButton("Deselect", BTN_BG, BTN_HOVER_BG, Color.LIGHT_GRAY, BTN_BORDER);
		clearBtn.setToolTipText("Deselect active spot and clear highlights, pins, and route");
		clearBtn.addActionListener(e -> onClearRoute.run());
		bannerBtns.add(clearBtn);

		activeBanner.add(bannerBtns, BorderLayout.SOUTH);

		container.add(Box.createVerticalStrut(6));
		container.add(activeBanner);

		resultCountLabel.setFont(FontManager.getRunescapeSmallFont());
		resultCountLabel.setForeground(Color.GRAY);
		resultCountLabel.setBorder(new EmptyBorder(4, 0, 2, 0));
		resultCountLabel.setAlignmentX(LEFT_ALIGNMENT);
		container.add(resultCountLabel);

		return container;
	}

	private JScrollPane buildResultsScrollPane()
	{
		spotListPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);

		ViewportWidthPanel viewportPanel = new ViewportWidthPanel();
		viewportPanel.setLayout(new BorderLayout());
		viewportPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
		viewportPanel.add(spotListPanel, BorderLayout.NORTH);

		JScrollPane scroll = new JScrollPane(viewportPanel);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		scroll.setBackground(ColorScheme.DARK_GRAY_COLOR);
		scroll.getViewport().setBackground(ColorScheme.DARK_GRAY_COLOR);
		return scroll;
	}

	private void initFilterPill(JButton btn, String tooltip, Runnable onClick)
	{
		btn.setOpaque(true);
		btn.setFocusPainted(false);
		btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btn.setToolTipText(tooltip);
		btn.addActionListener(e -> onClick.run());
	}

	private void updateFilterPillStyles()
	{
		applyPillStyle(hideLockedBtn, hideLockedOnly, PILL_ON_BG, ACCENT_TEAL, PILL_ON_TEXT);
		applyPillStyle(f2pOnlyBtn, f2pOnly, PILL_ON_BG, ACCENT_TEAL, PILL_ON_TEXT);
		applyPillStyle(wildyBtn, includeWilderness, PILL_WILDY_BG, PILL_WILDY_BORDER, PILL_WILDY_TEXT);
		applyPillStyle(globalBtn, globalHighlight, PILL_GLOBAL_BG, PILL_GLOBAL_BORDER, PILL_GLOBAL_TEXT);
	}

	private static void applyPillStyle(JButton btn, boolean active, Color onBg, Color onBorder, Color onText)
	{
		btn.setBackground(active ? onBg : PILL_OFF_BG);
		btn.setForeground(active ? onText : Color.LIGHT_GRAY);
		btn.setFont(active
			? FontManager.getRunescapeSmallFont().deriveFont(Font.BOLD, 11f)
			: FontManager.getRunescapeSmallFont().deriveFont(11f));
		btn.setBorder(new CompoundBorder(
			new LineBorder(active ? onBorder : PILL_OFF_BORDER, 1),
			new EmptyBorder(2, 2, 2, 2)
		));
	}

	private void updateFavoritesButtonStyle()
	{
		favsOnlyBtn.setIcon(favoritesOnly ? SpotCardPanel.STAR_FILLED : SpotCardPanel.STAR_OUTLINE);
		favsOnlyBtn.setBackground(favoritesOnly ? FAV_ON_BG : BTN_BG);
		favsOnlyBtn.setBorder(new CompoundBorder(
			new LineBorder(favoritesOnly ? BANK_GOLD : BTN_BORDER, 1),
			new EmptyBorder(3, 5, 3, 5)
		));
	}

	private void clearSearchAndFavoritesQuietly()
	{
		if (favoritesOnly)
		{
			favoritesOnly = false;
			updateFavoritesButtonStyle();
		}
		if (searchField.getText() != null && !searchField.getText().isEmpty())
		{
			boolean prev = updatingControls;
			updatingControls = true;
			searchField.setText("");
			updatingControls = prev;
		}
	}

	private void selectSkill(GatheringSkill skill)
	{
		clearSearchAndFavoritesQuietly();
		this.selectedSkill = skill;
		persistString(KEY_LAST_SKILL, skill.name());
		updateSkillTabStyles();
		updateAccountStatusHeader();

		ResourceType preferred = SpotRanker.recommendBestResource(skill, accountSnapshot, buildRankOptions());
		populateResourceCombo(skill, preferred);
		if (preferred != null)
		{
			persistString(KEY_LAST_RESOURCE, preferred.name());
		}
		rebuildSpotList();
	}

	private void selectBestResourceForLevel()
	{
		clearSearchAndFavoritesQuietly();
		ResourceType best = SpotRanker.recommendBestResource(selectedSkill, accountSnapshot, buildRankOptions());
		if (best != null)
		{
			updatingControls = true;
			resourceCombo.setSelectedItem(best);
			updatingControls = false;
			persistString(KEY_LAST_RESOURCE, best.name());
			rebuildSpotList();
		}
	}

	private void toggleFavorite(String spotId)
	{
		if (!favoriteIds.remove(spotId))
		{
			favoriteIds.add(spotId);
		}
		persistString(KEY_FAVORITES, String.join(",", favoriteIds));
		rebuildSpotList();
	}

	private void populateResourceCombo(GatheringSkill skill, ResourceType initialSelection)
	{
		updatingControls = true;
		ResourceType[] items = ResourceType.forSkill(skill);
		resourceCombo.setModel(new DefaultComboBoxModel<>(items));
		if (initialSelection != null && initialSelection.getSkill() == skill)
		{
			resourceCombo.setSelectedItem(initialSelection);
		}
		else if (items.length > 0)
		{
			resourceCombo.setSelectedIndex(0);
		}
		updatingControls = false;
	}

	private void updateSkillTabStyles()
	{
		for (Map.Entry<GatheringSkill, JButton> entry : skillButtons.entrySet())
		{
			boolean isSelected = entry.getKey() == selectedSkill;
			JButton btn = entry.getValue();
			btn.setBackground(isSelected ? TAB_ACTIVE_BG : TAB_BG);
			btn.setBorder(isSelected
				? new CompoundBorder(
					new MatteBorder(1, 1, 0, 1, TAB_BORDER),
					new MatteBorder(0, 0, 2, 0, ACCENT_TEAL))
				: new LineBorder(TAB_BORDER, 1));
		}
	}

	private void updateAccountStatusHeader()
	{
		if (!accountSnapshot.isLoggedIn())
		{
			accountStatusLabel.setText("Not logged in - showing all spots");
			accountStatusLabel.setForeground(Color.GRAY);
			return;
		}
		String worldTag = accountSnapshot.isMembersWorld() ? "P2P" : "F2P";
		String acctTag = accountSnapshot.getAccountTypeShortLabel();
		String prefix = acctTag.isEmpty() ? worldTag : (worldTag + " " + acctTag);

		if (selectedSkill == GatheringSkill.STATIONS)
		{
			accountStatusLabel.setText(prefix + "  |  Skilling Stations");
		}
		else
		{
			int skillLv = accountSnapshot.getSkillLevel(selectedSkill.getApiSkill());
			accountStatusLabel.setText(prefix + "  |  " + selectedSkill.getDisplayName() + " Lv " + skillLv);
		}
		accountStatusLabel.setForeground(ACCENT_TEAL_TEXT);
	}

	private void updateActiveBanner()
	{
		if (activeSpot == null)
		{
			activeBanner.setVisible(false);
			return;
		}
		boolean routingBank = activeDestination == SpotRouteManager.RouteDestination.BANK && activeSpot.getBank().hasBanking();
		String targetText = routingBank
			? "Routing to Bank: " + activeSpot.getBank().getName()
			: "Active: " + activeSpot.getResource().getDisplayName() + " - " + activeSpot.getName();

		activeBanner.setBorder(new CompoundBorder(
			new MatteBorder(1, 3, 1, 1, routingBank ? BANK_GOLD : ACCENT_TEAL),
			new EmptyBorder(6, 7, 6, 7)
		));
		activeBannerText.setText(targetText);
		if (!config.routeWithShortestPath())
		{
			activeRouteHint.setText("World Map pin + minimap arrow active (Shortest Path disabled)");
			activeRouteHint.setForeground(BANK_GOLD);
		}
		else if (shortestPathAvailable)
		{
			activeRouteHint.setText("Shortest Path route + World Map pin active");
			activeRouteHint.setForeground(ACCENT_TEAL_TEXT);
		}
		else
		{
			activeRouteHint.setText("World Map pin + minimap arrow active. Install Shortest Path in Plugin Hub for turn-by-turn paths.");
			activeRouteHint.setForeground(BANK_GOLD);
		}
		if (routingBank)
		{
			activeBankBtn.setText("Spot");
			activeBankBtn.setEnabled(true);
			activeBankBtn.setForeground(ACCENT_TEAL_TEXT);
			activeBankBtn.setToolTipText("Route back to " + activeSpot.getName());
		}
		else
		{
			activeBankBtn.setText("Bank");
			boolean hasBank = activeSpot.getBank().hasBanking();
			activeBankBtn.setEnabled(hasBank);
			activeBankBtn.setForeground(hasBank ? BANK_GOLD : Color.GRAY);
			activeBankBtn.setToolTipText(hasBank ? "Route to " + activeSpot.getBank().getName() : "No nearby bank");
		}
		activeBanner.setVisible(true);
	}

	private RankOptions buildRankOptions()
	{
		return RankOptions.builder()
			.sortMode(getSelectedSortMode())
			.hideLocked(hideLockedOnly)
			.showBoostable(config.showBoostableSpots())
			.includeBoostableInUnlocked(config.includeBoostableInUnlocked())
			.f2pOnly(f2pOnly)
			.includeWilderness(includeWilderness)
			.accountMode(config.accountMode())
			.favoriteIds(favoriteIds)
			.build();
	}

	private void rebuildSpotList()
	{
		int prevScroll = resultsScrollPane != null ? resultsScrollPane.getVerticalScrollBar().getValue() : 0;

		spotListPanel.removeAll();

		String query = searchField.getText() != null ? searchField.getText().trim().toLowerCase(Locale.ROOT) : "";
		boolean isSearching = !query.isEmpty();
		ResourceType selectedResource = (ResourceType) resourceCombo.getSelectedItem();

		String contextKey = favoritesOnly
			? "FAV|" + query
			: (isSearching ? "SEARCH|" + query : selectedSkill.name() + "|" + (selectedResource != null ? selectedResource.name() : ""));
		boolean sameContext = contextKey.equals(lastListContext);
		lastListContext = contextKey;

		List<GatheringSpot> candidates;
		if (favoritesOnly)
		{
			List<GatheringSpot> favs = new ArrayList<>();
			for (GatheringSpot spot : SpotCatalog.getAllSpots())
			{
				if (favoriteIds.contains(spot.getId()))
				{
					favs.add(spot);
				}
			}
			candidates = isSearching ? filterBySearch(favs, query) : favs;
		}
		else if (isSearching)
		{
			candidates = filterBySearch(SpotCatalog.getAllSpots(), query);
		}
		else
		{
			candidates = selectedResource != null
				? SpotCatalog.getSpotsForResource(selectedResource)
				: SpotCatalog.getSpotsForSkill(selectedSkill);
		}

		RankOptions options = buildRankOptions();
		AccountMode effectiveMode = SpotRanker.resolveAccountMode(options.getAccountMode(), accountSnapshot);
		List<EvaluatedSpot> ranked = SpotRanker.rank(candidates, accountSnapshot, options);
		boolean showResourcePrefix = isSearching || favoritesOnly;

		if (ranked.isEmpty())
		{
			resultCountLabel.setText(favoritesOnly ? "0 favorite spots" : "0 spots matched");
			String emptyMsg = favoritesOnly && favoriteIds.isEmpty()
				? "No favorite spots pinned yet. Click the star on any spot card to pin it here."
				: "No spots match your current filters. Try toggling Unlocked or F2P off, or clearing search.";
			JTextArea empty = SpotCardPanel.createWrappedText(
				emptyMsg,
				FontManager.getRunescapeSmallFont(),
				Color.GRAY
			);
			empty.setBorder(new EmptyBorder(18, 8, 18, 8));
			spotListPanel.add(empty);
		}
		else
		{
			long unlockedCount = ranked.stream().filter(EvaluatedSpot::isUnlocked).count();
			long boostableCount = ranked.stream().filter(EvaluatedSpot::isBoostable).count();
			String countPrefix = favoritesOnly ? "Favorites: " : "";
			String noun = isSearching ? (ranked.size() == 1 ? " match" : " matches") : (ranked.size() == 1 ? " spot" : " spots");
			if (accountSnapshot.isLoggedIn())
			{
				String summary = countPrefix + ranked.size() + noun + " (" + unlockedCount + " unlocked";
				if (boostableCount > 0)
				{
					summary += ", " + boostableCount + " boostable";
				}
				summary += ")";
				resultCountLabel.setText(summary);
			}
			else
			{
				resultCountLabel.setText(countPrefix + ranked.size() + noun);
			}

			int rank = 1;
			for (EvaluatedSpot evaluated : ranked)
			{
				boolean isActive = activeSpot != null && activeSpot.getId().equals(evaluated.getSpot().getId());
				SpotCardPanel card = new SpotCardPanel(
					rank++,
					evaluated,
					accountSnapshot.isLoggedIn(),
					isActive,
					activeDestination,
					effectiveMode,
					showResourcePrefix,
					onSelectSpot,
					onClearRoute,
					this::toggleFavorite
				);
				spotListPanel.add(card);
			}
		}

		spotListPanel.revalidate();
		spotListPanel.repaint();

		if (resultsScrollPane != null)
		{
			int targetScroll = sameContext ? prevScroll : 0;
			SwingUtilities.invokeLater(() -> resultsScrollPane.getVerticalScrollBar().setValue(targetScroll));
		}
	}

	private static List<GatheringSpot> filterBySearch(List<GatheringSpot> source, String query)
	{
		List<GatheringSpot> matches = new ArrayList<>();
		for (GatheringSpot spot : source)
		{
			if (contains(spot.getName(), query)
				|| contains(spot.getRegion(), query)
				|| contains(spot.getResource().getDisplayName(), query)
				|| contains(spot.getResource().getSkill().getDisplayName(), query)
				|| (spot.getBank() != null && contains(spot.getBank().getName(), query))
				|| contains(spot.getTip(), query))
			{
				matches.add(spot);
			}
		}
		return matches;
	}

	private static boolean contains(String field, String query)
	{
		return field != null && field.toLowerCase(Locale.ROOT).contains(query);
	}

	private static <E extends Enum<E>> E parseEnum(String value, Class<E> enumClass, E fallback)
	{
		if (value == null || value.isEmpty())
		{
			return fallback;
		}
		try
		{
			return Enum.valueOf(enumClass, value);
		}
		catch (IllegalArgumentException ex)
		{
			return fallback;
		}
	}

	private static boolean parseBool(String value, boolean fallback)
	{
		if (value == null || value.isEmpty())
		{
			return fallback;
		}
		return Boolean.parseBoolean(value);
	}

	private static Image scalePreservingAspect(BufferedImage src, int maxSize)
	{
		int w = src.getWidth();
		int h = src.getHeight();
		if (w <= maxSize && h <= maxSize)
		{
			return src;
		}
		double scale = Math.min((double) maxSize / w, (double) maxSize / h);
		int targetW = Math.max(1, (int) Math.round(w * scale));
		int targetH = Math.max(1, (int) Math.round(h * scale));
		return src.getScaledInstance(targetW, targetH, Image.SCALE_SMOOTH);
	}

	private ImageIcon getResourceIcon(ResourceType resource)
	{
		ImageIcon cached = resourceIcons.get(resource);
		if (cached != null)
		{
			return cached;
		}
		AsyncBufferedImage img = itemManager.getImage(resource.getIconItemId());
		if (img == null)
		{
			return null;
		}
		ImageIcon icon = new ImageIcon(img.getScaledInstance(18, 18, Image.SCALE_SMOOTH));
		resourceIcons.put(resource, icon);
		img.onLoaded(() -> SwingUtilities.invokeLater(() -> {
			resourceIcons.put(resource, new ImageIcon(img.getScaledInstance(18, 18, Image.SCALE_SMOOTH)));
			resourceCombo.repaint();
		}));
		return icon;
	}

	private static final class ViewportWidthPanel extends JPanel implements Scrollable
	{
		@Override
		public Dimension getPreferredScrollableViewportSize()
		{
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction)
		{
			return 16;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction)
		{
			return Math.max(visibleRect.height - 16, 16);
		}

		@Override
		public boolean getScrollableTracksViewportWidth()
		{
			return true;
		}

		@Override
		public boolean getScrollableTracksViewportHeight()
		{
			return false;
		}
	}

	private class ResourceCellRenderer extends DefaultListCellRenderer
	{
		@Override
		public Component getListCellRendererComponent(
			JList<?> list,
			Object value,
			int index,
			boolean isSelected,
			boolean cellHasFocus)
		{
			super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
			if (value instanceof ResourceType)
			{
				ResourceType resource = (ResourceType) value;
				String label = resource.getSkill() == GatheringSkill.STATIONS
					? resource.getDisplayName()
					: resource.getDisplayName() + " (Lv " + resource.getRequiredLevel() + ")";
				setText(label);
				setIcon(getResourceIcon(resource));
				setFont(FontManager.getRunescapeSmallFont());

				if (!isSelected && accountSnapshot.isLoggedIn())
				{
					boolean worldOk = !resource.isMembersOnly() || accountSnapshot.isMembersWorld();
					int playerLevel = resource.getSkill() == GatheringSkill.STATIONS
						? 99
						: accountSnapshot.getSkillLevel(resource.getSkill().getApiSkill());
					if (!worldOk)
					{
						setForeground(Color.GRAY);
					}
					else if (playerLevel < resource.getRequiredLevel())
					{
						boolean boostable = config.showBoostableSpots()
							&& (resource.getRequiredLevel() - playerLevel) <= SpotRanker.MAX_BOOST_LEVELS;
						setForeground(boostable ? BOOSTABLE_TEXT : Color.GRAY);
					}
					else
					{
						setForeground(Color.WHITE);
					}
				}
			}
			return this;
		}
	}
}
