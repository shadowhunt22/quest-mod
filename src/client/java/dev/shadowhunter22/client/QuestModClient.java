//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client;

import dev.shadowhunter22.client.gui.screen.DialogueInteractionScreen;
import dev.shadowhunter22.client.gui.screen.StoryStartScreen;
import dev.shadowhunter22.client.light.LightManager;
import dev.shadowhunter22.client.renderer.block.PedestalBlockEntityRenderer;
import dev.shadowhunter22.client.renderer.entity.CreatureOfTheLightRenderer;
import dev.shadowhunter22.client.renderer.entity.OrbRenderer;
import dev.shadowhunter22.client.renderer.entity.QuestGuideVillagerRenderer;
import dev.shadowhunter22.client.renderer.level.InteractionKeyRenderer;
import dev.shadowhunter22.network.s2c.QuestInteractionS2CPayload;
import dev.shadowhunter22.network.s2c.SyncQuestScreenS2CPayload;
import dev.shadowhunter22.world.block.entity.ModBlockEntityTypes;
import dev.shadowhunter22.world.entity.type.ModEntityTypes;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.WritableRegistry;

public class QuestModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		LightManager.initialize();
		InteractionKeyRenderer.initialize();

		ModEntityModelLayers.registerModelLayers();

		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.ORB, OrbRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.CREATURE_OF_THE_LIGHT, CreatureOfTheLightRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.QUEST_GUIDE_VILLAGER, QuestGuideVillagerRenderer::new);

		BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, ModBlockEntityTypes.PEDESTAL_BLOCK_ENTITY, PedestalBlockEntityRenderer::new);

		ClientPlayNetworking.registerGlobalReceiver(QuestInteractionS2CPayload.TYPE, (payload, context) -> {
			context.client().gui.setScreen(new DialogueInteractionScreen(context.client().level.getEntity(payload.entityId()), payload.interaction()));
		});

		ClientPlayNetworking.registerGlobalReceiver(SyncQuestScreenS2CPayload.TYPE, (payload, context) -> {
			if (context.client().gui.screen() instanceof StoryStartScreen screen) {
				if (screen.getEntityId().equals(payload.entityId()) && payload.close()) {
					context.client().gui.setScreen(null);
				} else {
					screen.updateScreen(payload.members(), payload.secondsUntilClose());
				}
			}
		});
	}
}