//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client.mixin;

import dev.shadowhunter22.client.renderer.level.InteractionKeyRenderer;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Inject(
			method = "close",
			at = @At("TAIL")
	)
	private void onClose(CallbackInfo ci) {
		InteractionKeyRenderer.close();
	}
}
