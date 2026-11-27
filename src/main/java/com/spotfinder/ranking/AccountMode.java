package com.spotfinder.ranking;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AccountMode
{
	AUTO("Auto (Detect)"),
	MAIN("Main"),
	IRONMAN("Ironman"),
	UIM("Ultimate Ironman");

	private final String displayName;

	@Override
	public String toString()
	{
		return displayName;
	}
}
