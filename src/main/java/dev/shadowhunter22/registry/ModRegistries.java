//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.registry;

import dev.shadowhunter22.quest.Quest;
import dev.shadowhunter22.quest.QuestInteraction;

import net.fabricmc.fabric.api.event.registry.DynamicRegistries;

public class ModRegistries {
	public static void initialize() {
		DynamicRegistries.registerSynced(ModRegistryKeys.QUESTS, Quest.CODEC);
		DynamicRegistries.register(ModRegistryKeys.INTERACTIONS, QuestInteraction.CODEC);
	}
}
