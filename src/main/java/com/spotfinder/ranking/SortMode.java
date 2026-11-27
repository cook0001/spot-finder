package com.spotfinder.ranking;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SortMode
{
	BEST_OVERALL("Best Overall"),
	CLOSEST_BANK("Closest Bank"),
	MOST_NODES("Most Nodes"),
	NEAREST_TO_ME("Nearest to Me");

	private final String displayName;

	@Override
	public String toString()
	{
		return displayName;
	}
}
