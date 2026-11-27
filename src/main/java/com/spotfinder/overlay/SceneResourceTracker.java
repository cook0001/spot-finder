package com.spotfinder.overlay;

import com.spotfinder.data.BankInfo;
import com.spotfinder.data.GatheringSpot;
import com.spotfinder.data.ResourceType;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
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
 * Event-driven scene tracker for active resource objects, resource NPCs, and loaded bank/deposit objects.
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

	public void clear()
	{
		trackedResources.clear();
		trackedNpcs.clear();
		trackedBanks.clear();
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

		if (client.getGameState() != GameState.LOGGED_IN)
		{
			trackedBanks.clear();
			return;
		}

		WorldView worldView = client.getTopLevelWorldView();
		if (worldView == null)
		{
			return;
		}

		boolean needBankScan = trackedBanks.isEmpty();
		Scene scene = worldView.getScene();
		if (scene != null && (resource != null || needBankScan))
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
						}
					}
				}
			}
		}

		if (resource != null && (!resource.getNpcIds().isEmpty() || resource.getNpcAction() != null))
		{
			for (NPC npc : worldView.npcs())
			{
				if (npc != null && matchesActiveNpc(npc))
				{
					trackedNpcs.add(npc);
				}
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
	}

	public void onNpcSpawned(NPC npc)
	{
		if (npc != null && matchesActiveNpc(npc))
		{
			trackedNpcs.add(npc);
		}
	}

	public void onNpcDespawned(NPC npc)
	{
		if (npc != null)
		{
			trackedNpcs.remove(npc);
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
	 * When the spot defines a bank location, only objects near that bank are returned so unrelated
	 * banks in other towns are never mislabeled. When a spot has no predefined bank, falls back to
	 * a nearby bank only while the player is actually near the spot.
	 */
	@Nullable
	public TileObject findSpotBankObject(@Nullable GatheringSpot spot, WorldPoint playerLoc)
	{
		if (trackedBanks.isEmpty() || spot == null || playerLoc == null)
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
			TileObject bestNearHint = null;
			int bestPlayerDist = Integer.MAX_VALUE;
			for (TileObject bankObj : trackedBanks)
			{
				WorldPoint objLoc = bankObj.getWorldLocation();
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
						bestNearHint = bankObj;
					}
				}
			}
			return bestNearHint;
		}

		boolean sameBand = (playerLoc.getY() >= 4500) == (spot.getLocation().getY() >= 4500);
		if (!sameBand || playerLoc.distanceTo2D(spot.getLocation()) > spot.getHighlightRadius() + 24)
		{
			return null;
		}

		TileObject bestNearPlayer = null;
		int bestPlayerDist = BANK_FALLBACK_MAX_DISTANCE;
		for (TileObject bankObj : trackedBanks)
		{
			WorldPoint objLoc = bankObj.getWorldLocation();
			if (objLoc == null || objLoc.getPlane() != plane)
			{
				continue;
			}
			int distToPlayer = playerLoc.distanceTo2D(objLoc);
			if (distToPlayer < bestPlayerDist)
			{
				bestPlayerDist = distToPlayer;
				bestNearPlayer = bankObj;
			}
		}
		return bestNearPlayer;
	}

	private void considerTileObject(TileObject obj, boolean checkBank)
	{
		ResourceType resource = activeResource;
		boolean matchedResource = false;
		if (resource != null && resource.matchesObjectId(obj.getId()))
		{
			trackedResources.add(obj);
			matchedResource = true;
		}

		boolean needActionResource = resource != null && !matchedResource && resource.getObjectAction() != null;
		if (!checkBank && !needActionResource)
		{
			return;
		}

		String[] actions = getResolvedObjectActions(obj.getId());
		if (actions == null)
		{
			return;
		}
		for (String action : actions)
		{
			if (action == null)
			{
				continue;
			}
			if (needActionResource && action.equalsIgnoreCase(resource.getObjectAction()))
			{
				trackedResources.add(obj);
			}
			if (checkBank && (action.equalsIgnoreCase("Bank") || action.equalsIgnoreCase("Deposit")))
			{
				trackedBanks.add(obj);
			}
		}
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
	private String[] getResolvedObjectActions(int objectId)
	{
		ObjectComposition comp = client.getObjectDefinition(objectId);
		if (comp == null)
		{
			return null;
		}
		if (comp.getImpostorIds() != null)
		{
			comp = comp.getImpostor();
			if (comp == null)
			{
				return null;
			}
		}
		return comp.getActions();
	}
}
