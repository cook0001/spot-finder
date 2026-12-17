package com.spotfinder.overlay;

import com.spotfinder.SpotFinderConfig;
import com.spotfinder.data.BankInfo;
import com.spotfinder.data.GatheringSpot;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.ui.overlay.worldmap.WorldMapPoint;
import net.runelite.client.ui.overlay.worldmap.WorldMapPointManager;
import net.runelite.client.util.ImageUtil;

@Slf4j
@Singleton
public class SpotRouteManager
{
	private static final String SHORTEST_PATH_NAMESPACE = "shortestpath";
	private static final int SPOT_ARRIVAL_CLEAR_TILES = 6;
	private static final int BANK_ARRIVAL_CLEAR_TILES = 2;

	public enum RouteDestination
	{
		SPOT,
		BANK
	}

	private final Client client;
	private final ClientThread clientThread;
	private final EventBus eventBus;
	private final PluginManager pluginManager;
	private final WorldMapPointManager worldMapPointManager;
	private final SpotFinderConfig config;

	private final BufferedImage spotPinImage;
	private final BufferedImage bankPinImage;

	@Getter
	@Nullable
	private volatile GatheringSpot activeSpot;

	@Getter
	private volatile RouteDestination routeDestination = RouteDestination.SPOT;

	private final Object mapLock = new Object();
	private final AtomicLong routeGeneration = new AtomicLong();

	private WorldMapPoint spotMapPoint;
	private WorldMapPoint bankMapPoint;
	private volatile boolean shortestPathActive;
	@Nullable
	private volatile WorldPoint ownedHintArrowPoint;
	private volatile boolean running = true;
	private volatile boolean shortestPathAvailable;

	@Inject
	public SpotRouteManager(
		Client client,
		ClientThread clientThread,
		EventBus eventBus,
		PluginManager pluginManager,
		WorldMapPointManager worldMapPointManager,
		SpotFinderConfig config)
	{
		this.client = client;
		this.clientThread = clientThread;
		this.eventBus = eventBus;
		this.pluginManager = pluginManager;
		this.worldMapPointManager = worldMapPointManager;
		this.config = config;
		this.spotPinImage = ImageUtil.loadImageResource(SpotRouteManager.class, "/com/spotfinder/map_pin.png");
		this.bankPinImage = ImageUtil.loadImageResource(SpotRouteManager.class, "/com/spotfinder/bank_pin.png");
		refreshShortestPathAvailability();
	}

	public void refreshShortestPathAvailability()
	{
		boolean available = false;
		if (pluginManager != null)
		{
			for (Plugin plugin : pluginManager.getPlugins())
			{
				if ("Shortest Path".equalsIgnoreCase(plugin.getName()) && pluginManager.isPluginEnabled(plugin))
				{
					available = true;
					break;
				}
			}
		}
		shortestPathAvailable = available;
	}

	public boolean isShortestPathAvailable()
	{
		return shortestPathAvailable;
	}

	@Nullable
	public WorldPoint getActiveTargetPoint()
	{
		GatheringSpot spot = activeSpot;
		if (spot == null)
		{
			return null;
		}
		if (routeDestination == RouteDestination.BANK && spot.getBank().hasBanking())
		{
			return spot.getBank().getLocation();
		}
		return spot.getLocation();
	}

	public void selectAndRoute(GatheringSpot spot, RouteDestination destination)
	{
		if (spot == null)
		{
			clearRoute();
			return;
		}
		if (destination == RouteDestination.BANK && !spot.getBank().hasBanking())
		{
			destination = RouteDestination.SPOT;
		}

		this.running = true;
		this.routeGeneration.incrementAndGet();
		this.activeSpot = spot;
		this.routeDestination = destination;

		refreshMapPins();

		WorldPoint target = getActiveTargetPoint();
		if (target != null)
		{
			if (config.routeWithShortestPath())
			{
				dispatchShortestPath(target);
			}
			else
			{
				clearShortestPath();
			}
			updateHintArrowOnClientThread();
		}
	}

	public void clearRoute()
	{
		this.routeGeneration.incrementAndGet();
		this.activeSpot = null;
		this.routeDestination = RouteDestination.SPOT;
		clearMapPins();
		clearShortestPath();
		clearOwnedHintArrow();
	}

	public void onConfigUpdated()
	{
		WorldPoint target = getActiveTargetPoint();
		if (activeSpot == null || target == null)
		{
			if (!config.routeWithShortestPath())
			{
				clearShortestPath();
			}
			return;
		}
		refreshMapPins();
		if (config.routeWithShortestPath())
		{
			dispatchShortestPath(target);
		}
		else
		{
			clearShortestPath();
		}
		if (!config.showHintArrow())
		{
			clearOwnedHintArrow();
		}
		else
		{
			updateHintArrowOnClientThread();
		}
	}

