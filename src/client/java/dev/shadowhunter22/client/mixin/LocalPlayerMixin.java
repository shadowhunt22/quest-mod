//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client.mixin;

import dev.shadowhunter22.client.duck.LocalPlayerDuck;

import net.minecraft.client.player.LocalPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin implements LocalPlayerDuck {
	@Unique
	private boolean interactingWithInteractableEntity = false;

	@Override
	public boolean quest_mod$isInteractingWithInteractableEntity() {
		return this.interactingWithInteractableEntity;
	}

	@Override
	public void quest_mod$setInteractingWithInteractableEntity(boolean value) {
		this.interactingWithInteractableEntity = value;
	}
}
