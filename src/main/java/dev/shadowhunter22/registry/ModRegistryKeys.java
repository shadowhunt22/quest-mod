//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.registry;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.quest.Quest;
import dev.shadowhunter22.quest.QuestInteraction;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class ModRegistryKeys {
	public static final ResourceKey<Registry<Quest>> QUESTS = createKey(QuestMod.id("quests"));
	public static final ResourceKey<Registry<QuestInteraction>> INTERACTIONS = createKey(QuestMod.id("interactions"));

	private static <T> ResourceKey<Registry<T>> createKey(Identifier id) {
		return ResourceKey.createRegistryKey(id);
	}
}
