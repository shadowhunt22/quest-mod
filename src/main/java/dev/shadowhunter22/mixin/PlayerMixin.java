//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.mixin;

import dev.shadowhunter22.world.entity.Orb;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

@Mixin(Player.class)
public class PlayerMixin {
	@WrapMethod(
			method = "damageStatsAndHearts"
	)
	private void cancelDamageHeartsForOrb(Entity entity, float oldLivingEntityHealth, Operation<Void> original) {
		if (entity instanceof Orb) {
			return;
		}

		original.call(entity, oldLivingEntityHealth);
	}
}
