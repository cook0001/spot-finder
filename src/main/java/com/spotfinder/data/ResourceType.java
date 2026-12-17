package com.spotfinder.data;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import javax.annotation.Nullable;
import lombok.Getter;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.client.game.FishingSpot;

@Getter
public enum ResourceType
{
	TREE(
		GatheringSkill.WOODCUTTING, "Normal Tree", 1, ItemID.LOGS, false, "Tree",
		ids(
			ObjectID.TREE, ObjectID.TREE2, ObjectID.TREE3,
			ObjectID.EVERGREEN, ObjectID.EVERGREEN_LARGE,
			ObjectID.DEADTREE1, ObjectID.DEADTREE2, ObjectID.DEADTREE3, ObjectID.DEADTREE4,
			ObjectID.PRIF_TREE_NORMAL_1, ObjectID.PRIF_TREE_NORMAL_2
		),
		ids(), null, null
	),
	OAK_TREE(
		GatheringSkill.WOODCUTTING, "Oak Tree", 15, ItemID.OAK_LOGS, false, "Oak_tree",
		ids(
			ObjectID.OAKTREE, ObjectID.GIM_OAKTREE,
			ObjectID.OAK_TREE_FULLYGROWN_1, ObjectID.OAK_TREE_FULLYGROWN_2
		),
		ids(), null, null
	),
	WILLOW_TREE(
		GatheringSkill.WOODCUTTING, "Willow Tree", 30, ItemID.WILLOW_LOGS, false, "Willow_tree",
		ids(ObjectID.WILLOWTREE, ObjectID.WILLOW_TREE2, ObjectID.WILLOW_TREE3, ObjectID.WILLOW_TREE4),
		ids(), null, null
	),
	TEAK_TREE(
		GatheringSkill.WOODCUTTING, "Teak Tree", 35, ItemID.TEAK_LOGS, true, "Teak_tree",
		ids(ObjectID.TEAKTREE, ObjectID.TEAKTREE_UPDATE, ObjectID.PRIF_TEAKTREE, ObjectID.TEAK_TREE_FULLYGROWN),
		ids(), actions(), null, false, true, null
	),
	MAPLE_TREE(
		GatheringSkill.WOODCUTTING, "Maple Tree", 45, ItemID.MAPLE_LOGS, true, "Maple_tree",
		ids(ObjectID.MAPLETREE, ObjectID.MAPLETREE_UPDATE, ObjectID.PRIF_MAPLETREE),
		ids(), null, null
	),
	MAHOGANY_TREE(
		GatheringSkill.WOODCUTTING, "Mahogany Tree", 50, ItemID.MAHOGANY_LOGS, true, "Mahogany_tree",
		ids(ObjectID.MAHOGANYTREE, ObjectID.MAHOGANYTREE_UPDATE, ObjectID.PRIF_MAHOGANYTREE, ObjectID.MAHOGANY_TREE_FULLYGROWN),
		ids(), actions(), null, false, true, null
	),
	YEW_TREE(
		GatheringSkill.WOODCUTTING, "Yew Tree", 60, ItemID.YEW_LOGS, false, "Yew_tree",
		ids(ObjectID.YEWTREE, ObjectID.YEWTREE_UPDATE, ObjectID.YEWTREE_UPDATE2, ObjectID.PRIF_YEWTREE),
		ids(), null, null
	),
	BLISTERWOOD_TREE(
		GatheringSkill.WOODCUTTING, "Blisterwood Tree", 62, ItemID.BLISTERWOOD_LOGS, true, "Blisterwood_tree",
		ids(ObjectID.BLISTERWOOD_TREE),
		ids(), null, null
	),
	SULLIUSCEP(
		GatheringSkill.WOODCUTTING, "Sulliusceps", 65, ItemID.FOSSIL_VOLCANIC_ASH, true, "Sulliuscep",
		ids(
			ObjectID.FOSSIL_CEP_MULTI1, ObjectID.FOSSIL_CEP_MULTI2, ObjectID.FOSSIL_CEP_MULTI3,
			ObjectID.FOSSIL_CEP_MULTI4, ObjectID.FOSSIL_CEP_MULTI5, ObjectID.FOSSIL_CEP_MULTI6
		),
		ids(), actions("Chop"), null, true, true, null
	),
	CAMPHOR_TREE(
		GatheringSkill.WOODCUTTING, "Camphor Tree", 66, ItemID.CAMPHOR_LOGS, true, "Camphor_tree",
		ids(ObjectID.CAMPHOR_TREE, ObjectID.CAMPHOR_TREE_FULLYGROWN),
		ids(), actions(), null, false, true, null
	),
	MAGIC_TREE(
		GatheringSkill.WOODCUTTING, "Magic Tree", 75, ItemID.MAGIC_LOGS, true, "Magic_tree",
		ids(ObjectID.MAGICTREE, ObjectID.PRIF_MAGICTREE),
		ids(), actions(), null, false, false, null
	),
	IRONWOOD_TREE(
		GatheringSkill.WOODCUTTING, "Ironwood Tree", 80, ItemID.IRONWOOD_LOGS, true, "Ironwood_tree",
		ids(ObjectID.IRONWOOD_TREE, ObjectID.IRONWOOD_TREE_FULLYGROWN),
		ids(), actions(), null, false, true, null
	),
	REDWOOD_TREE(
		GatheringSkill.WOODCUTTING, "Redwood Tree", 90, ItemID.REDWOOD_LOGS, true, "Redwood_tree",
		ids(ObjectID.REDWOODTREE_L, ObjectID.REDWOODTREE_R),
		ids(), actions("Chop down"), terms("Redwood"), false, true, null
	),
	ROSEWOOD_TREE(
		GatheringSkill.WOODCUTTING, "Rosewood Tree", 92, ItemID.ROSEWOOD_LOGS, true, "Rosewood_tree",
		ids(ObjectID.ROSEWOOD_TREE, ObjectID.ROSEWOOD_TREE_FULLYGROWN),
		ids(), actions(), null, false, true, null
	),

