//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.server.commands;

import java.util.List;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.party.PartyMember;
import dev.shadowhunter22.quest.Story;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

public class PartyCommand {
	public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(
				Commands.literal("party")
						.then(Commands.literal("form").executes(PartyCommand::formPartyCommand))
						.then(Commands.literal("leave").executes(PartyCommand::leavePartyCommand))
						.then(Commands.literal("disband").executes(PartyCommand::disbandPartyCommand))
						.then(Commands.literal("add")
							.then(Commands.argument("target", EntityArgument.player())
								.executes(PartyCommand::addToPartyCommand)
							)
						)
						.then(Commands.literal("remove")
								.then(Commands.argument("target", EntityArgument.player())
										.executes(PartyCommand::removeFromPartyCommand)
								)
						)
						.then(Commands.literal("list").executes(PartyCommand::listPartyMembers))
		);
	}

	private static int formPartyCommand(CommandContext<CommandSourceStack> context) {
		MinecraftServer server = context.getSource().getServer();
		Player executingPlayer = context.getSource().getPlayer();

		if (executingPlayer == null) {
			context.getSource().sendFailure(Component.literal("Failed to form the quest party."));

			return 0;
		}

		Story story = QuestMod.getSavedStoryData(server);

		if (story.hasPartyMember(executingPlayer)) {
			context.getSource().sendFailure(Component.literal("You are already in the quest party!"));

			return 0;
		}

		story.addPartyMember(executingPlayer);

		context.getSource().sendSystemMessage(Component.literal("Successfully formed the party!"));

		return Command.SINGLE_SUCCESS;
	}

	private static int addToPartyCommand(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		MinecraftServer server = context.getSource().getServer();
		Player targetPlayer = EntityArgument.getPlayer(context, "target");

		Story story = QuestMod.getSavedStoryData(server);

		if (story.hasPartyMember(targetPlayer)) {
			context.getSource().sendFailure(Component.literal(String.format("%s is already in the quest party!", targetPlayer.getGameProfile().name())));

			return 0;
		}

		story.addPartyMember(targetPlayer);

		if (story.getPartyMembers().size() == 1) {
			context.getSource().sendSystemMessage(Component.literal("Successfully formed the party!"));
		} else {
			context.getSource().sendSystemMessage(Component.literal(String.format("Successfully added %s to the party!", targetPlayer.getGameProfile().name())));
		}


		return Command.SINGLE_SUCCESS;
	}

	private static int removeFromPartyCommand(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		MinecraftServer server = context.getSource().getServer();
		Player targetPlayer = EntityArgument.getPlayer(context, "target");

		Story story = QuestMod.getSavedStoryData(server);

		if (!story.hasPartyMember(targetPlayer)) {
			context.getSource().sendFailure(Component.literal(String.format("%s is not in the quest party!", targetPlayer.getGameProfile().name())));

			return 0;
		}

		story.removePartyMember(targetPlayer);

		context.getSource().sendSystemMessage(Component.literal(String.format("Successfully removed %s from the party!", targetPlayer.getGameProfile().name())));

		return Command.SINGLE_SUCCESS;
	}

	private static int leavePartyCommand(CommandContext<CommandSourceStack> context) {
		MinecraftServer server = context.getSource().getServer();
		Player executingPlayer = context.getSource().getPlayer();

		if (executingPlayer == null) {
			context.getSource().sendFailure(Component.literal("Failed to leave the quest party."));

			return 0;
		}

		Story story = QuestMod.getSavedStoryData(server);

		if (!story.hasPartyMember(executingPlayer)) {
			context.getSource().sendFailure(Component.literal("You are not in a quest party!"));

			return 0;
		}

		boolean removed = story.removePartyMember(executingPlayer);

		if (!removed) {
			context.getSource().sendFailure(Component.literal("Failed to leave the quest party."));

			return 0;
		}

		context.getSource().sendSystemMessage(Component.literal("Successfully left the quest party!"));

		return Command.SINGLE_SUCCESS;
	}

	private static int disbandPartyCommand(CommandContext<CommandSourceStack> context) {
		MinecraftServer server = context.getSource().getServer();
		Player executingPlayer = context.getSource().getPlayer();

		if (executingPlayer == null) {
			context.getSource().sendFailure(Component.literal("Failed to leave the quest party."));

			return 0;
		}

		Story story = QuestMod.getSavedStoryData(server);
		List<PartyMember> members = story.getPartyMembers();

		if (members.isEmpty()) {
			context.getSource().sendFailure(Component.literal("There are no members in the quest party!"));

			return 0;
		}

		story.disbandParty();

		context.getSource().sendSystemMessage(Component.literal("Successfully disbanded the quest party!"));

		return Command.SINGLE_SUCCESS;
	}

	private static int listPartyMembers(CommandContext<CommandSourceStack> context) {
		MinecraftServer server = context.getSource().getServer();
		Player executingPlayer = context.getSource().getPlayer();

		if (executingPlayer == null) {
			context.getSource().sendFailure(Component.literal("Failed to list members of the quest party."));

			return 0;
		}

		Story story = QuestMod.getSavedStoryData(server);

		if (!story.hasPartyMember(executingPlayer)) {
			context.getSource().sendFailure(Component.literal("You need to join the quest party first!"));

			return 0;
		}

		List<PartyMember> members = QuestMod.getSavedStoryData(server).getPartyMembers();

		StringBuilder message = new StringBuilder("Party Members: ");

		for (PartyMember member : members) {
			String appender = ", ";

			if (members.getLast() == member) {
				appender = "";
			}

			message.append(member.name()).append(appender);
		}

		context.getSource().sendSystemMessage(
				Component.literal(
						String.valueOf(message)
				)
		);

		return Command.SINGLE_SUCCESS;
	}
}
