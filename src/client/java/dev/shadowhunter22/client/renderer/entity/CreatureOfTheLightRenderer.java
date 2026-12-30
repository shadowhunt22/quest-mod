//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client.renderer.entity;

import dev.shadowhunter22.QuestMod;
import dev.shadowhunter22.world.entity.CreatureOfTheLight;

import net.minecraft.client.model.animal.allay.AllayModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.AllayRenderState;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.allay.Allay;

public class CreatureOfTheLightRenderer extends MobRenderer<CreatureOfTheLight, AllayRenderState, AllayModel> {
    private static final Identifier ALLAY_TEXTURE = QuestMod.id("textures/entity/creature_of_the_light/creature_of_the_light.png");

    public CreatureOfTheLightRenderer(final EntityRendererProvider.Context context) {
        super(context, new AllayModel(context.bakeLayer(ModelLayers.ALLAY)), 0.4F);
    }

    public Identifier getTextureLocation(final AllayRenderState state) {
        return ALLAY_TEXTURE;
    }

    public AllayRenderState createRenderState() {
        return new AllayRenderState();
    }

    protected int getBlockLightLevel(final CreatureOfTheLight entity, final BlockPos blockPos) {
		return 15;
	}
}
