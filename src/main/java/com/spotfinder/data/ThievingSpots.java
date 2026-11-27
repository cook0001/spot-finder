package com.spotfinder.data;

import java.util.Arrays;
import java.util.List;
import net.runelite.api.Quest;
import net.runelite.api.coords.WorldPoint;

final class ThievingSpots
{
	private static final WorldPoint ARDY_SOUTH_BANK = new WorldPoint(2655, 3283, 0);
	private static final WorldPoint ARDY_NORTH_BANK = new WorldPoint(2616, 3333, 0);
	private static final WorldPoint VARROCK_EAST_BANK = new WorldPoint(3253, 3420, 0);
	private static final WorldPoint DRAYNOR_BANK = new WorldPoint(3092, 3245, 0);
	private static final WorldPoint HOSIDIUS_BANK = new WorldPoint(1748, 3598, 0);
	private static final WorldPoint FARMING_GUILD_BANK = new WorldPoint(1253, 3741, 0);
	private static final WorldPoint FORTIS_BAZAAR_BANK = new WorldPoint(1647, 3118, 0);
	private static final WorldPoint DARKMEYER_BANK = new WorldPoint(3604, 3366, 0);
	private static final WorldPoint PRIF_NORTH_BANK = new WorldPoint(3257, 6106, 0);
	private static final WorldPoint KELDAGRIM_BANK = new WorldPoint(2836, 10209, 0);

	private ThievingSpots()
	{
	}

