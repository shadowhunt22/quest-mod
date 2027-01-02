//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.item;

import dev.shadowhunter22.QuestMod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public class ModItemIds {
	public static final ResourceKey<Item> ORB = create("orb");
	public static final ResourceKey<Item> TRANSLATOR = create("translator");
	public static final ResourceKey<Item> CHARM_OF_THE_FALLEN = create("charm_of_the_fallen");
	public static final ResourceKey<Item> BLADE_OF_THE_LIVING = create("blade_of_the_living");

	private static ResourceKey<Item> create(final String name) {
		return ResourceKey.create(Registries.ITEM, QuestMod.id(name));
	}
}
