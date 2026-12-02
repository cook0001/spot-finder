package com.spotfinder.data;

import lombok.Builder;
import lombok.Value;
import net.runelite.api.coords.WorldPoint;

@Value
@Builder
public class GatheringSpot
{
	String id;
	ResourceType resource;
	String name;
	String region;
	WorldPoint location;
	@Builder.Default
	int highlightRadius = 24;
	int nodeCount;
	@Builder.Default
	BankInfo bank = BankInfo.NONE;
	@Builder.Default
	SpotRequirement requirements = SpotRequirement.F2P_OPEN;
	boolean guildBoost;
	boolean ironmanHighlight;
	boolean wilderness;
	String tip;

	public boolean isMembersOnly()
	{
		return resource.isMembersOnly() || requirements.isMembersOnly();
	}

	public boolean hasSevenLevelGuildBoost()
	{
		if (!guildBoost)
		{
			return false;
		}
		GatheringSkill skill = resource.getSkill();
		return skill == GatheringSkill.MINING
			|| skill == GatheringSkill.WOODCUTTING
			|| (skill == GatheringSkill.FISHING && resource != ResourceType.MINNOW);
	}
}
