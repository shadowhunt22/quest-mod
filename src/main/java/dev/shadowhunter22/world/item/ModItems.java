//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.item;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public class ModItems {
	public static final Item ORB = register(
			ModItemIds.ORB,
			OrbItem::new
	);

	public static final Item TRANSLATOR = register(
			ModItemIds.TRANSLATOR,
			FolkloreItem::new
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
}
