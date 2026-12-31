//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.item;

import dev.shadowhunter22.world.entity.Orb;
import dev.shadowhunter22.world.entity.type.ModEntityTypes;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class OrbItem extends FolkloreItem{
	public OrbItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level instanceof ServerLevel serverLevel) {
			double xRot = player.getXRot();
			double yRot = player.getYRot();

			float xd = -Mth.sin(yRot * (float) (Math.PI / 180.0)) * Mth.cos(xRot * (float) (Math.PI / 180.0));
			float yd = -Mth.sin((xRot) * (float) (Math.PI / 180.0));
			float zd = Mth.cos(yRot * (float) (Math.PI / 180.0)) * Mth.cos(xRot * (float) (Math.PI / 180.0));

			Orb orb = new Orb(ModEntityTypes.ORB, serverLevel);
			orb.setPos(player.getX(), player.getEyeY(), player.getZ());

			Vec3 movement = this.getMovementToShoot(level.getRandom(), xd, yd, zd, 2.2f);
			orb.setDeltaMovement(movement);

			orb.needsSync = true;

			orb.setOwner(player);

			serverLevel.addFreshEntity(orb);
		}

		if (!player.isCreative()) {
			player.getItemInHand(hand).shrink(1);
		}

		return InteractionResult.SUCCESS;
	}

	private Vec3 getMovementToShoot(RandomSource random, final double xd, final double yd, final double zd, final float pow) {
		return new Vec3(xd, yd, zd)
				.normalize()
				.add(
						random.triangle(0.0, 0.0172275), random.triangle(0.0, 0.0172275), random.triangle(0.0, 0.0172275)
				)
				.scale(pow);
	}

	@Override
	public int getDefaultMaxStackSize() {
		return 1;
	}
}
