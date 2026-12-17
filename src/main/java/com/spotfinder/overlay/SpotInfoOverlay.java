package com.spotfinder.overlay;

import com.spotfinder.SpotFinderConfig;
import com.spotfinder.SpotFinderPlugin;
import com.spotfinder.data.BankInfo;
import com.spotfinder.data.GatheringSpot;
import com.spotfinder.ranking.SpotRanker;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.MenuAction;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.TileObject;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

public class SpotInfoOverlay extends OverlayPanel
{
	private static final Color GUILD_BOOST_COLOR = new Color(120, 215, 255);
	private static final Color WARN_AMBER = new Color(245, 192, 72);
	private static final int MIN_PANEL_WIDTH = 185;
	private static final int MAX_PANEL_WIDTH = 280;
	private static final int COLUMN_GAP = 14;
	private static final int HORIZONTAL_PADDING = 22;

	private final Client client;
	private final SpotFinderConfig config;
	private final SpotRouteManager routeManager;
	private final SceneResourceTracker tracker;

	@Inject
	public SpotInfoOverlay(
		Client client,
		SpotFinderPlugin plugin,
		SpotFinderConfig config,
		SpotRouteManager routeManager,
		SceneResourceTracker tracker)
	{
		super(plugin);
		this.client = client;
		this.config = config;
		this.routeManager = routeManager;
		this.tracker = tracker;

		setPosition(OverlayPosition.TOP_LEFT);
		addMenuEntry(MenuAction.RUNELITE_OVERLAY, "Toggle Bank / Spot", "Spot Finder", e -> plugin.toggleBankRoute());
		addMenuEntry(MenuAction.RUNELITE_OVERLAY, "Deselect", "Spot Finder", e -> plugin.clearActiveSpot());
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showInfoOverlay())
		{
			return null;
		}
		GatheringSpot spot = routeManager.getActiveSpot();
		if (spot == null)
		{
			return null;
		}

		Player localPlayer = client.getLocalPlayer();
		WorldPoint playerLoc = localPlayer != null ? localPlayer.getWorldLocation() : null;
		FontMetrics fm = graphics.getFontMetrics();
		boolean routingToBank = routeManager.getRouteDestination() == SpotRouteManager.RouteDestination.BANK
			&& spot.getBank().hasBanking();

		String title = spot.getResource().getDisplayName();
		int widest = fm.stringWidth(title);

		panelComponent.getChildren().add(TitleComponent.builder()
			.text(title)
			.color(routingToBank ? config.bankColor() : config.resourceColor())
			.build());

		widest = addRow(fm, widest, "Spot:", spot.getName(), Color.WHITE);

		if (routingToBank)
		{
			widest = addRow(fm, widest, "Target:", spot.getBank().getName(), config.bankColor());
		}

		String distanceText = routingToBank
			? formatPointDistance(spot.getBank().getLocation(), 2, playerLoc, "At bank")
			: formatPointDistance(spot.getLocation(), spot.getHighlightRadius(), playerLoc, "At spot");
		Color distanceColor = ("At spot".equals(distanceText) || "At bank".equals(distanceText))
			? ColorScheme.PROGRESS_COMPLETE_COLOR
			: Color.LIGHT_GRAY;
		widest = addRow(fm, widest, "Distance:", distanceText, distanceColor);

		int visibleNodes = tracker.countVisibleMatchingNodes(spot, config.highlightOnlyNearSpot());
		String loadedText = config.highlightOnlyNearSpot()
			? visibleNodes + " / " + spot.getNodeCount() + " nodes"
			: visibleNodes + " loaded (global)";
		widest = addRow(
			fm,
			widest,
			"Loaded:",
			loadedText,
			visibleNodes > 0 ? config.resourceColor() : Color.LIGHT_GRAY
		);

		widest = addBankRow(fm, widest, spot, playerLoc);

		if (config.routeWithShortestPath())
		{
			boolean spReady = routeManager.isShortestPathAvailable();
			widest = addRow(
				fm,
				widest,
				"Route:",
				spReady ? "Shortest Path" : "Map pin (no Shortest Path)",
				spReady ? ColorScheme.PROGRESS_COMPLETE_COLOR : WARN_AMBER
			);
		}

		String perkText = spot.getEffectivePerkLabel();
		if (perkText != null)
		{
			widest = addRow(fm, widest, "Bonus:", perkText, GUILD_BOOST_COLOR);
		}

		if (spot.isWilderness())
		{
			widest = addRow(fm, widest, "Warning:", "Wilderness PvP", ColorScheme.PROGRESS_ERROR_COLOR);
		}

		int panelWidth = Math.min(MAX_PANEL_WIDTH, Math.max(MIN_PANEL_WIDTH, widest + HORIZONTAL_PADDING));
		panelComponent.setPreferredSize(new Dimension(panelWidth, 0));

		return super.render(graphics);
	}

	private int addRow(FontMetrics fm, int currentMax, String left, String right, Color rightColor)
	{
		panelComponent.getChildren().add(LineComponent.builder()
			.left(left)
			.right(right)
			.rightColor(rightColor)
			.build());

		int rowWidth = fm.stringWidth(left) + COLUMN_GAP + fm.stringWidth(right);
		return Math.max(currentMax, rowWidth);
	}

	private int addBankRow(FontMetrics fm, int currentMax, GatheringSpot spot, WorldPoint playerLoc)
	{
		BankInfo bankInfo = spot.getBank();
		TileObject spotBank = playerLoc != null ? tracker.findSpotBankObject(spot, playerLoc) : null;
		NPC bankNpc = playerLoc != null ? tracker.findSpotBankNpc(spot, playerLoc) : null;
		WorldPoint liveBankLoc = null;
		if (spotBank != null)
		{
			liveBankLoc = spotBank.getWorldLocation();
		}
		if (bankNpc != null && (liveBankLoc == null
			|| playerLoc.distanceTo2D(bankNpc.getWorldLocation()) < playerLoc.distanceTo2D(liveBankLoc)))
		{
			liveBankLoc = bankNpc.getWorldLocation();
		}

		if (liveBankLoc != null)
		{
			int liveDist = playerLoc.distanceTo2D(liveBankLoc);
			String bankLabel = (bankInfo != null && bankInfo.hasBanking())
				? liveDist + "t (" + bankInfo.getName() + ")"
				: liveDist + "t (Nearby Bank)";
			return addRow(fm, currentMax, "Bank:", bankLabel, config.bankColor());
		}

		if (bankInfo != null && bankInfo.hasBanking())
		{
			String bankLabel = bankInfo.getDistanceTiles() + "t (" + bankInfo.getName() + ")";
			return addRow(fm, currentMax, "Spot bank:", bankLabel, config.bankColor());
		}

		return addRow(fm, currentMax, "Spot bank:", "None nearby", Color.GRAY);
	}

	private static String formatPointDistance(WorldPoint target, int arrivalRadius, WorldPoint playerLoc, String arrivedLabel)
	{
		if (playerLoc == null || target == null)
		{
			return "Unknown";
		}
		if (playerLoc.getPlane() != target.getPlane())
		{
			return "Floor " + target.getPlane();
		}
		boolean playerUnderground = SpotRanker.isUnderground(playerLoc);
		boolean spotUnderground = SpotRanker.isUnderground(target);
		if (playerUnderground != spotUnderground)
		{
			return spotUnderground ? "Underground" : "Surface";
		}
		int dist = playerLoc.distanceTo2D(target);
		if (dist <= arrivalRadius)
		{
			return arrivedLabel;
		}
		return dist + " tiles";
	}
}
