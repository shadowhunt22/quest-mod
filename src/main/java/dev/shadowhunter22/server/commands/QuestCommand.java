//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.server.commands;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.quest.Quest;
import dev.shadowhunter22.quest.QuestLookup;
import dev.shadowhunter22.quest.Story;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;

public class QuestCommand {
	public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(
				Commands.literal("quest")
						.then(Commands.literal("start").executes(QuestCommand::startQuestCommand))
		);
	}

	private static int startQuestCommand(final CommandContext<CommandSourceStack> context) {
		MinecraftServer server = context.getSource().getServer();
		Level level = context.getSource().getLevel();

		Story story = QuestMod.getSavedStoryData(server);

		if (story.getPartyMembers().isEmpty()) {
			context.getSource().sendFailure(Component.literal("Failed to start quest: party is empty!"));

			return 0;
		}

		Quest quest = QuestLookup.lookup(level.registryAccess(), Quest.CREATURE_OF_THE_LIGHT);

		if (quest == null) {
			context.getSource().sendFailure(Component.literal("Couldn't find the 'Dungeon' quest"));

			return 0;
		}

		story.setCurrentQuest(quest);

		return Command.SINGLE_SUCCESS;
	}
}