	COPPER_ORE(
		GatheringSkill.MINING, "Copper Rocks", 1, ItemID.COPPER_ORE, false, "Copper_rocks",
		ids(ObjectID.COPPERROCK1, ObjectID.COPPERROCK2),
		ids(), null, null
	),
	TIN_ORE(
		GatheringSkill.MINING, "Tin Rocks", 1, ItemID.TIN_ORE, false, "Tin_rocks",
		ids(ObjectID.TINROCK1, ObjectID.TINROCK2),
		ids(), null, null
	),
	CLAY_ROCKS(
		GatheringSkill.MINING, "Clay & Soft Clay", 1, ItemID.SOFTCLAY, false, "Clay_rocks",
		ids(ObjectID.CLAYROCK1, ObjectID.CLAYROCK2, ObjectID.PRIF_MINE_SOFTCLAYROCK1),
		ids(), null, null
	),
	LIMESTONE(
		GatheringSkill.MINING, "Limestone Rocks", 10, ItemID.LIMESTONE, true, "Limestone_rock",
		ids(ObjectID.LIMESTONE_ROCK1, ObjectID.LIMESTONE_ROCK2, ObjectID.LIMESTONE_ROCK3),
		ids(), null, null
	),
	IRON_ORE(
		GatheringSkill.MINING, "Iron Rocks", 15, ItemID.IRON_ORE, false, "Iron_rocks",
		ids(ObjectID.IRONROCK1, ObjectID.IRONROCK2, ObjectID.PRIF_MINE_IRONROCK1),
		ids(), null, null
	),
	SILVER_ORE(
		GatheringSkill.MINING, "Silver Rocks", 20, ItemID.SILVER_ORE, false, "Silver_rocks",
		ids(ObjectID.SILVERROCK1, ObjectID.SILVERROCK2, ObjectID.PRIF_MINE_SILVERROCK1),
		ids(), null, null
	),
	LEAD_ORE(
		GatheringSkill.MINING, "Lead Rocks", 25, ItemID.LEAD_ORE, true, "Lead_rocks",
		ids(ObjectID.LEADROCK1),
		ids(), null, null
	),
	MOTHERLODE_MINE(
		GatheringSkill.MINING, "Motherlode Ore Veins", 30, ItemID.PAYDIRT, true, "Motherlode_Mine",
		ids(
			ObjectID.MOTHERLODE_ORE_SINGLE, ObjectID.MOTHERLODE_ORE_LEFT,
			ObjectID.MOTHERLODE_ORE_MIDDLE, ObjectID.MOTHERLODE_ORE_RIGHT
		),
		ids(), null, null
	),
	COAL(
		GatheringSkill.MINING, "Coal Rocks", 30, ItemID.COAL, false, "Coal_rocks",
		ids(ObjectID.COALROCK1, ObjectID.COALROCK2, ObjectID.PRIF_MINE_COALROCK1),
		ids(), null, null
	),
	SANDSTONE(
		GatheringSkill.MINING, "Sandstone Rocks", 35, ItemID.ENAKH_SANDSTONE_MEDIUM, true, "Sandstone_rocks",
		ids(ObjectID.ENAKH_SANDSTONE_ROCKS),
		ids(), null, null
	),
	DENSE_ESSENCE(
		GatheringSkill.MINING, "Dense Runestone", 38, ItemID.ARCEUUS_ESSENCE_BLOCK, true, "Dense_runestone",
		ids(ObjectID.ARCEUUS_RUNESTONE_BASE_1, ObjectID.ARCEUUS_RUNESTONE_BASE_2),
		ids(), null, null
	),
	GOLD_ORE(
		GatheringSkill.MINING, "Gold Rocks", 40, ItemID.GOLD_ORE, false, "Gold_rocks",
		ids(ObjectID.GOLDROCK1, ObjectID.GOLDROCK2, ObjectID.PRIF_MINE_GOLDROCK1),
		ids(), null, null
	),
	GEM_ROCKS(
		GatheringSkill.MINING, "Gem Rocks", 40, ItemID.UNCUT_RUBY, true, "Gem_rocks",
		ids(ObjectID.GEMROCK1, ObjectID.GEMROCK),
		ids(), null, null
	),
	CALCIFIED_ROCKS(
		GatheringSkill.MINING, "Calcified Rocks", 41, ItemID.CALCIFIED_DEPOSIT, true, "Calcified_rocks",
		ids(
			ObjectID.VARLAMORE_MINING_ROCK, ObjectID.VARLAMORE_MINING_ROCK02,
			ObjectID.VARLAMORE_MINING_ROCK03, ObjectID.VARLAMORE_MINING_ROCK04,
			ObjectID.VARLAMORE_MINING_SPECIAL_ROCK
		),
		ids(), null, null
	),
	GRANITE(
		GatheringSkill.MINING, "Granite Rocks", 45, ItemID.ENAKH_GRANITE_MEDIUM, true, "Granite_rocks",
		ids(ObjectID.ENAKH_GRANITE_ROCKS),
		ids(), null, null
	),
	RUBIUM(
		GatheringSkill.MINING, "Rubium Rocks", 48, ItemID.RUBIUM_SPLINTERS, true, "Rubium_rocks",
		ids(ObjectID.RUBIUMROCK1, ObjectID.RUBIUMDEPOSIT1),
		ids(), null, null
	),
	MITHRIL_ORE(
		GatheringSkill.MINING, "Mithril Rocks", 55, ItemID.MITHRIL_ORE, false, "Mithril_rocks",
		ids(ObjectID.MITHRILROCK1, ObjectID.MITHRILROCK2, ObjectID.PRIF_MINE_MITHRILROCK1),
		ids(), null, null
	),
	DAEYALT_ESSENCE(
		GatheringSkill.MINING, "Daeyalt Essence", 60, ItemID.DAEYALT_SHARD, true, "Daeyalt_essence",
		ids(ObjectID.DAEYALT_STONE_TOP_ACTIVE),
		ids(), null, null
	),
	ADAMANTITE_ORE(
		GatheringSkill.MINING, "Adamantite Rocks", 70, ItemID.ADAMANTITE_ORE, false, "Adamantite_rocks",
		ids(ObjectID.ADAMANTITEROCK1, ObjectID.ADAMANTITEROCK2, ObjectID.PRIF_MINE_ADAMANTITEROCK1),
		ids(), null, null
	),
	NICKEL_ORE(
		GatheringSkill.MINING, "Nickel Rocks", 74, ItemID.NICKEL_ORE, true, "Nickel_rocks",
		ids(ObjectID.NICKELROCK1),
		ids(), null, null
	),
	RUNITE_ORE(
		GatheringSkill.MINING, "Runite Rocks", 85, ItemID.RUNITE_ORE, false, "Runite_rocks",
		ids(ObjectID.RUNITEROCK1, ObjectID.RUNITEROCK2, ObjectID.PRIF_MINE_RUNITEROCK1),
		ids(), null, null
	),
	AMETHYST(
		GatheringSkill.MINING, "Amethyst Crystals", 92, ItemID.AMETHYST, true, "Amethyst_crystals",
		ids(ObjectID.AMETHYSTROCK1, ObjectID.AMETHYSTROCK2),
		ids(), null, null
	),

