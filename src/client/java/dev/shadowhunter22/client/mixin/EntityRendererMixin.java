//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client.mixin;

import dev.shadowhunter22.world.entity.LightSource;
import dev.shadowhunter22.client.light.LightManager;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
	@Unique
	private static final int MAX_SMOOTH_LIGHT_LEVEL = 240; // from LightCoordsUtil

	@ModifyReturnValue(
			method = "getPackedLightCoords",
			at = @At("RETURN")
	)
	private int modify(int original, @Local(argsOnly = true, name = "entity") Entity entity, @Local(argsOnly = true, name = "partialTickTime") float partialTicks) {
		int vanillaLight = LightCoordsUtil.smoothBlock(original);

		if (vanillaLight > MAX_SMOOTH_LIGHT_LEVEL) {
			return original;
		}

		if (entity instanceof LightSource source) {
			return LightCoordsUtil.pack(source.getLightLevel(), LightCoordsUtil.smoothSky(original));
		}

		Vec3 pos = entity.getPosition(partialTicks);

		int dynamicLightLevel = LightManager.getLightLevelAtPos(pos.x(), pos.y(), pos.z());
		int dynamicSmoothLightLevel = Math.clamp(Math.round(dynamicLightLevel * 16), 0, MAX_SMOOTH_LIGHT_LEVEL);

		if (vanillaLight > dynamicSmoothLightLevel) {
			return original;
		}

		return LightCoordsUtil.smoothPack(dynamicSmoothLightLevel, LightCoordsUtil.smoothSky(original));
	}
}
