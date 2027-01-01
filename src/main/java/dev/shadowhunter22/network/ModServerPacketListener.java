//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.network;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.network.c2s.InteractionWithInteractableEntityC2SPayload;
import dev.shadowhunter22.network.c2s.RequestPartyMemberInformationC2SPayload;
import dev.shadowhunter22.network.c2s.TellQuestGuideReadyC2SPayload;
import dev.shadowhunter22.network.s2c.QuestInteractionS2CPayload;
import dev.shadowhunter22.network.s2c.SyncQuestScreenS2CPayload;
import dev.shadowhunter22.quest.QuestContext;
import dev.shadowhunter22.quest.QuestInteraction;
import dev.shadowhunter22.quest.QuestLookup;
import dev.shadowhunter22.quest.Story;
import dev.shadowhunter22.world.entity.InteractableEntity;
import dev.shadowhunter22.world.entity.QuestGuideVillager;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

public class ModServerPacketListener {
	public static void register() {
		registerClientBound();
		registerServerBound();

		listener();
	}

	private static void registerClientBound() {
		PayloadTypeRegistry.clientboundPlay().register(QuestInteractionS2CPayload.TYPE, QuestInteractionS2CPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(SyncQuestScreenS2CPayload.TYPE, SyncQuestScreenS2CPayload.CODEC);
	}

	private static void registerServerBound() {
		PayloadTypeRegistry.serverboundPlay().register(InteractionWithInteractableEntityC2SPayload.TYPE, InteractionWithInteractableEntityC2SPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(RequestPartyMemberInformationC2SPayload.TYPE, RequestPartyMemberInformationC2SPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(TellQuestGuideReadyC2SPayload.TYPE, TellQuestGuideReadyC2SPayload.CODEC);
	}

	private static void listener() {
		ServerPlayNetworking.registerGlobalReceiver(InteractionWithInteractableEntityC2SPayload.TYPE, (payload, context) -> {
			Entity entity = context.player().level().getEntity(payload.interactableEntityId());

			if (entity instanceof InteractableEntity interactable) {
				interactable.startInteraction(context.player());

				if (payload.isStarting()) {
					Story story = QuestMod.getSavedStoryData(context.server());

					// Quest quest = story.getCurrentQuest();
					//
					// if (quest == null) {
					// 	return;
					// }

					QuestInteraction interaction = QuestLookup.lookupInteraction(context.server().registryAccess(), entity);

					if (interaction == null) {
						return;
					}

					QuestInteraction.Entry entry = interaction.resolve(
							new QuestContext(context.player().level(), story, context.player(), null)
					);

					if (entry != null) {
						context.responseSender().sendPacket(
								new QuestInteractionS2CPayload(entity.getUUID(), entry)
						);
					}
				} else {
					interactable.endInteraction(context.player());
				}
			}
		});

		ServerPlayNetworking.registerGlobalReceiver(RequestPartyMemberInformationC2SPayload.TYPE, (payload, context) -> {
			ServerLevel level = context.player().level();

			Entity entity = level.getEntity(payload.entityId());

			if (entity instanceof QuestGuideVillager villager) {
				villager.syncPlayersInteractionScreen();
			}
		});

		ServerPlayNetworking.registerGlobalReceiver(TellQuestGuideReadyC2SPayload.TYPE, (payload, context) -> {
			ServerLevel level = context.player().level();

			Entity entity = level.getEntity(payload.entityId());

			if (entity instanceof QuestGuideVillager villager) {
				villager.addReadyPlayer(payload.playerId());
			}
		});
	}
}
