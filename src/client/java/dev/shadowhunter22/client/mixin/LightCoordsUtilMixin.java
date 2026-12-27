//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client.mixin;

import dev.shadowhunter22.client.light.LightManager;

import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;

@Mixin(LightCoordsUtil.class)
public class LightCoordsUtilMixin {
	@ModifyReturnValue(
			method = "getLightCoords(Lnet/minecraft/util/LightCoordsUtil$BrightnessGetter;Lnet/minecraft/world/level/BlockAndLightGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I",
			at = @At("RETURN")
	)
	private static int modify(int original, @Local(argsOnly = true, name = "pos") BlockPos pos) {
		int vanillaLight = LightCoordsUtil.smoothBlock(original);
		int dynamicLight = LightManager.getLightLevelAtPos(pos.getX(), pos.getY(), pos.getZ());

		if (dynamicLight <= vanillaLight) {
			return original;
		}

		return LightCoordsUtil.smoothPack(dynamicLight, LightCoordsUtil.smoothSky(original));
	}
}
