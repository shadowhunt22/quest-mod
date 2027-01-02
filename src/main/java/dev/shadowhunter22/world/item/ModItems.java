//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.item;

import java.util.function.BiFunction;
import java.util.function.Function;

import dev.shadowhunter22.world.block.ModBlocks;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemId;
import net.minecraft.references.ItemIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.block.Block;

public class ModItems {
	public static final Item ORB = register(
			ModItemIds.ORB,
			OrbItem::new
	);

	public static final Item TRANSLATOR = register(
			ModItemIds.TRANSLATOR,
			Item::new
	);

	public static final Item CHARM_OF_THE_FALLEN = register(
			ModItemIds.CHARM_OF_THE_FALLEN,
			CharmOfTheFallenItem::new
	);

	public static final Item PEDESTAL = registerBlock(
			ModBlockItemIds.PEDESTAL,
			ModBlocks.PEDESTAL
	);

	public static final ToolMaterial LIGHT_BLADE = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1327, 12.0f, 3.5f, 15, ItemTags.DIAMOND_TOOL_MATERIALS);

	public static final Item BLADE_OF_THE_LIVING = register(
			ModItemIds.BLADE_OF_THE_LIVING, BladeOfTheLivingItem::new, new Item.Properties().sword(LIGHT_BLADE, 3.0F, -1.5f)
	);

	public static void initialize() {
	}

	private static Item register(ResourceKey<Item> key, Function<Item.Properties, Item> itemFactory) {
		return register(key, itemFactory, new Item.Properties());
	}

	private static Item register(ResourceKey<Item> key, Function<Item.Properties, Item> itemFactory, Item.Properties settings) {
		Item item = itemFactory.apply(settings.setId(key));

		Registry.register(BuiltInRegistries.ITEM, key, item);

		return item;
	}

	private static Item registerBlock(final BlockItemId id, final Block block) {
		return registerBlock(id, block, BlockItem::new, new Item.Properties());
	}

	private static Item registerBlock(
			final BlockItemId id, final Block block, final BiFunction<Block, Item.Properties, Item> itemFactory, final Item.Properties properties
	) {
		return register(id.item(), p -> itemFactory.apply(block, p), properties.useBlockDescriptionPrefix().requiredFeatures(block.requiredFeatures()));
	}
}
