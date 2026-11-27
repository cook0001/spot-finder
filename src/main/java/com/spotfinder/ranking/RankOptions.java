package com.spotfinder.ranking;

import java.util.Collections;
import java.util.Set;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RankOptions
{
	@Builder.Default
	SortMode sortMode = SortMode.BEST_OVERALL;
	boolean hideLocked;
	@Builder.Default
	boolean showBoostable = true;
	@Builder.Default
	boolean includeBoostableInUnlocked = true;
	boolean f2pOnly;
	boolean includeWilderness;
	@Builder.Default
	AccountMode accountMode = AccountMode.AUTO;
	@Builder.Default
	Set<String> favoriteIds = Collections.emptySet();
}
