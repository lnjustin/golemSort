package lnjustin.golemsort;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.registry.tag.TagKey;

import java.util.List;
import java.util.Set;

public final class ItemCategoryMatcher {
	private static final List<Set<Item>> FOCUSED_ITEM_GROUPS = List.of(
		Set.of(
			Items.ENCHANTED_BOOK
		),
		Set.of(
			Items.GLASS_BOTTLE,
			Items.POTION,
			Items.SPLASH_POTION,
			Items.LINGERING_POTION,
			Items.OMINOUS_BOTTLE,
			Items.DRAGON_BREATH,
			Items.BREWING_STAND
		),
		Set.of(
			Items.FIRE_CHARGE,
			Items.WIND_CHARGE
		),
		Set.of(
			Items.BLAZE_ROD,
			Items.BREEZE_ROD,
			Items.END_ROD
		),
		Set.of(
			Items.ANCIENT_DEBRIS,
			Items.NETHERITE_SCRAP
		),
		Set.of(
			Items.AMETHYST_SHARD,
			Items.AMETHYST_BLOCK,
			Items.BUDDING_AMETHYST,
			Items.SMALL_AMETHYST_BUD,
			Items.MEDIUM_AMETHYST_BUD,
			Items.LARGE_AMETHYST_BUD,
			Items.AMETHYST_CLUSTER
		),
		Set.of(
			Items.ECHO_SHARD
		),
		Set.of(
			Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE,
			Items.SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE,
			Items.DUNE_ARMOR_TRIM_SMITHING_TEMPLATE,
			Items.COAST_ARMOR_TRIM_SMITHING_TEMPLATE,
			Items.WILD_ARMOR_TRIM_SMITHING_TEMPLATE,
			Items.WARD_ARMOR_TRIM_SMITHING_TEMPLATE,
			Items.EYE_ARMOR_TRIM_SMITHING_TEMPLATE,
			Items.VEX_ARMOR_TRIM_SMITHING_TEMPLATE,
			Items.TIDE_ARMOR_TRIM_SMITHING_TEMPLATE,
			Items.SNOUT_ARMOR_TRIM_SMITHING_TEMPLATE,
			Items.RIB_ARMOR_TRIM_SMITHING_TEMPLATE,
			Items.SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE,
			Items.WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE,
			Items.SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE,
			Items.SILENCE_ARMOR_TRIM_SMITHING_TEMPLATE,
			Items.RAISER_ARMOR_TRIM_SMITHING_TEMPLATE,
			Items.HOST_ARMOR_TRIM_SMITHING_TEMPLATE,
			Items.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE,
			Items.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE
		)
	);
	private static final List<TagKey<Item>> CATEGORY_PRIORITY = List.of(
		ConventionalItemTags.ORES,
		ConventionalItemTags.RAW_MATERIALS,
		ConventionalItemTags.INGOTS,
		ConventionalItemTags.NUGGETS,
		ConventionalItemTags.GEMS,
		ConventionalItemTags.DUSTS,
		ConventionalItemTags.STORAGE_BLOCKS,
		ItemTags.LOGS,
		ItemTags.PLANKS,
		ConventionalItemTags.NATURAL_WOODS,
		ConventionalItemTags.STRIPPED_LOGS,
		ConventionalItemTags.STRIPPED_WOODS,
		ConventionalItemTags.FOODS,
		ConventionalItemTags.DRINKS,
		ConventionalItemTags.TOOLS,
		ItemTags.WEAPON_ENCHANTABLE,
		ConventionalItemTags.ARMORS,
		ConventionalItemTags.DYES,
		ConventionalItemTags.FLOWERS,
		ConventionalItemTags.SEEDS,
		ConventionalItemTags.CROPS,
		ItemTags.SAPLINGS,
		ItemTags.LEAVES,
		ItemTags.WOOL,
		ConventionalItemTags.CONCRETES,
		ConventionalItemTags.CONCRETE_POWDERS,
		ConventionalItemTags.GLAZED_TERRACOTTAS,
		ConventionalItemTags.SANDS,
		ConventionalItemTags.GLASS_BLOCKS,
		ConventionalItemTags.GLASS_PANES,
		ConventionalItemTags.SHULKER_BOXES
	);
	private static final List<Set<Item>> ITEM_GROUPS = List.of(
		Set.of(
			Items.GRASS_BLOCK,
			Items.DIRT,
			Items.COARSE_DIRT,
			Items.ROOTED_DIRT,
			Items.MUD,
			Items.CLAY,
			Items.GRAVEL,
			Items.SAND,
			Items.RED_SAND,
			Items.SANDSTONE,
			Items.RED_SANDSTONE,
			Items.STONE,
			Items.COBBLESTONE,
			Items.GRANITE,
			Items.DIORITE,
			Items.ANDESITE,
			Items.DEEPSLATE,
			Items.COBBLED_DEEPSLATE,
			Items.TUFF,
			Items.CALCITE,
			Items.DRIPSTONE_BLOCK,
			Items.POINTED_DRIPSTONE,
			Items.MOSS_BLOCK,
			Items.MOSSY_COBBLESTONE,
			Items.AZALEA,
			Items.FLOWERING_AZALEA,
			Items.VINE,
			Items.BROWN_MUSHROOM,
			Items.RED_MUSHROOM
		),
		Set.of(
			Items.WATER_BUCKET,
			Items.KELP,
			Items.DRIED_KELP,
			Items.DRIED_KELP_BLOCK,
			Items.SEAGRASS,
			Items.SEA_PICKLE,
			Items.PRISMARINE,
			Items.PRISMARINE_BRICKS,
			Items.DARK_PRISMARINE,
			Items.PRISMARINE_SHARD,
			Items.PRISMARINE_CRYSTALS,
			Items.HEART_OF_THE_SEA,
			Items.NAUTILUS_SHELL,
			Items.COD,
			Items.SALMON,
			Items.TROPICAL_FISH,
			Items.PUFFERFISH,
			Items.INK_SAC,
			Items.TURTLE_EGG,
			Items.TURTLE_SCUTE,
			Items.TURTLE_HELMET,
			Items.TUBE_CORAL,
			Items.BRAIN_CORAL,
			Items.BUBBLE_CORAL,
			Items.FIRE_CORAL,
			Items.HORN_CORAL,
			Items.TUBE_CORAL_BLOCK,
			Items.BRAIN_CORAL_BLOCK,
			Items.BUBBLE_CORAL_BLOCK,
			Items.FIRE_CORAL_BLOCK,
			Items.HORN_CORAL_BLOCK,
			Items.TUBE_CORAL_FAN,
			Items.BRAIN_CORAL_FAN,
			Items.BUBBLE_CORAL_FAN,
			Items.FIRE_CORAL_FAN,
			Items.HORN_CORAL_FAN
		),
		Set.of(
			Items.NETHERRACK,
			Items.CRIMSON_NYLIUM,
			Items.WARPED_NYLIUM,
			Items.SOUL_SAND,
			Items.SOUL_SOIL,
			Items.BASALT,
			Items.POLISHED_BASALT,
			Items.SMOOTH_BASALT,
			Items.BLACKSTONE,
			Items.GILDED_BLACKSTONE,
			Items.POLISHED_BLACKSTONE,
			Items.NETHER_QUARTZ_ORE,
			Items.NETHER_GOLD_ORE,
			Items.QUARTZ,
			Items.QUARTZ_BLOCK,
			Items.GLOWSTONE,
			Items.GLOWSTONE_DUST,
			Items.MAGMA_BLOCK,
			Items.MAGMA_CREAM,
			Items.NETHER_WART,
			Items.NETHER_WART_BLOCK,
			Items.NETHER_BRICK,
			Items.NETHER_BRICKS,
			Items.RED_NETHER_BRICKS,
			Items.CRIMSON_STEM,
			Items.WARPED_STEM,
			Items.CRIMSON_FUNGUS,
			Items.WARPED_FUNGUS,
			Items.NETHER_SPROUTS,
			Items.SHROOMLIGHT,
			Items.BLAZE_ROD,
			Items.BLAZE_POWDER,
			Items.GHAST_TEAR,
			Items.WITHER_SKELETON_SKULL
		),
		Set.of(
			Items.END_STONE,
			Items.END_STONE_BRICKS,
			Items.CHORUS_FRUIT,
			Items.POPPED_CHORUS_FRUIT,
			Items.CHORUS_PLANT,
			Items.CHORUS_FLOWER,
			Items.PURPUR_BLOCK,
			Items.PURPUR_PILLAR,
			Items.PURPUR_STAIRS,
			Items.PURPUR_SLAB,
			Items.END_ROD,
			Items.ENDER_PEARL,
			Items.ENDER_EYE,
			Items.DRAGON_BREATH,
			Items.SHULKER_SHELL
		)
	);

