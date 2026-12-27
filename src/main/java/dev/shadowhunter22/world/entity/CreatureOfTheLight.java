//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.entity;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class CreatureOfTheLight extends Monster {
	private final List<Entity> threats = new ArrayList<>();

	public CreatureOfTheLight(EntityType<? extends Monster> type, Level level) {
		super(type, level);

		this.moveControl = new FlyingMoveControl<>(this, 20, true);

		this.setItemInHand(InteractionHand.MAIN_HAND, Items.NETHERITE_SWORD.getDefaultInstance());
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();

		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(10, new DashAttackGoal(this, false));
	}

	@Override
	public void tick() {
		super.tick();

		this.findThreats();
		Entity threat = this.threats.getFirst();

		Vec3 pos = threat.position();
		Vec3 velocity = threat.getDeltaMovement();

		double drag = 0.91;

		boolean onGround = threat.onGround();

		for (int i = 0; i < 20; i++) {
			Vec3 nextPos = pos.add(velocity);

			if (!onGround) {
				velocity = new Vec3(velocity.x * drag, (velocity.y - 0.08) * 0.98, velocity.z * drag);
			}

			pos = nextPos;
		}

		this.fallDistance = 0;

		this.setNoGravity(true);
	}

	private void findThreats() {
		this.threats.clear();
		this.threats.add(CreatureOfTheLight.this.level().getNearestPlayer(CreatureOfTheLight.this, 1000));
	}

	@Override
	protected void checkFallDamage(boolean onGround, BlockState onState, BlockPos pos) {
		if (onGround) {
			this.setDeltaMovement(this.getDeltaMovement().x, 0.25f, this.getDeltaMovement().z);
		}
	}

	@Override
	public void travel(Vec3 input) {
		this.travelFlying(input, this.getSpeed());
	}

	private class DashAttackGoal extends TargetGoal {
		private static final int DEFAULT_ATTACK_COOLDOWN = 60;
		private static final int DEFAULT_CHARGING_TIME = 10;

		int charging = 0;
		int attackCooldown = 0;

		private Vec3 lastThreatPos = Vec3.ZERO;
		private Vec3 trackedThreatVelocity = Vec3.ZERO;

		DashAttackGoal(Mob mob, boolean mustSee) {
			super(mob, mustSee);

			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			return !CreatureOfTheLight.this.threats.isEmpty();
		}

		@Override
		public void tick() {
			if (this.attackCooldown > 45) {
				Entity threat = CreatureOfTheLight.this.threats.getFirst();

				Vec3 velocity = CreatureOfTheLight.this.getDeltaMovement();
				double speed = velocity.length();

				if (speed > 0.05) {
					Vec3 threatPos = threat.getEyePosition().subtract(CreatureOfTheLight.this.position()).normalize();
					Vec3 steeredMovement = velocity.normalize().scale(0.85).add(threatPos.scale(0.15)).normalize().scale(speed);

					CreatureOfTheLight.this.setDeltaMovement(steeredMovement);
				}
			}

			if (this.attackCooldown > 0) {
				Entity threat = CreatureOfTheLight.this.threats.getFirst();

				if (CreatureOfTheLight.this.getBoundingBox().inflate(0.8).intersects(threat.getBoundingBox())) {
					CreatureOfTheLight.this.doHurtTarget(getServerLevel(CreatureOfTheLight.this.level()), threat);
				}

				--this.attackCooldown;
			}

			if (this.attackCooldown == 0) {
				this.charging++;

				Entity threat = CreatureOfTheLight.this.threats.getFirst();
				this.mob.getLookControl().setLookAt(threat.getX(), threat.getEyeY(), threat.getZ());

				Vec3 instantVel = threat.position().subtract(this.lastThreatPos);

				this.trackedThreatVelocity = this.trackedThreatVelocity.scale(0.6).add(instantVel.scale(0.4));
				this.lastThreatPos = threat.position();

				if (this.charging > DEFAULT_CHARGING_TIME) {
					this.charging = 0;

					this.dash();
				}
			}
		}

		private void dash() {
			Entity threat = CreatureOfTheLight.this.threats.getFirst();

			int ticks = 10;

			Vec3 threatPos = this.predictThreatNextPos(threat, ticks);
			Vec3 selfPos = CreatureOfTheLight.this.position();

			Vec3 vector = new Vec3(threatPos.x - selfPos.x, threatPos.y - selfPos.y, threatPos.z - selfPos.z);

			double distance = vector.length();
			double drag = 0.91;

			vector = vector.normalize().scale(this.calculateDashSpeed(distance, ticks, drag));

			CreatureOfTheLight.this.setDeltaMovement(vector);

			this.attackCooldown = DEFAULT_ATTACK_COOLDOWN;
		}

		private Vec3 predictThreatNextPos(Entity threat, int ticks) {
			Vec3 pos = threat.position();
			Vec3 velocity = this.trackedThreatVelocity;

			boolean onGround = threat.onGround();

			if (onGround) {
				velocity = new Vec3(velocity.x, 0.0, velocity.z);
			}

			double drag = 0.91;

			for (int i = 0; i < ticks; i++) {
				Vec3 nextPos = pos.add(velocity);

				if (!onGround) {
					velocity = new Vec3(velocity.x * drag, (velocity.y - 0.08) * 0.98, velocity.z * drag);
				}

				pos = nextPos;
			}

			return pos;
		}

		private double calculateDashSpeed(double distance, int ticks, double drag) {
			if (ticks <= 0) {
				return 0;
			}

			if (Math.abs(1.0 - drag) < 1e-9) {
				return (distance / ticks);
			}

			double numerator = distance * (1 - drag);
			double denominator = 1 - Math.pow(drag, ticks);

			if (Math.abs(denominator) < 1e-12) {
				return (float) (distance / ticks);
			}

			return numerator / denominator;
		}
	}
}
