//
// Copyright (c) 2026 by ShadowHunter22. All rights reserved.
// See LICENSE file in the project root for details.
//

package dev.shadowhunter22.client.renderer.entity.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class OrbRenderState extends LivingEntityRenderState {
	public float health;
	public float maxHealth;
	public float deathOpacityTime;

	public void setHealth(float health) {
		this.health = health;
	}

	public void setMaxHealth(float maxHealth) {
		this.maxHealth = maxHealth;
	}
}
