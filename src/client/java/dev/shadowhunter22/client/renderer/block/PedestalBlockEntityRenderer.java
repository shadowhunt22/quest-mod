//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client.renderer.block;

import dev.shadowhunter22.client.renderer.block.state.PedestalBlockEntityRenderState;
import dev.shadowhunter22.world.block.entity.PedestalBlockEntity;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import org.jspecify.annotations.Nullable;

public class PedestalBlockEntityRenderer implements BlockEntityRenderer<PedestalBlockEntity, PedestalBlockEntityRenderState> {
	private final ItemModelResolver itemModelResolver;

	public PedestalBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	@Override
	public PedestalBlockEntityRenderState createRenderState() {
		return new PedestalBlockEntityRenderState();
	}

	@Override
	public void extractRenderState(PedestalBlockEntity blockEntity, PedestalBlockEntityRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

		state.spin = Mth.lerp(partialTicks, blockEntity.oldSpin, blockEntity.currentSpin);

		ItemStackRenderState itemState = new ItemStackRenderState();

		this.itemModelResolver
				.updateForTopItem(itemState, blockEntity.getItem().getDefaultInstance(), ItemDisplayContext.FIXED, blockEntity.getLevel(), null, 0);

		state.itemState = itemState;
	}

	@Override
	public void submit(PedestalBlockEntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		ItemStackRenderState itemState = state.itemState;

		poseStack.pushPose();

		poseStack.translate(0.5f, 1.25f, 0.5f);
		poseStack.rotateDegrees(Axis.YP, state.spin);
		poseStack.scale(0.375F, 0.375F, 0.375F);

		itemState.submit(poseStack, submitNodeCollector, 15728880, OverlayTexture.NO_OVERLAY, 0);

		poseStack.popPose();
	}
}
