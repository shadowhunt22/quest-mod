//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22;

import dev.shadowhunter22.quest.QuestContext;
import dev.shadowhunter22.quest.Story;
import dev.shadowhunter22.quest.predicate.QuestPredicateType;
import dev.shadowhunter22.registry.ModRegistries;
import dev.shadowhunter22.server.commands.PartyCommand;
import dev.shadowhunter22.server.commands.QuestCommand;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.event.player.PlayerPickItemEvents;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class QuestMod implements ModInitializer {
	public static final String MOD_ID = "quest-mod";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModRegistries.initialize();
		QuestPredicateType.initialize();

		CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> {
					PartyCommand.register(dispatcher);
					QuestCommand.register(dispatcher);
		});

		ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((level, entity, killedEntity, damageSource) -> {
			Story story = getSavedStoryData(level.getServer());

			story.evaluateCurrentQuest(new QuestContext(level, story, entity, killedEntity));
		});

		LOGGER.info("Successfully loaded {}!", MOD_ID);
	}

	// move somewhere else later

	public static Story getSavedStoryData(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(Story.TYPE);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
