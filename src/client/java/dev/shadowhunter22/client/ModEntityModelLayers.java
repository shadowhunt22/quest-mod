//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.client.model.OrbModel;

import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

import net.minecraft.client.model.geom.ModelLayerLocation;

public class ModEntityModelLayers {
	public static final ModelLayerLocation ORB = createMain("orb");

	private static ModelLayerLocation createMain(String name) {
		return new ModelLayerLocation(QuestMod.id(name), "main");
	}

	public static void registerModelLayers() {
		ModelLayerRegistry.registerModelLayer(ModEntityModelLayers.ORB, OrbModel::getTexturedModelData);
	}
}
