//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client.mixin;

import java.util.List;

import dev.shadowhunter22.world.entity.InteractableEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
	@Shadow
	@Nullable
	public ClientLevel level;

	@Shadow
	@Nullable
	public LocalPlayer player;

	@Inject(
			method = "handleKeybinds",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;isServerControlledInventory()Z"
			),
			cancellable = true
	)
	private void handleKeybinds(CallbackInfo ci) {
		List<Entity> entities = this.level.getEntities(this.player, this.player.getBoundingBox().inflate(2));

		if (entities.stream().anyMatch(entity -> entity instanceof InteractableEntity)) {
			System.out.println("Interaction!");

			// TODO:
			//  - SEND PACKET TO SERVER TO STOP THE ENTITY AND INTERACTING PLAYER FROM MOVING AROUND
			//  - CREATE A DATAPACK SYSTEM TO DEFINE A TEXT GIVEN THE CURRENT STATE OF THE QUEST (FOR NOW, NEED TO KNOW IF THE PARTY HAS THE ITEM NECESSARY TO TALK TO THE CREATURE OF THE LIGHT)
			//  - CREATE A HUD RENDERER THAT RENDERS SAID TEXT TO ADVANCE THE PARTY FORWARD IN THEIR QUEST

			ci.cancel();
		}
	}
}