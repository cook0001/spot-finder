package com.spotfinder;

import com.google.inject.Provides;
import com.spotfinder.data.AccountSnapshot;
import com.spotfinder.data.DiaryTier;
import com.spotfinder.data.GatheringSpot;
import com.spotfinder.data.SpotCatalog;
import com.spotfinder.overlay.SceneResourceTracker;
import com.spotfinder.overlay.SpotInfoOverlay;
import com.spotfinder.overlay.SpotMinimapOverlay;
import com.spotfinder.overlay.SpotRouteManager;
import com.spotfinder.overlay.SpotSceneOverlay;
import com.spotfinder.ranking.SortMode;
import com.spotfinder.ui.SpotFinderPanel;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.DecorativeObjectDespawned;
import net.runelite.api.events.DecorativeObjectSpawned;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.GroundObjectDespawned;
import net.runelite.api.events.GroundObjectSpawned;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.StatChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.events.WallObjectDespawned;
import net.runelite.api.events.WallObjectSpawned;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.PluginChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;

@Slf4j
@PluginDescriptor(
	name = "Spot Finder",
	description = "Account-aware spot finder for Woodcutting, Mining, Fishing, Hunter, Thieving, Agility, Runecraft, and Skilling Stations",
	tags = {"skilling", "woodcutting", "mining", "fishing", "hunter", "thieving", "agility", "runecraft", "stations", "spots", "bank", "shortestpath"}
)
public class SpotFinderPlugin extends Plugin
{
	private static final int DISTANCE_REFRESH_THRESHOLD_TILES = 8;
	private static final Set<Integer> TRACKED_VARBITS = new HashSet<>();
	private static final Set<String> NAVIGATION_CONFIG_KEYS = new HashSet<>(Arrays.asList(
		"routeWithShortestPath",
		"showWorldMapPin",
		"showHintArrow"
	));
	private static final Set<String> PANEL_CONFIG_KEYS = new HashSet<>(Arrays.asList(
		SpotFinderConfig.KEY_HIGHLIGHT_ONLY_NEAR_SPOT,
		"routeWithShortestPath",
		"accountMode",
		"showBoostableSpots",
		"includeBoostableInUnlocked",
		"defaultSortMode",
		"hideLockedByDefault",
		"includeWildernessByDefault"
	));

	static
	{
		TRACKED_VARBITS.add(VarbitID.IRONMAN);
		for (DiaryTier diary : DiaryTier.values())
		{
			TRACKED_VARBITS.add(diary.getVarbitId());
		}
	}

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ConfigManager configManager;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private SkillIconManager skillIconManager;

	@Inject
	private ItemManager itemManager;

	@Inject
	private SpotFinderConfig config;

	@Inject
	private SpotRouteManager routeManager;

	@Inject
	private SceneResourceTracker sceneTracker;

	@Inject
	private SpotSceneOverlay sceneOverlay;

	@Inject
	private SpotMinimapOverlay minimapOverlay;

	@Inject
	private SpotInfoOverlay infoOverlay;

	private volatile SpotFinderPanel panel;
	private NavigationButton navButton;

	private volatile boolean running;
	private boolean accountRefreshNeeded;
	private AccountSnapshot lastSnapshot;
	private WorldPoint lastSnapshotLocation;

	@Override
	protected void startUp() throws Exception
	{
		running = true;
		routeManager.refreshShortestPathAvailability();
		overlayManager.add(sceneOverlay);
		overlayManager.add(minimapOverlay);
		overlayManager.add(infoOverlay);

		panel = createPanelOnEdt();

		BufferedImage icon = ImageUtil.loadImageResource(SpotFinderPlugin.class, "/com/spotfinder/icon.png");
		navButton = NavigationButton.builder()
			.tooltip("Spot Finder")
			.icon(icon)
			.priority(6)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);

		if (client.getGameState() == GameState.LOGGED_IN)
		{
			requestAccountRefresh();
		}

