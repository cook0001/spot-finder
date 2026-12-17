package com.spotfinder.ranking;

import com.spotfinder.data.GatheringSpot;
import java.util.List;
import lombok.Value;

@Value
public class EvaluatedSpot
{
	GatheringSpot spot;
	UnlockStatus unlockStatus;
	boolean bankUnlocked;
	String bankLockReason;
	boolean favorite;
	List<String> missingRequirements;
	int maxBoostNeeded;
	int distanceFromPlayer;
	double score;

	public boolean isUnlocked()
	{
		return unlockStatus == UnlockStatus.UNLOCKED;
	}

	public boolean isBoostable()
	{
		return unlockStatus == UnlockStatus.BOOSTABLE;
	}

	public boolean hasPlayerDistance()
	{
		return distanceFromPlayer >= 0;
	}
}