	SHRIMP_ANCHOVIES(
		GatheringSkill.FISHING, "Shrimp & Anchovies", 1, ItemID.RAW_SHRIMP, false, "Raw_shrimps",
		ids(), ids(FishingSpot.SHRIMP.getIds()), null, null
	),
	KARAMBWANJI(
		GatheringSkill.FISHING, "Karambwanji", 5, ItemID.TBWT_RAW_KARAMBWANJI, true, "Raw_karambwanji",
		ids(), ids(FishingSpot.KARAMBWANJI.getIds()), null, null
	),
	TROUT_SALMON(
		GatheringSkill.FISHING, "Trout & Salmon", 20, ItemID.RAW_SALMON, false, "Fly_fishing_rod",
		ids(), ids(FishingSpot.SALMON.getIds()), null, null
	),
	SLIMY_CAVE_EEL(
		GatheringSkill.FISHING, "Slimy & Cave Eels", 28, ItemID.MORT_SLIMEY_EEL, true, "Raw_slimy_eel",
		ids(), mergeIds(FishingSpot.SLIMY_EEL.getIds(), FishingSpot.CAVE_EEL.getIds()), null, null
	),
	SWORDFISH_TUNA(
		GatheringSkill.FISHING, "Tuna & Swordfish", 35, ItemID.RAW_SWORDFISH, false, "Raw_swordfish",
		ids(), ids(FishingSpot.LOBSTER.getIds()), null, null
	),
	LOBSTER(
		GatheringSkill.FISHING, "Lobsters", 40, ItemID.RAW_LOBSTER, false, "Raw_lobster",
		ids(), ids(FishingSpot.LOBSTER.getIds()), null, null
	),
	AERIAL_FISHING(
		GatheringSkill.FISHING, "Aerial Fishing", 43, ItemID.AERIAL_FISHING_BLUEGILL, true, "Aerial_fishing",
		ids(), ids(FishingSpot.COMMON_TENCH.getIds()), null, null
	),
	BARBARIAN_FISHING(
		GatheringSkill.FISHING, "Barbarian Fishing", 48, ItemID.BRUT_STURGEON, true, "Barbarian_Fishing",
		ids(), ids(FishingSpot.BARB_FISH.getIds()), null, null
	),
	LAVA_EEL(
		GatheringSkill.FISHING, "Lava Eels", 53, ItemID.LAVA_EEL, true, "Lava_eel",
		ids(), ids(FishingSpot.LAVA_EEL.getIds()), null, null
	),
	MONKFISH(
		GatheringSkill.FISHING, "Monkfish", 62, ItemID.RAW_MONKFISH, true, "Raw_monkfish",
		ids(), ids(FishingSpot.MONKFISH.getIds()), null, null
	),
	KARAMBWAN(
		GatheringSkill.FISHING, "Karambwan", 65, ItemID.TBWT_RAW_KARAMBWAN, true, "Raw_karambwan",
		ids(), ids(FishingSpot.KARAMBWAN.getIds()), null, null
	),
	SHARK(
		GatheringSkill.FISHING, "Sharks", 76, ItemID.RAW_SHARK, true, "Raw_shark",
		ids(), ids(FishingSpot.SHARK.getIds()), null, null
	),
	INFERNAL_EEL(
		GatheringSkill.FISHING, "Infernal Eels", 80, ItemID.INFERNAL_EEL, true, "Infernal_eel",
		ids(), ids(FishingSpot.INFERNAL_EEL.getIds()), null, null
	),
	MINNOW(
		GatheringSkill.FISHING, "Minnows", 82, ItemID.MINNOW, true, "Minnow",
		ids(), ids(FishingSpot.MINNOW.getIds()), null, null
	),
	ANGLERFISH(
		GatheringSkill.FISHING, "Anglerfish", 82, ItemID.RAW_ANGLERFISH, true, "Raw_anglerfish",
		ids(), ids(FishingSpot.ANGLERFISH.getIds()), null, null
	),
	DARK_CRAB(
		GatheringSkill.FISHING, "Dark Crabs", 85, ItemID.RAW_DARK_CRAB, true, "Raw_dark_crab",
		ids(), ids(FishingSpot.DARK_CRAB.getIds()), null, null
	),
	SACRED_EEL(
		GatheringSkill.FISHING, "Sacred Eels", 87, ItemID.SNAKEBOSS_EEL, true, "Sacred_eel",
		ids(), ids(FishingSpot.SACRED_EEL.getIds()), null, null
	),