	private ItemCategoryMatcher() {
	}

	public static boolean matches(ItemStack frameStack, ItemStack carriedStack) {
		return matchType(frameStack, carriedStack) != MatchType.NONE;
	}

	public static MatchType matchType(ItemStack frameStack, ItemStack carriedStack) {
		if (frameStack.isEmpty() || carriedStack.isEmpty()) {
			return MatchType.NONE;
		}

		MatchType focusedMatchType = matchFocusedCategories(frameStack, carriedStack);
		if (focusedMatchType != null) {
			return focusedMatchType;
		}

		for (TagKey<Item> category : CATEGORY_PRIORITY) {
			if (frameStack.isIn(category)) {
				return carriedStack.isIn(category) ? MatchType.NORMAL : MatchType.NONE;
			}
		}

		for (Set<Item> group : ITEM_GROUPS) {
			if (group.contains(frameStack.getItem())) {
				return group.contains(carriedStack.getItem()) ? MatchType.LOCATION : MatchType.NONE;
			}
		}

		return MatchType.NONE;
	}

	private static MatchType matchFocusedCategories(ItemStack frameStack, ItemStack carriedStack) {
		MatchType rangedWeaponMatchType = matchRangedWeaponFamily(frameStack, carriedStack);
		if (rangedWeaponMatchType != null) {
			return rangedWeaponMatchType;
		}

		MatchType potionMatchType = matchPotionFamily(frameStack, carriedStack);
		if (potionMatchType != null) {
			return potionMatchType;
		}

		MatchType glassMatchType = matchGlassFamily(frameStack, carriedStack);
		if (glassMatchType != null) {
			return glassMatchType;
		}

		MatchType weaponMatchType = matchWeaponFamily(frameStack, carriedStack);
		if (weaponMatchType != null) {
			return weaponMatchType;
		}

		MatchType toolMatchType = matchToolFamily(frameStack, carriedStack);
		if (toolMatchType != null) {
			return toolMatchType;
		}

		MatchType projectileMatchType = matchProjectileFamily(frameStack, carriedStack);
		if (projectileMatchType != null) {
			return projectileMatchType;
		}

		MatchType vehicleMatchType = matchVehicleFamily(frameStack, carriedStack);
		if (vehicleMatchType != null) {
			return vehicleMatchType;
		}

		MatchType illuminanceMatchType = matchIlluminanceFamily(frameStack, carriedStack);
		if (illuminanceMatchType != null) {
			return illuminanceMatchType;
		}

		return matchItemGroup(FOCUSED_ITEM_GROUPS, frameStack, carriedStack, MatchType.FOCUSED);
	}

