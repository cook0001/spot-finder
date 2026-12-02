package com.spotfinder.overlay;

import com.spotfinder.SpotFinderConfig;
import com.spotfinder.data.BankInfo;
import com.spotfinder.data.GatheringSpot;
import com.spotfinder.ranking.SpotRanker;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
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

public class SpotMinimapOverlay extends Overlay
{
	private static final int[] MINIMAP_BEARING_RADII = {14, 11, 8, 6};
	private static final int MINIMAP_BEARING_MIN_DIST = 16;

	private final Client client;
	private final SpotFinderConfig config;
	private final SpotRouteManager routeManager;
	private final SceneResourceTracker tracker;

	private final Polygon arrowPoly = new Polygon(new int[3], new int[3], 3);

	@Inject
	public SpotMinimapOverlay(
		Client client,
		SpotFinderConfig config,
		SpotRouteManager routeManager,
		SceneResourceTracker tracker)
	{
		this.client = client;
		this.config = config;
		this.routeManager = routeManager;
		this.tracker = tracker;

		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showMinimapDots())
		{
			return null;
		}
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
		boolean onlyNearSpot = config.highlightOnlyNearSpot();
		Color resourceColor = config.resourceColor();

		if (config.highlightResources())
		{
			for (TileObject obj : tracker.getTrackedResources())
			{
				if (!SceneResourceTracker.isNodeInScope(obj.getWorldLocation(), plane, activeSpot, onlyNearSpot))
				{
					continue;
				}
				drawDot(graphics, obj.getLocalLocation(), resourceColor);
			}

			for (NPC npc : tracker.getTrackedNpcs())
			{
				if (!SceneResourceTracker.isNodeInScope(npc.getWorldLocation(), plane, activeSpot, onlyNearSpot))
				{
					continue;
				}
				drawDot(graphics, npc.getLocalLocation(), resourceColor);
			}
		}

		if (config.highlightNearestBank())
		{
			LocalPoint bankLocal = resolveBankLocalPoint(activeSpot, playerLoc, worldView);
			if (bankLocal != null)
			{
				Point minimapPt = Perspective.localToMinimap(client, bankLocal);
				if (minimapPt != null)
				{
					drawBankMarker(graphics, minimapPt, config.bankColor());
				}
			}
		}

		renderTargetBearingArrow(graphics, localPlayer, playerLoc, worldView);
		return null;
	}

	private void renderTargetBearingArrow(Graphics2D graphics, Player localPlayer, WorldPoint playerLoc, WorldView worldView)
	{
		WorldPoint target = routeManager.getActiveTargetPoint();
		if (target == null)
		{
			return;
		}

		if (SpotRanker.isUnderground(playerLoc) != SpotRanker.isUnderground(target))
		{
			return;
		}

		int dist = playerLoc.distanceTo2D(target);
		if (dist <= MINIMAP_BEARING_MIN_DIST)
		{
			return;
		}

		LocalPoint playerLocal = localPlayer.getLocalLocation();
		Point centerPt = Perspective.localToMinimap(client, playerLocal);
		if (centerPt == null)
		{
			return;
		}

		double dx = target.getX() - playerLoc.getX();
		double dy = target.getY() - playerLoc.getY();
		double len = Math.hypot(dx, dy);
		if (len <= 0.0)
		{
			return;
		}

		Point edgePt = null;
		for (int radius : MINIMAP_BEARING_RADII)
		{
			int stepX = (int) Math.round((dx / len) * radius * Perspective.LOCAL_TILE_SIZE);
			int stepY = (int) Math.round((dy / len) * radius * Perspective.LOCAL_TILE_SIZE);
			LocalPoint projected = new LocalPoint(playerLocal.getX() + stepX, playerLocal.getY() + stepY, worldView);
			edgePt = Perspective.localToMinimap(client, projected);
			if (edgePt != null)
			{
				break;
			}
		}
		if (edgePt == null)
		{
			return;
		}

		double angle = Math.atan2(edgePt.getY() - centerPt.getY(), edgePt.getX() - centerPt.getX());
		Color arrowColor = routeManager.getRouteDestination() == SpotRouteManager.RouteDestination.BANK
			? config.bankColor()
			: config.resourceColor();

		drawDirectionArrow(graphics, edgePt.getX(), edgePt.getY(), angle, arrowColor);
	}

	private void drawDirectionArrow(Graphics2D graphics, int cx, int cy, double angle, Color fill)
	{
		double tipX = cx + Math.cos(angle) * 6.5;
		double tipY = cy + Math.sin(angle) * 6.5;
		double leftX = cx + Math.cos(angle + 2.45) * 5.5;
		double leftY = cy + Math.sin(angle + 2.45) * 5.5;
		double rightX = cx + Math.cos(angle - 2.45) * 5.5;
		double rightY = cy + Math.sin(angle - 2.45) * 5.5;

		arrowPoly.xpoints[0] = (int) Math.round(tipX);
		arrowPoly.ypoints[0] = (int) Math.round(tipY);
		arrowPoly.xpoints[1] = (int) Math.round(leftX);
		arrowPoly.ypoints[1] = (int) Math.round(leftY);
		arrowPoly.xpoints[2] = (int) Math.round(rightX);
		arrowPoly.ypoints[2] = (int) Math.round(rightY);
		arrowPoly.invalidate();

		graphics.setColor(fill);
		graphics.fillPolygon(arrowPoly);
		graphics.setColor(Color.BLACK);
		graphics.drawPolygon(arrowPoly);
	}

	private void drawDot(Graphics2D graphics, LocalPoint localPoint, Color color)
	{
		if (localPoint == null)
		{
			return;
		}
		Point minimapPoint = Perspective.localToMinimap(client, localPoint);
		if (minimapPoint != null)
		{
			OverlayUtil.renderMinimapLocation(graphics, minimapPoint, color);
		}
	}

	private void drawBankMarker(Graphics2D graphics, Point pt, Color color)
	{
		int x = pt.getX();
		int y = pt.getY();
		graphics.setColor(Color.BLACK);
		graphics.fillRect(x - 3, y - 3, 7, 7);
		graphics.setColor(color);
		graphics.fillRect(x - 2, y - 2, 5, 5);
	}

	private LocalPoint resolveBankLocalPoint(GatheringSpot spot, WorldPoint playerLoc, WorldView worldView)
	{
		TileObject bankObj = tracker.findSpotBankObject(spot, playerLoc);
		NPC bankNpc = tracker.findSpotBankNpc(spot, playerLoc);
		if (bankNpc != null && (bankObj == null
			|| playerLoc.distanceTo2D(bankNpc.getWorldLocation()) < playerLoc.distanceTo2D(bankObj.getWorldLocation())))
		{
			return bankNpc.getLocalLocation();
		}
		if (bankObj != null)
		{
			return bankObj.getLocalLocation();
		}
		BankInfo bankInfo = spot.getBank();
		if (bankInfo != null && bankInfo.hasBanking() && bankInfo.getLocation() != null
			&& bankInfo.getLocation().getPlane() == worldView.getPlane())
		{
			LocalPoint local = LocalPoint.fromWorld(worldView, bankInfo.getLocation());
			if (local != null && worldView.contains(local))
			{
				return local;
			}
		}
		return null;
	}
}