	CRIMSON_SWIFT(
		GatheringSkill.HUNTER, "Crimson Swift", 1, ItemID.HUNTING_JUNGLE_FEATHER, true, "Crimson_swift",
		ids(), ids(NpcID.HUNTING_BIRD_JUNGLE), null, null
	),
	BIRDHOUSE_RUNS(
		GatheringSkill.HUNTER, "Birdhouse Spots", 5, ItemID.BIRDHOUSE_NORMAL, true, "Bird_house_trapping",
		ids(), ids(), actions("Build", "Interact", "Empty", "Investigate"), terms("Space", "Birdhouse"), false, true, null
	),
	COPPER_LONGTAIL(
		GatheringSkill.HUNTER, "Copper Longtail", 9, ItemID.HUNTING_WOODLAND_FEATHER, true, "Copper_longtail",
		ids(), ids(NpcID.HUNTING_BIRD_WOODLAND), null, null
	),
	TROPICAL_WAGTAIL(
		GatheringSkill.HUNTER, "Tropical Wagtail", 19, ItemID.HUNTING_STRIPY_BIRD_FEATHER, true, "Tropical_wagtail",
		ids(), ids(NpcID.MULTICOLOURED_BIRD), null, null
	),
	SWAMP_LIZARD(
		GatheringSkill.HUNTER, "Swamp Lizard", 29, ItemID.GREEN_SALAMANDER, true, "Swamp_lizard",
		ids(ObjectID.HUNTING_SAPLING_UP_SWAMP, ObjectID.HUNTING_SAPLING_UP_RESET_SWAMP), ids(NpcID.SALAMANDER_GREEN), null, null
	),
	SPINED_LARUPIA(
		GatheringSkill.HUNTER, "Spined Larupia", 31, ItemID.HUNTING_LARUPIA_MEAT, true, "Spined_larupia",
		ids(), ids(NpcID.HUNTING_JAGUAR), null, null
	),
	EMBERTAILED_JERBOA(
		GatheringSkill.HUNTER, "Embertailed Jerboa", 39, ItemID.HUNTGUIDE_JERBOA, true, "Embertailed_jerboa",
		ids(), ids(NpcID.VARLAMORE_HUNTERJERBOA01, NpcID.VARLAMORE_JERBOA), null, null
	),
	HORNED_GRAAHK(
		GatheringSkill.HUNTER, "Horned Graahk", 41, ItemID.HUNTING_GRAAHK_MEAT, true, "Horned_graahk",
		ids(), ids(NpcID.HUNTING_LEOPARD), null, null
	),
	FALCONRY_KEBBITS(
		GatheringSkill.HUNTER, "Falconry Kebbits", 43, ItemID.HUNTINGBEAST_SPEEDY2_MEAT, true, "Falconry",
		ids(), ids(NpcID.HUNTINGBEAST_SPEEDY, NpcID.HUNTINGBEAST_SILENT, NpcID.HUNTINGBEAST_SPEEDY2), null, null
	),
	ORANGE_SALAMANDER(
		GatheringSkill.HUNTER, "Orange Salamander", 47, ItemID.ORANGE_SALAMANDER, true, "Orange_salamander",
		ids(ObjectID.HUNTING_SAPLING_UP_ORANGE, ObjectID.HUNTING_SAPLING_UP_RESET_ORANGE), ids(NpcID.SALAMANDER_ORANGE), null, null
	),
	GREY_CHINCHOMPA(
		GatheringSkill.HUNTER, "Grey Chinchompa", 53, ItemID.CHINCHOMPA_CAPTURED, true, "Chinchompa",
		ids(), ids(NpcID.HUNTING_CHINCHOMPA), null, null
	),
	SABRE_TOOTHED_KYATT(
		GatheringSkill.HUNTER, "Sabre-toothed Kyatt", 55, ItemID.HUNTING_KYATT_MEAT, true, "Sabre-toothed_kyatt",
		ids(), ids(NpcID.HUNTING_SNOW_TIGER), null, null
	),
	PYRE_FOX(
		GatheringSkill.HUNTER, "Pyre Fox", 57, ItemID.HUNTGUIDE_FENNECFOX, true, "Pyre_fox",
		ids(ObjectID.HUNTING_DEADFALL_BOULDER), ids(NpcID.VARLAMORE_HUNTERFOX01, NpcID.VARLAMORE_FENNECFOX), null, null
	),
	RED_SALAMANDER(
		GatheringSkill.HUNTER, "Red Salamander", 59, ItemID.RED_SALAMANDER, true, "Red_salamander",
		ids(ObjectID.HUNTING_SAPLING_UP_RED, ObjectID.HUNTING_SAPLING_UP_RESET_RED), ids(NpcID.SALAMANDER_RED), null, null
	),
	MANIACAL_MONKEY(
		GatheringSkill.HUNTER, "Maniacal Monkeys", 60, ItemID.BALLISTA_ROPE, true, "Maniacal_monkey_(Hunter)",
		ids(ObjectID.HUNTING_DEADFALL_BOULDER), ids(NpcID.HUNTING_MONKEY), null, null
	),
	RED_CHINCHOMPA(
		GatheringSkill.HUNTER, "Red Chinchompa", 63, ItemID.CHINCHOMPA_BIG_CAPTURED, true, "Carnivorous_chinchompa",
		ids(), ids(NpcID.HUNTING_CHINCHOMPA_BIG, NpcID.HUNTER_GUILD_CHINCHOMPA), null, null
	),
	SUNLIGHT_MOTH(
		GatheringSkill.HUNTER, "Sunlight Moth", 65, ItemID.BUTTERFLY_JAR_SUNMOTH, true, "Sunlight_moth",
		ids(), ids(NpcID.MOTH_SUNLIGHT), null, null
	),
	BLACK_SALAMANDER(
		GatheringSkill.HUNTER, "Black Salamander", 67, ItemID.BLACK_SALAMANDER, true, "Black_salamander",
		ids(ObjectID.HUNTING_SAPLING_UP_BLACK, ObjectID.HUNTING_SAPLING_UP_RESET_BLACK), ids(NpcID.SALAMANDER_BLACK), null, null
	),
	SUNLIGHT_ANTELOPE(
		GatheringSkill.HUNTER, "Sunlight Antelope", 72, ItemID.SUNLIGHT_ANTLER, true, "Sunlight_antelope",
		ids(), ids(NpcID.SUNLIGHT_ANTELOPE), null, null
	),
	BLACK_CHINCHOMPA(
		GatheringSkill.HUNTER, "Black Chinchompa", 73, ItemID.CHINCHOMPA_BLACK, true, "Black_chinchompa",
		ids(), ids(NpcID.HUNTING_CHINCHOMPA_BLACK), null, null
	),
	MOONLIGHT_MOTH(
		GatheringSkill.HUNTER, "Moonlight Moth", 75, ItemID.BUTTERFLY_JAR_MOONMOTH, true, "Moonlight_moth",
		ids(), ids(NpcID.MOTH_MOONLIGHT), null, null
	),
	TECU_SALAMANDER(
		GatheringSkill.HUNTER, "Tecu Salamander", 79, ItemID.MOUNTAIN_SALAMANDER, true, "Tecu_salamander",
		ids(ObjectID.HUNTING_SAPLING_UP_MOUNTAIN, ObjectID.HUNTING_SAPLING_UP_RESET_MOUNTAIN), ids(NpcID.SALAMANDER_MOUNTAIN), null, null
	),
	HERBIBOAR(
		GatheringSkill.HUNTER, "Herbiboar", 80, ItemID.HERBIBOARPET, true, "Herbiboar",
		ids(), ids(NpcID.FOSSIL_HERBIBOAR_VISIBLE, NpcID.FOSSIL_HERBIBOAR_ANIM_VISIBLE), null, null
	),
	MOONLIGHT_ANTELOPE(
		GatheringSkill.HUNTER, "Moonlight Antelope", 91, ItemID.MOONLIGHT_ANTLER, true, "Moonlight_antelope",
		ids(), ids(NpcID.MOONLIGHT_ANTELOPE), null, null
	),

