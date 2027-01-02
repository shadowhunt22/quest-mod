//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22;

import java.util.List;

import dev.shadowhunter22.attachment.ModDataAttachmentTypes;
import dev.shadowhunter22.network.ModServerPacketListener;
import dev.shadowhunter22.quest.Quest;
import dev.shadowhunter22.quest.QuestContext;
import dev.shadowhunter22.quest.Story;
import dev.shadowhunter22.quest.predicate.QuestPredicateType;
import dev.shadowhunter22.registry.ModRegistries;
import dev.shadowhunter22.server.commands.PartyCommand;
import dev.shadowhunter22.server.commands.QuestCommand;
import dev.shadowhunter22.sounds.ModSounds;
import dev.shadowhunter22.world.block.ModBlocks;
import dev.shadowhunter22.world.entity.type.ModEntityTypes;
import dev.shadowhunter22.world.item.ModItems;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.BlockEvents;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class QuestMod implements ModInitializer {
	public static final String MOD_ID = "quest-mod";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModRegistries.initialize();
		QuestPredicateType.initialize();
		ModEntityTypes.initialize();
		ModSounds.initialize();
		ModItems.initialize();
		ModServerPacketListener.register();
		ModBlocks.register();
		ModDataAttachmentTypes.initialize();

		CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> {
					PartyCommand.register(dispatcher);
					QuestCommand.register(dispatcher);
		});

		// TODO: MOVE EVENTS TO THEIR OWN PACKAGE

		ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((level, entity, killedEntity, damageSource) -> {
			Story story = getSavedStoryData(level.getServer());

			story.evaluateCurrentQuest(new QuestContext(level, story, entity, killedEntity));
		});

		BlockEvents.USE_ITEM_ON.register((stack, state, level, pos, player, interactionHand, blockHitResult) -> {
			if (level.isClientSide() || interactionHand != InteractionHand.MAIN_HAND) {
				return null;
			}

			if (stack.isEmpty()) {
				return null;
			}

			MinecraftServer server = level.getServer();

			if (server == null) {
				return null;
			}

			Story story = getSavedStoryData(server);
			Quest quest = story.getCurrentQuest();

			if (quest != null) {
				boolean itemBlockMatch = quest.getCompletionCondition().onItemUse(story, stack, state);

				if (itemBlockMatch) {
					if (!player.isCreative()) {
						stack.shrink(1);
					}

					story.incrementCurrentQuestProgress();
					story.evaluateCurrentQuest(new QuestContext((ServerLevel) level, story, player, null));

					return InteractionResult.SUCCESS_SERVER;
				}
			}

			return null;
		});

		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			for (ServerPlayer player : level.players()) {
				int dashTicks = player.getAttachedOrElse(ModDataAttachmentTypes.PLAYER_SWORD_DASHING_TICKS, 0);

				if (player.onGround() && dashTicks > 0) {
					player.setAttached(ModDataAttachmentTypes.PLAYER_SWORD_DASHING_TICKS, 0);

					continue;
				}

				if (dashTicks > 0) {
					player.fallDistance = 0.0f;

					AABB hitBox = player.getBoundingBox().inflate(0.5);

					List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, hitBox, entity -> entity != player && entity.isAlive());

					for (LivingEntity entity : entities) {
						entity.hurtServer(level, player.damageSources().playerAttack(player), 4.5f);

						Vec3 knockback = player.getDeltaMovement().normalize().scale(0.38);
						entity.push(knockback.x, 0.13, knockback.z);
					}

					player.setAttached(ModDataAttachmentTypes.PLAYER_SWORD_DASHING_TICKS, dashTicks - 1);
				}
			}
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
