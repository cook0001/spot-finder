package com.spotfinder.data;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.Builder;
import lombok.Singular;
import lombok.Value;
import net.runelite.api.Quest;
import net.runelite.api.Skill;

@Value
@Builder
public class SpotRequirement
{
	public static final SpotRequirement F2P_OPEN = SpotRequirement.builder().membersOnly(false).build();
	public static final SpotRequirement MEMBERS_OPEN = SpotRequirement.builder().membersOnly(true).build();

	boolean membersOnly;

	@Builder.Default
	boolean boostable = true;

	@Singular("skillLevel")
	Map<Skill, Integer> extraSkillLevels;

	@Singular("nonBoostableSkill")
	Set<Skill> nonBoostableSkills;

	@Singular("quest")
	List<Quest> requiredQuests;

	@Singular("diary")
	List<DiaryTier> requiredDiaries;

	String extraNote;

	public boolean isSkillBoostable(Skill skill)
	{
		return boostable && (nonBoostableSkills == null || !nonBoostableSkills.contains(skill));
	}

	public Map<Skill, Integer> getEffectiveSkillLevels(GatheringSkill primarySkill, int baseLevel)
	{
		Map<Skill, Integer> combined = new EnumMap<>(Skill.class);
		combined.put(primarySkill.getApiSkill(), baseLevel);
		if (extraSkillLevels != null)
		{
			for (Map.Entry<Skill, Integer> entry : extraSkillLevels.entrySet())
			{
				combined.merge(entry.getKey(), entry.getValue(), Math::max);
			}
		}
		return Collections.unmodifiableMap(combined);
	}
}