	BAKERY_STALL(
		GatheringSkill.THIEVING, "Bakery / Cake Stall", 5, ItemID.CAKE, true, "Baker%27s_stall",
		ids(ObjectID.CAKETHIEFSTALL, ObjectID.DWARF_MARKET_BAKERY), ids(), "Steal-from", null
	),
	TEA_STALL(
		GatheringSkill.THIEVING, "Tea Stall", 5, ItemID.CUP_OF_TEA, true, "Tea_stall",
		ids(ObjectID.TEA_STALL), ids(), "Steal-from", null
	),
	SILK_STALL(
		GatheringSkill.THIEVING, "Silk Stall", 20, ItemID.SILK, true, "Silk_stall",
		ids(ObjectID.SILKTHIEFSTALL, ObjectID.SHAYZIEN_SILK_STALL), ids(), "Steal-from", null
	),
	FRUIT_STALL(
		GatheringSkill.THIEVING, "Fruit Stall", 25, ItemID.MACRO_TRIFFIDFRUIT, true, "Fruit_Stall",
		ids(ObjectID.HOS_FRUIT_STALL, ObjectID.HOS_FRUIT_STALL_01, ObjectID.HOS_FRUIT_STALL_02), ids(), "Steal-from", null
	),
	MASTER_FARMER(
		GatheringSkill.THIEVING, "Master Farmers", 38, ItemID.RANARR_SEED, true, "Master_Farmer",
		ids(),
		ids(
			NpcID.MASTER_FARMER_1, NpcID.MASTER_FARMER_2, NpcID.MARTIN_THE_MASTER_FARMER,
			NpcID.MASTER_FARMER_1_F, NpcID.MASTER_FARMER_2_F,
			NpcID.VARLAMORE_MASTER_FARMER_M_1, NpcID.VARLAMORE_MASTER_FARMER_M_2,
			NpcID.VARLAMORE_MASTER_FARMER_F_1, NpcID.VARLAMORE_MASTER_FARMER_F_2
		),
		null, null
	),
	WEALTHY_CITIZEN(
		GatheringSkill.THIEVING, "Wealthy Citizens", 50, ItemID.VARLAMORE_THIEVING_HOUSE_KEY, true, "Wealthy_citizen",
		ids(),
		ids(
			NpcID.VARLAMORE_WEALTHY_CITIZEN_A, NpcID.VARLAMORE_WEALTHY_CITIZEN_B,
			NpcID.VARLAMORE_WEALTHY_CITIZEN_C, NpcID.VARLAMORE_WEALTHY_CITIZEN_D
		),
		null, null
	),
	ARDOUGNE_KNIGHT(
		GatheringSkill.THIEVING, "Knights of Ardougne", 55, ItemID.COINS_10000, true, "Knight_of_Ardougne",
		ids(), ids(NpcID.KNIGHT_OF_ARDOUGNE, NpcID.KNIGHT_OF_ARDOUGNE2), null, null
	),
	GEM_STALL(
		GatheringSkill.THIEVING, "Gem Stall", 75, ItemID.UNCUT_DIAMOND, true, "Gem_stall",
		ids(ObjectID.GEMTHIEFSTALL, ObjectID.DWARF_MARKET_GEMS), ids(), "Steal-from", null
	),
	VYRES(
		GatheringSkill.THIEVING, "Vyres (Blood Shard)", 82, ItemID.BLOOD_SHARD, true, "Vyre",
		ids(),
		ids(
			NpcID.CANINELLE_DRAYNAR, NpcID.VALENTINA_DIAEMUS, NpcID.NAKASA_JOVKAI,
			NpcID.CRIMSONETTE_VAN_MARR, NpcID.PIPISTRELLE_DRAYNAR, NpcID.LADY_SHADUM
		),
		null, "Pickpocket"
	),
	PRIF_ELVES(
		GatheringSkill.THIEVING, "Prifddinas Elves", 85, ItemID.PRIF_TELEPORT_CRYSTAL, true, "Elf_(Prifddinas)",
		ids(), ids(NpcID.GWENITH_ELF_6), null, "Pickpocket"
	),