	private static MatchType matchGlassFamily(ItemStack frameStack, ItemStack carriedStack) {
		if (!isGlassFamily(frameStack)) {
			return null;
		}

		return isGlassFamily(carriedStack) ? MatchType.FOCUSED : MatchType.NONE;
	}

	private static boolean isGlassFamily(ItemStack stack) {
		return stack.isIn(ConventionalItemTags.GLASS_BLOCKS)
			|| stack.isIn(ConventionalItemTags.GLASS_PANES)
			|| stack.isOf(Items.GLASS_BOTTLE);
	}

	private static MatchType matchPotionFamily(ItemStack frameStack, ItemStack carriedStack) {
		if (!isPotionFamily(frameStack)) {
			return null;
		}

		return isPotionFamily(carriedStack) ? MatchType.FOCUSED : MatchType.NONE;
	}

	public static boolean isPotionFamily(ItemStack stack) {
		return stack.isOf(Items.GLASS_BOTTLE)
			|| stack.isOf(Items.POTION)
			|| stack.isOf(Items.SPLASH_POTION)
			|| stack.isOf(Items.LINGERING_POTION)
			|| stack.isOf(Items.OMINOUS_BOTTLE)
			|| stack.isOf(Items.DRAGON_BREATH)
			|| stack.isOf(Items.BREWING_STAND);
	}

	private static MatchType matchRangedWeaponFamily(ItemStack frameStack, ItemStack carriedStack) {
		if (!isRangedWeaponFamily(frameStack)) {
			return null;
		}

		return isRangedWeaponFamily(carriedStack) ? MatchType.FOCUSED : MatchType.NONE;
	}

	private static boolean isRangedWeaponFamily(ItemStack stack) {
		return stack.isOf(Items.BOW)
			|| stack.isOf(Items.CROSSBOW)
			|| stack.isIn(ItemTags.ARROWS)
			|| stack.isOf(Items.FIREWORK_ROCKET);
	}

	private static MatchType matchWeaponFamily(ItemStack frameStack, ItemStack carriedStack) {
		if (!isWeaponFamily(frameStack)) {
			return null;
		}

		return isWeaponFamily(carriedStack) ? MatchType.FOCUSED : MatchType.NONE;
	}

	private static boolean isWeaponFamily(ItemStack stack) {
		return stack.isIn(ItemTags.SWORDS)
			|| stack.isIn(ItemTags.AXES)
			|| stack.isIn(ItemTags.SPEARS)
			|| stack.isOf(Items.TRIDENT)
			|| stack.isOf(Items.MACE)
			|| stack.isOf(Items.SHIELD);
	}

	private static MatchType matchToolFamily(ItemStack frameStack, ItemStack carriedStack) {
		if (!isToolFamily(frameStack)) {
			return null;
		}

		return isToolFamily(carriedStack) ? MatchType.FOCUSED : MatchType.NONE;
	}

