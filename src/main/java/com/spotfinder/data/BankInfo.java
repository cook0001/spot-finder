package com.spotfinder.data;

import javax.annotation.Nullable;
import lombok.Value;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;

@Value
public class BankInfo
{
	public static final BankInfo NONE = new BankInfo("No nearby bank", null, BankType.NONE, Integer.MAX_VALUE, null, null, 0, false);

	String name;
	@Nullable
	WorldPoint location;
	BankType type;
	int distanceTiles;
	@Nullable
	DiaryTier bankDiaryRequirement;
	@Nullable
	Skill bankAltSkill;
	int bankAltSkillLevel;
	boolean membersOnly;

	public static BankInfo bank(String name, WorldPoint location, int distanceTiles)
	{
		return new BankInfo(name, location, BankType.BANK, distanceTiles, null, null, 0, false);
	}

	public static BankInfo membersBank(String name, WorldPoint location, int distanceTiles)
	{
		return new BankInfo(name, location, BankType.BANK, distanceTiles, null, null, 0, true);
	}

	public static BankInfo membersBank(
		String name,
		WorldPoint location,
		int distanceTiles,
		@Nullable DiaryTier diaryRequirement,
		@Nullable Skill altSkill,
		int altSkillLevel)
	{
		return new BankInfo(name, location, BankType.BANK, distanceTiles, diaryRequirement, altSkill, altSkillLevel, true);
	}

	public static BankInfo bank(String name, WorldPoint location, int distanceTiles, DiaryTier diaryRequirement)
	{
		return new BankInfo(name, location, BankType.BANK, distanceTiles, diaryRequirement, null, 0, true);
	}

	public static BankInfo bank(
		String name,
		WorldPoint location,
		int distanceTiles,
		DiaryTier diaryRequirement,
		Skill altSkill,
		int altSkillLevel)
	{
		return new BankInfo(name, location, BankType.BANK, distanceTiles, diaryRequirement, altSkill, altSkillLevel, false);
	}

	public static BankInfo depositBox(String name, WorldPoint location, int distanceTiles)
	{
		return new BankInfo(name, location, BankType.DEPOSIT_BOX, distanceTiles, null, null, 0, false);
	}

	public boolean hasBanking()
	{
		return type != BankType.NONE && location != null;
	}

	public String getBankRequirementSummary()
	{
		if (bankDiaryRequirement == null && bankAltSkill == null)
		{
			return "";
		}
		if (bankDiaryRequirement != null && bankAltSkill != null && bankAltSkillLevel > 0)
		{
			return bankDiaryRequirement.getDisplayName() + " or " + bankAltSkillLevel + " " + bankAltSkill.getName();
		}
		if (bankDiaryRequirement != null)
		{
			return bankDiaryRequirement.getDisplayName();
		}
		return bankAltSkillLevel + " " + bankAltSkill.getName();
	}
}