	ROOFTOP_COURSES(
		GatheringSkill.AGILITY, "Rooftop Courses", 10, ItemID.GRACE, true, "Rooftop_Agility_Courses",
		ids(), ids(), actions("Climb", "Climb-up", "Climb-on", "Climb-down", "Climb-over", "Squeeze-through", "Walk-across", "Swing-on", "Jump", "Leap", "Cross", "Balance", "Vault"), null, false, false, null
	),
	SPECIALTY_COURSES(
		GatheringSkill.AGILITY, "Specialty & Guild Courses", 1, ItemID.GRACEFUL_HOOD, true, "Agility_training",
		ids(), ids(), actions("Climb", "Climb-up", "Climb-on", "Climb-down", "Climb-over", "Squeeze-through", "Walk-across", "Swing-on", "Jump", "Leap", "Cross", "Balance", "Vault"), null, false, false, null
	),
	HALLOWED_SEPULCHRE(
		GatheringSkill.AGILITY, "Hallowed Sepulchre", 52, ItemID.HALLOWED_MARK, true, "Hallowed_Sepulchre",
		ids(ObjectID.SEPULCHRE_OW_ENTRANCE), ids(), actions("Enter", "Climb-down"), terms("Stairs", "Sepulchre"), false, false, null
	),

	F2P_ALTARS(
		GatheringSkill.RUNECRAFT, "F2P Runecraft Altars", 1, ItemID.AIRRUNE, false, "Runecraft",
		ids(
			ObjectID.AIR_ALTAR, ObjectID.AIRTEMPLE_RUINED,
			ObjectID.MIND_ALTAR, ObjectID.MINDTEMPLE_RUINED,
			ObjectID.WATER_ALTAR, ObjectID.WATERTEMPLE_RUINED,
			ObjectID.EARTH_ALTAR, ObjectID.EARTHTEMPLE_RUINED,
			ObjectID.FIRE_ALTAR, ObjectID.FIRETEMPLE_RUINED,
			ObjectID.BODY_ALTAR, ObjectID.BODYTEMPLE_RUINED
		),
		ids(), "Craft-rune", null
	),
	MEMBERS_ALTARS(
		GatheringSkill.RUNECRAFT, "Members Altars", 27, ItemID.NATURERUNE, true, "Runecraft",
		ids(
			ObjectID.COSMIC_ALTAR, ObjectID.COSMICTEMPLE_RUINED,
			ObjectID.CHAOS_ALTAR, ObjectID.CHAOSTEMPLE_RUINED,
			ObjectID.ASTRAL_ALTAR,
			ObjectID.NATURE_ALTAR, ObjectID.NATURETEMPLE_RUINED,
			ObjectID.LAW_ALTAR, ObjectID.LAWTEMPLE_RUINED,
			ObjectID.DEATH_ALTAR, ObjectID.DEATHTEMPLE_RUINED,
			ObjectID.WRATH_ALTAR, ObjectID.WRATHTEMPLE_RUINED
		),
		ids(), "Craft-rune", null
	),
	OURANIA_AND_GOTR(
		GatheringSkill.RUNECRAFT, "GOTR & Ourania (ZMI)", 1, ItemID.ABYSSAL_PEARL, true, "Guardians_of_the_Rift",
		ids(
			ObjectID.GOTR_PORTAL_AIR, ObjectID.GOTR_PORTAL_WATER,
			ObjectID.GOTR_PORTAL_EARTH, ObjectID.GOTR_PORTAL_FIRE,
			ObjectID.GOTR_PORTAL_MIND, ObjectID.GOTR_PORTAL_CHAOS,
			ObjectID.GOTR_PORTAL_DEATH, ObjectID.GOTR_PORTAL_BLOOD,
			ObjectID.GOTR_PORTAL_BODY, ObjectID.GOTR_PORTAL_COSMIC,
			ObjectID.GOTR_PORTAL_NATURE, ObjectID.GOTR_PORTAL_LAW,
			ObjectID.RC_ZMI_DUNGEON_CRACKED_CENTER_ALTAR
		),
		ids(), "Craft-rune", null
	),
	BLOOD_AND_SOUL(
		GatheringSkill.RUNECRAFT, "Blood & Soul Altars", 77, ItemID.BLOODRUNE, true, "Blood_altar",
		ids(ObjectID.ARCHEUS_ALTAR_BLOOD, ObjectID.ARCHEUS_ALTAR_SOUL, ObjectID.BLOOD_ALTAR, ObjectID.BLOODTEMPLE_RUINED),
		ids(), actions("Bind", "Craft-rune"), null, false, false, null
	),

