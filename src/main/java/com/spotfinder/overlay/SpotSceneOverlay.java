package com.spotfinder.overlay;

import com.spotfinder.HighlightStyle;
import com.spotfinder.SpotFinderConfig;
import com.spotfinder.data.BankInfo;
import com.spotfinder.data.GatheringSpot;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;
import java.awt.Stroke;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.api.TileObject;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;

public class SpotSceneOverlay extends Overlay
{
	private static final int FILL_ALPHA = 34;
	private static final int DEST_FILL_ALPHA = 48;

	private final Client client;
	private final SpotFinderConfig config;
	private final SpotRouteManager routeManager;
	private final SceneResourceTracker tracker;
	private final ModelOutlineRenderer modelOutlineRenderer;

	private int cachedStrokeWidth = -1;
	private Stroke cachedStroke = new BasicStroke(2f);
	private Stroke cachedClosestStroke = new BasicStroke(3f);
	private Color cachedResourceColor;
	private Color cachedResourceFill;
	private Color cachedDestFill;
	private Color cachedClosestColor;
	private Color cachedClosestFill;
	private Color cachedBankColor;
	private Color cachedBankFill;

	@Inject
	public SpotSceneOverlay(
		Client client,
		SpotFinderConfig config,
		SpotRouteManager routeManager,
		SceneResourceTracker tracker,
		ModelOutlineRenderer modelOutlineRenderer)
	{
		this.client = client;
		this.config = config;
		this.routeManager = routeManager;
		this.tracker = tracker;
		this.modelOutlineRenderer = modelOutlineRenderer;

		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		GatheringSpot activeSpot = routeManager.getActiveSpot();
		if (activeSpot == null)
		{
			return null;
		}

		Player localPlayer = client.getLocalPlayer();
		WorldView worldView = client.getTopLevelWorldView();
		if (localPlayer == null || worldView == null)
		{
			return null;
		}

		WorldPoint playerLoc = localPlayer.getWorldLocation();
		int plane = worldView.getPlane();
		int outlineWidth = config.outlineWidth();
		Stroke stroke = getStroke(outlineWidth);

		if (config.highlightResources())
		{
			renderResourceNodes(graphics, activeSpot, playerLoc, plane, stroke, outlineWidth);
		}

		if (config.highlightNearestBank())
		{
			renderNearestBank(graphics, activeSpot, playerLoc, worldView, stroke);
		}

		renderDestinationMarker(graphics, activeSpot, playerLoc, worldView, stroke);
		return null;
	}

	private void renderResourceNodes(
		Graphics2D graphics,
		GatheringSpot spot,
		WorldPoint playerLoc,
		int plane,
		Stroke stroke,
		int outlineWidth)
	{
		HighlightStyle style = config.highlightStyle();
		Color borderColor = config.resourceColor();
		Color fillColor = getResourceFill(borderColor);
		boolean onlyNearSpot = config.highlightOnlyNearSpot();
		int feather = config.outlineFeather();
		boolean emphasizeClosest = config.highlightClosestNode();

		TileObject closestObj = null;
		NPC closestNpc = null;
		int closestDist = Integer.MAX_VALUE;

		if (emphasizeClosest)
		{
			for (TileObject obj : tracker.getTrackedResources())
			{
				WorldPoint loc = obj.getWorldLocation();
				if (!SceneResourceTracker.isNodeInScope(loc, plane, spot, onlyNearSpot))
				{
					continue;
				}
				int d = playerLoc.distanceTo2D(loc);
				if (d < closestDist)
				{
					closestDist = d;
					closestObj = obj;
					closestNpc = null;
				}
			}
			for (NPC npc : tracker.getTrackedNpcs())
			{
				WorldPoint loc = npc.getWorldLocation();
				if (!SceneResourceTracker.isNodeInScope(loc, plane, spot, onlyNearSpot))
				{
					continue;
				}
				int d = playerLoc.distanceTo2D(loc);
				if (d < closestDist)
				{
					closestDist = d;
					closestObj = null;
					closestNpc = npc;
				}
			}
		}

		Color closestBorder = emphasizeClosest ? config.closestNodeColor() : borderColor;
		Color closestFill = emphasizeClosest ? getClosestFill(closestBorder) : fillColor;
		int closestOutlineWidth = Math.min(5, outlineWidth + 1);
		Stroke closestStroke = getClosestStroke(outlineWidth);

		for (TileObject obj : tracker.getTrackedResources())
		{
			if (!SceneResourceTracker.isNodeInScope(obj.getWorldLocation(), plane, spot, onlyNearSpot))
			{
				continue;
			}
			boolean isClosest = obj == closestObj;
			drawTileObjectHighlight(
				graphics,
				obj,
				style,
				isClosest ? closestBorder : borderColor,
				isClosest ? closestFill : fillColor,
				isClosest ? closestStroke : stroke,
				isClosest ? closestOutlineWidth : outlineWidth,
				feather
			);
		}

		for (NPC npc : tracker.getTrackedNpcs())
		{
			if (!SceneResourceTracker.isNodeInScope(npc.getWorldLocation(), plane, spot, onlyNearSpot))
			{
				continue;
			}
			boolean isClosest = npc == closestNpc;
			drawNpcHighlight(
				graphics,
				npc,
				style,
				isClosest ? closestBorder : borderColor,
				isClosest ? closestFill : fillColor,
				isClosest ? closestStroke : stroke,
				isClosest ? closestOutlineWidth : outlineWidth,
				feather
			);
		}
	}

