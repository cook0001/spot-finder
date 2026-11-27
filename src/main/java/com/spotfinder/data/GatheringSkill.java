package com.spotfinder.data;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.Skill;

@Getter
@RequiredArgsConstructor
public enum GatheringSkill
{
	WOODCUTTING("Woodcutting", Skill.WOODCUTTING),
	MINING("Mining", Skill.MINING),
	FISHING("Fishing", Skill.FISHING),
	HUNTER("Hunter", Skill.HUNTER),
	THIEVING("Thieving", Skill.THIEVING),
	AGILITY("Agility", Skill.AGILITY),
	RUNECRAFT("Runecraft", Skill.RUNECRAFT),
	STATIONS("Stations", Skill.SMITHING);

	private final String displayName;
	private final Skill apiSkill;
}