	FURNACE(
		GatheringSkill.STATIONS, "Furnaces", 1, ItemID.GOLD_BAR, false, "Furnace",
		ids(
			ObjectID.FURNACE, ObjectID.FURNACE2, ObjectID.VARROCK_DIARY_FURNACE,
			ObjectID.IZNOT_CLAY_FORGE, ObjectID.PRIF_FURNACE, ObjectID.CAM_TORUM_FURNACE
		),
		ids(), "Smelt", null
	),
	ANVIL(
		GatheringSkill.STATIONS, "Anvils", 1, ItemID.RUNITE_BAR, false, "Anvil",
		ids(ObjectID.ANVIL, ObjectID.CAM_TORUM_ANVIL),
		ids(), "Smith", null
	),
	COOKING_RANGE(
		GatheringSkill.STATIONS, "Cooking Ranges & Fires", 1, ItemID.SHARK, false, "Range",
		ids(
			ObjectID.RANGE, ObjectID.COOKSQUESTRANGE,
			ObjectID.HOS_COOKING_RANGE, ObjectID.HOS_COOKING_RANGE_02,
			ObjectID.DS2_GUILD_COOKING_RANGE, ObjectID.IZNOT_CLAY_RANGE,
			ObjectID.FIRE, ObjectID.FIRE_COOK
		),
		ids(), "Cook", null
	),
	SPINNING_WHEEL(
		GatheringSkill.STATIONS, "Spinning Wheels", 1, ItemID.BOW_STRING, false, "Spinning_wheel",
		ids(
			ObjectID.SPINNINGWHEEL, ObjectID.IZNOT_SPINNING_WHEEL,
			ObjectID.KR_SPINNINGWHEEL, ObjectID.ELF_VILLAGE_SPINNING_WHEEL
		),
		ids(), "Spin", null
	);