	/**
	 * Called on game tick on the client thread to manage the in-scene hint arrow cleanly.
	 */
	public void onGameTick()
	{
		if (activeSpot == null || !config.showHintArrow() || client.getGameState() != GameState.LOGGED_IN)
		{
			if (ownedHintArrowPoint != null)
			{
				clearHintArrowNow();
			}
			return;
		}

		// If another plugin or the game replaced our hint arrow, relinquish ownership instead of stomping it.
		if (ownedHintArrowPoint != null
			&& (!client.hasHintArrow() || !ownedHintArrowPoint.equals(client.getHintArrowPoint())))
		{
			ownedHintArrowPoint = null;
		}

		WorldPoint target = getActiveTargetPoint();
		Player player = client.getLocalPlayer();
		if (target == null || player == null)
		{
			return;
		}

		WorldPoint playerLoc = player.getWorldLocation();
		if (playerLoc.getPlane() != target.getPlane())
		{
			if (ownedHintArrowPoint != null)
			{
				clearHintArrowNow();
			}
			return;
		}

		int clearThreshold = routeDestination == RouteDestination.BANK
			? BANK_ARRIVAL_CLEAR_TILES
			: SPOT_ARRIVAL_CLEAR_TILES;
		int distance = playerLoc.distanceTo2D(target);
		if (distance <= clearThreshold)
		{
			if (ownedHintArrowPoint != null)
			{
				clearHintArrowNow();
			}
			return;
		}

		WorldView worldView = client.getTopLevelWorldView();
		LocalPoint local = worldView != null ? LocalPoint.fromWorld(worldView, target) : null;
		if (local != null && worldView.contains(local))
		{
			if (ownedHintArrowPoint == null || !target.equals(ownedHintArrowPoint))
			{
				if (!client.hasHintArrow() || ownedHintArrowPoint != null)
				{
					client.setHintArrow(target);
					ownedHintArrowPoint = target;
				}
			}
		}
		else if (ownedHintArrowPoint != null)
		{
			clearHintArrowNow();
		}
	}

	public void shutDown()
	{
		running = false;
		clearRoute();
	}

	private void refreshMapPins()
	{
		synchronized (mapLock)
		{
			clearMapPinsLocked();
			GatheringSpot spot = activeSpot;
			if (spot == null || !config.showWorldMapPin())
			{
				return;
			}

			spotMapPoint = WorldMapPoint.builder()
				.worldPoint(spot.getLocation())
				.image(spotPinImage)
				.tooltip("Spot Finder: " + spot.getResource().getDisplayName() + " - " + spot.getName())
				.name(spot.getName())
				.jumpOnClick(true)
				.snapToEdge(true)
				.build();
			worldMapPointManager.add(spotMapPoint);

			BankInfo bank = spot.getBank();
			if (bank != null && bank.hasBanking() && bank.getLocation() != null)
			{
				bankMapPoint = WorldMapPoint.builder()
					.worldPoint(bank.getLocation())
					.image(bankPinImage)
					.tooltip("Spot Finder Bank: " + bank.getName() + " (" + bank.getDistanceTiles() + "t)")
					.name(bank.getName())
					.jumpOnClick(true)
					.snapToEdge(true)
					.build();
				worldMapPointManager.add(bankMapPoint);
			}
		}
	}

	private void clearMapPins()
	{
		synchronized (mapLock)
		{
			clearMapPinsLocked();
		}
	}

	private void clearMapPinsLocked()
	{
		if (spotMapPoint != null)
		{
			worldMapPointManager.remove(spotMapPoint);
			spotMapPoint = null;
		}
		if (bankMapPoint != null)
		{
			worldMapPointManager.remove(bankMapPoint);
			bankMapPoint = null;
		}
	}

	private void dispatchShortestPath(WorldPoint target)
	{
		final long gen = routeGeneration.get();
		clientThread.invokeLater(() -> {
			if (!running
				|| client.getGameState() != GameState.LOGGED_IN
				|| routeGeneration.get() != gen
				|| !target.equals(getActiveTargetPoint())
				|| !config.routeWithShortestPath())
			{
				return;
			}
			Map<String, Object> data = new HashMap<>();
			data.put("target", target);
			Player player = client.getLocalPlayer();
			if (player != null)
			{
				data.put("start", player.getWorldLocation());
			}
			eventBus.post(new PluginMessage(SHORTEST_PATH_NAMESPACE, "clear"));
			eventBus.post(new PluginMessage(SHORTEST_PATH_NAMESPACE, "path", data));
			shortestPathActive = true;
			log.debug("Posted Shortest Path route to {}", target);
		});
	}

	private void clearShortestPath()
	{
		if (!shortestPathActive)
		{
			return;
		}
		shortestPathActive = false;
		clientThread.invokeLater(() -> eventBus.post(new PluginMessage(SHORTEST_PATH_NAMESPACE, "clear")));
	}

	private void updateHintArrowOnClientThread()
	{
		clientThread.invokeLater(this::onGameTick);
	}

	private void clearOwnedHintArrow()
	{
		if (ownedHintArrowPoint == null)
		{
			return;
		}
		clientThread.invokeLater(this::clearHintArrowNow);
	}

	private void clearHintArrowNow()
	{
		WorldPoint owned = ownedHintArrowPoint;
		if (owned != null)
		{
			if (client.hasHintArrow() && owned.equals(client.getHintArrowPoint()))
			{
				client.clearHintArrow();
			}
			ownedHintArrowPoint = null;
		}
	}
}