	private static boolean isToolFamily(ItemStack stack) {
		return stack.isIn(ItemTags.PICKAXES)
			|| stack.isIn(ItemTags.HOES)
			|| stack.isIn(ItemTags.SHOVELS)
			|| stack.isOf(Items.FISHING_ROD)
			|| stack.isOf(Items.SHEARS)
			|| stack.isOf(Items.BRUSH)
			|| stack.isOf(Items.FLINT_AND_STEEL)
			|| stack.isOf(Items.CARROT_ON_A_STICK)
			|| stack.isOf(Items.WARPED_FUNGUS_ON_A_STICK);
	}

	private static MatchType matchProjectileFamily(ItemStack frameStack, ItemStack carriedStack) {
		if (!isProjectileFamily(frameStack)) {
			return null;
		}

		return isProjectileFamily(carriedStack) ? MatchType.FOCUSED : MatchType.NONE;
	}

	private static boolean isProjectileFamily(ItemStack stack) {
		return stack.isOf(Items.SNOWBALL)
			|| stack.isOf(Items.EGG)
			|| stack.isOf(Items.BLUE_EGG)
			|| stack.isOf(Items.BROWN_EGG)
			|| stack.isOf(Items.ENDER_PEARL)
			|| stack.isOf(Items.EXPERIENCE_BOTTLE);
	}

	private static MatchType matchVehicleFamily(ItemStack frameStack, ItemStack carriedStack) {
		if (!isVehicleFamily(frameStack)) {
			return null;
		}

		return isVehicleFamily(carriedStack) ? MatchType.FOCUSED : MatchType.NONE;
	}

	private static boolean isVehicleFamily(ItemStack stack) {
		return stack.isIn(ItemTags.BOATS)
			|| stack.isIn(ItemTags.CHEST_BOATS)
			|| stack.isIn(ItemTags.RAILS)
			|| stack.isIn(ItemTags.HARNESSES)
			|| stack.isOf(Items.MINECART)
			|| stack.isOf(Items.CHEST_MINECART)
			|| stack.isOf(Items.FURNACE_MINECART)
			|| stack.isOf(Items.TNT_MINECART)
			|| stack.isOf(Items.HOPPER_MINECART)
			|| stack.isOf(Items.COMMAND_BLOCK_MINECART)
			|| stack.isOf(Items.SADDLE);
	}

	private static MatchType matchIlluminanceFamily(ItemStack frameStack, ItemStack carriedStack) {
		if (!isIlluminanceFamily(frameStack)) {
			return null;
		}

		return isIlluminanceFamily(carriedStack) ? MatchType.FOCUSED : MatchType.NONE;
	}

	private static boolean isIlluminanceFamily(ItemStack stack) {
		return stack.isIn(ItemTags.CANDLES)
			|| stack.isIn(ItemTags.LANTERNS)
			|| stack.isOf(Items.TORCH)
			|| stack.isOf(Items.SOUL_TORCH)
			|| stack.isOf(Items.COPPER_TORCH)
			|| stack.isOf(Items.REDSTONE_TORCH)
			|| stack.isOf(Items.GLOWSTONE)
			|| stack.isOf(Items.GLOWSTONE_DUST)
			|| stack.isOf(Items.SHROOMLIGHT)
			|| stack.isOf(Items.SEA_LANTERN)
			|| stack.isOf(Items.JACK_O_LANTERN)
			|| stack.isOf(Items.REDSTONE_LAMP)
			|| stack.isOf(Items.COPPER_BULB)
			|| stack.isOf(Items.EXPOSED_COPPER_BULB)
			|| stack.isOf(Items.WEATHERED_COPPER_BULB)
			|| stack.isOf(Items.OXIDIZED_COPPER_BULB)
			|| stack.isOf(Items.WAXED_COPPER_BULB)
			|| stack.isOf(Items.WAXED_EXPOSED_COPPER_BULB)
			|| stack.isOf(Items.WAXED_WEATHERED_COPPER_BULB)
			|| stack.isOf(Items.WAXED_OXIDIZED_COPPER_BULB)
			|| stack.isOf(Items.OCHRE_FROGLIGHT)
			|| stack.isOf(Items.VERDANT_FROGLIGHT)
			|| stack.isOf(Items.PEARLESCENT_FROGLIGHT);
	}

	private static MatchType matchItemGroup(List<Set<Item>> itemGroups, ItemStack frameStack, ItemStack carriedStack, MatchType matchedType) {
		for (Set<Item> group : itemGroups) {
			if (group.contains(frameStack.getItem())) {
				return group.contains(carriedStack.getItem()) ? matchedType : MatchType.NONE;
			}
		}

		return null;
	}

	public enum MatchType {
		NONE,
		FOCUSED,
		NORMAL,
		LOCATION
	}
}