		log.debug("Spot Finder started");
	}

	private SpotFinderPanel createPanelOnEdt() throws Exception
	{
		if (SwingUtilities.isEventDispatchThread())
		{
			return new SpotFinderPanel(
				config,
				configManager,
				skillIconManager,
				itemManager,
				this::handleSelectSpot,
				this::clearActiveSpot,
				this::requestAccountRefresh
			);
		}
		final SpotFinderPanel[] holder = new SpotFinderPanel[1];
		SwingUtilities.invokeAndWait(() -> holder[0] = new SpotFinderPanel(
			config,
			configManager,
			skillIconManager,
			itemManager,
			this::handleSelectSpot,
			this::clearActiveSpot,
			this::requestAccountRefresh
		));
		return holder[0];
	}

	@Override
	protected void shutDown()
	{
		running = false;
		if (navButton != null)
		{
			clientToolbar.removeNavigation(navButton);
			navButton = null;
		}
		overlayManager.remove(sceneOverlay);
		overlayManager.remove(minimapOverlay);
		overlayManager.remove(infoOverlay);

		routeManager.shutDown();
		clientThread.invokeLater(sceneTracker::clear);
		panel = null;
		lastSnapshot = null;
		lastSnapshotLocation = null;
		accountRefreshNeeded = false;

		log.debug("Spot Finder stopped");
	}

	@Provides
	SpotFinderConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(SpotFinderConfig.class);
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		if (state == GameState.LOADING || state == GameState.HOPPING || state == GameState.LOGIN_SCREEN)
		{
			// Preserve activeResource so newly loaded regions/worlds keep highlighting automatically.
			sceneTracker.clearScene();
		}

		if (state == GameState.LOGIN_SCREEN)
		{
			lastSnapshot = null;
			lastSnapshotLocation = null;
			accountRefreshNeeded = false;
			if (panel != null)
			{
				panel.updateAccountState(AccountSnapshot.LOGGED_OUT);
			}
		}
		else if (state == GameState.LOGGED_IN)
		{
			accountRefreshNeeded = true;
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		if (event.getSkill() == null || "Overall".equalsIgnoreCase(event.getSkill().getName()))
		{
			return;
		}
		if (lastSnapshot == null || event.getLevel() != lastSnapshot.getSkillLevel(event.getSkill()))
		{
			accountRefreshNeeded = true;
		}
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		if (TRACKED_VARBITS.contains(event.getVarbitId()))
		{
			accountRefreshNeeded = true;
		}
		sceneTracker.onVarbitChanged();
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() == ChatMessageType.GAMEMESSAGE
			&& event.getMessage() != null
			&& event.getMessage().contains("completed a quest"))
		{
			accountRefreshNeeded = true;
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		routeManager.onGameTick();

		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		if (!accountRefreshNeeded && panel != null && panel.getSelectedSortMode() == SortMode.NEAREST_TO_ME)
		{
			Player local = client.getLocalPlayer();
			if (local != null)
			{
				WorldPoint current = local.getWorldLocation();
				if (lastSnapshotLocation == null
					|| lastSnapshotLocation.getPlane() != current.getPlane()
					|| lastSnapshotLocation.distanceTo2D(current) >= DISTANCE_REFRESH_THRESHOLD_TILES)
				{
					accountRefreshNeeded = true;
				}
			}
		}

		if (accountRefreshNeeded)
		{
			accountRefreshNeeded = false;
			refreshAccountSnapshotNow(false);
		}
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		sceneTracker.onTileObjectSpawned(event.getGameObject());
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		sceneTracker.onTileObjectDespawned(event.getGameObject());
	}

	@Subscribe
	public void onWallObjectSpawned(WallObjectSpawned event)
	{
		sceneTracker.onTileObjectSpawned(event.getWallObject());
	}

	@Subscribe
	public void onWallObjectDespawned(WallObjectDespawned event)
	{
		sceneTracker.onTileObjectDespawned(event.getWallObject());
	}

	@Subscribe
	public void onGroundObjectSpawned(GroundObjectSpawned event)
	{
		sceneTracker.onTileObjectSpawned(event.getGroundObject());
	}

	@Subscribe
	public void onGroundObjectDespawned(GroundObjectDespawned event)
	{
		sceneTracker.onTileObjectDespawned(event.getGroundObject());
	}

	@Subscribe
	public void onDecorativeObjectSpawned(DecorativeObjectSpawned event)
	{
		sceneTracker.onTileObjectSpawned(event.getDecorativeObject());
	}

	@Subscribe
	public void onDecorativeObjectDespawned(DecorativeObjectDespawned event)
	{
		sceneTracker.onTileObjectDespawned(event.getDecorativeObject());
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		sceneTracker.onNpcSpawned(event.getNpc());
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		sceneTracker.onNpcDespawned(event.getNpc());
	}

	@Subscribe
	public void onPluginChanged(PluginChanged event)
	{
		routeManager.refreshShortestPathAvailability();
		SpotFinderPanel targetPanel = panel;
		if (targetPanel != null)
		{
			targetPanel.updateActiveSpot(
				routeManager.getActiveSpot(),
				routeManager.getRouteDestination(),
				routeManager.isShortestPathAvailable()
			);
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!SpotFinderConfig.GROUP.equals(event.getGroup()))
		{
			return;
		}
		String key = event.getKey();
		if (key != null && key.startsWith("ui"))
		{
			return;
		}
		if (key == null || NAVIGATION_CONFIG_KEYS.contains(key))
		{
			routeManager.onConfigUpdated();
		}
		if (key == null || PANEL_CONFIG_KEYS.contains(key))
		{
			SpotFinderPanel targetPanel = panel;
			if (targetPanel != null)
			{
				targetPanel.onConfigUpdated();
			}
		}
	}

	public void toggleBankRoute()
	{
		GatheringSpot spot = routeManager.getActiveSpot();
		if (spot == null || !spot.getBank().hasBanking())
		{
			return;
		}
		SpotRouteManager.RouteDestination next = routeManager.getRouteDestination() == SpotRouteManager.RouteDestination.BANK
			? SpotRouteManager.RouteDestination.SPOT
			: SpotRouteManager.RouteDestination.BANK;
		handleSelectSpot(spot, next);
	}

	private void handleSelectSpot(GatheringSpot spot, SpotRouteManager.RouteDestination destination)
	{
		routeManager.selectAndRoute(spot, destination);
		clientThread.invokeLater(() -> {
			if (running)
			{
				sceneTracker.setActiveResource(spot != null ? spot.getResource() : null);
			}
		});
		SpotFinderPanel targetPanel = panel;
		if (targetPanel != null)
		{
			targetPanel.updateActiveSpot(spot, destination, routeManager.isShortestPathAvailable());
		}
	}

	public void clearActiveSpot()
	{
		routeManager.clearRoute();
		clientThread.invokeLater(() -> {
			if (running)
			{
				sceneTracker.setActiveResource(null);
			}
		});
		SpotFinderPanel targetPanel = panel;
		if (targetPanel != null)
		{
			targetPanel.updateActiveSpot(null, SpotRouteManager.RouteDestination.SPOT, routeManager.isShortestPathAvailable());
		}
	}

	private void requestAccountRefresh()
	{
		clientThread.invokeLater(() -> {
			if (running)
			{
				refreshAccountSnapshotNow(true);
			}
		});
	}

	private void refreshAccountSnapshotNow(boolean forcePanelUpdate)
	{
		AccountSnapshot snapshot = AccountSnapshot.fromClient(client, SpotCatalog.getTrackedQuests());
		boolean changed = !snapshot.equals(lastSnapshot);
		lastSnapshot = snapshot;
		lastSnapshotLocation = snapshot.getPlayerLocation();
		if (forcePanelUpdate || changed)
		{
			SpotFinderPanel targetPanel = panel;
			if (targetPanel != null)
			{
				targetPanel.updateAccountState(snapshot);
			}
		}
	}
}
