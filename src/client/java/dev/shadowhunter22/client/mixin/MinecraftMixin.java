//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client.mixin;

import java.util.List;

import dev.shadowhunter22.client.renderer.level.InteractionKeyRenderer;
import dev.shadowhunter22.network.c2s.InteractionWithInteractableEntityC2SPayload;
import dev.shadowhunter22.world.entity.InteractableEntity;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

@Debug(export = true)
@Mixin(Minecraft.class)
public class MinecraftMixin {
	@Shadow
	@Nullable
	public ClientLevel level;

	@Shadow
	@Nullable
	public LocalPlayer player;

	@ModifyExpressionValue(
			method = "handleKeybinds",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/KeyMapping;consumeClick()Z",
					ordinal = 4
			)
	)
	private boolean handleKeybinds(boolean original) {
		if (original) {
			Entity interactableEntity = this.findInteractableEntity();

			if (interactableEntity == null || !((InteractableEntity) interactableEntity).isInteractable()) {
				return original;
			}

			if (InteractionKeyRenderer.isInteractableEntityWithinView(this.player, interactableEntity)) {
				ClientPlayNetworking.send(new InteractionWithInteractableEntityC2SPayload(interactableEntity.getUUID(), this.player.getUUID(), true));

				return false;
			}
		}

		return original;
	}

	@Unique
	private @Nullable Entity findInteractableEntity() {
		List<Entity> entities = this.level.getEntities(this.player, this.player.getBoundingBox().inflate(2));

		if (entities.isEmpty()) {
			return null;
		}

		return entities
				.stream()
				.filter(entity -> entity instanceof InteractableEntity)
				.findAny()
				.orElse(null);
	}
}