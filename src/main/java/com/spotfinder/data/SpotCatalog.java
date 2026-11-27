package com.spotfinder.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.runelite.api.Quest;

public final class SpotCatalog
{
	private static final List<GatheringSpot> ALL_SPOTS;
	private static final Map<ResourceType, List<GatheringSpot>> BY_RESOURCE;
	private static final Map<GatheringSkill, List<GatheringSpot>> BY_SKILL;
	private static final Map<String, GatheringSpot> BY_ID;
	private static final Set<Quest> TRACKED_QUESTS;

	static
	{
		List<GatheringSpot> all = new ArrayList<>();
		all.addAll(WoodcuttingSpots.all());
		all.addAll(MiningSpots.all());
		all.addAll(FishingSpots.all());
		all.addAll(HunterSpots.all());
		all.addAll(ThievingSpots.all());
		all.addAll(AgilitySpots.all());
		all.addAll(RunecraftSpots.all());
		all.addAll(StationSpots.all());

		Map<ResourceType, List<GatheringSpot>> byResource = new EnumMap<>(ResourceType.class);
		Map<GatheringSkill, List<GatheringSpot>> bySkill = new EnumMap<>(GatheringSkill.class);
		Map<String, GatheringSpot> byId = new LinkedHashMap<>();
		Set<Quest> quests = EnumSet.noneOf(Quest.class);

		for (ResourceType resource : ResourceType.values())
		{
			byResource.put(resource, new ArrayList<>());
		}
		for (GatheringSkill skill : GatheringSkill.values())
		{
			bySkill.put(skill, new ArrayList<>());
		}

		for (GatheringSpot spot : all)
		{
			if (byId.put(spot.getId(), spot) != null)
			{
				throw new IllegalStateException("Duplicate spot id in catalog: " + spot.getId());
			}
			byResource.get(spot.getResource()).add(spot);
			bySkill.get(spot.getResource().getSkill()).add(spot);
			if (spot.getRequirements() != null && spot.getRequirements().getRequiredQuests() != null)
			{
				quests.addAll(spot.getRequirements().getRequiredQuests());
			}
		}

		byResource.replaceAll((k, v) -> Collections.unmodifiableList(v));
		bySkill.replaceAll((k, v) -> Collections.unmodifiableList(v));

		ALL_SPOTS = Collections.unmodifiableList(all);
		BY_RESOURCE = Collections.unmodifiableMap(byResource);
		BY_SKILL = Collections.unmodifiableMap(bySkill);
		BY_ID = Collections.unmodifiableMap(byId);
		TRACKED_QUESTS = Collections.unmodifiableSet(quests);
	}

	private SpotCatalog()
	{
	}

	public static List<GatheringSpot> getAllSpots()
	{
		return ALL_SPOTS;
	}

	public static List<GatheringSpot> getSpotsForResource(ResourceType resource)
	{
		return BY_RESOURCE.getOrDefault(resource, Collections.emptyList());
	}

	public static List<GatheringSpot> getSpotsForSkill(GatheringSkill skill)
	{
		return BY_SKILL.getOrDefault(skill, Collections.emptyList());
	}

	public static Optional<GatheringSpot> findById(String id)
	{
		return Optional.ofNullable(BY_ID.get(id));
	}

	public static Set<Quest> getTrackedQuests()
	{
		return TRACKED_QUESTS;
	}
}
