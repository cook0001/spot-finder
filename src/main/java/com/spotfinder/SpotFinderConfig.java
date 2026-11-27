package com.spotfinder;

import com.spotfinder.ranking.AccountMode;
import com.spotfinder.ranking.SortMode;
import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

@ConfigGroup(SpotFinderConfig.GROUP)
public interface SpotFinderConfig extends Config
{
	String GROUP = "spot-finder";
	String KEY_HIGHLIGHT_ONLY_NEAR_SPOT = "highlightOnlyNearSpot";

	@ConfigSection(
		name = "Navigation & Routing",
		description = "World map pins, hint arrows, and Shortest Path integration",
		position = 0
	)
	String navigationSection = "navigation";

	@ConfigSection(
		name = "Resource Highlighting",
		description = "Highlight matching trees, rocks, fishing spots, stalls, altars, and stations",
		position = 1
	)
	String highlightSection = "highlighting";

	@ConfigSection(
		name = "Nearest Bank Indicator",
		description = "Highlight the active spot's bank or deposit box and show tile distance",
		position = 2
	)
	String bankSection = "bank";

	@ConfigSection(
		name = "Ranking & Account",
		description = "Account-type weighting and boostable spot behavior",
		position = 3
	)
	String rankingSection = "ranking";

	@ConfigSection(
		name = "HUD & Defaults",
		description = "Info overlay and default side panel settings",
		position = 4
	)
	String hudSection = "hud";

	@ConfigItem(
		keyName = "routeWithShortestPath",
		name = "Route via Shortest Path",
		description = "Send the selected spot or bank target to the Shortest Path plugin automatically",
		section = navigationSection,
		position = 0
	)
	default boolean routeWithShortestPath()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showWorldMapPin",
		name = "Show World Map Pin",
		description = "Add a clickable pin on the World Map for the selected spot and its bank",
		section = navigationSection,
		position = 1
	)
	default boolean showWorldMapPin()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showHintArrow",
		name = "Show Hint Arrow Nearby",
		description = "Point an in-game hint arrow toward the active destination while it is loaded in the scene",
		section = navigationSection,
		position = 2
	)
	default boolean showHintArrow()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightResources",
		name = "Highlight Matching Resources",
		description = "Highlight nodes, NPCs, stalls, altars, and stations for the selected resource",
		section = highlightSection,
		position = 0
	)
	default boolean highlightResources()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightStyle",
		name = "Highlight Style",
		description = "How matched resource nodes are drawn in the game world",
		section = highlightSection,
		position = 1
	)
	default HighlightStyle highlightStyle()
	{
		return HighlightStyle.OUTLINE_AND_TILE;
	}

	@ConfigItem(
		keyName = KEY_HIGHLIGHT_ONLY_NEAR_SPOT,
		name = "Only Highlight Near Selected Spot",
		description = "Restrict highlighting to the selected spot's area. Disable to highlight matching nodes anywhere.",
		section = highlightSection,
		position = 2
	)
	default boolean highlightOnlyNearSpot()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "resourceColor",
		name = "Resource Highlight Color",
		description = "Color used to highlight matching resources and stations",
		section = highlightSection,
		position = 3
	)
	default Color resourceColor()
	{
		return new Color(0, 216, 164, 220);
	}

	@ConfigItem(
		keyName = "highlightClosestNode",
		name = "Emphasize Closest Node",
		description = "Highlight the nearest available matching node with a brighter outline",
		section = highlightSection,
		position = 4
	)
	default boolean highlightClosestNode()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "closestNodeColor",
		name = "Closest Node Color",
		description = "Highlight color for the closest available matching node",
		section = highlightSection,
		position = 5
	)
	default Color closestNodeColor()
	{
		return new Color(155, 255, 226, 245);
	}

	@Range(min = 1, max = 5)
	@ConfigItem(
		keyName = "outlineWidth",
		name = "Outline Width",
		description = "Stroke width in pixels for model and tile outlines",
		section = highlightSection,
		position = 6
	)
	default int outlineWidth()
	{
		return 2;
	}

	@Range(min = 0, max = 4)
	@ConfigItem(
		keyName = "outlineFeather",
		name = "Outline Feather",
		description = "Softness of model outlines",
		section = highlightSection,
		position = 7
	)
	default int outlineFeather()
	{
		return 1;
	}

	@ConfigItem(
		keyName = "showMinimapDots",
		name = "Show Minimap Dots & Arrow",
		description = "Show matching nodes, bank markers, and a bearing arrow on the minimap",
		section = highlightSection,
		position = 8
	)
	default boolean showMinimapDots()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightNearestBank",
		name = "Highlight Spot Bank / Deposit Box",
		description = "Highlight the active spot's bank booth, bank chest, or deposit box in the scene",
		section = bankSection,
		position = 0
	)
	default boolean highlightNearestBank()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "bankColor",
		name = "Bank Highlight Color",
		description = "Color used to highlight the bank or deposit box",
		section = bankSection,
		position = 1
	)
	default Color bankColor()
	{
		return new Color(245, 184, 46, 230);
	}

	@ConfigItem(
		keyName = "showBankDistanceLabel",
		name = "Show Bank Distance Label",
		description = "Display the bank or deposit box name and tile distance over the object",
		section = bankSection,
		position = 2
	)
	default boolean showBankDistanceLabel()
	{
		return true;
	}

	@ConfigItem(
		keyName = "accountMode",
		name = "Account Weighting",
		description = "Auto-detect Ironman/UIM weighting or force Main, Ironman, or UIM scoring",
		section = rankingSection,
		position = 0
	)
	default AccountMode accountMode()
	{
		return AccountMode.AUTO;
	}

	@ConfigItem(
		keyName = "showBoostableSpots",
		name = "Show Boostable Spots (+5)",
		description = "Mark spots within 5 levels of your real level as BOOSTABLE instead of LOCKED",
		section = rankingSection,
		position = 1
	)
	default boolean showBoostableSpots()
	{
		return true;
	}

	@ConfigItem(
		keyName = "includeBoostableInUnlocked",
		name = "Include Boostable in Unlocked Filter",
		description = "Keep BOOSTABLE spots visible when the Unlocked filter pill is enabled",
		section = rankingSection,
		position = 2
	)
	default boolean includeBoostableInUnlocked()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showInfoOverlay",
		name = "Show Active Spot HUD",
		description = "Show a compact top-left overlay with active spot status, node count, and bank distance",
		section = hudSection,
		position = 0
	)
	default boolean showInfoOverlay()
	{
		return true;
	}

	@ConfigItem(
		keyName = "defaultSortMode",
		name = "Default Sort Mode",
		description = "Initial ranking order before saved session state overrides it",
		section = hudSection,
		position = 1
	)
	default SortMode defaultSortMode()
	{
		return SortMode.BEST_OVERALL;
	}

	@ConfigItem(
		keyName = "hideLockedByDefault",
		name = "Hide Locked Spots by Default",
		description = "Default state for the Unlocked filter pill",
		section = hudSection,
		position = 2
	)
	default boolean hideLockedByDefault()
	{
		return false;
	}

	@ConfigItem(
		keyName = "includeWildernessByDefault",
		name = "Include Wilderness Spots by Default",
		description = "Default state for the Wildy filter pill",
		section = hudSection,
		position = 3
	)
	default boolean includeWildernessByDefault()
	{
		return false;
	}
}
