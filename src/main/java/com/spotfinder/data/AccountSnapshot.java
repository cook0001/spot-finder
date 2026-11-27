package com.spotfinder.data;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import lombok.Builder;
import lombok.Value;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.Quest;
import net.runelite.api.QuestState;
import net.runelite.api.Skill;
import net.runelite.api.WorldType;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.VarbitID;

@Value
@Builder
public class AccountSnapshot
{
	public enum IronmanType
	{
		NORMAL(""),
		IRONMAN("IM"),
		ULTIMATE_IRONMAN("UIM"),
		HARDCORE_IRONMAN("HCIM"),
		GROUP_IRONMAN("GIM"),
		HARDCORE_GROUP_IRONMAN("HCGIM");

		private final String shortLabel;

		IronmanType(String shortLabel)
		{
			this.shortLabel = shortLabel;
		}

		public String getShortLabel()
		{
			return shortLabel;
		}
	}

	public static final AccountSnapshot LOGGED_OUT = AccountSnapshot.builder()
		.loggedIn(false)
		.membersWorld(true)
		.accountType(IronmanType.NORMAL)
		.skillLevels(Collections.emptyMap())
		.completedQuests(Collections.emptySet())
		.completedDiaries(Collections.emptySet())
		.build();

	boolean loggedIn;
	boolean membersWorld;
	@Builder.Default
	IronmanType accountType = IronmanType.NORMAL;
	@Nullable
	WorldPoint playerLocation;
	Map<Skill, Integer> skillLevels;
	Set<Quest> completedQuests;
	Set<DiaryTier> completedDiaries;

	public int getSkillLevel(Skill skill)
	{
		if (!loggedIn || skillLevels == null)
		{
			return 1;
		}
		return skillLevels.getOrDefault(skill, 1);
	}

	public boolean hasCompletedQuest(Quest quest)
	{
		return loggedIn && completedQuests != null && completedQuests.contains(quest);
	}

	public boolean hasCompletedDiary(DiaryTier diary)
	{
		return loggedIn && completedDiaries != null && completedDiaries.contains(diary);
	}

	public boolean isUltimateIronman()
	{
		return accountType == IronmanType.ULTIMATE_IRONMAN;
	}

	public boolean isIronmanFamily()
	{
		return accountType != null && accountType != IronmanType.NORMAL;
	}

	public String getAccountTypeShortLabel()
	{
		return accountType != null ? accountType.getShortLabel() : "";
	}

	/**
	 * Must be called on the RuneLite client thread.
	 */
	public static AccountSnapshot fromClient(Client client, Set<Quest> trackedQuests)
	{
		if (client == null || client.getGameState() != GameState.LOGGED_IN)
		{
			return LOGGED_OUT;
		}

		Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
		for (Skill skill : Skill.values())
		{
			if (!"Overall".equalsIgnoreCase(skill.getName()))
			{
				levels.put(skill, client.getRealSkillLevel(skill));
			}
		}

		Set<Quest> finishedQuests = EnumSet.noneOf(Quest.class);
		for (Quest quest : trackedQuests)
		{
			if (quest.getState(client) == QuestState.FINISHED)
			{
				finishedQuests.add(quest);
			}
		}

		Set<DiaryTier> finishedDiaries = EnumSet.noneOf(DiaryTier.class);
		for (DiaryTier diary : DiaryTier.values())
		{
			if (client.getVarbitValue(diary.getVarbitId()) >= 1)
			{
				finishedDiaries.add(diary);
			}
		}

		Player localPlayer = client.getLocalPlayer();
		WorldPoint location = localPlayer != null ? localPlayer.getWorldLocation() : null;
		boolean members = client.getWorldType().contains(WorldType.MEMBERS);
		IronmanType detectedType = decodeAccountType(client.getVarbitValue(VarbitID.IRONMAN));

		return AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(members)
			.accountType(detectedType)
			.playerLocation(location)
			.skillLevels(Collections.unmodifiableMap(levels))
			.completedQuests(Collections.unmodifiableSet(finishedQuests))
			.completedDiaries(Collections.unmodifiableSet(finishedDiaries))
			.build();
	}

	public static IronmanType decodeAccountType(int ironmanVarbit)
	{
		switch (ironmanVarbit)
		{
			case 1:
				return IronmanType.IRONMAN;
			case 2:
				return IronmanType.ULTIMATE_IRONMAN;
			case 3:
				return IronmanType.HARDCORE_IRONMAN;
			case 4:
			case 6:
				return IronmanType.GROUP_IRONMAN;
			case 5:
				return IronmanType.HARDCORE_GROUP_IRONMAN;
			default:
				return IronmanType.NORMAL;
		}
	}
}
