package com.spotfinder.overlay;

import com.spotfinder.data.BankInfo;
import com.spotfinder.data.GatheringSkill;
import com.spotfinder.data.GatheringSpot;
import com.spotfinder.data.ResourceType;
import com.spotfinder.ranking.SpotRanker;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.DecorativeObject;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
import net.runelite.api.GroundObject;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.ObjectComposition;
import net.runelite.api.Scene;
import net.runelite.api.Tile;
import net.runelite.api.TileObject;
import net.runelite.api.WallObject;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;

/**
 * Event-driven scene tracker for active resource objects, resource NPCs, and loaded bank/deposit entities.
 * Avoids per-frame or per-tick full-scene scans; scans once only when the active resource changes.
 */
@Singleton
public class SceneResourceTracker
{
	private static final int BANK_SEARCH_RADIUS_AROUND_HINT = 12;
	private static final int BANK_FALLBACK_MAX_DISTANCE = 48;

	private final Client client;
	private final Set<TileObject> trackedResources = new HashSet<>();
	private final Set<NPC> trackedNpcs = new HashSet<>();
	private final Set<TileObject> trackedBanks = new HashSet<>();
	private final Set<NPC> trackedBankNpcs = new HashSet<>();
	private final Set<TileObject> trackedMultiLocs = new HashSet<>();
	private final Set<TileObject> trackedResourcesView = Collections.unmodifiableSet(trackedResources);
	private final Set<NPC> trackedNpcsView = Collections.unmodifiableSet(trackedNpcs);
	private final Set<TileObject> trackedBanksView = Collections.unmodifiableSet(trackedBanks);

	@Nullable
	private ResourceType activeResource;

	@Inject
	public SceneResourceTracker(Client client)
	{
		this.client = client;
	}

	public Set<TileObject> getTrackedResources()
	{
		return trackedResourcesView;
	}

	public Set<NPC> getTrackedNpcs()
	{
		return trackedNpcsView;
	}

	public Set<TileObject> getTrackedBanks()
	{
		return trackedBanksView;
	}

	/**
	 * Clears scene entity caches while preserving {@code activeResource} so newly loaded
	 * tiles after teleports, chunk transitions, or world hops continue tracking automatically.
	 */
	public void clearScene()
	{
		trackedResources.clear();
		trackedNpcs.clear();
		trackedBanks.clear();
		trackedBankNpcs.clear();
		trackedMultiLocs.clear();
	}

	public void clear()
	{
		activeResource = null;
		clearScene();
	}

	/**
	 * Updates the tracked resource type and performs a one-time scan of the currently loaded scene
	 * so already-visible nodes highlight immediately. Must be invoked on the client thread.
	 */
	public void setActiveResource(@Nullable ResourceType resource)
	{
		this.activeResource = resource;
		trackedResources.clear();
		trackedNpcs.clear();
		trackedMultiLocs.clear();

		if (client.getGameState() != GameState.LOGGED_IN)
		{
			trackedBanks.clear();
			trackedBankNpcs.clear();
			return;
		}

		if (resource == null)
		{
			return;
		}

		WorldView worldView = client.getTopLevelWorldView();
		if (worldView == null)
		{
			return;
		}

		boolean needBankScan = trackedBanks.isEmpty() && trackedBankNpcs.isEmpty();
		Scene scene = worldView.getScene();
		if (scene != null)
		{
			Tile[][][] tiles = scene.getTiles();
			if (tiles != null)
			{
				// Scan all loaded planes so climbing ladders/stairs (e.g. Redwood platforms) needs no rescan.
				for (Tile[][] planeTiles : tiles)
				{
					if (planeTiles == null)
					{
						continue;
					}
					for (Tile[] column : planeTiles)
					{
						if (column == null)
						{
							continue;
						}
						for (Tile tile : column)
						{
							if (tile == null)
							{
								continue;
							}
							GameObject[] gameObjects = tile.getGameObjects();
							if (gameObjects != null)
							{
								for (GameObject obj : gameObjects)
								{
									if (obj != null)
									{
										considerTileObject(obj, needBankScan);
									}
								}
							}
							WallObject wall = tile.getWallObject();
							if (wall != null)
							{
								considerTileObject(wall, needBankScan);
							}
							GroundObject ground = tile.getGroundObject();
							if (ground != null)
							{
								considerTileObject(ground, needBankScan);
							}
							DecorativeObject decorative = tile.getDecorativeObject();
							if (decorative != null)
							{
								considerTileObject(decorative, needBankScan);
							}
						}
					}
				}
			}
		}

		if (!resource.getNpcIds().isEmpty() || resource.getNpcAction() != null || needBankScan)
		{
			for (NPC npc : worldView.npcs())
			{
				if (npc != null)
				{
					considerNpc(npc, needBankScan);
				}
			}
		}
	}

