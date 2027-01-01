//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.entity.type;

import dev.shadowhunter22.QuestMod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;

public class ModEntityTypeIds {
	public static final ResourceKey<EntityType<?>> ORB = create("orb");
	public static final ResourceKey<EntityType<?>> CREATURE_OF_THE_LIGHT = create("creature_of_the_light");
	public static final ResourceKey<EntityType<?>> QUEST_GUIDE_VILLAGER = create("quest_guide_villager");

	private static ResourceKey<EntityType<?>> create(final String name) {
		return ResourceKey.create(Registries.ENTITY_TYPE, QuestMod.id(name));
	}
}
