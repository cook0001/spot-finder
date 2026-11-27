package com.spotfinder.data;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.VarbitID;

@Getter
@RequiredArgsConstructor
public enum DiaryTier
{
	ARDOUGNE_MEDIUM("Ardougne Medium Diary", VarbitID.ARDOUGNE_DIARY_MEDIUM_COMPLETE),
	FALADOR_HARD("Falador Hard Diary", VarbitID.FALADOR_DIARY_HARD_COMPLETE),
	FREMENNIK_HARD("Fremennik Hard Diary", VarbitID.FREMENNIK_DIARY_HARD_COMPLETE),
	FREMENNIK_ELITE("Fremennik Elite Diary", VarbitID.FREMENNIK_DIARY_ELITE_COMPLETE),
	KANDARIN_HARD("Kandarin Hard Diary", VarbitID.KANDARIN_DIARY_HARD_COMPLETE),
	KARAMJA_HARD("Karamja Hard Diary", VarbitID.ATJUN_HARD_DONE),
	KOUREND_HARD("Kourend & Kebos Hard Diary", VarbitID.KOUREND_DIARY_HARD_COMPLETE),
	KOUREND_ELITE("Kourend & Kebos Elite Diary", VarbitID.KOUREND_DIARY_ELITE_COMPLETE),
	MORYTANIA_EASY("Morytania Easy Diary", VarbitID.MORYTANIA_DIARY_EASY_COMPLETE),
	VARROCK_EASY("Varrock Easy Diary", VarbitID.VARROCK_DIARY_EASY_COMPLETE),
	WESTERN_HARD("Western Provinces Hard Diary", VarbitID.WESTERN_DIARY_HARD_COMPLETE),
	WILDERNESS_MEDIUM("Wilderness Medium Diary", VarbitID.WILDERNESS_DIARY_MEDIUM_COMPLETE),
	WILDERNESS_ELITE("Wilderness Elite Diary", VarbitID.WILDERNESS_DIARY_ELITE_COMPLETE);

	private final String displayName;
	private final int varbitId;
}
