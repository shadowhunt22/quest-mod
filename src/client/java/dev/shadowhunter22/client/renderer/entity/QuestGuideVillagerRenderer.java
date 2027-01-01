//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client.renderer.entity;

import dev.shadowhunter22.client.model.QuestGuideVillagerModel;
import dev.shadowhunter22.client.renderer.entity.state.QuestGuideVillagerRendererState;
import dev.shadowhunter22.world.entity.QuestGuideVillager;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.Identifier;

import com.mojang.blaze3d.vertex.PoseStack;

public class QuestGuideVillagerRenderer extends LivingEntityRenderer<QuestGuideVillager, QuestGuideVillagerRendererState, QuestGuideVillagerModel> {
	private static final Identifier VILLAGER_BASE_LOCATION = Identifier.withDefaultNamespace("textures/entity/villager/villager.png");

	public QuestGuideVillagerRenderer(EntityRendererProvider.Context context) {
		super(context, new QuestGuideVillagerModel(context.bakeLayer(ModelLayers.VILLAGER)), 0.5F);
	}

	@Override
	protected void setupRotations(QuestGuideVillagerRendererState state, PoseStack poseStack, float bodyRot, float entityScale) {
		super.setupRotations(state, poseStack, bodyRot, entityScale);

		this.model.setupAnim(state);
	}

	@Override
	protected boolean shouldShowName(QuestGuideVillager entity, double distanceToCameraSq) {
		return false;
	}

	@Override
	public Identifier getTextureLocation(QuestGuideVillagerRendererState state) {
		return VILLAGER_BASE_LOCATION;
	}

	@Override
	public QuestGuideVillagerRendererState createRenderState() {
		return new QuestGuideVillagerRendererState();
	}
}
