//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.quest;

import dev.shadowhunter22.registry.ModRegistryKeys;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public final class QuestLookup {
	public static @Nullable Quest lookup(RegistryAccess registryAccess, Identifier id) {
		if (id == null) {
			return null;
		}

		return registryAccess.lookupOrThrow(ModRegistryKeys.QUESTS)
				.get(id)
				.map(Holder.Reference::value)
            	.orElse(null);
	}

	public static @Nullable QuestInteraction lookupInteraction(RegistryAccess registryAccess, Identifier id) {
		if (id == null) {
			return null;
		}

		return registryAccess.lookupOrThrow(ModRegistryKeys.INTERACTIONS)
				.get(id)
				.map(Holder.Reference::value)
				.orElse(null);
	}

	public static @Nullable QuestInteraction lookupInteraction(RegistryAccess registryAccess, @NonNull Entity entity) {
		return registryAccess.lookupOrThrow(ModRegistryKeys.INTERACTIONS)
				.stream()
				.filter(quest -> quest.entityId().equals(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())))
				.findFirst()
				.orElse(null);
	}

	public static Identifier lookupId(RegistryAccess registryAccess, Quest quest) {
		Identifier id = registryAccess.lookupOrThrow(ModRegistryKeys.QUESTS)
				.getKey(quest);

		return id == null ? Quest.NONE : id;
	}
}
