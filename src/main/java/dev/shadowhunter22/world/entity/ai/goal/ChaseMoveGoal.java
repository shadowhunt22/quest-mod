//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.entity.ai.goal;

import java.util.EnumSet;
import java.util.List;

import dev.shadowhunter22.world.entity.PhaseBossEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;

import org.jetbrains.annotations.Nullable;

public class ChaseMoveGoal extends BossGoal {
	private @Nullable BlockPos targetMovePos = null;
	private int remainingTicksToMoveToTarget = 0;

	public ChaseMoveGoal(PhaseBossEntity boss) {
		super(boss);

		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		if (this.boss.getPhase() != PhaseBossEntity.Phase.CHASING || this.boss.getThreats().isEmpty()) {
			return false;
		}

		this.targetMovePos = this.getNextTargetPos();

		return this.targetMovePos != null;
	}

	@Override
	public boolean canContinueToUse() {
		if (this.targetMovePos == null || this.remainingTicksToMoveToTarget <= 0) {
			return false;
		}

		return this.boss.getPhase() == PhaseBossEntity.Phase.CHASING && this.boss.distanceToSqr(
				this.targetMovePos.getX() + 0.5,
				this.targetMovePos.getY() + 0.5,
				this.targetMovePos.getZ() + 0.5
		) > 2.25;
	}

	@Override
	public void tick() {
		this.remainingTicksToMoveToTarget--;

		if (!this.boss.getMoveControl().hasWanted()) {
			this.boss.getMoveControl().setWantedPosition(
					this.targetMovePos.getX(),
					this.targetMovePos.getY(),
					this.targetMovePos.getZ(),
					2f
			);
		}
	}

	@Override
	public void start() {
		this.remainingTicksToMoveToTarget = 20;

		this.targetMovePos = this.getNextTargetPos();

		if (this.targetMovePos == null) {
			return;
		}

		this.boss.getMoveControl().setWantedPosition(
				this.targetMovePos.getX() + 0.5,
				this.targetMovePos.getY() + 0.5,
				this.targetMovePos.getZ() + 0.5,
				3f
		);
	}

	@Override
	public void stop() {
		this.targetMovePos = null;
		this.remainingTicksToMoveToTarget = 0;
	}

	public @Nullable BlockPos getNextTargetPos() {
		List<Entity> threats = this.boss.getThreats();

		if (threats.isEmpty()) {
			return null;
		}

		return threats.getFirst()
				.blockPosition()
				.above(3);
	}
}
