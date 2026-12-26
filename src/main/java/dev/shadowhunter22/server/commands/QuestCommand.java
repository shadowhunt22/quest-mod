//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.server.commands;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

public class QuestCommand {
	public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(
				Commands.literal("quest")
						.then(Commands.literal("start").executes(QuestCommand::startQuestCommand))
		);
	}

	private static int startQuestCommand(final CommandContext<CommandSourceStack> context) {
		// TODO: IMPLEMENT QUESTS AND START IT!

		return Command.SINGLE_SUCCESS;
	}
}
