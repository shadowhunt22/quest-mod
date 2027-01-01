//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.item;

import dev.shadowhunter22.QuestMod;

import net.minecraft.core.registries.Registries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class ModBlockItemIds {
	public static final BlockItemId PEDESTAL = create("pedestal");

	private static BlockItemId create(final Identifier blockId, final Identifier itemId) {
		return new BlockItemId(ResourceKey.create(Registries.BLOCK, blockId), ResourceKey.create(Registries.ITEM, itemId));
	}

	private static BlockItemId create(final String name) {
		Identifier id = QuestMod.id(name);

		return create(id, id);
	}
}
