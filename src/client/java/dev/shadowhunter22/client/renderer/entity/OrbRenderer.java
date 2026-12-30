//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client.renderer.entity;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.client.ModEntityModelLayers;
import dev.shadowhunter22.client.model.OrbModel;
import dev.shadowhunter22.client.renderer.entity.state.OrbRenderState;
import dev.shadowhunter22.world.entity.Orb;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.Identifier;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

public class OrbRenderer extends LivingEntityRenderer<Orb, OrbRenderState, OrbModel<OrbRenderState>> {
	private static final Identifier[] TEXTURES = new Identifier[] {
			QuestMod.id("textures/entity/orb/orb.png"),
			QuestMod.id("textures/entity/orb/orb_damaged_1.png"),
			QuestMod.id("textures/entity/orb/orb_damaged_2.png"),
			QuestMod.id("textures/entity/orb/orb_damaged_3.png")
	};

	public OrbRenderer(EntityRendererProvider.Context context) {
		super(context, new OrbModel<>(context.bakeLayer(ModEntityModelLayers.ORB)), 0.25f);
	}

	@Override
	public void extractRenderState(Orb entity, OrbRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);

		state.setHealth(entity.getHealth());
		state.setMaxHealth(entity.getMaxHealth());
		state.hasRedOverlay = false;
		state.deathOpacityTime = state.deathTime;
		state.deathTime = 0;
	}

	@Override
	protected boolean shouldShowName(Orb entity, double distanceToCameraSq) {
		return false;
	}

	@Override
	protected void setupRotations(OrbRenderState state, PoseStack poseStack, float bodyRot, float entityScale) {
		super.setupRotations(state, poseStack, bodyRot, entityScale);

		float angle = (state.ageInTicks + 1.0f) * 0.02f;
		poseStack.rotate(Axis.YP, angle);
	}

	@Override
	public Identifier getTextureLocation(OrbRenderState state) {
		float health = state.health / state.maxHealth;

		if (health > 0.75f) {
			return TEXTURES[0];
		} else if (health > 0.5f) {
			return TEXTURES[1];
		} else if (health > 0.25f) {
			return TEXTURES[2];
		}

		return TEXTURES[3];
	}

	@Override
	protected int getModelTint(OrbRenderState state) {
		float deathTime = state.deathOpacityTime / 40.0f;

		int a = 255;

		if (deathTime != 0) {
			a = (int) (255 - deathTime * 255);
		}

		int r = 255;
		int g = 255;
		int b = 255;

		return a << 24 | r << 16 | g << 8 | b;
	}

	@Override
	public OrbRenderState createRenderState() {
		return new OrbRenderState();
	}
}
