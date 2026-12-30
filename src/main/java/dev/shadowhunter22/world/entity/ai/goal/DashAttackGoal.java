//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.entity.ai.goal;

import java.util.EnumSet;

import dev.shadowhunter22.world.entity.PhaseBossEntity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

public class DashAttackGoal extends BossGoal {
	private static final int DEFAULT_CHARGING_TIME = 20;

	int dashChargeProgress = 0;
	boolean doneChargingDash = false;

	private Vec3 lastThreatPos = Vec3.ZERO;
	private Vec3 trackedThreatVelocity = Vec3.ZERO;

	public DashAttackGoal(PhaseBossEntity boss) {
		super(boss);

		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		if (!this.boss.isInBossMode() || this.boss.getThreats().isEmpty()) {
			return false;
		}

		Entity entity = this.boss.getThreats().getFirst();

		if (entity == null) {
			return false;
		}

		if (!this.boss.hasLineOfSight(entity)) {
			return false;
		}

		return this.boss.getPhase() == PhaseBossEntity.Phase.SPECIAL_MOVE;
	}

	@Override
	public boolean canContinueToUse() {
		return this.canUse();
	}

	@Override
	public void start() {
		this.dashChargeProgress = 0;
		this.doneChargingDash = false;

		// TODO: PROPER IMPL OF SELECTING A THREAT

		if (this.boss.getThreats().getFirst() != null) {
			this.lastThreatPos = this.boss.getThreats().getFirst().getEyePosition();
		}
	}

	@Override
	public void stop() {
		this.dashChargeProgress = 0;
		this.doneChargingDash = false;
		this.lastThreatPos = Vec3.ZERO;
		this.trackedThreatVelocity = Vec3.ZERO;
	}

	@Override
	public void tick() {
		if (this.doneChargingDash) {
			Entity threat = this.boss.getThreats().getFirst();

			Vec3 velocity = this.boss.getDeltaMovement();
			double speed = velocity.length();

			if (speed > 0.05) {
				Vec3 threatPos = threat.getEyePosition().subtract(this.boss.getEyePosition()).normalize();
				Vec3 steeredMovement = velocity.normalize().scale(0.85).add(threatPos.scale(0.15)).normalize().scale(speed);

				this.boss.setDeltaMovement(steeredMovement);
			}
		}

		if (this.boss.getPhase() == PhaseBossEntity.Phase.SPECIAL_MOVE && !this.doneChargingDash) {
			this.dashChargeProgress++;

			Entity threat = this.boss.getThreats().getFirst();
			this.boss.getLookControl().setLookAt(threat.getX(), threat.getEyeY(), threat.getZ());

			Vec3 instantVel = threat.position().subtract(this.lastThreatPos);

			this.trackedThreatVelocity = this.trackedThreatVelocity.scale(0.6).add(instantVel.scale(0.4));
			this.lastThreatPos = threat.position();

			if (this.dashChargeProgress > DEFAULT_CHARGING_TIME) {
				this.dashChargeProgress = 0;
				this.doneChargingDash = true;

				this.dash();
			}
		}
	}

	private void dash() {
		Entity threat = this.boss.getThreats().getFirst();

		int ticks = 10;

		Vec3 threatPos = this.predictThreatNextPos(threat, ticks);
		Vec3 selfPos = this.boss.position();

		Vec3 vector = new Vec3(threatPos.x - selfPos.x, threatPos.y - selfPos.y, threatPos.z - selfPos.z);

		double distance = vector.length();
		double drag = 0.91;

		vector = vector.normalize().scale(this.calculateDashSpeed(distance, ticks, drag));

		this.boss.setDeltaMovement(vector);
	}

	private Vec3 predictThreatNextPos(Entity threat, int ticks) {
		Vec3 pos = threat.getEyePosition();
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