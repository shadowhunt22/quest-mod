//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.entity;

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
	public Orb(EntityType<? extends LivingEntity> type, Level level) {
		super(type, level);

		this.setNoGravity(true);
		this.noPhysics = true;
	}

	@Override
	public void tick() {
		double targetY = this.getY() + Math.sin((this.tickCount + 3) * 2) * 0.75;
		double dy = targetY - this.getY();

		Vec3 motion = this.getDeltaMovement();
		this.setDeltaMovement(motion.x(), dy, motion.z());

		super.tick();

		this.resetFallDistance();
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

		return 8;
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
