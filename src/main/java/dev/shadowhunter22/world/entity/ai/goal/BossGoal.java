//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.world.entity.ai.goal;

import dev.shadowhunter22.world.entity.PhaseBossEntity;

import net.minecraft.world.entity.ai.goal.Goal;

public abstract class BossGoal extends Goal {
	protected final PhaseBossEntity boss;

	public BossGoal(PhaseBossEntity boss) {
		this.boss = boss;
	}
}