	private void drawTileObjectHighlight(
		Graphics2D graphics,
		TileObject obj,
		HighlightStyle style,
		Color borderColor,
		Color fillColor,
		Stroke stroke,
		int outlineWidth,
		int feather)
	{
		if (style == HighlightStyle.OUTLINE || style == HighlightStyle.OUTLINE_AND_TILE)
		{
			modelOutlineRenderer.drawOutline(obj, outlineWidth, borderColor, feather);
		}
		if (style == HighlightStyle.HULL)
		{
			Shape clickbox = obj.getClickbox();
			if (clickbox != null)
			{
				OverlayUtil.renderPolygon(graphics, clickbox, borderColor, fillColor, stroke);
			}
		}
		if (style == HighlightStyle.TILE || style == HighlightStyle.OUTLINE_AND_TILE)
		{
			Polygon tilePoly = obj.getCanvasTilePoly();
			if (tilePoly != null)
			{
				OverlayUtil.renderPolygon(graphics, tilePoly, borderColor, fillColor, stroke);
			}
		}
	}

	private void drawNpcHighlight(
		Graphics2D graphics,
		NPC npc,
		HighlightStyle style,
		Color borderColor,
		Color fillColor,
		Stroke stroke,
		int outlineWidth,
		int feather)
	{
		if (style == HighlightStyle.OUTLINE || style == HighlightStyle.OUTLINE_AND_TILE)
		{
			modelOutlineRenderer.drawOutline(npc, outlineWidth, borderColor, feather);
		}
		if (style == HighlightStyle.HULL)
		{
			Shape hull = npc.getConvexHull();
			if (hull != null)
			{
				OverlayUtil.renderPolygon(graphics, hull, borderColor, fillColor, stroke);
			}
		}
		if (style == HighlightStyle.TILE || style == HighlightStyle.OUTLINE_AND_TILE)
		{
			Polygon tilePoly = npc.getCanvasTilePoly();
			if (tilePoly != null)
			{
				OverlayUtil.renderPolygon(graphics, tilePoly, borderColor, fillColor, stroke);
			}
		}
	}

	private void renderNearestBank(
		Graphics2D graphics,
		GatheringSpot spot,
		WorldPoint playerLoc,
		WorldView worldView,
		Stroke stroke)
	{
		Color bankColor = config.bankColor();
		Color bankFill = getBankFill(bankColor);
		boolean routingToBank = routeManager.getRouteDestination() == SpotRouteManager.RouteDestination.BANK;
		int bankOutlineWidth = routingToBank ? Math.min(5, config.outlineWidth() + 1) : config.outlineWidth();

		TileObject bankObj = tracker.findSpotBankObject(spot, playerLoc);
		NPC bankNpc = tracker.findSpotBankNpc(spot, playerLoc);
		boolean useNpc = bankNpc != null && (bankObj == null
			|| playerLoc.distanceTo2D(bankNpc.getWorldLocation()) < playerLoc.distanceTo2D(bankObj.getWorldLocation()));

		if (useNpc)
		{
			modelOutlineRenderer.drawOutline(bankNpc, bankOutlineWidth, bankColor, config.outlineFeather());
			Polygon poly = bankNpc.getCanvasTilePoly();
			if (poly != null)
			{
				OverlayUtil.renderPolygon(graphics, poly, bankColor, bankFill, stroke);
			}
			renderBankDistanceLabel(graphics, spot, playerLoc, bankNpc.getWorldLocation(), bankNpc.getLocalLocation(), routingToBank, bankColor);
			return;
		}

		if (bankObj != null)
		{
			modelOutlineRenderer.drawOutline(bankObj, bankOutlineWidth, bankColor, config.outlineFeather());
			Polygon poly = bankObj.getCanvasTilePoly();
			if (poly != null)
			{
				OverlayUtil.renderPolygon(graphics, poly, bankColor, bankFill, stroke);
			}
			renderBankDistanceLabel(graphics, spot, playerLoc, bankObj.getWorldLocation(), bankObj.getLocalLocation(), routingToBank, bankColor);
			return;
		}

		BankInfo bankInfo = spot.getBank();
		if (bankInfo != null && bankInfo.hasBanking() && bankInfo.getLocation() != null
			&& bankInfo.getLocation().getPlane() == worldView.getPlane())
		{
			LocalPoint local = LocalPoint.fromWorld(worldView, bankInfo.getLocation());
			if (local != null && worldView.contains(local))
			{
				Polygon poly = Perspective.getCanvasTilePoly(client, local);
				if (poly != null)
				{
					OverlayUtil.renderPolygon(graphics, poly, bankColor, bankFill, stroke);
				}
				if (config.showBankDistanceLabel() || routingToBank)
				{
					int dist = playerLoc.distanceTo2D(bankInfo.getLocation());
					String label = (routingToBank ? "Target: " : "") + bankInfo.getName() + " (" + dist + "t)";
					Point textLoc = Perspective.getCanvasTextLocation(client, graphics, local, label, 20);
					if (textLoc != null)
					{
						OverlayUtil.renderTextLocation(graphics, textLoc, label, bankColor);
					}
				}
			}
		}
	}