	private final GatheringSkill skill;
	private final String displayName;
	private final int requiredLevel;
	private final int iconItemId;
	private final boolean membersOnly;
	private final String wikiSlug;
	private final Set<Integer> objectIds;
	private final Set<Integer> npcIds;
	private final Set<String> objectActions;
	private final Set<String> objectNameTerms;
	private final boolean requireActionMatch;
	private final boolean dynamicMultiLoc;
	@Nullable
	private final String npcAction;

	ResourceType(
		GatheringSkill skill,
		String displayName,
		int requiredLevel,
		int iconItemId,
		boolean membersOnly,
		String wikiSlug,
		Set<Integer> objectIds,
		Set<Integer> npcIds,
		@Nullable String objectAction,
		@Nullable String npcAction)
	{
		this(
			skill,
			displayName,
			requiredLevel,
			iconItemId,
			membersOnly,
			wikiSlug,
			objectIds,
			npcIds,
			objectAction != null ? Collections.singleton(objectAction) : Collections.emptySet(),
			Collections.emptySet(),
			false,
			false,
			npcAction
		);
	}

	ResourceType(
		GatheringSkill skill,
		String displayName,
		int requiredLevel,
		int iconItemId,
		boolean membersOnly,
		String wikiSlug,
		Set<Integer> objectIds,
		Set<Integer> npcIds,
		Set<String> objectActions,
		@Nullable Set<String> objectNameTerms,
		boolean requireActionMatch,
		boolean dynamicMultiLoc,
		@Nullable String npcAction)
	{
		this.skill = skill;
		this.displayName = displayName;
		this.requiredLevel = requiredLevel;
		this.iconItemId = iconItemId;
		this.membersOnly = membersOnly;
		this.wikiSlug = wikiSlug;
		this.objectIds = objectIds;
		this.npcIds = npcIds;
		this.objectActions = objectActions != null ? objectActions : Collections.emptySet();
		this.objectNameTerms = objectNameTerms != null ? objectNameTerms : Collections.emptySet();
		this.requireActionMatch = requireActionMatch;
		this.dynamicMultiLoc = dynamicMultiLoc;
		this.npcAction = npcAction;
	}

	private static Set<String> actions(String... values)
	{
		if (values == null || values.length == 0)
		{
			return Collections.emptySet();
		}
		Set<String> set = new HashSet<>(values.length * 2);
		for (String v : values)
		{
			if (v != null && !v.isEmpty())
			{
				set.add(v.toLowerCase(Locale.ROOT));
			}
		}
		return Collections.unmodifiableSet(set);
	}

	private static Set<String> terms(String... values)
	{
		return actions(values);
	}

	private static Set<Integer> ids(int... values)
	{
		if (values == null || values.length == 0)
		{
			return Collections.emptySet();
		}
		Set<Integer> set = new HashSet<>(values.length * 2);
		for (int v : values)
		{
			set.add(v);
		}
		return Collections.unmodifiableSet(set);
	}

	private static Set<Integer> mergeIds(int[] a, int[] b)
	{
		Set<Integer> set = new HashSet<>((a.length + b.length) * 2);
		for (int v : a)
		{
			set.add(v);
		}
		for (int v : b)
		{
			set.add(v);
		}
		return Collections.unmodifiableSet(set);
	}

	public boolean matchesObjectId(int objectId)
	{
		return objectIds.contains(objectId);
	}

	public boolean matchesNpcId(int npcId)
	{
		return npcIds.contains(npcId);
	}

	public boolean matchesObjectActionAndName(@Nullable String[] actions, @Nullable String objectName)
	{
		if (objectActions.isEmpty() || actions == null)
		{
			return false;
		}
		boolean actionMatched = false;
		for (String action : actions)
		{
			if (action != null && objectActions.contains(action.toLowerCase(Locale.ROOT)))
			{
				actionMatched = true;
				break;
			}
		}
		if (!actionMatched)
		{
			return false;
		}
		if (objectNameTerms.isEmpty())
		{
			return true;
		}
		if (objectName == null)
		{
			return false;
		}
		String lowerName = objectName.toLowerCase(Locale.ROOT);
		for (String term : objectNameTerms)
		{
			if (lowerName.contains(term))
			{
				return true;
			}
		}
		return false;
	}

	public boolean hasHighlightMatcher()
	{
		return !objectIds.isEmpty() || !npcIds.isEmpty() || !objectActions.isEmpty() || npcAction != null;
	}

	public String getWikiUrl()
	{
		return "https://oldschool.runescape.wiki/w/" + wikiSlug;
	}

	public static ResourceType[] forSkill(GatheringSkill skill)
	{
		return Arrays.stream(values())
			.filter(r -> r.skill == skill)
			.toArray(ResourceType[]::new);
	}
}