	public void onVarbitChanged()
	{
		ResourceType resource = activeResource;
		if (resource == null || !resource.isDynamicMultiLoc() || client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		for (TileObject obj : trackedMultiLocs)
		{
			trackedResources.remove(obj);
			ObjectComposition resolvedComp = resolveObjectComposition(obj.getId());
			if (matchesResourceObject(resource, obj.getId(), resolvedComp))
			{
				trackedResources.add(obj);
			}
		}
	}

	public void onTileObjectSpawned(TileObject obj)
	{
		if (obj == null)
		{
			return;
		}
		considerTileObject(obj, true);
	}

	public void onTileObjectDespawned(TileObject obj)
	{
		if (obj == null)
		{
			return;
		}
		trackedResources.remove(obj);
		trackedBanks.remove(obj);
		trackedMultiLocs.remove(obj);
	}

	public void onNpcSpawned(NPC npc)
	{
		if (npc != null)
		{
			considerNpc(npc, true);
		}
	}

	public void onNpcDespawned(NPC npc)
	{
		if (npc != null)
		{
			trackedNpcs.remove(npc);
			trackedBankNpcs.remove(npc);
		}
	}

	/**
	 * Counts how many tracked resource nodes currently satisfy the active spot's plane and radius constraints.
	 */
	public int countVisibleMatchingNodes(@Nullable GatheringSpot spot, boolean onlyNearSpot)
	{
		if (spot == null)
		{
			return 0;
		}
		WorldView worldView = client.getTopLevelWorldView();
		int plane = worldView != null ? worldView.getPlane() : 0;
		int count = 0;

		for (TileObject obj : trackedResources)
		{
			if (isNodeInScope(obj.getWorldLocation(), plane, spot, onlyNearSpot))
			{
				count++;
			}
		}
		for (NPC npc : trackedNpcs)
		{
			if (isNodeInScope(npc.getWorldLocation(), plane, spot, onlyNearSpot))
			{
				count++;
			}
		}
		return count;
	}

	public static boolean isNodeInScope(WorldPoint nodeLoc, int currentPlane, GatheringSpot spot, boolean onlyNearSpot)
	{
		if (nodeLoc == null || nodeLoc.getPlane() != currentPlane)
		{
			return false;
		}
		ResourceType resource = spot.getResource();
		// Runecraft altars reside in altar dimensions (y 4750..5050), away from the surface mysterious ruins.
		if (resource.getSkill() == GatheringSkill.RUNECRAFT && nodeLoc.getY() >= 4750 && nodeLoc.getY() <= 5050)
		{
			return true;
		}
		// Action-only resources (e.g. Agility "Climb") always stay scoped to the spot radius to avoid false matches.
		boolean forceLocal = resource.getObjectIds().isEmpty() && resource.getNpcIds().isEmpty();
		if (!onlyNearSpot && !forceLocal)
		{
			return true;
		}
		// Match 2D footprint on the player's active plane so multi-floor spots (e.g. Redwood platforms) stay in scope.
		return nodeLoc.distanceTo2D(spot.getLocation()) <= spot.getHighlightRadius();
	}

	/**
	 * Finds a loaded bank or deposit box object belonging to the active spot.
	 */
	@Nullable
	public TileObject findSpotBankObject(@Nullable GatheringSpot spot, WorldPoint playerLoc)
	{
		return findClosestBankCandidate(trackedBanks, TileObject::getWorldLocation, spot, playerLoc);
	}

	/**
	 * Finds a loaded bank NPC belonging to the active spot.
	 */
	@Nullable
	public NPC findSpotBankNpc(@Nullable GatheringSpot spot, WorldPoint playerLoc)
	{
		return findClosestBankCandidate(trackedBankNpcs, NPC::getWorldLocation, spot, playerLoc);
	}

	@Nullable
	private static <T> T findClosestBankCandidate(
		Set<T> candidates,
		Function<T, WorldPoint> locFn,
		@Nullable GatheringSpot spot,
		@Nullable WorldPoint playerLoc)
	{
		if (candidates.isEmpty() || spot == null || playerLoc == null)
		{
			return null;
		}

		int plane = playerLoc.getPlane();
		BankInfo bankInfo = spot.getBank();
		if (bankInfo != null && bankInfo.hasBanking() && bankInfo.getLocation() != null)
		{
			WorldPoint bankHint = bankInfo.getLocation();
			if (bankHint.getPlane() != plane)
			{
				return null;
			}
			T bestNearHint = null;
			int bestPlayerDist = Integer.MAX_VALUE;
			for (T candidate : candidates)
			{
				WorldPoint objLoc = locFn.apply(candidate);
				if (objLoc == null || objLoc.getPlane() != plane)
				{
					continue;
				}
				if (objLoc.distanceTo2D(bankHint) <= BANK_SEARCH_RADIUS_AROUND_HINT)
				{
					int distToPlayer = playerLoc.distanceTo2D(objLoc);
					if (distToPlayer < bestPlayerDist)
					{
						bestPlayerDist = distToPlayer;
						bestNearHint = candidate;
					}
				}
			}
			return bestNearHint;
		}

		if (SpotRanker.isUnderground(playerLoc) != SpotRanker.isUnderground(spot.getLocation())
			|| playerLoc.distanceTo2D(spot.getLocation()) > spot.getHighlightRadius() + 24)
		{
			return null;
		}

		T bestNearPlayer = null;
		int bestPlayerDist = BANK_FALLBACK_MAX_DISTANCE;
		for (T candidate : candidates)
		{
			WorldPoint objLoc = locFn.apply(candidate);
			if (objLoc == null || objLoc.getPlane() != plane)
			{
				continue;
			}
			int distToPlayer = playerLoc.distanceTo2D(objLoc);
			if (distToPlayer < bestPlayerDist)
			{
				bestPlayerDist = distToPlayer;
				bestNearPlayer = candidate;
			}
		}
		return bestNearPlayer;
	}

	private void considerTileObject(TileObject obj, boolean checkBank)
	{
		ResourceType resource = activeResource;
		ObjectComposition baseComp = client.getObjectDefinition(obj.getId());
		ObjectComposition resolvedComp = baseComp;
		if (baseComp != null && baseComp.getImpostorIds() != null)
		{
			if (resource != null && resource.isDynamicMultiLoc())
			{
				trackedMultiLocs.add(obj);
			}
			resolvedComp = baseComp.getImpostor();
		}

		if (resource != null && matchesResourceObject(resource, obj.getId(), resolvedComp))
		{
			trackedResources.add(obj);
		}

		if (checkBank && isBankObject(resolvedComp))
		{
			trackedBanks.add(obj);
		}
	}

	private static boolean matchesResourceObject(ResourceType resource, int baseObjectId, @Nullable ObjectComposition resolvedComp)
	{
		int resolvedId = resolvedComp != null ? resolvedComp.getId() : baseObjectId;
		boolean idMatch = resource.matchesObjectId(baseObjectId) || resource.matchesObjectId(resolvedId);
		String resolvedName = resolvedComp != null ? resolvedComp.getName() : null;
		String[] actions = resolvedComp != null ? resolvedComp.getActions() : null;
		boolean actionMatch = resource.matchesObjectActionAndName(actions, resolvedName);
		if (resource.isRequireActionMatch())
		{
			return (idMatch || resource.getObjectIds().isEmpty()) && actionMatch;
		}
		return idMatch || actionMatch;
	}

	private static boolean isBankObject(@Nullable ObjectComposition comp)
	{
		if (comp == null || comp.getActions() == null)
		{
			return false;
		}
		String name = comp.getName();
		String lowerName = name != null ? name.toLowerCase(java.util.Locale.ROOT) : "";
		boolean bankNamed = lowerName.contains("bank") || lowerName.contains("deposit");
		for (String action : comp.getActions())
		{
			if (action == null)
			{
				continue;
			}
			if (action.equalsIgnoreCase("Bank") || action.equalsIgnoreCase("Deposit"))
			{
				return true;
			}
			if (bankNamed && (action.equalsIgnoreCase("Use") || action.equalsIgnoreCase("Collect")))
			{
				return true;
			}
		}
		return false;
	}

	private void considerNpc(NPC npc, boolean checkBank)
	{
		if (matchesActiveNpc(npc))
		{
			trackedNpcs.add(npc);
		}
		if (checkBank && isBankNpc(npc))
		{
			trackedBankNpcs.add(npc);
		}
	}

	private static boolean isBankNpc(NPC npc)
	{
		NPCComposition comp = npc.getTransformedComposition();
		if (comp == null)
		{
			comp = npc.getComposition();
		}
		if (comp == null || comp.getActions() == null)
		{
			return false;
		}
		for (String action : comp.getActions())
		{
			if (action != null && action.equalsIgnoreCase("Bank"))
			{
				return true;
			}
		}
		return false;
	}

	private boolean matchesActiveNpc(NPC npc)
	{
		ResourceType resource = activeResource;
		if (resource == null)
		{
			return false;
		}
		if (resource.matchesNpcId(npc.getId()))
		{
			return true;
		}
		String expectedAction = resource.getNpcAction();
		if (expectedAction == null)
		{
			return false;
		}
		NPCComposition comp = npc.getTransformedComposition();
		if (comp == null)
		{
			comp = npc.getComposition();
		}
		if (comp == null || comp.getActions() == null)
		{
			return false;
		}
		for (String action : comp.getActions())
		{
			if (action != null && action.equalsIgnoreCase(expectedAction))
			{
				return true;
			}
		}
		return false;
	}

	@Nullable
	private ObjectComposition resolveObjectComposition(int objectId)
	{
		ObjectComposition comp = client.getObjectDefinition(objectId);
		if (comp == null)
		{
			return null;
		}
		if (comp.getImpostorIds() != null)
		{
			return comp.getImpostor();
		}
		return comp;
	}
}
