//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.entity;

import dev.shadowhunter22.sounds.ModSounds;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class Orb extends AnchoredLivingEntity implements LightSource {
	private double anchorY = 0.0;
	private boolean hasAnchor = false;

	public Orb(EntityType<? extends LivingEntity> type, Level level) {
		super(type, level);

		this.setNoGravity(true);
	}

	@Override
	public void tick() {
		super.tick();

		if (!this.hasAnchor) {
			Vec3 velocity = this.getDeltaMovement();

			if (velocity.lengthSqr() < 0.0025 || this.horizontalCollision || this.verticalCollision) {
				this.anchorY = this.getY();
				this.hasAnchor = true;

				this.setDeltaMovement(Vec3.ZERO);
			} else {
				this.setDeltaMovement(velocity.scale(0.84));
			}

			return;
		}

		if (this.deathTime == 0) {
			double targetY = this.anchorY + Math.sin((this.tickCount + 3) * 0.1) * 0.45;
			double dy = targetY - this.getY();

			this.setDeltaMovement(0, dy, 0);
		} else {
			this.setDeltaMovement(0, 0, 0);
		}
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		// TODO: POLISH
		this.playBreakingSound();

		return super.hurtServer(level, source, damage);
	}

	private void playBreakingSound() {
		this.playSound(ModSounds.ORB_BREAKING, this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
	}

	@Override
	protected void tickDeath() {
		this.deathTime++;

		if (this.deathTime >= 40 && !this.level().isClientSide() && !this.isRemoved()) {
			this.level().broadcastEntityEvent(this, (byte)60);

			this.remove(Entity.RemovalReason.KILLED);
		}
	}

	@Override
	public int getLightLevel() {
		float health = this.getHealth() / this.getMaxHealth();

		if (health > 0.75f) {
			return 15;
		} else if (health > 0.50f) {
			return 12;
		} else if (health > 0.25f) {
			return 10;
		}

		return this.getHealth() <= 0.0 ? 0 : 8;
	}

	@Override
	public Vec3 getSourcePosition() {
		return this.getClientPosition();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return LivingEntity.createLivingAttributes()
				.add(Attributes.SCALE, 2.0f)
				.add(Attributes.MAX_HEALTH, 50.0f);
	}

	@Override
	public HumanoidArm getMainArm() {
		return HumanoidArm.LEFT;
	}
}
