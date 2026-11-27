package com.spotfinder;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum HighlightStyle
{
	OUTLINE("Outline"),
	HULL("Clickbox / Hull"),
	TILE("Tile"),
	OUTLINE_AND_TILE("Outline + Tile");

	private final String displayName;

	@Override
	public String toString()
	{
		return displayName;
	}
}
