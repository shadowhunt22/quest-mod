//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client;

import dev.shadowhunter22.client.light.LightManager;
import dev.shadowhunter22.client.renderer.entity.CreatureOfTheLightRenderer;
import dev.shadowhunter22.client.renderer.entity.OrbRenderer;
import dev.shadowhunter22.client.renderer.level.InteractionKeyRenderer;
import dev.shadowhunter22.world.entity.type.ModEntityTypes;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;

public class QuestModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		LightManager.initialize();
		InteractionKeyRenderer.initialize();

		ModEntityModelLayers.registerModelLayers();

		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.ORB, OrbRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntityTypes.CREATURE_OF_THE_LIGHT, CreatureOfTheLightRenderer::new);
	}
}