//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.block;

import dev.shadowhunter22.QuestMod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ModBlockIds {
	public static final ResourceKey<Block> PEDESTAL = create("pedestal");

	private static ResourceKey<Block> create(final String name) {
		return ResourceKey.create(Registries.BLOCK, QuestMod.id(name));
	}
}
