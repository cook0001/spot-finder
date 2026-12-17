package com.spotfinder;

import com.spotfinder.data.AccountSnapshot;
import com.spotfinder.data.DiaryTier;
import com.spotfinder.data.GatheringSkill;
import com.spotfinder.data.GatheringSpot;
import com.spotfinder.data.ResourceType;
import com.spotfinder.data.SpotCatalog;
import com.spotfinder.overlay.SceneResourceTracker;
import com.spotfinder.ranking.AccountMode;
import com.spotfinder.ranking.EvaluatedSpot;
import com.spotfinder.ranking.RankOptions;
import com.spotfinder.ranking.SortMode;
import com.spotfinder.ranking.SpotRanker;
import com.spotfinder.ranking.UnlockStatus;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ObjectID;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SpotRankerTest
{
	@Test
	public void evaluatesSkillQuestDiaryAndBankRequirementsAccurately()
	{
		Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
		levels.put(Skill.WOODCUTTING, 45);
		levels.put(Skill.MINING, 50);
		levels.put(Skill.CRAFTING, 40);

		AccountSnapshot midP2p = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.playerLocation(new WorldPoint(3095, 3245, 0))
			.skillLevels(levels)
			.completedQuests(EnumSet.of(Quest.SHILO_VILLAGE))
			.completedDiaries(Collections.emptySet())
			.build();

		GatheringSpot draynorOaks = SpotCatalog.findById("wc-oak-draynor").orElseThrow();
		EvaluatedSpot evalDraynor = SpotRanker.evaluate(draynorOaks, midP2p);
		assertTrue("Lv 45 WC should unlock Draynor oaks", evalDraynor.isUnlocked());
		assertTrue(evalDraynor.getMissingRequirements().isEmpty());
		assertTrue("Player near Draynor should have short distance", evalDraynor.getDistanceFromPlayer() < 15);

		GatheringSpot wcGuildOaks = SpotCatalog.findById("wc-oak-wc-guild").orElseThrow();
		EvaluatedSpot evalGuild = SpotRanker.evaluate(wcGuildOaks, midP2p);
		assertEquals(UnlockStatus.LOCKED, evalGuild.getUnlockStatus());
		assertTrue(evalGuild.getMissingRequirements().stream().anyMatch(s -> s.contains("60 Woodcutting")));

		GatheringSpot shiloSurfaceGems = SpotCatalog.findById("mine-gem-shilo-surface").orElseThrow();
		assertTrue("Shilo Village quest + 50 Mining unlocks surface gem rocks",
			SpotRanker.evaluate(shiloSurfaceGems, midP2p).isUnlocked());

		GatheringSpot shiloUndergroundGems = SpotCatalog.findById("mine-gem-shilo-underground").orElseThrow();
		EvaluatedSpot evalUnderground = SpotRanker.evaluate(shiloUndergroundGems, midP2p);
		assertEquals(UnlockStatus.LOCKED, evalUnderground.getUnlockStatus());
		assertTrue(evalUnderground.getMissingRequirements().contains(DiaryTier.KARAMJA_MEDIUM.getDisplayName()));

		GatheringSpot craftingGuildSilver = SpotCatalog.findById("mine-silver-crafting-guild").orElseThrow();
		EvaluatedSpot evalNoBank = SpotRanker.evaluate(craftingGuildSilver, midP2p);
		assertTrue("Spot itself is unlocked at 40 Crafting + 50 Mining", evalNoBank.isUnlocked());
		assertFalse("Crafting Guild bank chest requires Falador Hard or 99 Crafting", evalNoBank.isBankUnlocked());

		AccountSnapshot withFaladorHard = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.skillLevels(levels)
			.completedQuests(Collections.emptySet())
			.completedDiaries(EnumSet.of(DiaryTier.FALADOR_HARD))
			.build();
		assertTrue("Falador Hard Diary unlocks Crafting Guild bank",
			SpotRanker.evaluate(craftingGuildSilver, withFaladorHard).isBankUnlocked());

		Map<Skill, Integer> crafting99 = new EnumMap<>(levels);
		crafting99.put(Skill.CRAFTING, 99);
		AccountSnapshot withCraftingCape = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.skillLevels(crafting99)
			.completedQuests(Collections.emptySet())
			.completedDiaries(Collections.emptySet())
			.build();
		assertTrue("99 Crafting unlocks Crafting Guild bank without Falador Hard",
			SpotRanker.evaluate(craftingGuildSilver, withCraftingCape).isBankUnlocked());
	}

	@Test
	public void boostableSpotsRequirePureSkillDeficitWithinFiveLevels()
	{
		GatheringSpot wcGuildOaks = SpotCatalog.findById("wc-oak-wc-guild").orElseThrow();
		GatheringSpot shiloSurfaceGems = SpotCatalog.findById("mine-gem-shilo-surface").orElseThrow();

		AccountSnapshot wc55P2p = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.skillLevels(Collections.singletonMap(Skill.WOODCUTTING, 55))
			.completedQuests(Collections.emptySet())
			.completedDiaries(Collections.emptySet())
			.build();
		EvaluatedSpot boostableGuild = SpotRanker.evaluate(wcGuildOaks, wc55P2p);
		assertEquals(UnlockStatus.BOOSTABLE, boostableGuild.getUnlockStatus());
		assertEquals(5, boostableGuild.getMaxBoostNeeded());

		AccountSnapshot wc54P2p = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.skillLevels(Collections.singletonMap(Skill.WOODCUTTING, 54))
			.completedQuests(Collections.emptySet())
			.completedDiaries(Collections.emptySet())
			.build();
		EvaluatedSpot tooLowGuild = SpotRanker.evaluate(wcGuildOaks, wc54P2p);
		assertEquals(UnlockStatus.LOCKED, tooLowGuild.getUnlockStatus());
		assertEquals(0, tooLowGuild.getMaxBoostNeeded());

		AccountSnapshot wc55F2p = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(false)
			.skillLevels(Collections.singletonMap(Skill.WOODCUTTING, 55))
			.completedQuests(Collections.emptySet())
			.completedDiaries(Collections.emptySet())
			.build();
		assertEquals("Members blocker prevents boostable status on F2P world",
			UnlockStatus.LOCKED, SpotRanker.evaluate(wcGuildOaks, wc55F2p).getUnlockStatus());

		AccountSnapshot mining37NoQuest = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.skillLevels(Collections.singletonMap(Skill.MINING, 37))
			.completedQuests(Collections.emptySet())
			.completedDiaries(Collections.emptySet())
			.build();
		assertEquals("Missing quest prevents boostable status",
			UnlockStatus.LOCKED, SpotRanker.evaluate(shiloSurfaceGems, mining37NoQuest).getUnlockStatus());

		List<EvaluatedSpot> withBoostableIncluded = SpotRanker.rank(
			SpotCatalog.getSpotsForResource(ResourceType.OAK_TREE),
			wc55P2p,
			RankOptions.builder().hideLocked(true).showBoostable(true).includeBoostableInUnlocked(true).build()
		);
		assertTrue(withBoostableIncluded.stream().anyMatch(e -> e.getSpot().getId().equals("wc-oak-wc-guild") && e.isBoostable()));
		assertTrue("Unlocked spots must rank above boostable spots", withBoostableIncluded.get(0).isUnlocked());

		List<EvaluatedSpot> strictUnlocked = SpotRanker.rank(
			SpotCatalog.getSpotsForResource(ResourceType.OAK_TREE),
			wc55P2p,
			RankOptions.builder().hideLocked(true).showBoostable(true).includeBoostableInUnlocked(false).build()
		);
		assertTrue(strictUnlocked.stream().noneMatch(EvaluatedSpot::isBoostable));
	}

	@Test
	public void accountModeDecodingAndIronmanUimWeighting()
	{
		assertEquals(AccountSnapshot.IronmanType.NORMAL, AccountSnapshot.decodeAccountType(0));
		assertEquals(AccountSnapshot.IronmanType.IRONMAN, AccountSnapshot.decodeAccountType(1));
		assertEquals(AccountSnapshot.IronmanType.ULTIMATE_IRONMAN, AccountSnapshot.decodeAccountType(2));
		assertEquals(AccountSnapshot.IronmanType.HARDCORE_IRONMAN, AccountSnapshot.decodeAccountType(3));
		assertEquals(AccountSnapshot.IronmanType.GROUP_IRONMAN, AccountSnapshot.decodeAccountType(4));
		assertEquals(AccountSnapshot.IronmanType.HARDCORE_GROUP_IRONMAN, AccountSnapshot.decodeAccountType(5));
		assertEquals(AccountSnapshot.IronmanType.GROUP_IRONMAN, AccountSnapshot.decodeAccountType(6));

		AccountSnapshot uimAccount = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.accountType(AccountSnapshot.IronmanType.ULTIMATE_IRONMAN)
			.skillLevels(Collections.singletonMap(Skill.WOODCUTTING, 90))
			.completedQuests(Collections.emptySet())
			.completedDiaries(Collections.emptySet())
			.build();
		assertEquals(AccountMode.UIM, SpotRanker.resolveAccountMode(AccountMode.AUTO, uimAccount));
		assertEquals(AccountMode.MAIN, SpotRanker.resolveAccountMode(AccountMode.MAIN, uimAccount));

		AccountSnapshot gimAccount = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.accountType(AccountSnapshot.IronmanType.GROUP_IRONMAN)
			.skillLevels(Collections.singletonMap(Skill.MINING, 70))
			.completedQuests(Collections.emptySet())
			.completedDiaries(Collections.emptySet())
			.build();
		assertEquals(AccountMode.IRONMAN, SpotRanker.resolveAccountMode(AccountMode.AUTO, gimAccount));

		GatheringSpot sandQuarry = SpotCatalog.findById("mine-sandstone-quarry").orElseThrow();
		EvaluatedSpot mainEval = SpotRanker.evaluate(sandQuarry, gimAccount,
			RankOptions.builder().accountMode(AccountMode.MAIN).build());
		EvaluatedSpot ironEval = SpotRanker.evaluate(sandQuarry, gimAccount,
			RankOptions.builder().accountMode(AccountMode.IRONMAN).build());
		assertTrue("Ironman highlight spot should score higher in Ironman mode", ironEval.getScore() > mainEval.getScore());

		GatheringSpot barbFishing = SpotCatalog.findById("fish-barb-ottos").orElseThrow();
		EvaluatedSpot barbMain = SpotRanker.evaluate(barbFishing, uimAccount,
			RankOptions.builder().accountMode(AccountMode.MAIN).build());
		EvaluatedSpot barbUim = SpotRanker.evaluate(barbFishing, uimAccount,
			RankOptions.builder().accountMode(AccountMode.UIM).build());
		assertTrue("UIM mode weights node density instead of penalizing missing bank", barbUim.getScore() > barbMain.getScore());
	}

	@Test
	public void favoriteSpotsPinToTopOfResults()
	{
		AccountSnapshot account = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.skillLevels(Collections.singletonMap(Skill.WOODCUTTING, 75))
			.completedQuests(Collections.emptySet())
			.completedDiaries(Collections.emptySet())
			.build();

		List<EvaluatedSpot> ranked = SpotRanker.rank(
			SpotCatalog.getSpotsForResource(ResourceType.OAK_TREE),
			account,
			RankOptions.builder()
				.sortMode(SortMode.CLOSEST_BANK)
				.hideLocked(true)
				.favoriteIds(Collections.singleton("wc-oak-varrock-west"))
				.build()
		);
		assertEquals("wc-oak-varrock-west", ranked.get(0).getSpot().getId());
		assertTrue(ranked.get(0).isFavorite());
	}

	@Test
	public void groupedCategoriesRankHigherUnlockedTiersFirst()
	{
		AccountSnapshot agil60 = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.skillLevels(Collections.singletonMap(Skill.AGILITY, 60))
			.completedQuests(EnumSet.of(Quest.PRIEST_IN_PERIL))
			.completedDiaries(Collections.emptySet())
			.build();

		List<EvaluatedSpot> rooftops = SpotRanker.rank(
			SpotCatalog.getSpotsForResource(ResourceType.ROOFTOP_COURSES),
			agil60,
			RankOptions.builder().sortMode(SortMode.BEST_OVERALL).build()
		);

		assertEquals("Seers' Rooftop (Lv 60) should top unlocked rooftops at 60 Agility",
			"agil-rooftop-seers", rooftops.get(0).getSpot().getId());
		EvaluatedSpot ardy = rooftops.stream()
			.filter(e -> e.getSpot().getId().equals("agil-rooftop-ardougne"))
			.findFirst()
			.orElseThrow();
		assertEquals(UnlockStatus.LOCKED, ardy.getUnlockStatus());
	}

	@Test
	public void f2pWorldMarksMembersSpotsLockedAndF2pFilterExcludesThem()
	{
		Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
		levels.put(Skill.WOODCUTTING, 70);

		AccountSnapshot f2pAccount = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(false)
			.playerLocation(new WorldPoint(3090, 3480, 0))
			.skillLevels(levels)
			.completedQuests(Collections.emptySet())
			.completedDiaries(Collections.emptySet())
			.build();

		List<EvaluatedSpot> allYews = SpotRanker.rank(
			SpotCatalog.getSpotsForResource(ResourceType.YEW_TREE),
			f2pAccount,
			RankOptions.builder().build()
		);

		assertTrue("Top yew spot on F2P world must be unlocked F2P spot", allYews.get(0).isUnlocked());
		assertFalse("Top yew spot on F2P world must not be members-only", allYews.get(0).getSpot().isMembersOnly());

		EvaluatedSpot wcGuildYew = allYews.stream()
			.filter(e -> e.getSpot().getId().equals("wc-yew-wc-guild"))
			.findFirst()
			.orElseThrow();
		assertFalse(wcGuildYew.isUnlocked());
		assertTrue(wcGuildYew.getMissingRequirements().contains("Members world"));

		List<EvaluatedSpot> f2pOnly = SpotRanker.rank(
			SpotCatalog.getSpotsForResource(ResourceType.YEW_TREE),
			f2pAccount,
			RankOptions.builder().f2pOnly(true).build()
		);
		assertTrue(f2pOnly.stream().noneMatch(e -> e.getSpot().isMembersOnly()));
	}

	@Test
	public void sortModesOrderSpotsAccordingToCriteria()
	{
		Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
		levels.put(Skill.WOODCUTTING, 75);

		AccountSnapshot nearVarrockWest = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.playerLocation(new WorldPoint(3170, 3420, 0))
			.skillLevels(levels)
			.completedQuests(Collections.emptySet())
			.completedDiaries(Collections.emptySet())
			.build();

		List<GatheringSpot> oakSpots = SpotCatalog.getSpotsForResource(ResourceType.OAK_TREE);

		List<EvaluatedSpot> closestBank = SpotRanker.rank(oakSpots, nearVarrockWest,
			RankOptions.builder().sortMode(SortMode.CLOSEST_BANK).hideLocked(true).build());
		assertEquals("wc-oak-draynor", closestBank.get(0).getSpot().getId());

		List<EvaluatedSpot> nearestToMe = SpotRanker.rank(oakSpots, nearVarrockWest,
			RankOptions.builder().sortMode(SortMode.NEAREST_TO_ME).hideLocked(true).build());
		assertEquals("wc-oak-varrock-west", nearestToMe.get(0).getSpot().getId());

		List<EvaluatedSpot> mostNodes = SpotRanker.rank(oakSpots, nearVarrockWest,
			RankOptions.builder().sortMode(SortMode.MOST_NODES).hideLocked(true).build());
		assertTrue(mostNodes.get(0).getSpot().getNodeCount() >= mostNodes.get(mostNodes.size() - 1).getSpot().getNodeCount());
	}

	@Test
	public void wildernessFilterExcludesWildernessByDefault()
	{
		Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
		levels.put(Skill.MINING, 90);

		AccountSnapshot account = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.skillLevels(levels)
			.completedQuests(Set.of(Quest.SONG_OF_THE_ELVES))
			.completedDiaries(Collections.emptySet())
			.build();

		List<EvaluatedSpot> safeRunite = SpotRanker.rank(
			SpotCatalog.getSpotsForResource(ResourceType.RUNITE_ORE),
			account,
			RankOptions.builder().build()
		);
		assertTrue(safeRunite.stream().noneMatch(e -> e.getSpot().isWilderness()));

		List<EvaluatedSpot> withWildy = SpotRanker.rank(
			SpotCatalog.getSpotsForResource(ResourceType.RUNITE_ORE),
			account,
			RankOptions.builder().includeWilderness(true).build()
		);
		assertTrue(withWildy.stream().anyMatch(e -> e.getSpot().isWilderness()));
	}

	@Test
	public void recommendBestResourceRespectsPlayerLevelAndF2p()
	{
		Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
		levels.put(Skill.WOODCUTTING, 52);

		AccountSnapshot p2p = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.skillLevels(levels)
			.completedQuests(EnumSet.of(Quest.JUNGLE_POTION))
			.completedDiaries(Collections.emptySet())
			.build();

		assertEquals(ResourceType.MAHOGANY_TREE,
			SpotRanker.recommendBestResource(GatheringSkill.WOODCUTTING, p2p, RankOptions.builder().build()));
		assertEquals(ResourceType.WILLOW_TREE,
			SpotRanker.recommendBestResource(GatheringSkill.WOODCUTTING, p2p, RankOptions.builder().f2pOnly(true).build()));
	}

	@Test
	public void undergroundSpotsDoNotComputeBogusSurfaceDistance()
	{
		AccountSnapshot onSurface = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.playerLocation(new WorldPoint(3020, 3340, 0))
			.skillLevels(Collections.singletonMap(Skill.MINING, 99))
			.completedQuests(Collections.emptySet())
			.completedDiaries(Collections.emptySet())
			.build();

		GatheringSpot miningGuildIron = SpotCatalog.findById("mine-iron-mining-guild").orElseThrow();
		EvaluatedSpot evaluated = SpotRanker.evaluate(miningGuildIron, onSurface);
		assertFalse("Surface player should not show straight-line distance to y=9720 underground mine", evaluated.hasPlayerDistance());
	}

	@Test
	public void sceneNodeScopeRespectsRadiusPlaneGlobalAndActionOnlyResources()
	{
		GatheringSpot draynorOaks = SpotCatalog.findById("wc-oak-draynor").orElseThrow();
		WorldPoint nearNode = new WorldPoint(3105, 3245, 0);
		WorldPoint farNode = new WorldPoint(3250, 3420, 0);
		WorldPoint wrongPlane = new WorldPoint(3105, 3245, 1);

		assertTrue(SceneResourceTracker.isNodeInScope(nearNode, 0, draynorOaks, true));
		assertFalse(SceneResourceTracker.isNodeInScope(farNode, 0, draynorOaks, true));
		assertTrue("Global mode highlights matching nodes anywhere on current plane",
			SceneResourceTracker.isNodeInScope(farNode, 0, draynorOaks, false));
		assertFalse(SceneResourceTracker.isNodeInScope(wrongPlane, 0, draynorOaks, false));

		// Multi-plane Redwood platform walls (plane 1) stay in scope when player climbs to plane 1.
		GatheringSpot redwoods = SpotCatalog.findById("wc-redwood-wc-guild").orElseThrow();
		WorldPoint upperRedwoodWall = new WorldPoint(1570, 3490, 1);
		assertTrue(SceneResourceTracker.isNodeInScope(upperRedwoodWall, 1, redwoods, true));
		assertFalse(SceneResourceTracker.isNodeInScope(upperRedwoodWall, 0, redwoods, true));

		// Action-only resources stay local to the spot radius even in Global mode.
		GatheringSpot draynorRooftop = SpotCatalog.findById("agil-rooftop-draynor").orElseThrow();
		WorldPoint nearClimb = new WorldPoint(3103, 3279, 0);
		WorldPoint farClimb = new WorldPoint(3220, 3414, 0);
		assertTrue(SceneResourceTracker.isNodeInScope(nearClimb, 0, draynorRooftop, false));
		assertFalse("Action-only rooftop start must not highlight ladders across the map in Global mode",
			SceneResourceTracker.isNodeInScope(farClimb, 0, draynorRooftop, false));

		// Runecraft altars live in altar rooms (y 4750..5050), separate from Mysterious Ruins on surface.
		GatheringSpot airAltar = SpotCatalog.findById("rc-altar-air").orElseThrow();
		assertTrue(SceneResourceTracker.isNodeInScope(new WorldPoint(2841, 4830, 0), 0, airAltar, true));

		// Fossil Island Birdhouse radius covers both Verdant Valley and Mushroom Meadow.
		GatheringSpot birdhouses = SpotCatalog.findById("hunt-birdhouse-verdant").orElseThrow();
		assertTrue(SceneResourceTracker.isNodeInScope(new WorldPoint(3677, 3882, 0), 0, birdhouses, true));
	}

	@Test
	public void f2pBankGatingNonBoostablePrifDistanceAndDataFixesHold()
	{
		Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
		levels.put(Skill.CRAFTING, 99);
		levels.put(Skill.MINING, 69);
		levels.put(Skill.FISHING, 85);
		levels.put(Skill.FARMING, 40);
		levels.put(Skill.HUNTER, 39);
		levels.put(Skill.AGILITY, 10);

		AccountSnapshot f2p99Craft = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(false)
			.playerLocation(new WorldPoint(3210, 3424, 0))
			.skillLevels(levels)
			.completedQuests(EnumSet.of(Quest.FISHING_CONTEST, Quest.CHILDREN_OF_THE_SUN, Quest.SONG_OF_THE_ELVES))
			.completedDiaries(Collections.emptySet())
			.build();

		GatheringSpot craftingSilver = SpotCatalog.findById("mine-silver-crafting-guild").orElseThrow();
		EvaluatedSpot f2pCraftingEval = SpotRanker.evaluate(craftingSilver, f2p99Craft);
		assertFalse("Crafting Guild bank chest is members-only on F2P worlds even at 99 Crafting",
			f2pCraftingEval.isBankUnlocked());
		assertEquals("F2P bank lock reason must cite Members world",
			"Members world", f2pCraftingEval.getBankLockReason());

		AccountSnapshot p2p = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.playerLocation(new WorldPoint(3210, 3424, 0))
			.skillLevels(levels)
			.completedQuests(EnumSet.of(Quest.FISHING_CONTEST, Quest.CHILDREN_OF_THE_SUN, Quest.SONG_OF_THE_ELVES))
			.completedDiaries(Collections.emptySet())
			.build();

		GatheringSpot mlmUpper = SpotCatalog.findById("mine-mlm-upper").orElseThrow();
		assertEquals("MLM Upper Level is non-boostable at 69 Mining",
			UnlockStatus.LOCKED, SpotRanker.evaluate(mlmUpper, p2p).getUnlockStatus());

		GatheringSpot prifMagic = SpotCatalog.findById("wc-magic-prif").orElseThrow();
		assertFalse("Prifddinas surface should not be treated as underground",
			SpotRanker.isUnderground(prifMagic.getLocation()));
		assertTrue("Prifddinas surface distance should be computed from Varrock",
			SpotRanker.evaluate(prifMagic, p2p).hasPlayerDistance());
		GatheringSpot trahaearnRunite = SpotCatalog.findById("mine-runite-trahaearn").orElseThrow();
		assertTrue("Trahaearn Mine should be underground",
			SpotRanker.isUnderground(trahaearnRunite.getLocation()));

		GatheringSpot darkCrab = SpotCatalog.findById("fish-dark-crab-resource-area").orElseThrow();
		assertTrue("85 Fishing unlocks Dark Crabs without Wilderness Elite",
			SpotRanker.evaluate(darkCrab, p2p).isUnlocked());

		GatheringSpot minnows = SpotCatalog.findById("fish-minnow-guild").orElseThrow();
		assertFalse("Minnows do not receive +7 guild boost", minnows.hasSevenLevelGuildBoost());
		assertTrue(minnows.getRequirements().getRequiredQuests().contains(Quest.FISHING_CONTEST));

		GatheringSpot farmerGuild = SpotCatalog.findById("thief-farmer-farming-guild").orElseThrow();
		assertEquals("40 Farming cannot enter Farming Guild",
			UnlockStatus.LOCKED, SpotRanker.evaluate(farmerGuild, p2p).getUnlockStatus());

		GatheringSpot jerboa = SpotCatalog.findById("hunt-jerboa-hunter-guild").orElseThrow();
		assertTrue("Hunter Guild bank chest is usable on P2P worlds without 46 Hunter",
			SpotRanker.evaluate(jerboa, p2p).isBankUnlocked());
		assertFalse("Hunter Guild bank chest is locked on F2P worlds",
			SpotRanker.evaluate(jerboa, f2p99Craft).isBankUnlocked());

		assertEquals(ResourceType.FURNACE,
			SpotRanker.recommendBestResource(GatheringSkill.STATIONS, p2p, RankOptions.builder().build()));
		assertEquals(ResourceType.ROOFTOP_COURSES,
			SpotRanker.recommendBestResource(GatheringSkill.AGILITY, p2p, RankOptions.builder().build()));
		assertEquals(10, ResourceType.ROOFTOP_COURSES.getRequiredLevel());

		assertTrue(ResourceType.SULLIUSCEP.isDynamicMultiLoc());
		assertTrue(ResourceType.REDWOOD_TREE.matchesObjectActionAndName(new String[]{"Chop down"}, "Redwood tree"));
		assertTrue(ResourceType.ROOFTOP_COURSES.matchesObjectActionAndName(new String[]{"Squeeze-through"}, "Obstacle pipe"));
		assertTrue(ResourceType.ROOFTOP_COURSES.matchesObjectActionAndName(new String[]{"Jump"}, "Gap"));
		assertTrue(ResourceType.BLOOD_AND_SOUL.matchesObjectActionAndName(new String[]{"Craft-rune"}, "Altar"));
		assertTrue(ResourceType.BLOOD_AND_SOUL.matchesObjectId(ObjectID.BLOOD_ALTAR));
		assertTrue(ResourceType.OURANIA_AND_GOTR.matchesObjectId(ObjectID.GOTR_PORTAL_BLOOD));
		assertTrue(ResourceType.OURANIA_AND_GOTR.matchesObjectId(ObjectID.RC_ZMI_DUNGEON_CRACKED_CENTER_ALTAR));
		assertTrue(ResourceType.TECU_SALAMANDER.matchesObjectId(ObjectID.HUNTING_SAPLING_UP_MOUNTAIN));
		assertTrue(ResourceType.COOKING_RANGE.matchesObjectId(ObjectID.FIRE_COOK));
		assertTrue(ResourceType.HALLOWED_SEPULCHRE.matchesObjectId(ObjectID.SEPULCHRE_OW_ENTRANCE));
	}

	@Test
	public void sailingSpotsNonBoostableMooringZanarisAndMiningGuildCoordinatesHold()
	{
		GatheringSpot cosmicZanaris = SpotCatalog.findById("rc-altar-cosmic").orElseThrow();
		assertTrue("Zanaris must be isolated from mainland surface distance",
			SpotRanker.isUnderground(cosmicZanaris.getLocation()));

		GatheringSpot grimstoneRunite = SpotCatalog.findById("mine-runite-grimstone").orElseThrow();
		assertFalse("Grimstone island surface must not be treated as underground",
			SpotRanker.isUnderground(grimstoneRunite.getLocation()));

		GatheringSpot miningGuildRunite = SpotCatalog.findById("mine-runite-mining-guild").orElseThrow();
		assertTrue("Mining Guild runite rock 1 must be well within highlight radius",
			SceneResourceTracker.isNodeInScope(new WorldPoint(3056, 9721, 0), 0, miningGuildRunite, true));
		assertTrue("Mining Guild runite rock 2 must be well within highlight radius",
			SceneResourceTracker.isNodeInScope(new WorldPoint(3054, 9725, 0), 0, miningGuildRunite, true));

		GatheringSpot hosidiusKitchen = SpotCatalog.findById("station-cook-hosidius").orElseThrow();
		assertEquals("-5% burn rate", hosidiusKitchen.getEffectivePerkLabel());

		GatheringSpot rosewood = SpotCatalog.findById("wc-rosewood-drumstick").orElseThrow();

		Map<Skill, Integer> lowSailingLevels = new EnumMap<>(Skill.class);
		lowSailingLevels.put(Skill.WOODCUTTING, 92);
		lowSailingLevels.put(Skill.SAILING, 76);
		AccountSnapshot lowSailing = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.skillLevels(lowSailingLevels)
			.completedQuests(Collections.emptySet())
			.completedDiaries(Collections.emptySet())
			.build();
		assertEquals("Unboostable 79 Sailing mooring gate must stay LOCKED at 76 Sailing",
			UnlockStatus.LOCKED, SpotRanker.evaluate(rosewood, lowSailing).getUnlockStatus());

		Map<Skill, Integer> boostableWcLevels = new EnumMap<>(Skill.class);
		boostableWcLevels.put(Skill.WOODCUTTING, 89);
		boostableWcLevels.put(Skill.SAILING, 79);
		AccountSnapshot boostableWc = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.skillLevels(boostableWcLevels)
			.completedQuests(Collections.emptySet())
			.completedDiaries(Collections.emptySet())
			.build();
		EvaluatedSpot boostableRosewood = SpotRanker.evaluate(rosewood, boostableWc);
		assertEquals("89 WC with 79 Sailing met should be BOOSTABLE (+3) for Rosewood",
			UnlockStatus.BOOSTABLE, boostableRosewood.getUnlockStatus());
		assertEquals(3, boostableRosewood.getMaxBoostNeeded());

		Map<Skill, Integer> unlockedLevels = new EnumMap<>(Skill.class);
		unlockedLevels.put(Skill.WOODCUTTING, 92);
		unlockedLevels.put(Skill.SAILING, 79);
		AccountSnapshot unlockedRosewood = AccountSnapshot.builder()
			.loggedIn(true)
			.membersWorld(true)
			.skillLevels(unlockedLevels)
			.completedQuests(Collections.emptySet())
			.completedDiaries(Collections.emptySet())
			.build();
		assertTrue("92 WC and 79 Sailing unlocks Drumstick Isle Rosewood",
			SpotRanker.evaluate(rosewood, unlockedRosewood).isUnlocked());

		GatheringSpot sacredGrove = SpotCatalog.findById("wc-camphor-sacred-grove").orElseThrow();
		assertTrue("The Red Reef quest must be tracked by SpotCatalog",
			SpotCatalog.getTrackedQuests().contains(Quest.THE_RED_REEF));
		assertEquals(UnlockStatus.LOCKED, SpotRanker.evaluate(sacredGrove, unlockedRosewood).getUnlockStatus());
	}
}
