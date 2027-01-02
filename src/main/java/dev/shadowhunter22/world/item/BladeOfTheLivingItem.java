//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.item;

import dev.shadowhunter22.attachment.ModDataAttachmentTypes;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

public class BladeOfTheLivingItem extends FolkloreItem{
	public BladeOfTheLivingItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		Vec3 lookAngle = player.getLookAngle()
				.scale(2.35f)
				.add(0, 0.35f, 0);

		Vec3 finalMovement = new Vec3(lookAngle.x, Math.clamp(lookAngle.y, 0.25f, 0.8f), lookAngle.z);

		player.setDeltaMovement(finalMovement);

		player.setAttached(ModDataAttachmentTypes.PLAYER_SWORD_DASHING_TICKS, 15);

		player.getCooldowns().addCooldown(new ItemStack(this), 80);

		return InteractionResult.SUCCESS;
	}
}
