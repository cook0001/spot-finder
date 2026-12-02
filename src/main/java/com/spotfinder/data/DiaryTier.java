package com.spotfinder.data;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.VarbitID;

@Getter
@RequiredArgsConstructor
public enum DiaryTier
{
	FALADOR_HARD("Falador Hard Diary", VarbitID.FALADOR_DIARY_HARD_COMPLETE),
	FALADOR_ELITE("Falador Elite Diary", VarbitID.FALADOR_DIARY_ELITE_COMPLETE),
	KARAMJA_MEDIUM("Karamja Medium Diary", VarbitID.ATJUN_MED_REWARD),
	WESTERN_HARD("Western Provinces Hard Diary", VarbitID.WESTERN_DIARY_HARD_COMPLETE);

	private final String displayName;
	private final int varbitId;
}