	private void renderBankDistanceLabel(
		Graphics2D graphics,
		GatheringSpot spot,
		WorldPoint playerLoc,
		WorldPoint bankLoc,
		LocalPoint bankLocal,
		boolean routingToBank,
		Color bankColor)
	{
		if (!config.showBankDistanceLabel() && !routingToBank)
		{
			return;
		}
		int dist = playerLoc.distanceTo2D(bankLoc);
		BankInfo bankInfo = spot.getBank();
		String prefix = (bankInfo != null && bankInfo.hasBanking()) ? bankInfo.getType().getDisplayName() : "Bank";
		String label = (routingToBank ? "Target: " : "") + prefix + " (" + dist + "t)";
		Point textLoc = Perspective.getCanvasTextLocation(client, graphics, bankLocal, label, 40);
		if (textLoc != null)
		{
			OverlayUtil.renderTextLocation(graphics, textLoc, label, bankColor);
		}
	}

	private void renderDestinationMarker(
		Graphics2D graphics,
		GatheringSpot spot,
		WorldPoint playerLoc,
		WorldView worldView,
		Stroke stroke)
	{
		if (routeManager.getRouteDestination() != SpotRouteManager.RouteDestination.SPOT)
		{
			return;
		}
		WorldPoint spotLoc = spot.getLocation();
		if (spotLoc.getPlane() != worldView.getPlane())
		{
			return;
		}
		int dist = playerLoc.distanceTo2D(spotLoc);
		if (dist <= 6)
		{
			return;
		}
		LocalPoint local = LocalPoint.fromWorld(worldView, spotLoc);
		if (local == null || !worldView.contains(local))
		{
			return;
		}

		Color accent = config.resourceColor();
		Polygon poly = Perspective.getCanvasTilePoly(client, local);
		if (poly != null)
		{
			OverlayUtil.renderPolygon(graphics, poly, accent, getDestinationFill(accent), stroke);
		}
		String label = spot.getName() + " (" + dist + "t)";
		Point textLoc = Perspective.getCanvasTextLocation(client, graphics, local, label, 20);
		if (textLoc != null)
		{
			OverlayUtil.renderTextLocation(graphics, textLoc, label, accent);
		}
	}

	private Stroke getStroke(int width)
	{
		if (width != cachedStrokeWidth)
		{
			cachedStrokeWidth = width;
			cachedStroke = new BasicStroke((float) width);
			cachedClosestStroke = new BasicStroke((float) Math.min(5, width + 1));
		}
		return cachedStroke;
	}

	private Stroke getClosestStroke(int width)
	{
		getStroke(width);
		return cachedClosestStroke;
	}

	private Color getResourceFill(Color base)
	{
		if (!base.equals(cachedResourceColor))
		{
			cachedResourceColor = base;
			cachedResourceFill = new Color(base.getRed(), base.getGreen(), base.getBlue(), FILL_ALPHA);
			cachedDestFill = new Color(base.getRed(), base.getGreen(), base.getBlue(), DEST_FILL_ALPHA);
		}
		return cachedResourceFill;
	}

	private Color getClosestFill(Color base)
	{
		if (!base.equals(cachedClosestColor))
		{
			cachedClosestColor = base;
			cachedClosestFill = new Color(base.getRed(), base.getGreen(), base.getBlue(), FILL_ALPHA);
		}
		return cachedClosestFill;
	}

	private Color getDestinationFill(Color base)
	{
		getResourceFill(base);
		return cachedDestFill;
	}

	private Color getBankFill(Color base)
	{
		if (!base.equals(cachedBankColor))
		{
			cachedBankColor = base;
			cachedBankFill = new Color(base.getRed(), base.getGreen(), base.getBlue(), FILL_ALPHA);
		}
		return cachedBankFill;
	}
}