	static List<GatheringSpot> all()
	{
		return Arrays.asList(
			GatheringSpot.builder()
				.id("thief-bakery-ardy")
				.resource(ResourceType.BAKERY_STALL)
				.name("East Ardougne Market")
				.region("Kandarin")
				.location(new WorldPoint(2668, 3310, 0))
				.highlightRadius(14)
				.nodeCount(2)
				.bank(BankInfo.bank("Ardougne South Bank", ARDY_SOUTH_BANK, 30))
				.requirements(SpotRequirement.MEMBERS_OPEN)
				.ironmanHighlight(true)
				.tip("Stand behind the stall to avoid guard aggro; staple early Ironman food supply.")
				.build(),
			GatheringSpot.builder()
				.id("thief-bakery-keldagrim")
				.resource(ResourceType.BAKERY_STALL)
				.name("Keldagrim West Market")
				.region("Keldagrim")
				.location(new WorldPoint(2843, 10205, 0))
				.highlightRadius(14)
				.nodeCount(1)
				.bank(BankInfo.bank("Keldagrim Bank", KELDAGRIM_BANK, 10))
				.requirements(SpotRequirement.builder()
					.membersOnly(true)
					.quest(Quest.THE_GIANT_DWARF)
					.build())
				.tip("Very close to Keldagrim Bank with quiet stalls.")
				.build(),

			GatheringSpot.builder()
				.id("thief-tea-varrock")
				.resource(ResourceType.TEA_STALL)
				.name("Varrock South-East Gate")
				.region("Misthalin")
				.location(new WorldPoint(3270, 3412, 0))
				.highlightRadius(12)
				.nodeCount(1)
				.bank(BankInfo.bank("Varrock East Bank", VARROCK_EAST_BANK, 18))
				.requirements(SpotRequirement.MEMBERS_OPEN)
				.tip("Fastest 5-25 Thieving without guard interruptions; drop cups of tea.")
				.build(),

			GatheringSpot.builder()
				.id("thief-silk-ardy")
				.resource(ResourceType.SILK_STALL)
				.name("East Ardougne Market")
				.region("Kandarin")
				.location(new WorldPoint(2662, 3315, 0))
				.highlightRadius(14)
				.nodeCount(1)
				.bank(BankInfo.bank("Ardougne South Bank", ARDY_SOUTH_BANK, 34))
				.requirements(SpotRequirement.MEMBERS_OPEN)
				.tip("Sell stolen silk back to the silk merchant later for 60gp each on early Ironmen.")
				.build(),

			GatheringSpot.builder()
				.id("thief-fruit-hosidius-east")
				.resource(ResourceType.FRUIT_STALL)
				.name("Hosidius Market House (East)")
				.region("Great Kourend")
				.location(new WorldPoint(1798, 3607, 0))
				.highlightRadius(14)
				.nodeCount(2)
				.bank(BankInfo.bank("Hosidius Bank", HOSIDIUS_BANK, 52))
				.requirements(SpotRequirement.MEMBERS_OPEN)
				.ironmanHighlight(true)
				.tip("Best 25-55 stall XP: trap both dogs in the house and alternate the two stalls; bank strange fruit & golovanova tops.")
				.build(),

			GatheringSpot.builder()
				.id("thief-farmer-farming-guild")
				.resource(ResourceType.MASTER_FARMER)
				.name("Farming Guild")
				.region("Great Kourend")
				.location(new WorldPoint(1249, 3730, 0))
				.highlightRadius(18)
				.nodeCount(1)
				.bank(BankInfo.bank("Farming Guild Bank", FARMING_GUILD_BANK, 14))
				.requirements(SpotRequirement.builder()
					.membersOnly(true)
					.extraNote("Requires 45 Farming to enter guild; 71+ Farming boosts Ranarr/Snapdragon rolls")
					.build())
				.ironmanHighlight(true)
				.tip("Easy trap next to Farming Guild bank chest; wear Rogue outfit for 2x seeds.")
				.build(),
			GatheringSpot.builder()
				.id("thief-farmer-draynor")
				.resource(ResourceType.MASTER_FARMER)
				.name("Draynor Village Market")
				.region("Misthalin")
				.location(new WorldPoint(3081, 3250, 0))
				.highlightRadius(22)
				.nodeCount(1)
				.bank(BankInfo.bank("Draynor Bank", DRAYNOR_BANK, 14))
				.requirements(SpotRequirement.MEMBERS_OPEN)
				.ironmanHighlight(true)
				.tip("Classic seed-farming spot steps from Draynor Bank; bring Seed Box and Dodgers.")
				.build(),

			GatheringSpot.builder()
				.id("thief-wealthy-fortis")
				.resource(ResourceType.WEALTHY_CITIZEN)
				.name("Civitas illa Fortis Bazaar")
				.region("Varlamore")
				.location(new WorldPoint(1681, 3113, 0))
				.highlightRadius(24)
				.nodeCount(4)
				.bank(BankInfo.bank("Fortis Bazaar Bank", FORTIS_BAZAAR_BANK, 36))
				.requirements(SpotRequirement.builder()
					.membersOnly(true)
					.quest(Quest.CHILDREN_OF_THE_SUN)
					.build())
				.ironmanHighlight(true)
				.tip("100% auto-pickpocket when a citizen is distracted (~15s AFK); collect house keys for Varlamore burglary.")
				.build(),

			GatheringSpot.builder()
				.id("thief-knight-ardy")
				.resource(ResourceType.ARDOUGNE_KNIGHT)
				.name("East Ardougne South Bank")
				.region("Kandarin")
				.location(new WorldPoint(2653, 3284, 0))
				.highlightRadius(18)
				.nodeCount(2)
				.bank(BankInfo.bank("Ardougne South Bank", ARDY_SOUTH_BANK, 4))
				.requirements(SpotRequirement.builder()
					.membersOnly(true)
					.extraNote("Ardougne Medium Diary + Dodgy Necklaces + Shadow Veil strongly recommended")
					.build())
				.tip("Join a splash world with the knight trapped in the bank; zero movement, bank right beside you.")
				.build(),

			GatheringSpot.builder()
				.id("thief-gem-ardy")
				.resource(ResourceType.GEM_STALL)
				.name("East Ardougne Market")
				.region("Kandarin")
				.location(new WorldPoint(2667, 3303, 0))
				.highlightRadius(14)
				.nodeCount(1)
				.bank(BankInfo.bank("Ardougne South Bank", ARDY_SOUTH_BANK, 26))
				.requirements(SpotRequirement.MEMBERS_OPEN)
				.tip("Steal uncut sapphires through dragonstones; bring Gem Bag.")
				.build(),
			GatheringSpot.builder()
				.id("thief-gem-keldagrim")
				.resource(ResourceType.GEM_STALL)
				.name("Keldagrim West Market")
				.region("Keldagrim")
				.location(new WorldPoint(2843, 10209, 0))
				.highlightRadius(14)
				.nodeCount(1)
				.bank(BankInfo.bank("Keldagrim Bank", KELDAGRIM_BANK, 8))
				.requirements(SpotRequirement.builder()
					.membersOnly(true)
					.quest(Quest.THE_GIANT_DWARF)
					.build())
				.tip("Eight tiles from Keldagrim Bank; no roving knights nearby.")
				.build(),

			GatheringSpot.builder()
				.id("thief-vyre-darkmeyer")
				.resource(ResourceType.VYRES)
				.name("Darkmeyer (Vallessia / Eastern Houses)")
				.region("Morytania")
				.location(new WorldPoint(3660, 3375, 0))
				.highlightRadius(22)
				.nodeCount(4)
				.bank(BankInfo.bank("Darkmeyer Bank", DARKMEYER_BANK, 58))
				.requirements(SpotRequirement.builder()
					.membersOnly(true)
					.quest(Quest.SINS_OF_THE_FATHER)
					.extraNote("Wear Vyre Noble outfit + Rogue outfit + Shadow Veil")
					.build())
				.ironmanHighlight(true)
				.tip("High GP/hr and Blood Shards for Amulet of Blood Fury; trap a lone Vyre inside a house.")
				.build(),

			GatheringSpot.builder()
				.id("thief-elf-prif")
				.resource(ResourceType.PRIF_ELVES)
				.name("Prifddinas (Tower of Voices / Crwys)")
				.region("Tirannwn")
				.location(new WorldPoint(3264, 6084, 0))
				.highlightRadius(26)
				.nodeCount(8)
				.bank(BankInfo.bank("Prifddinas North Bank", PRIF_NORTH_BANK, 24))
				.requirements(SpotRequirement.builder()
					.membersOnly(true)
					.quest(Quest.SONG_OF_THE_ELVES)
					.extraNote("Bring Rogue outfit, Dodgy Necklaces, and Shadow Veil")
					.build())
				.ironmanHighlight(true)
				.tip("Top source of Enhanced Crystal Teleport Seeds & Crystal Shards; bank steps north.")
				.build()
		);
	}
}
